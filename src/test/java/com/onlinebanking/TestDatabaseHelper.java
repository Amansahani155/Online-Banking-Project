package com.onlinebanking;

import com.onlinebanking.config.DBConnection;
import com.onlinebanking.config.DatabaseInitializer;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;

/**
 * Configures an isolated in-memory H2 database for each test class.
 */
public final class TestDatabaseHelper {

    private TestDatabaseHelper() {
    }

    public static void initCleanDatabase() throws SQLException {
        String dbName = "testdb_" + UUID.randomUUID().toString().replace("-", "");
        DBConnection.configure("jdbc:h2:mem:" + dbName + ";DB_CLOSE_DELAY=-1", "sa", "");
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("DROP ALL OBJECTS");
        }
        DatabaseInitializer.initialize();
    }
}
