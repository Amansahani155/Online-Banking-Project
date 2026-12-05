package com.onlinebanking;

import com.onlinebanking.dao.UserDAO;
import com.onlinebanking.model.BankAccount;
import com.onlinebanking.model.ServiceResult;
import com.onlinebanking.model.User;
import com.onlinebanking.service.AuthService;
import com.onlinebanking.service.BankingService;
import com.onlinebanking.util.PasswordUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {

    private AuthService authService;
    private BankingService bankingService;
    private UserDAO userDAO;

    @BeforeEach
    void setUp() throws SQLException {
        TestDatabaseHelper.initCleanDatabase();
        authService = new AuthService();
        bankingService = new BankingService();
        userDAO = new UserDAO();
    }

    @Test
    void customerRegistrationHashesPasswordAndCreatesStarterCheckingAccount() throws SQLException {
        ServiceResult<User> res = authService.registerCustomer(
                "charlie99", "Secret@99", "Secret@99",
                "Charlie Brown", "charlie@example.com", "+1-555-0199", "12 Cedar Ln");

        assertTrue(res.isSuccess(), res.getMessage());
        User created = res.getData();
        assertNotNull(created);
        assertEquals("CUSTOMER", created.getRole());

        User persisted = userDAO.findByUsername("charlie99").orElseThrow();
        assertNotEquals("Secret@99", persisted.getPasswordHash());
        assertTrue(persisted.getPasswordHash().startsWith("$2a$") || persisted.getPasswordHash().startsWith("$2b$"));
        assertTrue(PasswordUtil.verifyPassword("Secret@99", persisted.getPasswordHash()));

        List<BankAccount> accounts = bankingService.getUserAccounts(created.getUserId());
        assertEquals(1, accounts.size());
        assertEquals("CHECKING", accounts.get(0).getAccountType());
    }

    @Test
    void duplicateUsernameOrEmailRegistrationIsRejected() {
        ServiceResult<User> first = authService.registerCustomer(
                "diana", "Pass@1234", "Pass@1234",
                "Diana Prince", "diana@example.com", "", "");
        assertTrue(first.isSuccess());

        ServiceResult<User> dupUser = authService.registerCustomer(
                "diana", "Pass@1234", "Pass@1234",
                "Diana Clone", "diana2@example.com", "", "");
        assertFalse(dupUser.isSuccess());

        ServiceResult<User> dupEmail = authService.registerCustomer(
                "diana2", "Pass@1234", "Pass@1234",
                "Diana Two", "diana@example.com", "", "");
        assertFalse(dupEmail.isSuccess());
    }

    @Test
    void loginSucceedsWithValidCredentialsAndFailsWithInvalidCredentials() {
        ServiceResult<User> adminOk = authService.authenticate("admin", "Admin@1234");
        assertTrue(adminOk.isSuccess());
        assertEquals("ADMIN", adminOk.getData().getRole());

        ServiceResult<User> customerOk = authService.authenticate("alice", "Bank@1234");
        assertTrue(customerOk.isSuccess());
        assertEquals("CUSTOMER", customerOk.getData().getRole());

        ServiceResult<User> wrongPass = authService.authenticate("alice", "WrongPassword1");
        assertFalse(wrongPass.isSuccess());

        ServiceResult<User> missingUser = authService.authenticate("nobody", "Bank@1234");
        assertFalse(missingUser.isSuccess());
    }

    @Test
    void changePasswordRequiresValidCurrentPasswordAndStrongNewPassword() throws SQLException {
        User alice = userDAO.findByUsername("alice").orElseThrow();

        ServiceResult<Void> wrongCurrent = authService.changePassword(
                alice.getUserId(), "Wrong@123", "NewPass@123", "NewPass@123");
        assertFalse(wrongCurrent.isSuccess());

        ServiceResult<Void> weakNew = authService.changePassword(
                alice.getUserId(), "Bank@1234", "weak", "weak");
        assertFalse(weakNew.isSuccess());

        ServiceResult<Void> ok = authService.changePassword(
                alice.getUserId(), "Bank@1234", "NewStrong@99", "NewStrong@99");
        assertTrue(ok.isSuccess());

        assertFalse(authService.authenticate("alice", "Bank@1234").isSuccess());
        assertTrue(authService.authenticate("alice", "NewStrong@99").isSuccess());
    }

    @Test
    void invalidRegistrationInputsAreRejected() {
        assertFalse(authService.registerCustomer(
                "ab", "Strong@12", "Strong@12", "Valid Name", "v@example.com", "", "").isSuccess());
        assertFalse(authService.registerCustomer(
                "validuser", "weak", "weak", "Valid Name", "v@example.com", "", "").isSuccess());
        assertFalse(authService.registerCustomer(
                "validuser", "Strong@12", "Mismatch@12", "Valid Name", "v@example.com", "", "").isSuccess());
        assertFalse(authService.registerCustomer(
                "validuser", "Strong@12", "Strong@12", "Valid Name", "not-an-email", "", "").isSuccess());
    }
}
