package com.foodiehub.dao;

import com.foodiehub.model.DashboardStats;
import com.foodiehub.util.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DashboardDAO {

    public DashboardStats getStats() throws SQLException {
        DashboardStats stats = new DashboardStats();
        try (Connection conn = DBConnection.getConnection()) {
            stats.setTotalCustomers(queryInt(conn, "SELECT COUNT(*) FROM customers"));
            stats.setTotalFoodItems(queryInt(conn, "SELECT COUNT(*) FROM food_items"));
            stats.setTotalCategories(queryInt(conn, "SELECT COUNT(*) FROM categories"));

            String orderAggSql = "SELECT " +
                    "COUNT(*) AS total_orders, " +
                    "COALESCE(SUM(CASE WHEN order_status <> 'CANCELLED' THEN total_amount ELSE 0 END), 0) AS total_revenue, " +
                    "SUM(CASE WHEN order_status IN ('PLACED', 'ACCEPTED', 'PREPARING', 'OUT_FOR_DELIVERY') THEN 1 ELSE 0 END) AS pending_orders, " +
                    "SUM(CASE WHEN order_status = 'DELIVERED' THEN 1 ELSE 0 END) AS completed_orders, " +
                    "SUM(CASE WHEN order_status = 'CANCELLED' THEN 1 ELSE 0 END) AS cancelled_orders " +
                    "FROM orders";
            try (PreparedStatement ps = conn.prepareStatement(orderAggSql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stats.setTotalOrders(rs.getInt("total_orders"));
                    BigDecimal rev = rs.getBigDecimal("total_revenue");
                    stats.setTotalRevenue(rev != null ? rev : BigDecimal.ZERO);
                    stats.setPendingOrders(rs.getInt("pending_orders"));
                    stats.setCompletedOrders(rs.getInt("completed_orders"));
                    stats.setCancelledOrders(rs.getInt("cancelled_orders"));
                }
            }

            // Daily Revenue for last 7 days
            String dailySql = "SELECT DATE(created_at) AS order_day, COALESCE(SUM(total_amount), 0) AS day_revenue " +
                    "FROM orders WHERE order_status <> 'CANCELLED' AND created_at >= DATE_SUB(CURDATE(), INTERVAL 7 DAY) " +
                    "GROUP BY DATE(created_at) ORDER BY order_day ASC";
            try (PreparedStatement ps = conn.prepareStatement(dailySql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    stats.getDailyRevenue().put(rs.getString("order_day"), rs.getBigDecimal("day_revenue"));
                }
            }

            // Status distribution
            String statusSql = "SELECT order_status, COUNT(*) AS cnt FROM orders GROUP BY order_status";
            try (PreparedStatement ps = conn.prepareStatement(statusSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    stats.getStatusDistribution().put(rs.getString("order_status"), rs.getInt("cnt"));
                }
            }

            // Category sales breakdown
            String catSql = "SELECT c.name AS category_name, COALESCE(SUM(oi.line_total), 0) AS cat_sales " +
                    "FROM order_items oi " +
                    "JOIN orders o ON oi.order_id = o.id " +
                    "JOIN food_items f ON oi.food_item_id = f.id " +
                    "JOIN categories c ON f.category_id = c.id " +
                    "WHERE o.order_status <> 'CANCELLED' " +
                    "GROUP BY c.id, c.name ORDER BY cat_sales DESC";
            try (PreparedStatement ps = conn.prepareStatement(catSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    stats.getCategorySales().put(rs.getString("category_name"), rs.getBigDecimal("cat_sales"));
                }
            }
        }
        return stats;
    }

    private int queryInt(Connection conn, String sql) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
