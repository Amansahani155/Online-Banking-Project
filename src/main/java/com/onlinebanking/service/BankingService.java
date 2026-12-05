package com.onlinebanking.service;

import com.onlinebanking.config.DBConnection;
import com.onlinebanking.dao.AccountDAO;
import com.onlinebanking.dao.SystemSettingDAO;
import com.onlinebanking.dao.TransactionDAO;
import com.onlinebanking.model.BankAccount;
import com.onlinebanking.model.ServiceResult;
import com.onlinebanking.model.Transaction;
import com.onlinebanking.util.ValidationUtil;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Core banking business logic with BigDecimal precision, ownership validation,
 * atomic JDBC transactions (commit/rollback), and deadlock-free row locking.
 */
public class BankingService {

    private final AccountDAO accountDAO;
    private final TransactionDAO transactionDAO;
    private final SystemSettingDAO settingDAO;

    public BankingService() {
        this(new AccountDAO(), new TransactionDAO(), new SystemSettingDAO());
    }

    public BankingService(AccountDAO accountDAO, TransactionDAO transactionDAO, SystemSettingDAO settingDAO) {
        this.accountDAO = accountDAO;
        this.transactionDAO = transactionDAO;
        this.settingDAO = settingDAO;
    }

    public List<BankAccount> getUserAccounts(long userId) {
        try {
            return accountDAO.findByUserId(userId);
        } catch (SQLException ex) {
            return Collections.emptyList();
        }
    }

    public Optional<BankAccount> getOwnedAccount(long userId, long accountId) {
        try {
            Optional<BankAccount> opt = accountDAO.findById(accountId);
            if (opt.isPresent() && opt.get().getUserId() == userId) {
                return opt;
            }
            return Optional.empty();
        } catch (SQLException ex) {
            return Optional.empty();
        }
    }

    public BigDecimal getTotalBalance(long userId) {
        BigDecimal total = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        for (BankAccount acc : getUserAccounts(userId)) {
            if (!"CLOSED".equalsIgnoreCase(acc.getStatus())) {
                total = total.add(acc.getBalance());
            }
        }
        return total;
    }

    public ServiceResult<BankAccount> openAccount(long userId, String rawAccountType, BigDecimal initialDeposit) {
        String type = ValidationUtil.trimToEmpty(rawAccountType).toUpperCase();
        if (!"CHECKING".equals(type) && !"SAVINGS".equals(type)) {
            return ServiceResult.fail("Account type must be CHECKING or SAVINGS.");
        }
        BigDecimal deposit = initialDeposit != null
                ? initialDeposit.setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        if (deposit.compareTo(BigDecimal.ZERO) < 0) {
            return ServiceResult.fail("Opening deposit cannot be negative.");
        }

        Connection conn = null;
        try {
            BigDecimal maxDeposit = settingDAO.getDecimalValue("max_deposit_limit", new BigDecimal("50000.00"));
            if (deposit.compareTo(maxDeposit) > 0) {
                return ServiceResult.fail("Opening deposit cannot exceed $" + maxDeposit + ".");
            }

            BigDecimal interestRate = "SAVINGS".equals(type)
                    ? settingDAO.getDecimalValue("default_savings_interest_rate", new BigDecimal("3.50"))
                    : new BigDecimal("0.00");

            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            String prefix = "CHECKING".equals(type) ? "CHK" : "SAV";
            String accountNumber = AuthService.generateUniqueAccountNumber(conn, prefix);

            BankAccount account = new BankAccount();
            account.setAccountNumber(accountNumber);
            account.setUserId(userId);
            account.setAccountType(type);
            account.setBalance(deposit);
            account.setInterestRate(interestRate);
            account.setStatus("ACTIVE");
            accountDAO.create(conn, account);

            if (deposit.compareTo(BigDecimal.ZERO) > 0) {
                Transaction tx = buildTransaction(
                        "OPENING_DEPOSIT",
                        deposit,
                        deposit,
                        null,
                        account.getAccountId(),
                        null,
                        accountNumber,
                        userId,
                        "Opening deposit for new " + type.toLowerCase() + " account"
                );
                transactionDAO.create(conn, tx);
            }

            conn.commit();
            return ServiceResult.ok("New " + type + " account " + accountNumber + " opened successfully.", account);
        } catch (SQLException ex) {
            DBConnection.rollbackQuietly(conn);
            return ServiceResult.fail("Could not open new account due to a database error.");
        } finally {
            closeTransactionalConnection(conn);
        }
    }

