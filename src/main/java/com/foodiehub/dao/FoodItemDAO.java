package com.foodiehub.dao;

import com.foodiehub.model.FoodItem;
import com.foodiehub.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FoodItemDAO {

    public List<FoodItem> findFiltered(Integer categoryId, String search, String diet,
                                       String sort, boolean onlyAvailable, int page, int pageSize) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT f.*, c.name AS category_name FROM food_items f " +
                "JOIN categories c ON f.category_id = c.id WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (onlyAvailable) {
            sql.append("AND f.is_available = 1 AND c.is_active = 1 ");
        }
        if (categoryId != null && categoryId > 0) {
            sql.append("AND f.category_id = ? ");
            params.add(categoryId);
        }
        if (search != null && !search.trim().isEmpty()) {
            sql.append("AND (f.name LIKE ? OR f.description LIKE ? OR c.name LIKE ?) ");
            String pattern = "%" + search.trim() + "%";
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }
        if ("veg".equalsIgnoreCase(diet)) {
            sql.append("AND f.is_veg = 1 ");
        } else if ("nonveg".equalsIgnoreCase(diet)) {
            sql.append("AND f.is_veg = 0 ");
        }

        if ("price_asc".equalsIgnoreCase(sort)) {
            sql.append("ORDER BY f.price ASC, f.id DESC ");
        } else if ("price_desc".equalsIgnoreCase(sort)) {
            sql.append("ORDER BY f.price DESC, f.id DESC ");
        } else if ("rating".equalsIgnoreCase(sort)) {
            sql.append("ORDER BY f.rating_avg DESC, f.review_count DESC ");
        } else {
            // default: popularity
            sql.append("ORDER BY f.is_bestseller DESC, f.order_count DESC, f.id DESC ");
        }

        sql.append("LIMIT ? OFFSET ?");
        params.add(pageSize);
        params.add(Math.max(0, (page - 1) * pageSize));

        List<FoodItem> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public int countFiltered(Integer categoryId, String search, String diet, boolean onlyAvailable) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) FROM food_items f JOIN categories c ON f.category_id = c.id WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (onlyAvailable) {
            sql.append("AND f.is_available = 1 AND c.is_active = 1 ");
        }
        if (categoryId != null && categoryId > 0) {
            sql.append("AND f.category_id = ? ");
            params.add(categoryId);
        }
        if (search != null && !search.trim().isEmpty()) {
            sql.append("AND (f.name LIKE ? OR f.description LIKE ? OR c.name LIKE ?) ");
            String pattern = "%" + search.trim() + "%";
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }
        if ("veg".equalsIgnoreCase(diet)) {
            sql.append("AND f.is_veg = 1 ");
        } else if ("nonveg".equalsIgnoreCase(diet)) {
            sql.append("AND f.is_veg = 0 ");
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public List<FoodItem> findFeatured(int limit) throws SQLException {
        String sql = "SELECT f.*, c.name AS category_name FROM food_items f " +
                "JOIN categories c ON f.category_id = c.id " +
                "WHERE f.is_available = 1 AND c.is_active = 1 AND f.is_featured = 1 " +
                "ORDER BY f.order_count DESC LIMIT ?";
        return queryLimit(sql, limit);
    }

    public List<FoodItem> findBestSellers(int limit) throws SQLException {
        String sql = "SELECT f.*, c.name AS category_name FROM food_items f " +
                "JOIN categories c ON f.category_id = c.id " +
                "WHERE f.is_available = 1 AND c.is_active = 1 " +
                "ORDER BY f.is_bestseller DESC, f.order_count DESC LIMIT ?";
        return queryLimit(sql, limit);
    }

    public List<FoodItem> findAllForAdmin() throws SQLException {
        String sql = "SELECT f.*, c.name AS category_name FROM food_items f " +
                "JOIN categories c ON f.category_id = c.id " +
                "ORDER BY f.created_at DESC, f.id DESC";
        List<FoodItem> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public FoodItem findById(int id) throws SQLException {
        String sql = "SELECT f.*, c.name AS category_name FROM food_items f " +
                "JOIN categories c ON f.category_id = c.id WHERE f.id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public int create(FoodItem item) throws SQLException {
        String sql = "INSERT INTO food_items (category_id, name, slug, description, price, original_price, " +
                "image_url, is_veg, is_available, is_featured, is_bestseller, prep_time_mins, calories) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindFields(ps, item);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    item.setId(keys.getInt(1));
                    return item.getId();
                }
            }
        }
        return -1;
    }

    public boolean update(FoodItem item) throws SQLException {
        String sql = "UPDATE food_items SET category_id = ?, name = ?, slug = ?, description = ?, price = ?, " +
                "original_price = ?, image_url = ?, is_veg = ?, is_available = ?, is_featured = ?, " +
                "is_bestseller = ?, prep_time_mins = ?, calories = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindFields(ps, item);
            ps.setInt(14, item.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM food_items WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public void recalculateRating(int foodItemId) throws SQLException {
        String sql = "UPDATE food_items f SET " +
                "f.review_count = (SELECT COUNT(*) FROM reviews r WHERE r.food_item_id = ?), " +
                "f.rating_avg = COALESCE((SELECT ROUND(AVG(r.rating), 2) FROM reviews r WHERE r.food_item_id = ?), 4.50) " +
                "WHERE f.id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, foodItemId);
            ps.setInt(2, foodItemId);
            ps.setInt(3, foodItemId);
            ps.executeUpdate();
        }
    }

    private void bindFields(PreparedStatement ps, FoodItem item) throws SQLException {
        ps.setInt(1, item.getCategoryId());
        ps.setString(2, item.getName());
        ps.setString(3, item.getSlug());
        ps.setString(4, item.getDescription());
        ps.setBigDecimal(5, item.getPrice());
        if (item.getOriginalPrice() != null) {
            ps.setBigDecimal(6, item.getOriginalPrice());
        } else {
            ps.setNull(6, Types.DECIMAL);
        }
        ps.setString(7, item.getImageUrl());
        ps.setBoolean(8, item.isVeg());
        ps.setBoolean(9, item.isAvailable());
        ps.setBoolean(10, item.isFeatured());
        ps.setBoolean(11, item.isBestseller());
        ps.setInt(12, item.getPrepTimeMins());
        if (item.getCalories() != null) {
            ps.setInt(13, item.getCalories());
        } else {
            ps.setNull(13, Types.INTEGER);
        }
    }

    private List<FoodItem> queryLimit(String sql, int limit) throws SQLException {
        List<FoodItem> list = new ArrayList<>();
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

    private FoodItem mapRow(ResultSet rs) throws SQLException {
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
        int cal = rs.getInt("calories");
        f.setCalories(rs.wasNull() ? null : cal);
        f.setRatingAvg(rs.getBigDecimal("rating_avg"));
        f.setReviewCount(rs.getInt("review_count"));
        f.setOrderCount(rs.getInt("order_count"));
        f.setCreatedAt(rs.getTimestamp("created_at"));
        return f;
    }
}
