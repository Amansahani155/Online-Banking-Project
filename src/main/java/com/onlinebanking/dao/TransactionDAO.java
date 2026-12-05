package com.onlinebanking.dao;

import com.onlinebanking.config.DBConnection;
import com.onlinebanking.model.DashboardStats;
import com.onlinebanking.model.Transaction;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Data Access Object for the transactions table and analytical aggregates.
 */
public class TransactionDAO {

    private static final String BASE_SELECT =
            "SELECT t.transaction_id, t.transaction_number, t.transaction_type, t.amount, t.balance_after, " +
            "t.from_account_id, t.to_account_id, t.from_account_number, t.to_account_number, " +
            "t.user_id, u.username, u.full_name AS customer_name, t.description, t.status, t.created_at " +
            "FROM transactions t JOIN users u ON t.user_id = u.user_id ";

    public long create(Connection conn, Transaction tx) throws SQLException {
        String sql = "INSERT INTO transactions (transaction_number, transaction_type, amount, balance_after, " +
                     "from_account_id, to_account_id, from_account_number, to_account_number, user_id, description, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, tx.getTransactionNumber());
            ps.setString(2, tx.getTransactionType());
            ps.setBigDecimal(3, tx.getAmount());
            ps.setBigDecimal(4, tx.getBalanceAfter());
            if (tx.getFromAccountId() != null) {
                ps.setLong(5, tx.getFromAccountId());
            } else {
                ps.setNull(5, Types.BIGINT);
            }
            if (tx.getToAccountId() != null) {
                ps.setLong(6, tx.getToAccountId());
            } else {
                ps.setNull(6, Types.BIGINT);
            }
            ps.setString(7, tx.getFromAccountNumber());
            ps.setString(8, tx.getToAccountNumber());
            ps.setLong(9, tx.getUserId());
            ps.setString(10, tx.getDescription());
            ps.setString(11, tx.getStatus() != null ? tx.getStatus() : "COMPLETED");
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    tx.setTransactionId(id);
                    return id;
                }
                throw new SQLException("Failed to retrieve generated transaction_id.");
            }
        }
    }

    public List<Transaction> findByUserFiltered(long userId, Long accountId, String type,
                                                LocalDate startDate, LocalDate endDate, String search, int limit) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT).append("WHERE t.user_id = ? ");
        List<Object> params = new ArrayList<>();
        params.add(userId);

        if (accountId != null) {
            sql.append("AND (t.from_account_id = ? OR t.to_account_id = ?) ");
            params.add(accountId);
            params.add(accountId);
        }
        appendCommonFilters(sql, params, type, null, null, startDate, endDate, null, null, search);
        sql.append("ORDER BY t.created_at DESC, t.transaction_id DESC ");
        if (limit > 0) {
            sql.append("LIMIT ?");
            params.add(limit);
        }

        return executeQuery(sql.toString(), params);
    }

    public List<Transaction> findAllFiltered(String type, String username, String accountNumber,
                                             LocalDate startDate, LocalDate endDate,
                                             BigDecimal minAmount, BigDecimal maxAmount, String search) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT).append("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        appendCommonFilters(sql, params, type, username, accountNumber, startDate, endDate, minAmount, maxAmount, search);
        sql.append("ORDER BY t.created_at DESC, t.transaction_id DESC");
        return executeQuery(sql.toString(), params);
    }

    private void appendCommonFilters(StringBuilder sql, List<Object> params, String type, String username,
                                     String accountNumber, LocalDate startDate, LocalDate endDate,
                                     BigDecimal minAmount, BigDecimal maxAmount, String search) {
        if (type != null && !type.isBlank() && !"ALL".equalsIgnoreCase(type)) {
            sql.append("AND t.transaction_type = ? ");
            params.add(type.trim().toUpperCase());
        }
        if (username != null && !username.isBlank()) {
            sql.append("AND LOWER(u.username) LIKE ? ");
            params.add("%" + username.trim().toLowerCase() + "%");
        }
        if (accountNumber != null && !accountNumber.isBlank()) {
            sql.append("AND (LOWER(COALESCE(t.from_account_number, '')) LIKE ? OR LOWER(COALESCE(t.to_account_number, '')) LIKE ?) ");
            String pattern = "%" + accountNumber.trim().toLowerCase() + "%";
            params.add(pattern);
            params.add(pattern);
        }
        if (startDate != null) {
            sql.append("AND t.created_at >= ? ");
            params.add(Timestamp.valueOf(startDate.atStartOfDay()));
        }
        if (endDate != null) {
            sql.append("AND t.created_at < ? ");
            params.add(Timestamp.valueOf(endDate.plusDays(1).atStartOfDay()));
        }
        if (minAmount != null) {
            sql.append("AND t.amount >= ? ");
            params.add(minAmount);
        }
        if (maxAmount != null) {
            sql.append("AND t.amount <= ? ");
            params.add(maxAmount);
        }
        if (search != null && !search.isBlank()) {
            sql.append("AND (LOWER(t.transaction_number) LIKE ? OR LOWER(COALESCE(t.description, '')) LIKE ? " +
                       "OR LOWER(COALESCE(t.from_account_number, '')) LIKE ? OR LOWER(COALESCE(t.to_account_number, '')) LIKE ?) ");
            String pattern = "%" + search.trim().toLowerCase() + "%";
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }
    }

    private List<Transaction> executeQuery(String sql, List<Object> params) throws SQLException {
        List<Transaction> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public DashboardStats computeDashboardStats() throws SQLException {
        DashboardStats stats = new DashboardStats();
        try (Connection conn = DBConnection.getConnection()) {
            String userSql = "SELECT COUNT(*) AS total_cust, " +
                             "COALESCE(SUM(CASE WHEN status = 'ACTIVE' THEN 1 ELSE 0 END), 0) AS active_cust " +
                             "FROM users WHERE role = 'CUSTOMER'";
            try (PreparedStatement ps = conn.prepareStatement(userSql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stats.setTotalCustomers(rs.getLong("total_cust"));
                    stats.setActiveCustomers(rs.getLong("active_cust"));
                }
            }

            String accSql = "SELECT COUNT(*) AS total_acc, " +
                            "COALESCE(SUM(CASE WHEN status = 'ACTIVE' THEN 1 ELSE 0 END), 0) AS active_acc, " +
                            "COALESCE(SUM(balance), 0) AS total_bal, " +
                            "COALESCE(SUM(CASE WHEN account_type = 'CHECKING' THEN balance ELSE 0 END), 0) AS chk_bal, " +
                            "COALESCE(SUM(CASE WHEN account_type = 'SAVINGS' THEN balance ELSE 0 END), 0) AS sav_bal " +
                            "FROM accounts";
            try (PreparedStatement ps = conn.prepareStatement(accSql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stats.setTotalAccounts(rs.getLong("total_acc"));
                    stats.setActiveAccounts(rs.getLong("active_acc"));
                    stats.setTotalBalance(rs.getBigDecimal("total_bal"));
                    stats.setTotalCheckingBalance(rs.getBigDecimal("chk_bal"));
                    stats.setTotalSavingsBalance(rs.getBigDecimal("sav_bal"));
                }
            }

            String txSql = "SELECT transaction_type, COUNT(*) AS cnt, COALESCE(SUM(amount), 0) AS vol " +
                           "FROM transactions GROUP BY transaction_type ORDER BY transaction_type";
            Map<String, Long> counts = new LinkedHashMap<>();
            Map<String, BigDecimal> volumes = new LinkedHashMap<>();
            long totalTx = 0;
            BigDecimal depositVol = BigDecimal.ZERO;
            BigDecimal withdrawalVol = BigDecimal.ZERO;
            BigDecimal transferVol = BigDecimal.ZERO;

            try (PreparedStatement ps = conn.prepareStatement(txSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String type = rs.getString("transaction_type");
                    long cnt = rs.getLong("cnt");
                    BigDecimal vol = rs.getBigDecimal("vol");
                    counts.put(type, cnt);
                    volumes.put(type, vol);
                    totalTx += cnt;

                    if ("DEPOSIT".equals(type) || "OPENING_DEPOSIT".equals(type)) {
                        depositVol = depositVol.add(vol);
                    } else if ("WITHDRAWAL".equals(type)) {
                        withdrawalVol = withdrawalVol.add(vol);
                    } else if ("TRANSFER_OUT".equals(type)) {
                        transferVol = transferVol.add(vol);
                    }
                }
            }
            stats.setTotalTransactions(totalTx);
            stats.setTotalDepositVolume(depositVol);
            stats.setTotalWithdrawalVolume(withdrawalVol);
            stats.setTotalTransferVolume(transferVol);
            stats.setTransactionCountsByType(counts);
            stats.setTransactionVolumesByType(volumes);
        }
        return stats;
    }

    private Transaction mapRow(ResultSet rs) throws SQLException {
        Transaction tx = new Transaction();
        tx.setTransactionId(rs.getLong("transaction_id"));
        tx.setTransactionNumber(rs.getString("transaction_number"));
        tx.setTransactionType(rs.getString("transaction_type"));
        tx.setAmount(rs.getBigDecimal("amount"));
        tx.setBalanceAfter(rs.getBigDecimal("balance_after"));
        long fromId = rs.getLong("from_account_id");
        tx.setFromAccountId(rs.wasNull() ? null : fromId);
        long toId = rs.getLong("to_account_id");
        tx.setToAccountId(rs.wasNull() ? null : toId);
        tx.setFromAccountNumber(rs.getString("from_account_number"));
        tx.setToAccountNumber(rs.getString("to_account_number"));
        tx.setUserId(rs.getLong("user_id"));
        tx.setUsername(rs.getString("username"));
        tx.setCustomerName(rs.getString("customer_name"));
        tx.setDescription(rs.getString("description"));
        tx.setStatus(rs.getString("status"));
        tx.setCreatedAt(rs.getTimestamp("created_at"));
        return tx;
    }
}