    public ServiceResult<Transaction> deposit(long userId, long accountId, BigDecimal rawAmount, String rawDescription) {
        if (rawAmount == null || rawAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return ServiceResult.fail("Deposit amount must be greater than zero.");
        }
        BigDecimal amount = rawAmount.setScale(2, RoundingMode.HALF_UP);
        String description = ValidationUtil.trimToEmpty(rawDescription);
        if (description.isEmpty()) {
            description = "Customer deposit";
        } else if (description.length() > 255) {
            description = description.substring(0, 255);
        }

        Connection conn = null;
        try {
            BigDecimal minAmount = settingDAO.getDecimalValue("min_transaction_amount", new BigDecimal("1.00"));
            BigDecimal maxDeposit = settingDAO.getDecimalValue("max_deposit_limit", new BigDecimal("50000.00"));
            if (amount.compareTo(minAmount) < 0) {
                return ServiceResult.fail("Minimum deposit amount is $" + minAmount + ".");
            }
            if (amount.compareTo(maxDeposit) > 0) {
                return ServiceResult.fail("Deposit exceeds maximum limit of $" + maxDeposit + ".");
            }

            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            Optional<BankAccount> optAcc = accountDAO.findByIdForUpdate(conn, accountId);
            if (optAcc.isEmpty() || optAcc.get().getUserId() != userId) {
                DBConnection.rollbackQuietly(conn);
                return ServiceResult.fail("Account not found or access denied.");
            }
            BankAccount account = optAcc.get();
            if (!account.isActive()) {
                DBConnection.rollbackQuietly(conn);
                return ServiceResult.fail("Cannot deposit to a " + account.getStatus().toLowerCase() + " account.");
            }

            BigDecimal newBalance = account.getBalance().add(amount).setScale(2, RoundingMode.HALF_UP);
            if (!accountDAO.updateBalance(conn, accountId, newBalance)) {
                DBConnection.rollbackQuietly(conn);
                return ServiceResult.fail("Failed to update account balance.");
            }

            Transaction tx = buildTransaction(
                    "DEPOSIT",
                    amount,
                    newBalance,
                    null,
                    accountId,
                    null,
                    account.getAccountNumber(),
                    userId,
                    description
            );
            transactionDAO.create(conn, tx);

            conn.commit();
            return ServiceResult.ok("Deposited $" + amount + " into " + account.getAccountNumber() +
                    ". New balance: $" + newBalance + ".", tx);
        } catch (SQLException ex) {
            DBConnection.rollbackQuietly(conn);
            return ServiceResult.fail("Deposit failed due to a database error.");
        } finally {
            closeTransactionalConnection(conn);
        }
    }

    public ServiceResult<Transaction> withdraw(long userId, long accountId, BigDecimal rawAmount, String rawDescription) {
        if (rawAmount == null || rawAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return ServiceResult.fail("Withdrawal amount must be greater than zero.");
        }
        BigDecimal amount = rawAmount.setScale(2, RoundingMode.HALF_UP);
        String description = ValidationUtil.trimToEmpty(rawDescription);
        if (description.isEmpty()) {
            description = "Customer withdrawal";
        } else if (description.length() > 255) {
            description = description.substring(0, 255);
        }

        Connection conn = null;
        try {
            BigDecimal minAmount = settingDAO.getDecimalValue("min_transaction_amount", new BigDecimal("1.00"));
            BigDecimal maxWithdrawal = settingDAO.getDecimalValue("max_withdrawal_limit", new BigDecimal("10000.00"));
            if (amount.compareTo(minAmount) < 0) {
                return ServiceResult.fail("Minimum withdrawal amount is $" + minAmount + ".");
            }
            if (amount.compareTo(maxWithdrawal) > 0) {
                return ServiceResult.fail("Withdrawal exceeds maximum single limit of $" + maxWithdrawal + ".");
            }

            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            Optional<BankAccount> optAcc = accountDAO.findByIdForUpdate(conn, accountId);
            if (optAcc.isEmpty() || optAcc.get().getUserId() != userId) {
                DBConnection.rollbackQuietly(conn);
                return ServiceResult.fail("Account not found or access denied.");
            }
            BankAccount account = optAcc.get();
            if (!account.isActive()) {
                DBConnection.rollbackQuietly(conn);
                return ServiceResult.fail("Cannot withdraw from a " + account.getStatus().toLowerCase() + " account.");
            }
            if (account.getBalance().compareTo(amount) < 0) {
                DBConnection.rollbackQuietly(conn);
                return ServiceResult.fail("Insufficient funds. Available balance: $" + account.getBalance() + ".");
            }

            BigDecimal newBalance = account.getBalance().subtract(amount).setScale(2, RoundingMode.HALF_UP);
            if (!accountDAO.updateBalance(conn, accountId, newBalance)) {
                DBConnection.rollbackQuietly(conn);
                return ServiceResult.fail("Failed to update account balance.");
            }

            Transaction tx = buildTransaction(
                    "WITHDRAWAL",
                    amount,
                    newBalance,
                    accountId,
                    null,
                    account.getAccountNumber(),
                    null,
                    userId,
                    description
            );
            transactionDAO.create(conn, tx);

            conn.commit();
            return ServiceResult.ok("Withdrew $" + amount + " from " + account.getAccountNumber() +
                    ". Remaining balance: $" + newBalance + ".", tx);
        } catch (SQLException ex) {
            DBConnection.rollbackQuietly(conn);
            return ServiceResult.fail("Withdrawal failed due to a database error.");
        } finally {
            closeTransactionalConnection(conn);
        }
    }

