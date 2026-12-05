package com.onlinebanking.config;

import com.onlinebanking.util.PasswordUtil;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;

/**
 * Initializes the database schema, default system settings, admin user, and sample customer data.
 */
public final class DatabaseInitializer {

    private DatabaseInitializer() {
    }

    public static void initialize() {
        try (Connection conn = DBConnection.getConnection()) {
            executeSchema(conn);
            seedSystemSettings(conn);
            seedDefaultUsersAndData(conn);
        } catch (SQLException | IOException ex) {
            throw new IllegalStateException("Failed to initialize database.", ex);
        }
    }

    private static void executeSchema(Connection conn) throws IOException, SQLException {
        StringBuilder sqlBuffer = new StringBuilder();
        try (InputStream in = DatabaseInitializer.class.getClassLoader().getResourceAsStream("schema.sql")) {
            if (in == null) {
                throw new IllegalStateException("schema.sql not found on classpath.");
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String trimmed = line.trim();
                    if (trimmed.isEmpty() || trimmed.startsWith("--")) {
                        continue;
                    }
                    sqlBuffer.append(line).append('\n');
                }
            }
        }

        String[] statements = sqlBuffer.toString().split(";");
        try (Statement stmt = conn.createStatement()) {
            for (String raw : statements) {
                String sql = raw.trim();
                if (!sql.isEmpty()) {
                    stmt.execute(sql);
                }
            }
        }
    }

    private static void seedSystemSettings(Connection conn) throws SQLException {
        String[][] defaults = {
                {"bank_name", "Apex Trust Bank", "Display name of the banking institution"},
                {"min_transaction_amount", "1.00", "Minimum deposit, withdrawal, or transfer amount"},
                {"max_deposit_limit", "50000.00", "Maximum single deposit limit"},
                {"max_withdrawal_limit", "10000.00", "Maximum single withdrawal limit"},
                {"max_transfer_limit", "25000.00", "Maximum single transfer limit"},
                {"default_savings_interest_rate", "3.50", "Default annual interest rate (%) for new savings accounts"},
                {"allow_customer_registration", "true", "Whether public self-registration is enabled (true/false)"}
        };

        String checkSql = "SELECT COUNT(*) FROM system_settings WHERE setting_key = ?";
        String insertSql = "INSERT INTO system_settings (setting_key, setting_value, description, updated_by) VALUES (?, ?, ?, ?)";

        try (PreparedStatement checkPs = conn.prepareStatement(checkSql);
             PreparedStatement insertPs = conn.prepareStatement(insertSql)) {
            for (String[] item : defaults) {
                checkPs.setString(1, item[0]);
                try (ResultSet rs = checkPs.executeQuery()) {
                    if (rs.next() && rs.getInt(1) == 0) {
                        insertPs.setString(1, item[0]);
                        insertPs.setString(2, item[1]);
                        insertPs.setString(3, item[2]);
                        insertPs.setString(4, "SYSTEM");
                        insertPs.executeUpdate();
                    }
                }
            }
        }
    }

    private static void seedDefaultUsersAndData(Connection conn) throws SQLException {
        try (PreparedStatement countPs = conn.prepareStatement("SELECT COUNT(*) FROM users");
             ResultSet rs = countPs.executeQuery()) {
            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
        }

        boolean originalAutoCommit = conn.getAutoCommit();
        conn.setAutoCommit(false);
        try {
            String adminUsername = DBConnection.getProperty("BANK_ADMIN_USERNAME", "seed.admin.username", "admin");
            String adminPass = DBConnection.getProperty("BANK_ADMIN_INITIAL_PASSWORD", "seed.admin.password", "Admin@1234");
            String custPass = DBConnection.getProperty("BANK_DEMO_INITIAL_PASSWORD", "seed.customer.password", "Bank@1234");

            String adminHash = PasswordUtil.hashPassword(adminPass);
            String custHash = PasswordUtil.hashPassword(custPass);

            insertUser(conn, adminUsername, adminHash, "System Administrator", "admin@apextrustbank.local",
                    "+1-555-0100", "100 Financial Plaza, Suite 500", "ADMIN", "ACTIVE");

            long aliceId = insertUser(conn, "alice", custHash, "Alice Johnson", "alice@example.com",
                    "+1-555-0142", "245 Oakridge Ave, Springfield", "CUSTOMER", "ACTIVE");
            long bobId = insertUser(conn, "bob", custHash, "Bob Carter", "bob@example.com",
                    "+1-555-0188", "782 Maple Street, Riverdale", "CUSTOMER", "ACTIVE");

            long aliceChk = insertAccount(conn, "CHK-1001-0001", aliceId, "CHECKING",
                    new BigDecimal("2500.00"), BigDecimal.ZERO);
            long aliceSav = insertAccount(conn, "SAV-1001-0002", aliceId, "SAVINGS",
                    new BigDecimal("8750.00"), new BigDecimal("3.50"));

            long bobChk = insertAccount(conn, "CHK-1002-0001", bobId, "CHECKING",
                    new BigDecimal("1200.00"), BigDecimal.ZERO);
            long bobSav = insertAccount(conn, "SAV-1002-0002", bobId, "SAVINGS",
                    new BigDecimal("4500.00"), new BigDecimal("3.50"));

            insertTransaction(conn, "OPENING_DEPOSIT", new BigDecimal("2000.00"), new BigDecimal("2000.00"),
                    null, aliceChk, null, "CHK-1001-0001", aliceId, "Initial checking account opening deposit");
            insertTransaction(conn, "DEPOSIT", new BigDecimal("700.00"), new BigDecimal("2700.00"),
                    null, aliceChk, null, "CHK-1001-0001", aliceId, "Payroll direct deposit");
            insertTransaction(conn, "WITHDRAWAL", new BigDecimal("200.00"), new BigDecimal("2500.00"),
                    aliceChk, null, "CHK-1001-0001", null, aliceId, "ATM cash withdrawal");
            insertTransaction(conn, "OPENING_DEPOSIT", new BigDecimal("8750.00"), new BigDecimal("8750.00"),
                    null, aliceSav, null, "SAV-1001-0002", aliceId, "Initial savings account opening deposit");

            insertTransaction(conn, "OPENING_DEPOSIT", new BigDecimal("1200.00"), new BigDecimal("1200.00"),
                    null, bobChk, null, "CHK-1002-0001", bobId, "Initial checking account opening deposit");
            insertTransaction(conn, "OPENING_DEPOSIT", new BigDecimal("4500.00"), new BigDecimal("4500.00"),
                    null, bobSav, null, "SAV-1002-0002", bobId, "Initial savings account opening deposit");

            conn.commit();
        } catch (SQLException ex) {
            DBConnection.rollbackQuietly(conn);
            throw ex;
        } finally {
            conn.setAutoCommit(originalAutoCommit);
        }
    }

    private static long insertUser(Connection conn, String username, String passwordHash, String fullName,
                                   String email, String phone, String address, String role, String status) throws SQLException {
        String sql = "INSERT INTO users (username, password_hash, full_name, email, phone, address, role, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, username);
            ps.setString(2, passwordHash);
            ps.setString(3, fullName);
            ps.setString(4, email);
            ps.setString(5, phone);
            ps.setString(6, address);
            ps.setString(7, role);
            ps.setString(8, status);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
                throw new SQLException("Failed to obtain generated user_id for " + username);
            }
        }
    }

    private static long insertAccount(Connection conn, String accountNumber, long userId, String type,
                                      BigDecimal balance, BigDecimal interestRate) throws SQLException {
        String sql = "INSERT INTO accounts (account_number, user_id, account_type, balance, interest_rate, status) " +
                     "VALUES (?, ?, ?, ?, ?, 'ACTIVE')";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, accountNumber);
            ps.setLong(2, userId);
            ps.setString(3, type);
            ps.setBigDecimal(4, balance);
            ps.setBigDecimal(5, interestRate);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
                throw new SQLException("Failed to obtain generated account_id for " + accountNumber);
            }
        }
    }

    private static void insertTransaction(Connection conn, String type, BigDecimal amount, BigDecimal balanceAfter,
                                          Long fromAccId, Long toAccId, String fromAccNum, String toAccNum,
                                          long userId, String description) throws SQLException {
        String sql = "INSERT INTO transactions (transaction_number, transaction_type, amount, balance_after, " +
                     "from_account_id, to_account_id, from_account_number, to_account_number, user_id, description, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'COMPLETED')";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "TXN-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase());
            ps.setString(2, type);
            ps.setBigDecimal(3, amount);
            ps.setBigDecimal(4, balanceAfter);
            if (fromAccId != null) {
                ps.setLong(5, fromAccId);
            } else {
                ps.setNull(5, java.sql.Types.BIGINT);
            }
            if (toAccId != null) {
                ps.setLong(6, toAccId);
            } else {
                ps.setNull(6, java.sql.Types.BIGINT);
            }
            ps.setString(7, fromAccNum);
            ps.setString(8, toAccNum);
            ps.setLong(9, userId);
            ps.setString(10, description);
            ps.executeUpdate();
        }
    }
}
