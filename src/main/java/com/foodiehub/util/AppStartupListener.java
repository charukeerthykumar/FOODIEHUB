
package com.foodiehub.util;

import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Enumeration;

/**
 * Application startup listener.
 * Ensures demo admin and customer accounts have valid BCrypt hashes matching
 * documented demo credentials if seeded with placeholder hashes.
 */
@WebListener
public class AppStartupListener implements ServletContextListener {

    private static final String PLACEHOLDER_HASH =
            "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy";

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try (Connection conn = DBConnection.getConnection()) {
            ensureDemoAdminPassword(conn);
            ensureDemoCustomerPasswords(conn);

            System.out.println(
                    "[FoodieHub] Database connection verified and demo credentials ready."
            );

        } catch (Exception e) {
            System.err.println(
                    "[FoodieHub] Startup DB check skipped (MySQL may not be configured yet): "
                            + e.getMessage()
            );
        }
    }

    private void ensureDemoAdminPassword(Connection conn) throws Exception {
        String checkSql =
                "SELECT id, password_hash FROM admins WHERE username = 'admin'";

        try (PreparedStatement ps = conn.prepareStatement(checkSql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                String hash = rs.getString("password_hash");

                if (PLACEHOLDER_HASH.equals(hash)) {
                    String newHash = PasswordUtil.hash("Admin@123");

                    try (PreparedStatement ups = conn.prepareStatement(
                            "UPDATE admins SET password_hash = ? WHERE id = ?")) {

                        ups.setString(1, newHash);
                        ups.setInt(2, rs.getInt("id"));
                        ups.executeUpdate();
                    }
                }
            }
        }
    }

    private void ensureDemoCustomerPasswords(Connection conn) throws Exception {
        String checkSql =
                "SELECT id, email, password_hash FROM customers "
                        + "WHERE email IN ('customer@foodiehub.local', 'rohan@foodiehub.local')";

        try (PreparedStatement ps = conn.prepareStatement(checkSql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String hash = rs.getString("password_hash");

                if (PLACEHOLDER_HASH.equals(hash)) {
                    String newHash = PasswordUtil.hash("Customer@123");

                    try (PreparedStatement ups = conn.prepareStatement(
                            "UPDATE customers SET password_hash = ? WHERE id = ?")) {

                        ups.setString(1, newHash);
                        ups.setInt(2, rs.getInt("id"));
                        ups.executeUpdate();
                    }
                }
            }
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {

        // Stop the MySQL Connector/J cleanup thread.
        try {
            AbandonedConnectionCleanupThread.checkedShutdown();
            System.out.println(
                    "[FoodieHub] MySQL cleanup thread stopped."
            );
        } catch (Exception e) {
            System.err.println(
                    "[FoodieHub] Failed to stop MySQL cleanup thread: "
                            + e.getMessage()
            );
        }

        // Deregister JDBC drivers loaded by this web application.
        Enumeration<Driver> drivers = DriverManager.getDrivers();

        while (drivers.hasMoreElements()) {
            Driver driver = drivers.nextElement();

            if (driver.getClass().getClassLoader() == getClass().getClassLoader()) {
                try {
                    DriverManager.deregisterDriver(driver);

                    System.out.println(
                            "[FoodieHub] JDBC driver deregistered."
                    );

                } catch (SQLException e) {
                    System.err.println(
                            "[FoodieHub] Failed to deregister JDBC driver: "
                                    + e.getMessage()
                    );
                }
            }
        }
    }
}
