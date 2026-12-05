package com.onlinebanking.service;

import com.onlinebanking.config.DBConnection;
import com.onlinebanking.dao.AccountDAO;
import com.onlinebanking.dao.SystemSettingDAO;
import com.onlinebanking.dao.TransactionDAO;
import com.onlinebanking.dao.UserDAO;
import com.onlinebanking.model.BankAccount;
import com.onlinebanking.model.DashboardStats;
import com.onlinebanking.model.ServiceResult;
import com.onlinebanking.model.SystemSetting;
import com.onlinebanking.model.Transaction;
import com.onlinebanking.model.User;
import com.onlinebanking.util.PasswordUtil;
import com.onlinebanking.util.ValidationUtil;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Administrative operations: user management, account oversight, transaction monitoring,
 * operational statistics, and system settings.
 */
public class AdminService {

    private final UserDAO userDAO;
    private final AccountDAO accountDAO;
    private final TransactionDAO transactionDAO;
    private final SystemSettingDAO settingDAO;

    public AdminService() {
        this(new UserDAO(), new AccountDAO(), new TransactionDAO(), new SystemSettingDAO());
    }

    public AdminService(UserDAO userDAO, AccountDAO accountDAO, TransactionDAO transactionDAO, SystemSettingDAO settingDAO) {
        this.userDAO = userDAO;
        this.accountDAO = accountDAO;
        this.transactionDAO = transactionDAO;
        this.settingDAO = settingDAO;
    }

    public DashboardStats getDashboardStats() {
        try {
            return transactionDAO.computeDashboardStats();
        } catch (SQLException ex) {
            return new DashboardStats();
        }
    }

    public List<User> listUsers(String roleFilter, String search) {
        try {
            return userDAO.findAll(roleFilter, search);
        } catch (SQLException ex) {
            return Collections.emptyList();
        }
    }

    public Optional<User> getUserById(long userId) {
        try {
            return userDAO.findById(userId);
        } catch (SQLException ex) {
            return Optional.empty();
        }
    }

