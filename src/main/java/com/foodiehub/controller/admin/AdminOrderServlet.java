package com.foodiehub.controller.admin;

import com.foodiehub.dao.OrderDAO;
import com.foodiehub.model.Order;
import com.foodiehub.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * Admin Order Management Controller: view all orders, view details, update lifecycle status, manage cancellations.
 */
@WebServlet("/admin/orders")
public class AdminOrderServlet extends HttpServlet {

    private static final List<String> VALID_STATUSES = Arrays.asList(
            "PLACED", "ACCEPTED", "PREPARING", "OUT_FOR_DELIVERY", "DELIVERED", "CANCELLED"
    );

    private final OrderDAO orderDAO = new OrderDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String statusFilter = ValidationUtil.trimOrEmpty(req.getParameter("status"));
        if (statusFilter.isEmpty()) statusFilter = "ALL";
        int detailId = ValidationUtil.parsePositiveInt(req.getParameter("id"), 0);

        try {
            if (detailId > 0) {
                Order detailOrder = orderDAO.findById(detailId);
                req.setAttribute("detailOrder", detailOrder);
            }
            List<Order> orders = orderDAO.findAllForAdmin(statusFilter);
            req.setAttribute("orders", orders);
            req.setAttribute("statusFilter", statusFilter);
            req.setAttribute("validStatuses", VALID_STATUSES);
            req.getRequestDispatcher("/WEB-INF/views/admin/orders.jsp").forward(req, resp);
        } catch (Exception e) {
            req.setAttribute("error", "Unable to load orders: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/admin/orders.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int orderId = ValidationUtil.parsePositiveInt(req.getParameter("orderId"), 0);
        String newStatus = ValidationUtil.trimOrEmpty(req.getParameter("orderStatus")).toUpperCase();
        String reason = ValidationUtil.trimOrEmpty(req.getParameter("cancellationReason"));

        if (orderId <= 0 || !VALID_STATUSES.contains(newStatus)) {
            req.getSession().setAttribute("flashError", "Invalid order or status selection.");
            resp.sendRedirect(req.getContextPath() + "/admin/orders");
            return;
        }

        try {
            if (orderDAO.updateStatusByAdmin(orderId, newStatus, reason)) {
                req.getSession().setAttribute("flashSuccess", "Order status updated to " + newStatus.replace('_', ' ') + ".");
            } else {
                req.getSession().setAttribute("flashError", "Order not found.");
            }
        } catch (Exception e) {
            req.getSession().setAttribute("flashError", "Failed to update order status: " + e.getMessage());
        }

        String backToDetail = req.getParameter("detail");
        if ("1".equals(backToDetail)) {
            resp.sendRedirect(req.getContextPath() + "/admin/orders?id=" + orderId);
        } else {
            resp.sendRedirect(req.getContextPath() + "/admin/orders");
        }
    }
}
