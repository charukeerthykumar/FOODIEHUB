package com.foodiehub.dao;

import com.foodiehub.model.Address;
import com.foodiehub.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AddressDAO {

    public List<Address> findByCustomerId(int customerId) throws SQLException {
        String sql = "SELECT * FROM addresses WHERE customer_id = ? ORDER BY is_default DESC, created_at DESC";
        List<Address> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public Address findByIdAndCustomer(int addressId, int customerId) throws SQLException {
        String sql = "SELECT * FROM addresses WHERE id = ? AND customer_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, addressId);
            ps.setInt(2, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public int create(Address addr) throws SQLException {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            if (addr.isDefaultAddress()) {
                clearDefault(conn, addr.getCustomerId());
            }

            String sql = "INSERT INTO addresses (customer_id, label, recipient_name, phone, street_address, landmark, city, state, postal_code, is_default) " +
                         "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, addr.getCustomerId());
                ps.setString(2, addr.getLabel());
                ps.setString(3, addr.getRecipientName());
                ps.setString(4, addr.getPhone());
                ps.setString(5, addr.getStreetAddress());
                ps.setString(6, addr.getLandmark());
                ps.setString(7, addr.getCity());
                ps.setString(8, addr.getState());
                ps.setString(9, addr.getPostalCode());
                ps.setBoolean(10, addr.isDefaultAddress());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        addr.setId(keys.getInt(1));
                    }
                }
            }
            conn.commit();
            return addr.getId();
        } catch (SQLException e) {
            DBConnection.rollbackQuietly(conn);
            throw e;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
                DBConnection.closeQuietly(conn);
            }
        }
    }

    public boolean setDefault(int addressId, int customerId) throws SQLException {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);
            clearDefault(conn, customerId);
            try (PreparedStatement ps = conn.prepareStatement("UPDATE addresses SET is_default = 1 WHERE id = ? AND customer_id = ?")) {
                ps.setInt(1, addressId);
                ps.setInt(2, customerId);
                boolean updated = ps.executeUpdate() > 0;
                conn.commit();
                return updated;
            }
        } catch (SQLException e) {
            DBConnection.rollbackQuietly(conn);
            throw e;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
                DBConnection.closeQuietly(conn);
            }
        }
    }

    public boolean delete(int addressId, int customerId) throws SQLException {
        String sql = "DELETE FROM addresses WHERE id = ? AND customer_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, addressId);
            ps.setInt(2, customerId);
            return ps.executeUpdate() > 0;
        }
    }

    private void clearDefault(Connection conn, int customerId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE addresses SET is_default = 0 WHERE customer_id = ?")) {
            ps.setInt(1, customerId);
            ps.executeUpdate();
        }
    }

    private Address mapRow(ResultSet rs) throws SQLException {
        Address a = new Address();
        a.setId(rs.getInt("id"));
        a.setCustomerId(rs.getInt("customer_id"));
        a.setLabel(rs.getString("label"));
        a.setRecipientName(rs.getString("recipient_name"));
        a.setPhone(rs.getString("phone"));
        a.setStreetAddress(rs.getString("street_address"));
        a.setLandmark(rs.getString("landmark"));
        a.setCity(rs.getString("city"));
        a.setState(rs.getString("state"));
        a.setPostalCode(rs.getString("postal_code"));
        a.setDefaultAddress(rs.getBoolean("is_default"));
        a.setCreatedAt(rs.getTimestamp("created_at"));
        return a;
    }
}
