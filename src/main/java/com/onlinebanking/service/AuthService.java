package com.onlinebanking.service;

import com.onlinebanking.config.DBConnection;
import com.onlinebanking.dao.AccountDAO;
import com.onlinebanking.dao.SystemSettingDAO;
import com.onlinebanking.dao.UserDAO;
import com.onlinebanking.model.BankAccount;
import com.onlinebanking.model.ServiceResult;
import com.onlinebanking.model.User;
import com.onlinebanking.util.PasswordUtil;
import com.onlinebanking.util.ValidationUtil;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Handles authentication, customer registration, profile updates, and password changes.
 */
public class AuthService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserDAO userDAO;
    private final AccountDAO accountDAO;
    private final SystemSettingDAO settingDAO;

    public AuthService() {
        this(new UserDAO(), new AccountDAO(), new SystemSettingDAO());
    }

    public AuthService(UserDAO userDAO, AccountDAO accountDAO, SystemSettingDAO settingDAO) {
        this.userDAO = userDAO;
        this.accountDAO = accountDAO;
        this.settingDAO = settingDAO;
    }

    public ServiceResult<User> registerCustomer(String username, String password, String confirmPassword,
                                                String fullName, String email, String phone, String address) {
        try {
            if (!settingDAO.getBooleanValue("allow_customer_registration", true)) {
                return ServiceResult.fail("Customer registration is currently disabled by the administrator.");
            }
        } catch (SQLException ex) {
            return ServiceResult.fail("Unable to verify registration settings. Please try again.");
        }

        String cleanUsername = ValidationUtil.trimToEmpty(username);
        String cleanFullName = ValidationUtil.trimToEmpty(fullName);
        String cleanEmail = ValidationUtil.trimToEmpty(email);
        String cleanPhone = ValidationUtil.trimToEmpty(phone);
        String cleanAddress = ValidationUtil.trimToEmpty(address);

        if (!ValidationUtil.isValidUsername(cleanUsername)) {
            return ServiceResult.fail("Username must be 3-50 characters and contain only letters, digits, dots, underscores, or hyphens.");
        }
        if (!ValidationUtil.isValidFullName(cleanFullName)) {
            return ServiceResult.fail("Full name must be between 2 and 100 characters.");
        }
        if (!ValidationUtil.isValidEmail(cleanEmail)) {
            return ServiceResult.fail("Please enter a valid email address.");
        }
        if (!ValidationUtil.isValidPhone(cleanPhone)) {
            return ServiceResult.fail("Phone number format is invalid.");
        }
        if (cleanAddress.length() > 255) {
            return ServiceResult.fail("Address must be 255 characters or fewer.");
        }
        if (!ValidationUtil.isStrongPassword(password)) {
            return ServiceResult.fail("Password must be 8-72 characters and include uppercase, lowercase, and numeric characters.");
        }
        if (!password.equals(confirmPassword)) {
            return ServiceResult.fail("Password and confirmation password do not match.");
        }

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            if (userDAO.existsByUsernameOrEmail(conn, cleanUsername, cleanEmail)) {
                DBConnection.rollbackQuietly(conn);
                return ServiceResult.fail("An account with that username or email already exists.");
            }

            User user = new User();
            user.setUsername(cleanUsername);
            user.setPasswordHash(PasswordUtil.hashPassword(password));
            user.setFullName(cleanFullName);
            user.setEmail(cleanEmail);
            user.setPhone(cleanPhone.isEmpty() ? null : cleanPhone);
            user.setAddress(cleanAddress.isEmpty() ? null : cleanAddress);
            user.setRole("CUSTOMER");
            user.setStatus("ACTIVE");

            long userId = userDAO.create(conn, user);

            BankAccount starterChecking = new BankAccount();
            starterChecking.setAccountNumber(generateUniqueAccountNumber(conn, "CHK"));
            starterChecking.setUserId(userId);
            starterChecking.setAccountType("CHECKING");
            starterChecking.setBalance(new BigDecimal("0.00"));
            starterChecking.setInterestRate(new BigDecimal("0.00"));
            starterChecking.setStatus("ACTIVE");
            accountDAO.create(conn, starterChecking);

            conn.commit();
            return ServiceResult.ok("Registration successful! A starter Checking account (" +
                    starterChecking.getAccountNumber() + ") has been opened for you.", user);
        } catch (SQLException ex) {
            DBConnection.rollbackQuietly(conn);
            return ServiceResult.fail("Registration failed due to a database error. Please try again.");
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

    public ServiceResult<User> authenticate(String username, String password) {
        String cleanUsername = ValidationUtil.trimToEmpty(username);
        if (cleanUsername.isEmpty() || password == null || password.isEmpty()) {
            return ServiceResult.fail("Username and password are required.");
        }

        try {
            Optional<User> optUser = userDAO.findByUsername(cleanUsername);
            if (optUser.isEmpty()) {
                return ServiceResult.fail("Invalid username or password.");
            }
            User user = optUser.get();
            if (!PasswordUtil.verifyPassword(password, user.getPasswordHash())) {
                return ServiceResult.fail("Invalid username or password.");
            }
            if (!user.isActive()) {
                return ServiceResult.fail("Your account is currently " + user.getStatus().toLowerCase() +
                        ". Please contact an administrator.");
            }
            return ServiceResult.ok("Login successful.", user);
        } catch (SQLException ex) {
            return ServiceResult.fail("Unable to verify credentials at this time.");
        }
    }

    public Optional<User> getUserById(long userId) {
        try {
            return userDAO.findById(userId);
        } catch (SQLException ex) {
            return Optional.empty();
        }
    }

    public ServiceResult<User> updateProfile(long userId, String fullName, String email, String phone, String address) {
        String cleanFullName = ValidationUtil.trimToEmpty(fullName);
        String cleanEmail = ValidationUtil.trimToEmpty(email);
        String cleanPhone = ValidationUtil.trimToEmpty(phone);
        String cleanAddress = ValidationUtil.trimToEmpty(address);

        if (!ValidationUtil.isValidFullName(cleanFullName)) {
            return ServiceResult.fail("Full name must be between 2 and 100 characters.");
        }
        if (!ValidationUtil.isValidEmail(cleanEmail)) {
            return ServiceResult.fail("Please provide a valid email address.");
        }
        if (!ValidationUtil.isValidPhone(cleanPhone)) {
            return ServiceResult.fail("Phone number format is invalid.");
        }
        if (cleanAddress.length() > 255) {
            return ServiceResult.fail("Address must be 255 characters or fewer.");
        }

        try {
            if (userDAO.existsEmailForOtherUser(cleanEmail, userId)) {
                return ServiceResult.fail("That email address is already registered to another user.");
            }
            boolean updated = userDAO.updateProfile(userId, cleanFullName, cleanEmail,
                    cleanPhone.isEmpty() ? null : cleanPhone,
                    cleanAddress.isEmpty() ? null : cleanAddress);
            if (!updated) {
                return ServiceResult.fail("User profile not found.");
            }
            User refreshed = userDAO.findById(userId).orElse(null);
            return ServiceResult.ok("Profile updated successfully.", refreshed);
        } catch (SQLException ex) {
            return ServiceResult.fail("Failed to update profile.");
        }
    }

    public ServiceResult<Void> changePassword(long userId, String currentPassword, String newPassword, String confirmPassword) {
        if (ValidationUtil.isBlank(currentPassword)) {
            return ServiceResult.fail("Current password is required.");
        }
        if (!ValidationUtil.isStrongPassword(newPassword)) {
            return ServiceResult.fail("New password must be 8-72 characters and include uppercase, lowercase, and numeric characters.");
        }
        if (!newPassword.equals(confirmPassword)) {
            return ServiceResult.fail("New password and confirmation do not match.");
        }
        if (currentPassword.equals(newPassword)) {
            return ServiceResult.fail("New password must be different from your current password.");
        }

        try {
            Optional<User> optUser = userDAO.findById(userId);
            if (optUser.isEmpty()) {
                return ServiceResult.fail("User not found.");
            }
            User user = optUser.get();
            if (!PasswordUtil.verifyPassword(currentPassword, user.getPasswordHash())) {
                return ServiceResult.fail("Current password is incorrect.");
            }
            String newHash = PasswordUtil.hashPassword(newPassword);
            if (!userDAO.updatePasswordHash(userId, newHash)) {
                return ServiceResult.fail("Failed to update password.");
            }
            return ServiceResult.ok("Password changed successfully.");
        } catch (SQLException ex) {
            return ServiceResult.fail("Unable to change password due to a database error.");
        }
    }

    public static String generateUniqueAccountNumber(Connection conn, String prefix) throws SQLException {
        AccountDAO dao = new AccountDAO();
        for (int attempt = 0; attempt < 20; attempt++) {
            int part1 = 1000 + RANDOM.nextInt(9000);
            int part2 = 1000 + RANDOM.nextInt(9000);
            String candidate = prefix + "-" + part1 + "-" + part2;
            if (!dao.existsAccountNumber(conn, candidate)) {
                return candidate;
            }
        }
        throw new SQLException("Unable to generate a unique account number.");
    }
}
