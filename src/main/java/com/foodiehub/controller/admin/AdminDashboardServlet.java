package com.foodiehub.controller.admin;

import com.foodiehub.dao.DashboardDAO;
import com.foodiehub.dao.FoodItemDAO;
import com.foodiehub.dao.OrderDAO;
import com.foodiehub.model.DashboardStats;
import com.foodiehub.model.FoodItem;
import com.foodiehub.model.Order;
import com.google.gson.Gson;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Admin Dashboard Controller calculating live MySQL KPIs, recent orders,
 * best-selling items, and Chart.js analytics JSON payloads.
 */
@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {

    private final DashboardDAO dashboardDAO = new DashboardDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final FoodItemDAO foodItemDAO = new FoodItemDAO();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            DashboardStats stats = dashboardDAO.getStats();
            List<Order> recentOrders = orderDAO.findRecent(6);
            List<FoodItem> bestSellers = foodItemDAO.findBestSellers(5);

            req.setAttribute("stats", stats);
            req.setAttribute("recentOrders", recentOrders);
            req.setAttribute("bestSellers", bestSellers);

            req.setAttribute("dailyLabelsJson", gson.toJson(stats.getDailyRevenue().keySet()));
            req.setAttribute("dailyValuesJson", gson.toJson(stats.getDailyRevenue().values()));
            req.setAttribute("statusLabelsJson", gson.toJson(stats.getStatusDistribution().keySet()));
            req.setAttribute("statusValuesJson", gson.toJson(stats.getStatusDistribution().values()));
            req.setAttribute("categoryLabelsJson", gson.toJson(stats.getCategorySales().keySet()));
            req.setAttribute("categoryValuesJson", gson.toJson(stats.getCategorySales().values()));

            req.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(req, resp);
        } catch (Exception e) {
            req.setAttribute("error", "Unable to compute dashboard statistics: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(req, resp);
        }
    }
}
