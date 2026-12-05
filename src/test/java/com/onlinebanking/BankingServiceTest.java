package com.onlinebanking;

import com.onlinebanking.dao.UserDAO;
import com.onlinebanking.model.BankAccount;
import com.onlinebanking.model.ServiceResult;
import com.onlinebanking.model.Transaction;
import com.onlinebanking.model.User;
import com.onlinebanking.service.BankingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;

class BankingServiceTest {

    private BankingService bankingService;
    private UserDAO userDAO;
    private User alice;
    private User bob;
    private BankAccount aliceChecking;
    private BankAccount aliceSavings;
    private BankAccount bobChecking;

    @BeforeEach
    void setUp() throws SQLException {
        TestDatabaseHelper.initCleanDatabase();
        bankingService = new BankingService();
        userDAO = new UserDAO();
        alice = userDAO.findByUsername("alice").orElseThrow();
        bob = userDAO.findByUsername("bob").orElseThrow();

        List<BankAccount> aliceAccs = bankingService.getUserAccounts(alice.getUserId());
        aliceChecking = aliceAccs.stream().filter(a -> "CHECKING".equals(a.getAccountType())).findFirst().orElseThrow();
        aliceSavings = aliceAccs.stream().filter(a -> "SAVINGS".equals(a.getAccountType())).findFirst().orElseThrow();

        bobChecking = bankingService.getUserAccounts(bob.getUserId()).stream()
                .filter(a -> "CHECKING".equals(a.getAccountType())).findFirst().orElseThrow();
    }

    @Test
    void openAccountCreatesSavingsAccountWithDefaultInterestAndOpeningDeposit() {
        ServiceResult<BankAccount> res = bankingService.openAccount(
                alice.getUserId(), "SAVINGS", new BigDecimal("500.00"));
        assertTrue(res.isSuccess(), res.getMessage());

        BankAccount created = res.getData();
        assertEquals("SAVINGS", created.getAccountType());
        assertEquals(new BigDecimal("500.00"), created.getBalance());
        assertEquals(new BigDecimal("3.50"), created.getInterestRate());
    }

    @Test
    void depositValidatesPositiveAmountAndUpdatesBigDecimalBalance() {
        assertFalse(bankingService.deposit(alice.getUserId(), aliceChecking.getAccountId(), BigDecimal.ZERO, "Zero").isSuccess());
        assertFalse(bankingService.deposit(alice.getUserId(), aliceChecking.getAccountId(), new BigDecimal("-50.00"), "Neg").isSuccess());

        BigDecimal before = aliceChecking.getBalance();
        ServiceResult<Transaction> res = bankingService.deposit(
                alice.getUserId(), aliceChecking.getAccountId(), new BigDecimal("250.75"), "Bonus deposit");
        assertTrue(res.isSuccess(), res.getMessage());

        BankAccount updated = bankingService.getOwnedAccount(alice.getUserId(), aliceChecking.getAccountId()).orElseThrow();
        assertEquals(before.add(new BigDecimal("250.75")), updated.getBalance());
    }

    @Test
    void withdrawRejectsInsufficientBalanceAndUpdatesValidWithdrawal() {
        BigDecimal huge = aliceChecking.getBalance().add(new BigDecimal("100.00"));
        ServiceResult<Transaction> overdraw = bankingService.withdraw(
                alice.getUserId(), aliceChecking.getAccountId(), huge, "Overdraw");
        assertFalse(overdraw.isSuccess());
        assertTrue(overdraw.getMessage().toLowerCase().contains("insufficient"));

        // Ensure balance did not change
        BankAccount afterFail = bankingService.getOwnedAccount(alice.getUserId(), aliceChecking.getAccountId()).orElseThrow();
        assertEquals(aliceChecking.getBalance(), afterFail.getBalance());

        ServiceResult<Transaction> ok = bankingService.withdraw(
                alice.getUserId(), aliceChecking.getAccountId(), new BigDecimal("150.25"), "Groceries");
        assertTrue(ok.isSuccess(), ok.getMessage());

        BankAccount afterOk = bankingService.getOwnedAccount(alice.getUserId(), aliceChecking.getAccountId()).orElseThrow();
        assertEquals(aliceChecking.getBalance().subtract(new BigDecimal("150.25")), afterOk.getBalance());
    }

