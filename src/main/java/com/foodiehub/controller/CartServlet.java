package com.foodiehub.controller;

import com.foodiehub.dao.CartDAO;
import com.foodiehub.dao.CouponDAO;
import com.foodiehub.dao.FoodItemDAO;
import com.foodiehub.dao.OrderDAO;
import com.foodiehub.model.CartItem;
import com.foodiehub.model.Coupon;
import com.foodiehub.model.Customer;
import com.foodiehub.model.FoodItem;
import com.foodiehub.util.ValidationUtil;
import com.google.gson.JsonObject;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Interactive Cart Controller backed by MySQL `carts` & `cart_items`.
 * Computes subtotal, coupon discount, delivery charge, GST, and final payable on the server.
 */
@WebServlet("/cart")
public class CartServlet extends HttpServlet {

    private final CartDAO cartDAO = new CartDAO();
    private final FoodItemDAO foodItemDAO = new FoodItemDAO();
    private final CouponDAO couponDAO = new CouponDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Customer customer = (Customer) req.getSession().getAttribute("sessionCustomer");
        try {
            populateCartViewAttributes(req, customer.getId());
            req.getRequestDispatcher("/WEB-INF/views/customer/cart.jsp").forward(req, resp);
        } catch (Exception e) {
            req.setAttribute("error", "Unable to load cart: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/customer/cart.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Customer customer = (Customer) req.getSession().getAttribute("sessionCustomer");
        String action = ValidationUtil.trimOrEmpty(req.getParameter("action"));
        boolean isAjax = "XMLHttpRequest".equals(req.getHeader("X-Requested-With"));

        try {
            switch (action) {
                case "add": {
                    int foodId = ValidationUtil.parsePositiveInt(req.getParameter("foodId"), 0);
                    int qty = ValidationUtil.parsePositiveInt(req.getParameter("quantity"), 1);
                    FoodItem item = foodItemDAO.findById(foodId);
                    if (item == null || !item.isAvailable()) {
                        throw new IllegalArgumentException("This dish is currently unavailable.");
                    }
                    cartDAO.addOrIncrementItem(customer.getId(), foodId, qty);
                    if (!isAjax) {
                        req.getSession().setAttribute("flashSuccess", item.getName() + " added to your cart.");
                    }
                    break;
                }
                case "update": {
                    int foodId = ValidationUtil.parsePositiveInt(req.getParameter("foodId"), 0);
                    int qty = ValidationUtil.parsePositiveInt(req.getParameter("quantity"), 0);
                    cartDAO.updateQuantity(customer.getId(), foodId, qty);
                    break;
                }
                case "remove": {
                    int foodId = ValidationUtil.parsePositiveInt(req.getParameter("foodId"), 0);
                    cartDAO.removeItem(customer.getId(), foodId);
                    if (!isAjax) {
                        req.getSession().setAttribute("flashSuccess", "Item removed from cart.");
                    }
                    break;
                }
                case "applyCoupon": {
                    String code = ValidationUtil.trimOrEmpty(req.getParameter("couponCode")).toUpperCase();
                    Coupon coupon = couponDAO.findValidByCode(code);
                    if (coupon == null) {
                        req.getSession().setAttribute("flashError", "Coupon '" + code + "' is invalid or expired.");
                    } else {
                        List<CartItem> items = cartDAO.getCartItems(customer.getId());
                        BigDecimal subtotal = computeSubtotal(items);
                        if (subtotal.compareTo(coupon.getMinOrderAmount()) < 0) {
                            req.getSession().setAttribute("flashError",
                                    "Minimum order of Rs. " + coupon.getMinOrderAmount() + " required for " + coupon.getCode());
                        } else {
                            cartDAO.setCouponCode(customer.getId(), coupon.getCode());
                            req.getSession().setAttribute("flashSuccess", "Coupon " + coupon.getCode() + " applied!");
                        }
                    }
                    break;
                }
                case "removeCoupon": {
                    cartDAO.setCouponCode(customer.getId(), null);
                    req.getSession().setAttribute("flashSuccess", "Coupon removed.");
                    break;
                }
                case "clear": {
                    cartDAO.clearCart(customer.getId());
                    req.getSession().setAttribute("flashSuccess", "Cart cleared.");
                    break;
                }
                default:
                    throw new IllegalArgumentException("Unsupported cart action.");
            }

            if (isAjax) {
                int count = cartDAO.getTotalItemCount(customer.getId());
                resp.setContentType("application/json");
                JsonObject json = new JsonObject();
                json.addProperty("success", true);
                json.addProperty("cartCount", count);
                json.addProperty("message", "Cart updated");
                resp.getWriter().write(json.toString());
                return;
            }
        } catch (Exception e) {
            if (isAjax) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.setContentType("application/json");
                JsonObject json = new JsonObject();
                json.addProperty("success", false);
                json.addProperty("message", e.getMessage());
                resp.getWriter().write(json.toString());
                return;
            }
            req.getSession().setAttribute("flashError", e.getMessage());
        }

        if ("add".equals(action) && "menu".equals(req.getParameter("source"))) {
            String referer = req.getHeader("Referer");
            resp.sendRedirect(referer != null ? referer : req.getContextPath() + "/menu");
        } else {
            resp.sendRedirect(req.getContextPath() + "/cart");
        }
    }

    public void populateCartViewAttributes(HttpServletRequest req, int customerId) throws Exception {
        List<CartItem> items = cartDAO.getCartItems(customerId);
        BigDecimal subtotal = computeSubtotal(items);

        String couponCode = cartDAO.getAppliedCouponCode(customerId);
        Coupon appliedCoupon = null;
        BigDecimal discount = BigDecimal.ZERO;

        if (couponCode != null && !couponCode.isEmpty() && !items.isEmpty()) {
            appliedCoupon = couponDAO.findValidByCode(couponCode);
            if (appliedCoupon != null && subtotal.compareTo(appliedCoupon.getMinOrderAmount()) >= 0) {
                discount = appliedCoupon.computeDiscount(subtotal);
            } else {
                cartDAO.setCouponCode(customerId, null);
                appliedCoupon = null;
            }
        }

        BigDecimal discountedSubtotal = subtotal.subtract(discount).max(BigDecimal.ZERO);
        BigDecimal deliveryFee = items.isEmpty() ? BigDecimal.ZERO
                : (discountedSubtotal.compareTo(OrderDAO.FREE_DELIVERY_THRESHOLD) >= 0
                        ? BigDecimal.ZERO : OrderDAO.STANDARD_DELIVERY_FEE);
        BigDecimal taxAmount = discountedSubtotal.multiply(OrderDAO.TAX_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal grandTotal = discountedSubtotal.add(deliveryFee).add(taxAmount).setScale(2, RoundingMode.HALF_UP);

        req.setAttribute("cartItems", items);
        req.setAttribute("availableCoupons", couponDAO.findActivePublic());
        req.setAttribute("appliedCoupon", appliedCoupon);
        req.setAttribute("subtotal", subtotal);
        req.setAttribute("discountAmount", discount);
        req.setAttribute("deliveryFee", deliveryFee);
        req.setAttribute("taxAmount", taxAmount);
        req.setAttribute("grandTotal", grandTotal);
        req.setAttribute("freeDeliveryThreshold", OrderDAO.FREE_DELIVERY_THRESHOLD);
    }

    private BigDecimal computeSubtotal(List<CartItem> items) {
        BigDecimal sum = BigDecimal.ZERO;
        for (CartItem item : items) {
            sum = sum.add(item.getLineTotal());
        }
        return sum.setScale(2, RoundingMode.HALF_UP);
    }
}
