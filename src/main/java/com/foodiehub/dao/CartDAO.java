package com.foodiehub.dao;

import com.foodiehub.model.CartItem;
import com.foodiehub.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CartDAO {

    public int getOrCreateCartId(int customerId) throws SQLException {
        String findSql = "SELECT id FROM carts WHERE customer_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(findSql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
            String insertSql = "INSERT INTO carts (customer_id) VALUES (?)";
            try (PreparedStatement ins = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                ins.setInt(1, customerId);
                ins.executeUpdate();
                try (ResultSet keys = ins.getGeneratedKeys()) {
                    if (keys.next()) {
                        return keys.getInt(1);
                    }
                }
            }
        }
        throw new SQLException("Unable to create or retrieve cart for customer " + customerId);
    }

    public List<CartItem> getCartItems(int customerId) throws SQLException {
        String sql = "SELECT ci.id, ci.cart_id, ci.food_item_id, ci.quantity, " +
                "f.name AS food_name, f.slug AS food_slug, f.image_url, f.price AS unit_price, " +
                "f.is_veg, f.is_available " +
                "FROM carts c " +
                "JOIN cart_items ci ON ci.cart_id = c.id " +
                "JOIN food_items f ON f.id = ci.food_item_id " +
                "WHERE c.customer_id = ? " +
                "ORDER BY ci.created_at ASC";
        List<CartItem> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    CartItem item = new CartItem();
                    item.setId(rs.getInt("id"));
                    item.setCartId(rs.getInt("cart_id"));
                    item.setFoodItemId(rs.getInt("food_item_id"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setFoodName(rs.getString("food_name"));
                    item.setFoodSlug(rs.getString("food_slug"));
                    item.setImageUrl(rs.getString("image_url"));
                    item.setUnitPrice(rs.getBigDecimal("unit_price"));
                    item.setVeg(rs.getBoolean("is_veg"));
                    item.setAvailable(rs.getBoolean("is_available"));
                    list.add(item);
                }
            }
        }
        return list;
    }

    public int getTotalItemCount(int customerId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(ci.quantity), 0) FROM carts c " +
                "JOIN cart_items ci ON ci.cart_id = c.id WHERE c.customer_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public void addOrIncrementItem(int customerId, int foodItemId, int quantityToAdd) throws SQLException {
        int cartId = getOrCreateCartId(customerId);
        String sql = "INSERT INTO cart_items (cart_id, food_item_id, quantity) VALUES (?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE quantity = LEAST(quantity + VALUES(quantity), 20)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cartId);
            ps.setInt(2, foodItemId);
            ps.setInt(3, Math.max(1, Math.min(20, quantityToAdd)));
            ps.executeUpdate();
        }
    }

    public void updateQuantity(int customerId, int foodItemId, int quantity) throws SQLException {
        if (quantity <= 0) {
            removeItem(customerId, foodItemId);
            return;
        }
        String sql = "UPDATE cart_items ci JOIN carts c ON ci.cart_id = c.id " +
                "SET ci.quantity = ? WHERE c.customer_id = ? AND ci.food_item_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Math.min(20, quantity));
            ps.setInt(2, customerId);
            ps.setInt(3, foodItemId);
            ps.executeUpdate();
        }
    }

    public void removeItem(int customerId, int foodItemId) throws SQLException {
        String sql = "DELETE ci FROM cart_items ci JOIN carts c ON ci.cart_id = c.id " +
                "WHERE c.customer_id = ? AND ci.food_item_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ps.setInt(2, foodItemId);
            ps.executeUpdate();
        }
    }

    public String getAppliedCouponCode(int customerId) throws SQLException {
        String sql = "SELECT coupon_code FROM carts WHERE customer_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("coupon_code") : null;
            }
        }
    }

    public void setCouponCode(int customerId, String couponCode) throws SQLException {
        int cartId = getOrCreateCartId(customerId);
        String sql = "UPDATE carts SET coupon_code = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (couponCode == null || couponCode.trim().isEmpty()) {
                ps.setNull(1, Types.VARCHAR);
            } else {
                ps.setString(1, couponCode.trim().toUpperCase());
            }
            ps.setInt(2, cartId);
            ps.executeUpdate();
        }
    }

    public void clearCart(int customerId) throws SQLException {
        String sql = "DELETE ci FROM cart_items ci JOIN carts c ON ci.cart_id = c.id WHERE c.customer_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ps.executeUpdate();
        }
        setCouponCode(customerId, null);
    }
}
