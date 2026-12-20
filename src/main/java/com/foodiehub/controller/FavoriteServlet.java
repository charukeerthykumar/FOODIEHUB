package com.foodiehub.controller;

import com.foodiehub.dao.FavoriteDAO;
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
import java.util.List;

/**
 * Customer Wishlist / Favorites Controller.
 */
@WebServlet("/favorites")
public class FavoriteServlet extends HttpServlet {

    private final FavoriteDAO favoriteDAO = new FavoriteDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Customer customer = (Customer) req.getSession().getAttribute("sessionCustomer");
        try {
            List<FoodItem> favorites = favoriteDAO.findFavoriteItems(customer.getId());
            req.setAttribute("favorites", favorites);
            req.getRequestDispatcher("/WEB-INF/views/customer/favorites.jsp").forward(req, resp);
        } catch (Exception e) {
            req.setAttribute("error", "Unable to load wishlist: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/customer/favorites.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Customer customer = (Customer) req.getSession().getAttribute("sessionCustomer");
        int foodId = ValidationUtil.parsePositiveInt(req.getParameter("foodId"), 0);
        boolean isAjax = "XMLHttpRequest".equals(req.getHeader("X-Requested-With"));

        try {
            if (foodId <= 0) {
                throw new IllegalArgumentException("Invalid dish selection.");
            }
            boolean favorited = favoriteDAO.toggle(customer.getId(), foodId);

            if (isAjax) {
                resp.setContentType("application/json");
                JsonObject json = new JsonObject();
                json.addProperty("success", true);
                json.addProperty("favorited", favorited);
                json.addProperty("message", favorited ? "Added to wishlist" : "Removed from wishlist");
                resp.getWriter().write(json.toString());
                return;
            }
            req.getSession().setAttribute("flashSuccess", favorited ? "Added to your wishlist." : "Removed from your wishlist.");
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
            req.getSession().setAttribute("flashError", "Wishlist update failed: " + e.getMessage());
        }

        String referer = req.getHeader("Referer");
        resp.sendRedirect(referer != null && !referer.isEmpty() ? referer : req.getContextPath() + "/favorites");
    }
}