    public ServiceResult<Transaction> transferByAccountNumber(long userId, long sourceAccountId,
                                                            String destinationAccountNumber,
                                                            BigDecimal rawAmount, String rawDescription) {
        String cleanDestNum = ValidationUtil.trimToEmpty(destinationAccountNumber).toUpperCase();
        if (!ValidationUtil.isValidAccountNumber(cleanDestNum)) {
            return ServiceResult.fail("Please enter a valid destination account number.");
        }
        try {
            Optional<BankAccount> destOpt = accountDAO.findByAccountNumber(cleanDestNum);
            if (destOpt.isEmpty()) {
                return ServiceResult.fail("Destination account " + cleanDestNum + " was not found.");
            }
            return transfer(userId, sourceAccountId, destOpt.get().getAccountId(), rawAmount, rawDescription);
        } catch (SQLException ex) {
            return ServiceResult.fail("Transfer failed while looking up destination account.");
        }
    }

    public ServiceResult<Transaction> transfer(long userId, long sourceAccountId, long destinationAccountId,
                                               BigDecimal rawAmount, String rawDescription) {
        if (sourceAccountId == destinationAccountId) {
            return ServiceResult.fail("Source and destination accounts cannot be the same.");
        }
        if (rawAmount == null || rawAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return ServiceResult.fail("Transfer amount must be greater than zero.");
        }
        BigDecimal amount = rawAmount.setScale(2, RoundingMode.HALF_UP);
        String note = ValidationUtil.trimToEmpty(rawDescription);
        if (note.length() > 200) {
            note = note.substring(0, 200);
        }

        Connection conn = null;
        try {
            BigDecimal minAmount = settingDAO.getDecimalValue("min_transaction_amount", new BigDecimal("1.00"));
            BigDecimal maxTransfer = settingDAO.getDecimalValue("max_transfer_limit", new BigDecimal("25000.00"));
            if (amount.compareTo(minAmount) < 0) {
                return ServiceResult.fail("Minimum transfer amount is $" + minAmount + ".");
            }
            if (amount.compareTo(maxTransfer) > 0) {
                return ServiceResult.fail("Transfer exceeds maximum single limit of $" + maxTransfer + ".");
            }

            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // Lock accounts in deterministic ascending ID order to avoid deadlocks under concurrent transfers
            long firstId = Math.min(sourceAccountId, destinationAccountId);
            long secondId = Math.max(sourceAccountId, destinationAccountId);

            Optional<BankAccount> firstOpt = accountDAO.findByIdForUpdate(conn, firstId);
            Optional<BankAccount> secondOpt = accountDAO.findByIdForUpdate(conn, secondId);
            if (firstOpt.isEmpty() || secondOpt.isEmpty()) {
                DBConnection.rollbackQuietly(conn);
                return ServiceResult.fail("Source or destination account does not exist.");
            }

            BankAccount src = firstId == sourceAccountId ? firstOpt.get() : secondOpt.get();
            BankAccount dst = firstId == destinationAccountId ? firstOpt.get() : secondOpt.get();

            if (src.getUserId() != userId) {
                DBConnection.rollbackQuietly(conn);
                return ServiceResult.fail("Unauthorized: You do not own the selected source account.");
            }
            if (!src.isActive()) {
                DBConnection.rollbackQuietly(conn);
                return ServiceResult.fail("Source account is " + src.getStatus().toLowerCase() + " and cannot send funds.");
            }
            if (!dst.isActive()) {
                DBConnection.rollbackQuietly(conn);
                return ServiceResult.fail("Destination account is " + dst.getStatus().toLowerCase() + " and cannot receive funds.");
            }
            if (src.getBalance().compareTo(amount) < 0) {
                DBConnection.rollbackQuietly(conn);
                return ServiceResult.fail("Insufficient balance in " + src.getAccountNumber() +
                        ". Available: $" + src.getBalance() + ".");
            }

            BigDecimal newSrcBalance = src.getBalance().subtract(amount).setScale(2, RoundingMode.HALF_UP);
            BigDecimal newDstBalance = dst.getBalance().add(amount).setScale(2, RoundingMode.HALF_UP);

            if (!accountDAO.updateBalance(conn, src.getAccountId(), newSrcBalance)
                    || !accountDAO.updateBalance(conn, dst.getAccountId(), newDstBalance)) {
                DBConnection.rollbackQuietly(conn);
                return ServiceResult.fail("Failed to update account balances.");
            }

            String debitDesc = note.isEmpty()
                    ? "Transfer to " + dst.getAccountNumber()
                    : "Transfer to " + dst.getAccountNumber() + " - " + note;
            String creditDesc = note.isEmpty()
                    ? "Transfer from " + src.getAccountNumber()
                    : "Transfer from " + src.getAccountNumber() + " - " + note;

            Transaction debitTx = buildTransaction(
                    "TRANSFER_OUT",
                    amount,
                    newSrcBalance,
                    src.getAccountId(),
                    dst.getAccountId(),
                    src.getAccountNumber(),
                    dst.getAccountNumber(),
                    src.getUserId(),
                    debitDesc
            );
            Transaction creditTx = buildTransaction(
                    "TRANSFER_IN",
                    amount,
                    newDstBalance,
                    src.getAccountId(),
                    dst.getAccountId(),
                    src.getAccountNumber(),
                    dst.getAccountNumber(),
                    dst.getUserId(),
                    creditDesc
            );

            transactionDAO.create(conn, debitTx);
            transactionDAO.create(conn, creditTx);

            conn.commit();
            return ServiceResult.ok("Transferred $" + amount + " from " + src.getAccountNumber() +
                    " to " + dst.getAccountNumber() + ". Remaining balance: $" + newSrcBalance + ".", debitTx);
        } catch (SQLException ex) {
            DBConnection.rollbackQuietly(conn);
            return ServiceResult.fail("Transfer failed due to a database error. No funds were moved.");
        } finally {
            closeTransactionalConnection(conn);
        }
    }

