package com.onlinebanking.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Manages JDBC connections to the embedded H2 database without hardcoded credentials.
 * Configuration is loaded from db.properties and can be overridden via environment
 * variables, JVM system properties, or programmatic configuration in tests.
 */
public final class DBConnection {

    private static final Properties FILE_PROPS = loadProperties();

    private static volatile String driverClass = resolveSetting("BANK_DB_DRIVER", "bank.db.driver", "db.driver", "org.h2.Driver");
    private static volatile String jdbcUrl = resolveSetting("BANK_DB_URL", "bank.db.url", "db.url", "jdbc:h2:file:~/onlinebanking-data/onlinebanking;DB_CLOSE_DELAY=-1");
    private static volatile String dbUser = resolveSetting("BANK_DB_USER", "bank.db.user", "db.user", "sa");
    private static volatile String dbPassword = resolveSetting("BANK_DB_PASSWORD", "bank.db.password", "db.password", "");
    private static volatile boolean driverLoaded = false;

    private DBConnection() {
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to load db.properties from classpath.", ex);
        }
        return props;
    }

    private static String resolveSetting(String envKey, String sysKey, String propKey, String fallback) {
        String envVal = System.getenv(envKey);
        if (envVal != null) {
            return envVal;
        }
        String sysVal = System.getProperty(sysKey);
        if (sysVal != null) {
            return sysVal;
        }
        String fileVal = FILE_PROPS.getProperty(propKey);
        return fileVal != null ? fileVal : fallback;
    }

    public static synchronized void configure(String url, String user, String password) {
        jdbcUrl = url;
        dbUser = user;
        dbPassword = password != null ? password : "";
        driverLoaded = false;
    }

    public static String getProperty(String envKey, String propKey, String fallback) {
        String envVal = System.getenv(envKey);
        if (envVal != null && !envVal.isBlank()) {
            return envVal;
        }
        String fileVal = FILE_PROPS.getProperty(propKey);
        return (fileVal != null && !fileVal.isBlank()) ? fileVal : fallback;
    }

    public static Connection getConnection() throws SQLException {
        ensureDriverLoaded();
        return DriverManager.getConnection(jdbcUrl, dbUser, dbPassword);
    }

    private static void ensureDriverLoaded() throws SQLException {
        if (!driverLoaded) {
            synchronized (DBConnection.class) {
                if (!driverLoaded) {
                    try {
                        Class.forName(driverClass);
                        driverLoaded = true;
                    } catch (ClassNotFoundException ex) {
                        throw new SQLException("JDBC driver not found: " + driverClass, ex);
                    }
                }
            }
        }
    }

    public static void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.getAutoCommit()) {
                    conn.rollback();
                }
            } catch (SQLException ignored) {
                // Best-effort rollback in error handling path
            }
        }
    }

    public static void resetAutoCommitQuietly(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.getAutoCommit()) {
                    conn.setAutoCommit(true);
                }
            } catch (SQLException ignored) {
                // Best-effort auto-commit restore
            }
        }
    }
}
