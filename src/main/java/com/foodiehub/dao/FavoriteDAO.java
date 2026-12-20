package com.foodiehub.dao;

import com.foodiehub.model.FoodItem;
import com.foodiehub.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class FavoriteDAO {

    public Set<Integer> findFavoriteFoodIds(int customerId) throws SQLException {
        String sql = "SELECT food_item_id FROM favorites WHERE customer_id = ?";
        Set<Integer> ids = new HashSet<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt("food_item_id"));
                }
            }
        }
        return ids;
    }

    public List<FoodItem> findFavoriteItems(int customerId) throws SQLException {
        String sql = "SELECT f.*, c.name AS category_name FROM favorites fav " +
                "JOIN food_items f ON fav.food_item_id = f.id " +
                "JOIN categories c ON f.category_id = c.id " +
                "WHERE fav.customer_id = ? ORDER BY fav.created_at DESC";
        List<FoodItem> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    FoodItem f = new FoodItem();
                    f.setId(rs.getInt("id"));
                    f.setCategoryId(rs.getInt("category_id"));
                    f.setCategoryName(rs.getString("category_name"));
                    f.setName(rs.getString("name"));
                    f.setSlug(rs.getString("slug"));
                    f.setDescription(rs.getString("description"));
                    f.setPrice(rs.getBigDecimal("price"));
                    f.setOriginalPrice(rs.getBigDecimal("original_price"));
                    f.setImageUrl(rs.getString("image_url"));
                    f.setVeg(rs.getBoolean("is_veg"));
                    f.setAvailable(rs.getBoolean("is_available"));
                    f.setFeatured(rs.getBoolean("is_featured"));
                    f.setBestseller(rs.getBoolean("is_bestseller"));
                    f.setPrepTimeMins(rs.getInt("prep_time_mins"));
                    f.setRatingAvg(rs.getBigDecimal("rating_avg"));
                    f.setReviewCount(rs.getInt("review_count"));
                    f.setOrderCount(rs.getInt("order_count"));
                    f.setFavorited(true);
                    list.add(f);
                }
            }
        }
        return list;
    }

    public boolean toggle(int customerId, int foodItemId) throws SQLException {
        String checkSql = "SELECT id FROM favorites WHERE customer_id = ? AND food_item_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(checkSql)) {
            ps.setInt(1, customerId);
            ps.setInt(2, foodItemId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    try (PreparedStatement del = conn.prepareStatement(
                            "DELETE FROM favorites WHERE customer_id = ? AND food_item_id = ?")) {
                        del.setInt(1, customerId);
                        del.setInt(2, foodItemId);
                        del.executeUpdate();
                    }
                    return false;
                } else {
                    try (PreparedStatement ins = conn.prepareStatement(
                            "INSERT INTO favorites (customer_id, food_item_id) VALUES (?, ?)")) {
                        ins.setInt(1, customerId);
                        ins.setInt(2, foodItemId);
                        ins.executeUpdate();
                    }
                    return true;
                }
            }
        }
    }
}