    @Test
    void transferMovesMoneyAtomicallyRecordsBothSidesAndPreventsSameAccountOrUnauthorized() {
        // Prevent self-transfer
        assertFalse(bankingService.transfer(
                alice.getUserId(), aliceChecking.getAccountId(), aliceChecking.getAccountId(),
                new BigDecimal("10.00"), "Self").isSuccess());

        // Prevent unauthorized transfer from Bob's account by Alice
        assertFalse(bankingService.transfer(
                alice.getUserId(), bobChecking.getAccountId(), aliceChecking.getAccountId(),
                new BigDecimal("10.00"), "Steal").isSuccess());

        BigDecimal srcBefore = aliceChecking.getBalance();
        BigDecimal dstBefore = bobChecking.getBalance();
        BigDecimal transferAmt = new BigDecimal("300.50");

        ServiceResult<Transaction> res = bankingService.transferByAccountNumber(
                alice.getUserId(), aliceChecking.getAccountId(), bobChecking.getAccountNumber(),
                transferAmt, "Rent share");
        assertTrue(res.isSuccess(), res.getMessage());

        BankAccount srcAfter = bankingService.getOwnedAccount(alice.getUserId(), aliceChecking.getAccountId()).orElseThrow();
        BankAccount dstAfter = bankingService.getOwnedAccount(bob.getUserId(), bobChecking.getAccountId()).orElseThrow();

        assertEquals(srcBefore.subtract(transferAmt), srcAfter.getBalance());
        assertEquals(dstBefore.add(transferAmt), dstAfter.getBalance());

        // Verify both sides of transaction were recorded for respective owners
        List<Transaction> aliceTx = bankingService.getCustomerTransactions(
                alice.getUserId(), aliceChecking.getAccountId(), "TRANSFER_OUT", null, null, null, 20);
        assertFalse(aliceTx.isEmpty());
        assertEquals(transferAmt, aliceTx.get(0).getAmount());

        List<Transaction> bobTx = bankingService.getCustomerTransactions(
                bob.getUserId(), bobChecking.getAccountId(), "TRANSFER_IN", null, null, null, 20);
        assertFalse(bobTx.isEmpty());
        assertEquals(transferAmt, bobTx.get(0).getAmount());
    }

    @Test
    void transferRollbackWhenDestinationAccountDoesNotExistLeavesSourceUnchanged() {
        BigDecimal before = aliceChecking.getBalance();
        ServiceResult<Transaction> failed = bankingService.transfer(
                alice.getUserId(), aliceChecking.getAccountId(), 999999L,
                new BigDecimal("100.00"), "Bad target");
        assertFalse(failed.isSuccess());

        BankAccount after = bankingService.getOwnedAccount(alice.getUserId(), aliceChecking.getAccountId()).orElseThrow();
        assertEquals(before, after.getBalance());
    }

    @Test
    void concurrentTransfersNeverLoseOrDuplicateMoney() throws Exception {
        BigDecimal initialCombined = aliceChecking.getBalance().add(aliceSavings.getBalance());

        ExecutorService pool = Executors.newFixedThreadPool(8);
        List<Callable<ServiceResult<Transaction>>> tasks = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            final int idx = i;
            tasks.add(() -> {
                if (idx % 2 == 0) {
                    return bankingService.transfer(
                            alice.getUserId(), aliceChecking.getAccountId(), aliceSavings.getAccountId(),
                            new BigDecimal("25.00"), "Concurrent A->B " + idx);
                } else {
                    return bankingService.transfer(
                            alice.getUserId(), aliceSavings.getAccountId(), aliceChecking.getAccountId(),
                            new BigDecimal("25.00"), "Concurrent B->A " + idx);
                }
            });
        }

        List<Future<ServiceResult<Transaction>>> futures = pool.invokeAll(tasks);
        pool.shutdown();
        for (Future<ServiceResult<Transaction>> f : futures) {
            assertTrue(f.get().isSuccess(), "Concurrent transfer should succeed cleanly without deadlock");
        }

        BankAccount chkAfter = bankingService.getOwnedAccount(alice.getUserId(), aliceChecking.getAccountId()).orElseThrow();
        BankAccount savAfter = bankingService.getOwnedAccount(alice.getUserId(), aliceSavings.getAccountId()).orElseThrow();
        assertEquals(initialCombined, chkAfter.getBalance().add(savAfter.getBalance()));
    }

    @Test
    void customerTransactionHistoryIsScopedToOwnerAndSupportsFilters() {
        List<Transaction> aliceToday = bankingService.getCustomerTransactions(
                alice.getUserId(), null, null, LocalDate.now(), LocalDate.now(), null, 50);
        assertFalse(aliceToday.isEmpty());
        assertTrue(aliceToday.stream().allMatch(t -> t.getUserId() == alice.getUserId()));

        List<Transaction> depositsOnly = bankingService.getCustomerTransactions(
                alice.getUserId(), null, "DEPOSIT", null, null, "Payroll", 50);
        assertFalse(depositsOnly.isEmpty());
        assertTrue(depositsOnly.stream().allMatch(t -> "DEPOSIT".equals(t.getTransactionType())));
    }
}
