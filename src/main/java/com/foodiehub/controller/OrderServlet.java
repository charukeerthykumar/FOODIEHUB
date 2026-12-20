package com.foodiehub.controller;

import com.foodiehub.dao.CartDAO;
import com.foodiehub.dao.FoodItemDAO;
import com.foodiehub.dao.OrderDAO;
import com.foodiehub.model.Customer;
import com.foodiehub.model.FoodItem;
import com.foodiehub.model.Order;
import com.foodiehub.model.OrderItem;
import com.foodiehub.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Handles Customer Order History, Order Status Tracking, Eligible Cancellations, and Reordering.
 */
@WebServlet(urlPatterns = {"/orders", "/order-track"})
public class OrderServlet extends HttpServlet {

    private final OrderDAO orderDAO = new OrderDAO();
    private final CartDAO cartDAO = new CartDAO();
    private final FoodItemDAO foodItemDAO = new FoodItemDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Customer customer = (Customer) req.getSession().getAttribute("sessionCustomer");
        String path = req.getServletPath();

        try {
            if ("/order-track".equals(path)) {
                String orderNumber = ValidationUtil.trimOrEmpty(req.getParameter("orderNumber"));
                Order order = orderDAO.findByOrderNumberAndCustomer(orderNumber, customer.getId());
                if (order == null) {
                    req.getSession().setAttribute("flashError", "Order not found.");
                    resp.sendRedirect(req.getContextPath() + "/orders");
                    return;
                }
                req.setAttribute("order", order);
                req.setAttribute("isNewOrder", "1".equals(req.getParameter("new")));
                req.getRequestDispatcher("/WEB-INF/views/customer/order-track.jsp").forward(req, resp);
            } else {
                List<Order> orders = orderDAO.findByCustomerId(customer.getId());
                req.setAttribute("orders", orders);
                req.getRequestDispatcher("/WEB-INF/views/customer/orders.jsp").forward(req, resp);
            }
        } catch (Exception e) {
            req.setAttribute("error", "Unable to load order details: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/customer/orders.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Customer customer = (Customer) req.getSession().getAttribute("sessionCustomer");
        String action = ValidationUtil.trimOrEmpty(req.getParameter("action"));
        String orderNumber = ValidationUtil.trimOrEmpty(req.getParameter("orderNumber"));

        try {
            if ("cancel".equals(action)) {
                String reason = ValidationUtil.trimOrEmpty(req.getParameter("reason"));
                boolean cancelled = orderDAO.cancelByCustomer(orderNumber, customer.getId(), reason);
                if (cancelled) {
                    req.getSession().setAttribute("flashSuccess", "Order " + orderNumber + " has been cancelled.");
                } else {
                    req.getSession().setAttribute("flashError", "This order can no longer be cancelled because preparation has started.");
                }
                resp.sendRedirect(req.getContextPath() + "/order-track?orderNumber=" + orderNumber);
                return;
            } else if ("reorder".equals(action)) {
                Order oldOrder = orderDAO.findByOrderNumberAndCustomer(orderNumber, customer.getId());
                if (oldOrder == null) {
                    req.getSession().setAttribute("flashError", "Original order not found.");
                    resp.sendRedirect(req.getContextPath() + "/orders");
                    return;
                }
                int added = 0;
                for (OrderItem item : oldOrder.getItems()) {
                    if (item.getFoodItemId() != null) {
                        FoodItem live = foodItemDAO.findById(item.getFoodItemId());
                        if (live != null && live.isAvailable()) {
                            cartDAO.addOrIncrementItem(customer.getId(), live.getId(), item.getQuantity());
                            added++;
                        }
                    }
                }
                if (added > 0) {
                    req.getSession().setAttribute("flashSuccess", added + " item(s) from " + orderNumber + " added to your cart.");
                    resp.sendRedirect(req.getContextPath() + "/cart");
                } else {
                    req.getSession().setAttribute("flashError", "Items from that order are currently unavailable.");
                    resp.sendRedirect(req.getContextPath() + "/orders");
                }
                return;
            }
        } catch (Exception e) {
            req.getSession().setAttribute("flashError", "Order action failed: " + e.getMessage());
        }

        resp.sendRedirect(req.getContextPath() + "/orders");
    }
}