    public List<Transaction> getCustomerTransactions(long userId, Long accountId, String type,
                                                     LocalDate startDate, LocalDate endDate,
                                                     String search, int limit) {
        try {
            return transactionDAO.findByUserFiltered(userId, accountId, type, startDate, endDate, search, limit);
        } catch (SQLException ex) {
            return Collections.emptyList();
        }
    }

    private Transaction buildTransaction(String type, BigDecimal amount, BigDecimal balanceAfter,
                                        Long fromAccId, Long toAccId,
                                        String fromAccNum, String toAccNum,
                                        long userId, String description) {
        Transaction tx = new Transaction();
        tx.setTransactionNumber("TXN-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase());
        tx.setTransactionType(type);
        tx.setAmount(amount);
        tx.setBalanceAfter(balanceAfter);
        tx.setFromAccountId(fromAccId);
        tx.setToAccountId(toAccId);
        tx.setFromAccountNumber(fromAccNum);
        tx.setToAccountNumber(toAccNum);
        tx.setUserId(userId);
        tx.setDescription(description);
        tx.setStatus("COMPLETED");
        return tx;
    }

    private void closeTransactionalConnection(Connection conn) {
        DBConnection.resetAutoCommitQuietly(conn);
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException ignored) {
            }
        }
    }
}
