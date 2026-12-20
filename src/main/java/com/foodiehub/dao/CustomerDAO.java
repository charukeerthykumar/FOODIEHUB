package com.foodiehub.dao;

import com.foodiehub.model.Customer;
import com.foodiehub.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    public Customer findById(int id) throws SQLException {
        String sql = "SELECT * FROM customers WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public Customer findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM customers WHERE email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public int create(Customer customer) throws SQLException {
        String sql = "INSERT INTO customers (full_name, email, phone, password_hash, is_active) VALUES (?, ?, ?, ?, 1)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, customer.getFullName());
            ps.setString(2, customer.getEmail());
            ps.setString(3, customer.getPhone());
            ps.setString(4, customer.getPasswordHash());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    customer.setId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    public boolean updateProfile(int customerId, String fullName, String phone) throws SQLException {
        String sql = "UPDATE customers SET full_name = ?, phone = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fullName);
            ps.setString(2, phone);
            ps.setInt(3, customerId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updatePassword(int customerId, String newPasswordHash) throws SQLException {
        String sql = "UPDATE customers SET password_hash = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newPasswordHash);
            ps.setInt(2, customerId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean toggleActive(int customerId, boolean active) throws SQLException {
        String sql = "UPDATE customers SET is_active = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, active);
            ps.setInt(2, customerId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Customer> findAllWithOrderSummary() throws SQLException {
        String sql = "SELECT c.*, " +
                "COUNT(o.id) AS total_orders, " +
                "COALESCE(SUM(CASE WHEN o.order_status <> 'CANCELLED' THEN o.total_amount ELSE 0 END), 0) AS total_spent " +
                "FROM customers c " +
                "LEFT JOIN orders o ON o.customer_id = c.id " +
                "GROUP BY c.id " +
                "ORDER BY c.created_at DESC";
        List<Customer> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Customer c = mapRow(rs);
                c.setTotalOrders(rs.getInt("total_orders"));
                c.setTotalSpent(rs.getDouble("total_spent"));
                list.add(c);
            }
        }
        return list;
    }

    private Customer mapRow(ResultSet rs) throws SQLException {
        Customer c = new Customer();
        c.setId(rs.getInt("id"));
        c.setFullName(rs.getString("full_name"));
        c.setEmail(rs.getString("email"));
        c.setPhone(rs.getString("phone"));
        c.setPasswordHash(rs.getString("password_hash"));
        c.setActive(rs.getBoolean("is_active"));
        c.setCreatedAt(rs.getTimestamp("created_at"));
        c.setUpdatedAt(rs.getTimestamp("updated_at"));
        return c;
    }
}
