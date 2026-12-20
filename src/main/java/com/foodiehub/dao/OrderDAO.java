package com.foodiehub.dao;

import com.foodiehub.model.*;
import com.foodiehub.util.DBConnection;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class OrderDAO {

    public static final BigDecimal FREE_DELIVERY_THRESHOLD = new BigDecimal("499.00");
    public static final BigDecimal STANDARD_DELIVERY_FEE = new BigDecimal("29.00");
    public static final BigDecimal TAX_RATE = new BigDecimal("0.05");

    /**
     * Atomically creates a customer order using JDBC transactions.
     * Re-computes item prices, discounts, delivery fee, and taxes strictly on the server from MySQL state.
     */
    public Order placeOrder(int customerId, Address address, String paymentMethod,
                            String couponCode, String specialInstructions) throws SQLException {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // 1. Read cart items and current DB prices
            String cartSql = "SELECT ci.food_item_id, ci.quantity, f.name, f.price, f.is_veg, f.is_available " +
                    "FROM carts c " +
                    "JOIN cart_items ci ON ci.cart_id = c.id " +
                    "JOIN food_items f ON f.id = ci.food_item_id " +
                    "WHERE c.customer_id = ? FOR UPDATE";

            List<OrderItem> orderItems = new ArrayList<>();
            BigDecimal subtotal = BigDecimal.ZERO;

            try (PreparedStatement ps = conn.prepareStatement(cartSql)) {
                ps.setInt(1, customerId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        boolean available = rs.getBoolean("is_available");
                        String foodName = rs.getString("name");
                        if (!available) {
                            throw new SQLException("Item '" + foodName + "' is currently unavailable. Please remove it from your cart.");
                        }
                        int qty = rs.getInt("quantity");
                        BigDecimal price = rs.getBigDecimal("price");
                        BigDecimal lineTotal = price.multiply(BigDecimal.valueOf(qty)).setScale(2, RoundingMode.HALF_UP);

                        OrderItem oi = new OrderItem();
                        oi.setFoodItemId(rs.getInt("food_item_id"));
                        oi.setFoodNameSnapshot(foodName);
                        oi.setUnitPrice(price);
                        oi.setQuantity(qty);
                        oi.setLineTotal(lineTotal);
                        oi.setVegSnapshot(rs.getBoolean("is_veg"));
                        orderItems.add(oi);
                        subtotal = subtotal.add(lineTotal);
                    }
                }
            }

            if (orderItems.isEmpty()) {
                throw new SQLException("Your cart is empty. Add items before placing an order.");
            }

            // 2. Validate & apply coupon server-side if provided
            BigDecimal discountAmount = BigDecimal.ZERO;
            String validCouponCode = null;
            if (couponCode != null && !couponCode.trim().isEmpty()) {
                String couponSql = "SELECT * FROM coupons WHERE UPPER(code) = UPPER(?) " +
                        "AND is_active = 1 AND NOW() BETWEEN valid_from AND valid_until AND used_count < usage_limit FOR UPDATE";
                try (PreparedStatement ps = conn.prepareStatement(couponSql)) {
                    ps.setString(1, couponCode.trim());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            BigDecimal minOrder = rs.getBigDecimal("min_order_amount");
                            if (subtotal.compareTo(minOrder) >= 0) {
                                Coupon coupon = new Coupon();
                                coupon.setId(rs.getInt("id"));
                                coupon.setCode(rs.getString("code"));
                                coupon.setDiscountType(rs.getString("discount_type"));
                                coupon.setDiscountValue(rs.getBigDecimal("discount_value"));
                                coupon.setMinOrderAmount(minOrder);
                                coupon.setMaxDiscountAmount(rs.getBigDecimal("max_discount_amount"));
                                discountAmount = coupon.computeDiscount(subtotal);
                                validCouponCode = coupon.getCode();

                                try (PreparedStatement incCoupon = conn.prepareStatement(
                                        "UPDATE coupons SET used_count = used_count + 1 WHERE id = ?")) {
                                    incCoupon.setInt(1, coupon.getId());
                                    incCoupon.executeUpdate();
                                }
                            }
                        }
                    }
                }
            }

            // 3. Server-side totals
            BigDecimal discountedSubtotal = subtotal.subtract(discountAmount).max(BigDecimal.ZERO);
            BigDecimal deliveryFee = discountedSubtotal.compareTo(FREE_DELIVERY_THRESHOLD) >= 0
                    ? BigDecimal.ZERO : STANDARD_DELIVERY_FEE;
            BigDecimal taxAmount = discountedSubtotal.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
            BigDecimal totalAmount = discountedSubtotal.add(deliveryFee).add(taxAmount).setScale(2, RoundingMode.HALF_UP);

            String normalizedPaymentMethod = "SIMULATED_ONLINE".equalsIgnoreCase(paymentMethod)
                    ? "SIMULATED_ONLINE" : "COD";
            String paymentStatus = "SIMULATED_ONLINE".equals(normalizedPaymentMethod)
                    ? "SIMULATED_PAID" : "PENDING";
            String orderNumber = "FH-" + LocalDate.now().getYear() + "-"
                    + UUID.randomUUID().toString().substring(0, 6).toUpperCase();

            // 4. Insert Order
            String insertOrderSql = "INSERT INTO orders (order_number, customer_id, address_id, delivery_recipient, " +
                    "delivery_phone, delivery_address_snapshot, subtotal, discount_amount, coupon_code, " +
                    "delivery_fee, tax_amount, total_amount, payment_method, payment_status, order_status, special_instructions) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'PLACED', ?)";

            Order order = new Order();
            try (PreparedStatement ps = conn.prepareStatement(insertOrderSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, orderNumber);
                ps.setInt(2, customerId);
                ps.setInt(3, address.getId());
                ps.setString(4, address.getRecipientName());
                ps.setString(5, address.getPhone());
                ps.setString(6, address.getFormattedAddress());
                ps.setBigDecimal(7, subtotal);
                ps.setBigDecimal(8, discountAmount);
                if (validCouponCode != null) ps.setString(9, validCouponCode); else ps.setNull(9, Types.VARCHAR);
                ps.setBigDecimal(10, deliveryFee);
                ps.setBigDecimal(11, taxAmount);
                ps.setBigDecimal(12, totalAmount);
                ps.setString(13, normalizedPaymentMethod);
                ps.setString(14, paymentStatus);
                ps.setString(15, specialInstructions);
                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        order.setId(keys.getInt(1));
                    }
                }
            }

            // 5. Insert Order Items and increment popularity count
            String insertItemSql = "INSERT INTO order_items (order_id, food_item_id, food_name_snapshot, unit_price, quantity, line_total, is_veg_snapshot) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)";
            String incPopularitySql = "UPDATE food_items SET order_count = order_count + ? WHERE id = ?";
            try (PreparedStatement itemPs = conn.prepareStatement(insertItemSql);
                 PreparedStatement popPs = conn.prepareStatement(incPopularitySql)) {
                for (OrderItem oi : orderItems) {
                    itemPs.setInt(1, order.getId());
                    itemPs.setInt(2, oi.getFoodItemId());
                    itemPs.setString(3, oi.getFoodNameSnapshot());
                    itemPs.setBigDecimal(4, oi.getUnitPrice());
                    itemPs.setInt(5, oi.getQuantity());
                    itemPs.setBigDecimal(6, oi.getLineTotal());
                    itemPs.setBoolean(7, oi.isVegSnapshot());
                    itemPs.addBatch();

                    popPs.setInt(1, oi.getQuantity());
                    popPs.setInt(2, oi.getFoodItemId());
                    popPs.addBatch();
                }
                itemPs.executeBatch();
                popPs.executeBatch();
            }

            // 6. Clear customer cart
            try (PreparedStatement clearItems = conn.prepareStatement(
                    "DELETE ci FROM cart_items ci JOIN carts c ON ci.cart_id = c.id WHERE c.customer_id = ?")) {
                clearItems.setInt(1, customerId);
                clearItems.executeUpdate();
            }
            try (PreparedStatement clearCoupon = conn.prepareStatement(
                    "UPDATE carts SET coupon_code = NULL WHERE customer_id = ?")) {
                clearCoupon.setInt(1, customerId);
                clearCoupon.executeUpdate();
            }

            conn.commit();

            order.setOrderNumber(orderNumber);
            order.setCustomerId(customerId);
            order.setTotalAmount(totalAmount);
            order.setOrderStatus("PLACED");
            order.setItems(orderItems);
            return order;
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

    public List<Order> findByCustomerId(int customerId) throws SQLException {
        String sql = "SELECT o.*, c.full_name AS customer_name, c.email AS customer_email " +
                "FROM orders o JOIN customers c ON o.customer_id = c.id " +
                "WHERE o.customer_id = ? ORDER BY o.created_at DESC";
        List<Order> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Order o = mapOrderRow(rs);
                    o.setItems(findItemsByOrderId(conn, o.getId()));
                    list.add(o);
                }
            }
        }
        return list;
    }

    public Order findByOrderNumberAndCustomer(String orderNumber, int customerId) throws SQLException {
        String sql = "SELECT o.*, c.full_name AS customer_name, c.email AS customer_email " +
                "FROM orders o JOIN customers c ON o.customer_id = c.id " +
                "WHERE o.order_number = ? AND o.customer_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, orderNumber);
            ps.setInt(2, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Order o = mapOrderRow(rs);
                    o.setItems(findItemsByOrderId(conn, o.getId()));
                    return o;
                }
            }
        }
        return null;
    }

    public Order findById(int orderId) throws SQLException {
        String sql = "SELECT o.*, c.full_name AS customer_name, c.email AS customer_email " +
                "FROM orders o JOIN customers c ON o.customer_id = c.id WHERE o.id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Order o = mapOrderRow(rs);
                    o.setItems(findItemsByOrderId(conn, o.getId()));
                    return o;
                }
            }
        }
        return null;
    }

    public List<Order> findAllForAdmin(String statusFilter) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT o.*, c.full_name AS customer_name, c.email AS customer_email " +
                "FROM orders o JOIN customers c ON o.customer_id = c.id ");
        boolean hasFilter = statusFilter != null && !statusFilter.trim().isEmpty() && !"ALL".equalsIgnoreCase(statusFilter);
        if (hasFilter) {
            sql.append("WHERE o.order_status = ? ");
        }
        sql.append("ORDER BY o.created_at DESC");

        List<Order> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (hasFilter) {
                ps.setString(1, statusFilter.trim().toUpperCase());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Order o = mapOrderRow(rs);
                    o.setItems(findItemsByOrderId(conn, o.getId()));
                    list.add(o);
                }
            }
        }
        return list;
    }

    public List<Order> findRecent(int limit) throws SQLException {
        String sql = "SELECT o.*, c.full_name AS customer_name, c.email AS customer_email " +
                "FROM orders o JOIN customers c ON o.customer_id = c.id ORDER BY o.created_at DESC LIMIT ?";
        List<Order> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Order o = mapOrderRow(rs);
                    o.setItems(findItemsByOrderId(conn, o.getId()));
                    list.add(o);
                }
            }
        }
        return list;
    }

    public boolean cancelByCustomer(String orderNumber, int customerId, String reason) throws SQLException {
        String sql = "UPDATE orders SET order_status = 'CANCELLED', " +
                "payment_status = CASE WHEN payment_status = 'SIMULATED_PAID' THEN 'REFUNDED' ELSE payment_status END, " +
                "cancellation_reason = ? " +
                "WHERE order_number = ? AND customer_id = ? AND order_status IN ('PLACED', 'ACCEPTED')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, (reason == null || reason.trim().isEmpty()) ? "Cancelled by customer" : reason.trim());
            ps.setString(2, orderNumber);
            ps.setInt(3, customerId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateStatusByAdmin(int orderId, String newStatus, String reason) throws SQLException {
        String sql = "UPDATE orders SET order_status = ?, " +
                "payment_status = CASE WHEN ? = 'CANCELLED' AND payment_status = 'SIMULATED_PAID' THEN 'REFUNDED' " +
                "WHEN ? = 'DELIVERED' AND payment_method = 'COD' THEN 'SIMULATED_PAID' ELSE payment_status END, " +
                "cancellation_reason = CASE WHEN ? = 'CANCELLED' THEN ? ELSE cancellation_reason END " +
                "WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setString(2, newStatus);
            ps.setString(3, newStatus);
            ps.setString(4, newStatus);
            ps.setString(5, (reason == null || reason.trim().isEmpty()) ? "Cancelled by restaurant admin" : reason.trim());
            ps.setInt(6, orderId);
            return ps.executeUpdate() > 0;
        }
    }

    private List<OrderItem> findItemsByOrderId(Connection conn, int orderId) throws SQLException {
        String sql = "SELECT * FROM order_items WHERE order_id = ?";
        List<OrderItem> items = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    OrderItem oi = new OrderItem();
                    oi.setId(rs.getInt("id"));
                    oi.setOrderId(rs.getInt("order_id"));
                    int fid = rs.getInt("food_item_id");
                    oi.setFoodItemId(rs.wasNull() ? null : fid);
                    oi.setFoodNameSnapshot(rs.getString("food_name_snapshot"));
                    oi.setUnitPrice(rs.getBigDecimal("unit_price"));
                    oi.setQuantity(rs.getInt("quantity"));
                    oi.setLineTotal(rs.getBigDecimal("line_total"));
                    oi.setVegSnapshot(rs.getBoolean("is_veg_snapshot"));
                    items.add(oi);
                }
            }
        }
        return items;
    }

    private Order mapOrderRow(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setId(rs.getInt("id"));
        o.setOrderNumber(rs.getString("order_number"));
        o.setCustomerId(rs.getInt("customer_id"));
        o.setCustomerName(rs.getString("customer_name"));
        o.setCustomerEmail(rs.getString("customer_email"));
        int addrId = rs.getInt("address_id");
        o.setAddressId(rs.wasNull() ? null : addrId);
        o.setDeliveryRecipient(rs.getString("delivery_recipient"));
        o.setDeliveryPhone(rs.getString("delivery_phone"));
        o.setDeliveryAddressSnapshot(rs.getString("delivery_address_snapshot"));
        o.setSubtotal(rs.getBigDecimal("subtotal"));
        o.setDiscountAmount(rs.getBigDecimal("discount_amount"));
        o.setCouponCode(rs.getString("coupon_code"));
        o.setDeliveryFee(rs.getBigDecimal("delivery_fee"));
        o.setTaxAmount(rs.getBigDecimal("tax_amount"));
        o.setTotalAmount(rs.getBigDecimal("total_amount"));
        o.setPaymentMethod(rs.getString("payment_method"));
        o.setPaymentStatus(rs.getString("payment_status"));
        o.setOrderStatus(rs.getString("order_status"));
        o.setSpecialInstructions(rs.getString("special_instructions"));
        o.setCancellationReason(rs.getString("cancellation_reason"));
        o.setCreatedAt(rs.getTimestamp("created_at"));
        o.setUpdatedAt(rs.getTimestamp("updated_at"));
        return o;
    }
}
