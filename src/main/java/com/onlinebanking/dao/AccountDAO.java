package com.onlinebanking.dao;

import com.onlinebanking.config.DBConnection;
import com.onlinebanking.model.BankAccount;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for the accounts table.
 */
public class AccountDAO {

    private static final String SELECT_WITH_OWNER =
            "SELECT a.account_id, a.account_number, a.user_id, u.username AS owner_username, u.full_name AS owner_full_name, " +
            "a.account_type, a.balance, a.interest_rate, a.status, a.created_at, a.updated_at " +
            "FROM accounts a JOIN users u ON a.user_id = u.user_id ";

    public Optional<BankAccount> findById(long accountId) throws SQLException {
        String sql = SELECT_WITH_OWNER + "WHERE a.account_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public Optional<BankAccount> findByIdForUpdate(Connection conn, long accountId) throws SQLException {
        String sql = "SELECT a.account_id, a.account_number, a.user_id, u.username AS owner_username, u.full_name AS owner_full_name, " +
                     "a.account_type, a.balance, a.interest_rate, a.status, a.created_at, a.updated_at " +
                     "FROM accounts a JOIN users u ON a.user_id = u.user_id WHERE a.account_id = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public Optional<BankAccount> findByAccountNumber(String accountNumber) throws SQLException {
        String sql = SELECT_WITH_OWNER + "WHERE UPPER(a.account_number) = UPPER(?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNumber.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public List<BankAccount> findByUserId(long userId) throws SQLException {
        String sql = SELECT_WITH_OWNER + "WHERE a.user_id = ? ORDER BY a.account_type ASC, a.account_id ASC";
        List<BankAccount> accounts = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    accounts.add(mapRow(rs));
                }
            }
        }
        return accounts;
    }

    public List<BankAccount> findAll(String typeFilter, String statusFilter, String search) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_WITH_OWNER).append("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (typeFilter != null && !typeFilter.isBlank() && !"ALL".equalsIgnoreCase(typeFilter)) {
            sql.append("AND a.account_type = ? ");
            params.add(typeFilter.trim().toUpperCase());
        }
        if (statusFilter != null && !statusFilter.isBlank() && !"ALL".equalsIgnoreCase(statusFilter)) {
            sql.append("AND a.status = ? ");
            params.add(statusFilter.trim().toUpperCase());
        }
        if (search != null && !search.isBlank()) {
            sql.append("AND (LOWER(a.account_number) LIKE ? OR LOWER(u.username) LIKE ? OR LOWER(u.full_name) LIKE ?) ");
            String pattern = "%" + search.trim().toLowerCase() + "%";
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }
        sql.append("ORDER BY a.created_at DESC, a.account_id DESC");

        List<BankAccount> accounts = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    accounts.add(mapRow(rs));
                }
            }
        }
        return accounts;
    }

    public boolean existsAccountNumber(Connection conn, String accountNumber) throws SQLException {
        String sql = "SELECT COUNT(*) FROM accounts WHERE UPPER(account_number) = UPPER(?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public long create(Connection conn, BankAccount account) throws SQLException {
        String sql = "INSERT INTO accounts (account_number, user_id, account_type, balance, interest_rate, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, account.getAccountNumber());
            ps.setLong(2, account.getUserId());
            ps.setString(3, account.getAccountType());
            ps.setBigDecimal(4, account.getBalance());
            ps.setBigDecimal(5, account.getInterestRate());
            ps.setString(6, account.getStatus() != null ? account.getStatus() : "ACTIVE");
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    account.setAccountId(id);
                    return id;
                }
                throw new SQLException("Failed to retrieve generated account_id.");
            }
        }
    }

    public boolean updateBalance(Connection conn, long accountId, BigDecimal newBalance) throws SQLException {
        String sql = "UPDATE accounts SET balance = ?, updated_at = CURRENT_TIMESTAMP WHERE account_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, newBalance);
            ps.setLong(2, accountId);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean updateStatusAndInterest(long accountId, String status, BigDecimal interestRate) throws SQLException {
        String sql = "UPDATE accounts SET status = ?, interest_rate = ?, updated_at = CURRENT_TIMESTAMP WHERE account_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setBigDecimal(2, interestRate);
            ps.setLong(3, accountId);
            return ps.executeUpdate() == 1;
        }
    }

    private BankAccount mapRow(ResultSet rs) throws SQLException {
        BankAccount account = new BankAccount();
        account.setAccountId(rs.getLong("account_id"));
        account.setAccountNumber(rs.getString("account_number"));
        account.setUserId(rs.getLong("user_id"));
        account.setOwnerUsername(rs.getString("owner_username"));
        account.setOwnerFullName(rs.getString("owner_full_name"));
        account.setAccountType(rs.getString("account_type"));
        account.setBalance(rs.getBigDecimal("balance"));
        account.setInterestRate(rs.getBigDecimal("interest_rate"));
        account.setStatus(rs.getString("status"));
        account.setCreatedAt(rs.getTimestamp("created_at"));
        account.setUpdatedAt(rs.getTimestamp("updated_at"));
        return account;
    }
}
