package com.foodiehub.dao;

import com.foodiehub.model.Review;
import com.foodiehub.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReviewDAO {

    public List<Review> findByFoodItemId(int foodItemId) throws SQLException {
        String sql = "SELECT r.*, c.full_name AS customer_name, f.name AS food_item_name " +
                "FROM reviews r " +
                "JOIN customers c ON r.customer_id = c.id " +
                "JOIN food_items f ON r.food_item_id = f.id " +
                "WHERE r.food_item_id = ? ORDER BY r.created_at DESC";
        List<Review> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, foodItemId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<Review> findAll() throws SQLException {
        String sql = "SELECT r.*, c.full_name AS customer_name, f.name AS food_item_name " +
                "FROM reviews r " +
                "JOIN customers c ON r.customer_id = c.id " +
                "JOIN food_items f ON r.food_item_id = f.id " +
                "ORDER BY r.created_at DESC";
        List<Review> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Review> findHighlights(int limit) throws SQLException {
        String sql = "SELECT r.*, c.full_name AS customer_name, f.name AS food_item_name " +
                "FROM reviews r " +
                "JOIN customers c ON r.customer_id = c.id " +
                "JOIN food_items f ON r.food_item_id = f.id " +
                "WHERE r.rating >= 4 ORDER BY r.created_at DESC LIMIT ?";
        List<Review> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public void create(Review review) throws SQLException {
        String sql = "INSERT INTO reviews (customer_id, food_item_id, rating, comment) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, review.getCustomerId());
            ps.setInt(2, review.getFoodItemId());
            ps.setInt(3, review.getRating());
            ps.setString(4, review.getComment());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    review.setId(keys.getInt(1));
                }
            }
        }
    }

    public int delete(int reviewId) throws SQLException {
        int foodItemId = -1;
        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement find = conn.prepareStatement("SELECT food_item_id FROM reviews WHERE id = ?")) {
                find.setInt(1, reviewId);
                try (ResultSet rs = find.executeQuery()) {
                    if (rs.next()) {
                        foodItemId = rs.getInt("food_item_id");
                    }
                }
            }
            if (foodItemId > 0) {
                try (PreparedStatement del = conn.prepareStatement("DELETE FROM reviews WHERE id = ?")) {
                    del.setInt(1, reviewId);
                    del.executeUpdate();
                }
            }
        }
        return foodItemId;
    }

    private Review mapRow(ResultSet rs) throws SQLException {
        Review r = new Review();
        r.setId(rs.getInt("id"));
        r.setCustomerId(rs.getInt("customer_id"));
        r.setCustomerName(rs.getString("customer_name"));
        r.setFoodItemId(rs.getInt("food_item_id"));
        r.setFoodItemName(rs.getString("food_item_name"));
        r.setRating(rs.getInt("rating"));
        r.setComment(rs.getString("comment"));
        r.setCreatedAt(rs.getTimestamp("created_at"));
        return r;
    }
}
