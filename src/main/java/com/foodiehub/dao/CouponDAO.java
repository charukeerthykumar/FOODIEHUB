package com.foodiehub.dao;

import com.foodiehub.model.Coupon;
import com.foodiehub.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CouponDAO {

    public Coupon findValidByCode(String code) throws SQLException {
        if (code == null || code.trim().isEmpty()) return null;
        String sql = "SELECT * FROM coupons WHERE UPPER(code) = UPPER(?) " +
                "AND is_active = 1 AND NOW() BETWEEN valid_from AND valid_until AND used_count < usage_limit";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public List<Coupon> findActivePublic() throws SQLException {
        String sql = "SELECT * FROM coupons WHERE is_active = 1 AND NOW() BETWEEN valid_from AND valid_until " +
                "AND used_count < usage_limit ORDER BY discount_value DESC";
        return queryList(sql);
    }

    public List<Coupon> findAll() throws SQLException {
        String sql = "SELECT * FROM coupons ORDER BY created_at DESC";
        return queryList(sql);
    }

    public int create(Coupon coupon) throws SQLException {
        String sql = "INSERT INTO coupons (code, description, discount_type, discount_value, min_order_amount, " +
                "max_discount_amount, valid_from, valid_until, usage_limit, is_active) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, coupon.getCode().toUpperCase());
            ps.setString(2, coupon.getDescription());
            ps.setString(3, coupon.getDiscountType());
            ps.setBigDecimal(4, coupon.getDiscountValue());
            ps.setBigDecimal(5, coupon.getMinOrderAmount());
            if (coupon.getMaxDiscountAmount() != null) {
                ps.setBigDecimal(6, coupon.getMaxDiscountAmount());
            } else {
                ps.setNull(6, Types.DECIMAL);
            }
            ps.setTimestamp(7, coupon.getValidFrom());
            ps.setTimestamp(8, coupon.getValidUntil());
            ps.setInt(9, coupon.getUsageLimit());
            ps.setBoolean(10, coupon.isActive());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    coupon.setId(keys.getInt(1));
                    return coupon.getId();
                }
            }
        }
        return -1;
    }

    public boolean toggleActive(int id, boolean active) throws SQLException {
        String sql = "UPDATE coupons SET is_active = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, active);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM coupons WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private List<Coupon> queryList(String sql) throws SQLException {
        List<Coupon> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    private Coupon mapRow(ResultSet rs) throws SQLException {
        Coupon c = new Coupon();
        c.setId(rs.getInt("id"));
        c.setCode(rs.getString("code"));
        c.setDescription(rs.getString("description"));
        c.setDiscountType(rs.getString("discount_type"));
        c.setDiscountValue(rs.getBigDecimal("discount_value"));
        c.setMinOrderAmount(rs.getBigDecimal("min_order_amount"));
        c.setMaxDiscountAmount(rs.getBigDecimal("max_discount_amount"));
        c.setValidFrom(rs.getTimestamp("valid_from"));
        c.setValidUntil(rs.getTimestamp("valid_until"));
        c.setUsageLimit(rs.getInt("usage_limit"));
        c.setUsedCount(rs.getInt("used_count"));
        c.setActive(rs.getBoolean("is_active"));
        return c;
    }
}