    public ServiceResult<User> createUser(String username, String password, String fullName, String email,
                                        String phone, String address, String role,
                                        String initialAccountType, BigDecimal initialDeposit) {
        String cleanUsername = ValidationUtil.trimToEmpty(username);
        String cleanFullName = ValidationUtil.trimToEmpty(fullName);
        String cleanEmail = ValidationUtil.trimToEmpty(email);
        String cleanPhone = ValidationUtil.trimToEmpty(phone);
        String cleanAddress = ValidationUtil.trimToEmpty(address);
        String cleanRole = ValidationUtil.trimToEmpty(role).toUpperCase();

        if (!ValidationUtil.isValidUsername(cleanUsername)) {
            return ServiceResult.fail("Username must be 3-50 characters (letters, digits, ., _, -).");
        }
        if (!ValidationUtil.isValidFullName(cleanFullName)) {
            return ServiceResult.fail("Full name must be 2-100 characters.");
        }
        if (!ValidationUtil.isValidEmail(cleanEmail)) {
            return ServiceResult.fail("Valid email address is required.");
        }
        if (!ValidationUtil.isValidPhone(cleanPhone)) {
            return ServiceResult.fail("Phone format is invalid.");
        }
        if (!ValidationUtil.isStrongPassword(password)) {
            return ServiceResult.fail("Password must be 8-72 characters with uppercase, lowercase, and numeric characters.");
        }
        if (!"CUSTOMER".equals(cleanRole) && !"ADMIN".equals(cleanRole)) {
            return ServiceResult.fail("Role must be CUSTOMER or ADMIN.");
        }

        BigDecimal deposit = initialDeposit != null
                ? initialDeposit.setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        if (deposit.compareTo(BigDecimal.ZERO) < 0) {
            return ServiceResult.fail("Initial deposit cannot be negative.");
        }

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            if (userDAO.existsByUsernameOrEmail(conn, cleanUsername, cleanEmail)) {
                DBConnection.rollbackQuietly(conn);
                return ServiceResult.fail("Username or email already exists.");
            }

            User user = new User();
            user.setUsername(cleanUsername);
            user.setPasswordHash(PasswordUtil.hashPassword(password));
            user.setFullName(cleanFullName);
            user.setEmail(cleanEmail);
            user.setPhone(cleanPhone.isEmpty() ? null : cleanPhone);
            user.setAddress(cleanAddress.isEmpty() ? null : cleanAddress);
            user.setRole(cleanRole);
            user.setStatus("ACTIVE");
            long userId = userDAO.create(conn, user);

            if ("CUSTOMER".equals(cleanRole)) {
                String accType = "SAVINGS".equalsIgnoreCase(initialAccountType) ? "SAVINGS" : "CHECKING";
                String prefix = "SAVINGS".equals(accType) ? "SAV" : "CHK";
                BigDecimal rate = "SAVINGS".equals(accType)
                        ? settingDAO.getDecimalValue("default_savings_interest_rate", new BigDecimal("3.50"))
                        : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

                BankAccount account = new BankAccount();
                account.setAccountNumber(AuthService.generateUniqueAccountNumber(conn, prefix));
                account.setUserId(userId);
                account.setAccountType(accType);
                account.setBalance(deposit);
                account.setInterestRate(rate);
                account.setStatus("ACTIVE");
                accountDAO.create(conn, account);

                if (deposit.compareTo(BigDecimal.ZERO) > 0) {
                    Transaction tx = new Transaction();
                    tx.setTransactionNumber("TXN-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase());
                    tx.setTransactionType("OPENING_DEPOSIT");
                    tx.setAmount(deposit);
                    tx.setBalanceAfter(deposit);
                    tx.setToAccountId(account.getAccountId());
                    tx.setToAccountNumber(account.getAccountNumber());
                    tx.setUserId(userId);
                    tx.setDescription("Admin-created account opening deposit");
                    tx.setStatus("COMPLETED");
                    transactionDAO.create(conn, tx);
                }
            }

            conn.commit();
            return ServiceResult.ok("User '" + cleanUsername + "' created successfully.", user);
        } catch (SQLException ex) {
            DBConnection.rollbackQuietly(conn);
            return ServiceResult.fail("Failed to create user due to a database error.");
        } finally {
            DBConnection.resetAutoCommitQuietly(conn);
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    public ServiceResult<Void> updateUser(long actingAdminId, long targetUserId, String fullName, String email,
                                        String phone, String address, String role, String status) {
        String cleanFullName = ValidationUtil.trimToEmpty(fullName);
        String cleanEmail = ValidationUtil.trimToEmpty(email);
        String cleanPhone = ValidationUtil.trimToEmpty(phone);
        String cleanAddress = ValidationUtil.trimToEmpty(address);
        String cleanRole = ValidationUtil.trimToEmpty(role).toUpperCase();
        String cleanStatus = ValidationUtil.trimToEmpty(status).toUpperCase();

        if (!ValidationUtil.isValidFullName(cleanFullName)) {
            return ServiceResult.fail("Full name must be 2-100 characters.");
        }
        if (!ValidationUtil.isValidEmail(cleanEmail)) {
            return ServiceResult.fail("Valid email address is required.");
        }
        if (!ValidationUtil.isValidPhone(cleanPhone)) {
            return ServiceResult.fail("Phone format is invalid.");
        }
        if (!"CUSTOMER".equals(cleanRole) && !"ADMIN".equals(cleanRole)) {
            return ServiceResult.fail("Invalid role.");
        }
        if (!"ACTIVE".equals(cleanStatus) && !"LOCKED".equals(cleanStatus) && !"INACTIVE".equals(cleanStatus)) {
            return ServiceResult.fail("Invalid status.");
        }

        try {
            Optional<User> targetOpt = userDAO.findById(targetUserId);
            if (targetOpt.isEmpty()) {
                return ServiceResult.fail("User not found.");
            }
            User target = targetOpt.get();

            if (actingAdminId == targetUserId && (!"ADMIN".equals(cleanRole) || !"ACTIVE".equals(cleanStatus))) {
                return ServiceResult.fail("You cannot demote or deactivate your own administrator account.");
            }
            if (target.isAdmin() && target.isActive() && (!"ADMIN".equals(cleanRole) || !"ACTIVE".equals(cleanStatus))) {
                if (userDAO.countActiveAdmins() <= 1) {
                    return ServiceResult.fail("Cannot remove or deactivate the last active administrator.");
                }
            }
            if (userDAO.existsEmailForOtherUser(cleanEmail, targetUserId)) {
                return ServiceResult.fail("Email is already used by another user.");
            }

            boolean ok = userDAO.updateByAdmin(targetUserId, cleanFullName, cleanEmail,
                    cleanPhone.isEmpty() ? null : cleanPhone,
                    cleanAddress.isEmpty() ? null : cleanAddress,
                    cleanRole, cleanStatus);
            return ok ? ServiceResult.ok("User updated successfully.") : ServiceResult.fail("Update failed.");
        } catch (SQLException ex) {
            return ServiceResult.fail("Database error while updating user.");
        }
    }

    public ServiceResult<Void> deleteUser(long actingAdminId, long targetUserId) {
        if (actingAdminId == targetUserId) {
            return ServiceResult.fail("You cannot delete your own account.");
        }
        try {
            Optional<User> targetOpt = userDAO.findById(targetUserId);
            if (targetOpt.isEmpty()) {
                return ServiceResult.fail("User not found.");
            }
            User target = targetOpt.get();
            if (target.isAdmin() && target.isActive() && userDAO.countActiveAdmins() <= 1) {
                return ServiceResult.fail("Cannot delete the last active administrator.");
            }
            boolean deleted = userDAO.deleteUser(targetUserId);
            return deleted
                    ? ServiceResult.ok("User '" + target.getUsername() + "' deleted successfully.")
                    : ServiceResult.fail("Failed to delete user.");
        } catch (SQLException ex) {
            return ServiceResult.fail("Database error while deleting user.");
        }
    }

    public List<BankAccount> listAccounts(String typeFilter, String statusFilter, String search) {
        try {
            return accountDAO.findAll(typeFilter, statusFilter, search);
        } catch (SQLException ex) {
            return Collections.emptyList();
        }
    }

    public ServiceResult<Void> updateAccount(long accountId, String status, BigDecimal interestRate) {
        String cleanStatus = ValidationUtil.trimToEmpty(status).toUpperCase();
        if (!"ACTIVE".equals(cleanStatus) && !"FROZEN".equals(cleanStatus) && !"CLOSED".equals(cleanStatus)) {
            return ServiceResult.fail("Invalid account status.");
        }
        if (interestRate == null || interestRate.compareTo(BigDecimal.ZERO) < 0 || interestRate.compareTo(new BigDecimal("25.00")) > 0) {
            return ServiceResult.fail("Interest rate must be between 0.00% and 25.00%.");
        }
        try {
            boolean ok = accountDAO.updateStatusAndInterest(accountId, cleanStatus, interestRate.setScale(2, RoundingMode.HALF_UP));
            return ok ? ServiceResult.ok("Account updated successfully.") : ServiceResult.fail("Account not found.");
        } catch (SQLException ex) {
            return ServiceResult.fail("Database error while updating account.");
        }
    }

    public List<Transaction> searchTransactions(String type, String username, String accountNumber,
                                                LocalDate startDate, LocalDate endDate,
                                                BigDecimal minAmount, BigDecimal maxAmount, String search) {
        try {
            return transactionDAO.findAllFiltered(type, username, accountNumber, startDate, endDate, minAmount, maxAmount, search);
        } catch (SQLException ex) {
            return Collections.emptyList();
        }
    }

    public List<SystemSetting> listSettings() {
        try {
            return settingDAO.findAll();
        } catch (SQLException ex) {
            return Collections.emptyList();
        }
    }

    public Map<String, String> getSettingsMap() {
        try {
            return settingDAO.findMap();
        } catch (SQLException ex) {
            return Collections.emptyMap();
        }
    }

    public ServiceResult<Void> updateSettings(Map<String, String> updates, String adminUsername) {
        if (updates == null || updates.isEmpty()) {
            return ServiceResult.fail("No settings submitted.");
        }
        try {
            for (Map.Entry<String, String> entry : updates.entrySet()) {
                String key = entry.getKey();
                String val = ValidationUtil.trimToEmpty(entry.getValue());
                if (val.isEmpty()) {
                    return ServiceResult.fail("Setting '" + key + "' cannot be empty.");
                }
                if (key.endsWith("_limit") || key.endsWith("_amount") || key.endsWith("_rate")) {
                    BigDecimal num = ValidationUtil.parseNonNegativeAmount(val);
                    if (num == null) {
                        return ServiceResult.fail("Setting '" + key + "' must be a valid non-negative decimal amount.");
                    }
                    val = num.toPlainString();
                } else if ("allow_customer_registration".equals(key)) {
                    if (!"true".equalsIgnoreCase(val) && !"false".equalsIgnoreCase(val)) {
                        return ServiceResult.fail("Customer registration toggle must be true or false.");
                    }
                    val = val.toLowerCase();
                }
                settingDAO.updateSetting(key, val, adminUsername);
            }
            return ServiceResult.ok("System settings updated successfully.");
        } catch (SQLException ex) {
            return ServiceResult.fail("Failed to save system settings.");
        }
    }
}
