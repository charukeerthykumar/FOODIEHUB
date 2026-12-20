package com.foodiehub.dao;

import com.foodiehub.model.Category;
import com.foodiehub.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoryDAO {

    public List<Category> findAllActive() throws SQLException {
        String sql = "SELECT c.*, COUNT(f.id) AS item_count " +
                "FROM categories c " +
                "LEFT JOIN food_items f ON f.category_id = c.id AND f.is_available = 1 " +
                "WHERE c.is_active = 1 " +
                "GROUP BY c.id " +
                "ORDER BY c.display_order ASC, c.name ASC";
        return queryList(sql);
    }

    public List<Category> findAll() throws SQLException {
        String sql = "SELECT c.*, COUNT(f.id) AS item_count " +
                "FROM categories c " +
                "LEFT JOIN food_items f ON f.category_id = c.id " +
                "GROUP BY c.id " +
                "ORDER BY c.display_order ASC, c.name ASC";
        return queryList(sql);
    }

    public Category findById(int id) throws SQLException {
        String sql = "SELECT c.*, COUNT(f.id) AS item_count FROM categories c " +
                "LEFT JOIN food_items f ON f.category_id = c.id WHERE c.id = ? GROUP BY c.id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public int create(Category cat) throws SQLException {
        String sql = "INSERT INTO categories (name, slug, description, image_url, display_order, is_active) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cat.getName());
            ps.setString(2, cat.getSlug());
            ps.setString(3, cat.getDescription());
            ps.setString(4, cat.getImageUrl());
            ps.setInt(5, cat.getDisplayOrder());
            ps.setBoolean(6, cat.isActive());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    cat.setId(keys.getInt(1));
                    return cat.getId();
                }
            }
        }
        return -1;
    }

    public boolean update(Category cat) throws SQLException {
        String sql = "UPDATE categories SET name = ?, slug = ?, description = ?, image_url = ?, display_order = ?, is_active = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cat.getName());
            ps.setString(2, cat.getSlug());
            ps.setString(3, cat.getDescription());
            ps.setString(4, cat.getImageUrl());
            ps.setInt(5, cat.getDisplayOrder());
            ps.setBoolean(6, cat.isActive());
            ps.setInt(7, cat.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM categories WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private List<Category> queryList(String sql) throws SQLException {
        List<Category> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    private Category mapRow(ResultSet rs) throws SQLException {
        Category c = new Category();
        c.setId(rs.getInt("id"));
        c.setName(rs.getString("name"));
        c.setSlug(rs.getString("slug"));
        c.setDescription(rs.getString("description"));
        c.setImageUrl(rs.getString("image_url"));
        c.setDisplayOrder(rs.getInt("display_order"));
        c.setActive(rs.getBoolean("is_active"));
        c.setItemCount(rs.getInt("item_count"));
        c.setCreatedAt(rs.getTimestamp("created_at"));
        return c;
    }
}
