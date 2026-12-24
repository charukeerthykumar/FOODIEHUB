package com.foodiehub.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Centralized JDBC Connection Utility.
 * Loads connection settings from classpath resource /db.properties
 * and allows environment variable overrides (FOODIEHUB_DB_URL, FOODIEHUB_DB_USER, FOODIEHUB_DB_PASSWORD).
 */
public final class DBConnection {

    private static final String PROPERTIES_FILE = "/db.properties";
    private static String driverClass;
    private static String jdbcUrl;
    private static String username;
    private static String password;

    static {
        loadConfig();
    }

    private DBConnection() {
    }

    private static void loadConfig() {
        Properties props = new Properties();
        try (InputStream in = DBConnection.class.getResourceAsStream(PROPERTIES_FILE)) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            System.err.println("[FoodieHub] Failed to read db.properties: " + e.getMessage());
        }

        driverClass = getSetting(props, "FOODIEHUB_DB_DRIVER", "db.driver", "com.mysql.cj.jdbc.Driver");
        jdbcUrl = getSetting(props, "FOODIEHUB_DB_URL", "db.url",
                "jdbc:mysql://localhost:3306/foodiehub?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
        username = getSetting(props, "FOODIEHUB_DB_USER", "db.username", "root");
        password = getSetting(props, "FOODIEHUB_DB_PASSWORD", "db.password", "");

        try {
            Class.forName(driverClass);
        } catch (ClassNotFoundException e) {
            System.err.println("[FoodieHub] MySQL JDBC Driver not found: " + e.getMessage());
        }
    }

    private static String getSetting(Properties props, String envKey, String propKey, String defaultValue) {
        String envVal = System.getenv(envKey);
        if (envVal != null && !envVal.trim().isEmpty()) {
            return envVal.trim();
        }
        String propVal = props.getProperty(propKey);
        return (propVal != null && !propVal.trim().isEmpty()) ? propVal.trim() : defaultValue;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(jdbcUrl, username, password);
    }

    public static void closeQuietly(AutoCloseable resource) {
        if (resource != null) {
            try {
                resource.close();
            } catch (Exception ignored) {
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
            }
        }
    }
}
