package com.onlinebanking.dao;

import com.onlinebanking.config.DBConnection;
import com.onlinebanking.model.SystemSetting;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Data Access Object for system_settings table.
 */
public class SystemSettingDAO {

    public List<SystemSetting> findAll() throws SQLException {
        String sql = "SELECT setting_key, setting_value, description, updated_by, updated_at " +
                     "FROM system_settings ORDER BY setting_key ASC";
        List<SystemSetting> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                SystemSetting setting = new SystemSetting();
                setting.setSettingKey(rs.getString("setting_key"));
                setting.setSettingValue(rs.getString("setting_value"));
                setting.setDescription(rs.getString("description"));
                setting.setUpdatedBy(rs.getString("updated_by"));
                setting.setUpdatedAt(rs.getTimestamp("updated_at"));
                list.add(setting);
            }
        }
        return list;
    }

    public Map<String, String> findMap() throws SQLException {
        Map<String, String> map = new LinkedHashMap<>();
        for (SystemSetting setting : findAll()) {
            map.put(setting.getSettingKey(), setting.getSettingValue());
        }
        return map;
    }

    public String getValue(String key, String defaultValue) throws SQLException {
        String sql = "SELECT setting_value FROM system_settings WHERE setting_key = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, key);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String val = rs.getString("setting_value");
                    return val != null ? val : defaultValue;
                }
            }
        }
        return defaultValue;
    }

    public BigDecimal getDecimalValue(String key, BigDecimal defaultValue) throws SQLException {
        String raw = getValue(key, null);
        if (raw == null || raw.isBlank()) {
            return defaultValue;
        }
        try {
            return new BigDecimal(raw.trim());
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    public boolean getBooleanValue(String key, boolean defaultValue) throws SQLException {
        String raw = getValue(key, null);
        if (raw == null || raw.isBlank()) {
            return defaultValue;
        }
        return Boolean.parseBoolean(raw.trim());
    }

    public boolean updateSetting(String key, String value, String updatedBy) throws SQLException {
        String sql = "UPDATE system_settings SET setting_value = ?, updated_by = ?, updated_at = CURRENT_TIMESTAMP " +
                     "WHERE setting_key = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, value);
            ps.setString(2, updatedBy);
            ps.setString(3, key);
            return ps.executeUpdate() == 1;
        }
    }
}
