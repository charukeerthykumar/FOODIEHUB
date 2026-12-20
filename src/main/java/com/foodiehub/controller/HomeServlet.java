package com.foodiehub.controller;

import com.foodiehub.dao.*;
import com.foodiehub.model.*;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;
import java.util.Set;

/**
 * Landing page controller loading live categories, featured dishes, best sellers,
 * active offers, and customer testimonials from MySQL.
 */
@WebServlet(urlPatterns = {"/home"})
public class HomeServlet extends HttpServlet {

    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final FoodItemDAO foodItemDAO = new FoodItemDAO();
    private final CouponDAO couponDAO = new CouponDAO();
    private final ReviewDAO reviewDAO = new ReviewDAO();
    private final FavoriteDAO favoriteDAO = new FavoriteDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            List<Category> categories = categoryDAO.findAllActive();
            List<FoodItem> featured = foodItemDAO.findFeatured(6);
            List<FoodItem> bestSellers = foodItemDAO.findBestSellers(6);
            List<Coupon> offers = couponDAO.findActivePublic();
            List<Review> testimonials = reviewDAO.findHighlights(3);

            HttpSession session = req.getSession(false);
            if (session != null && session.getAttribute("sessionCustomer") != null) {
                Customer customer = (Customer) session.getAttribute("sessionCustomer");
                Set<Integer> favIds = favoriteDAO.findFavoriteFoodIds(customer.getId());
                featured.forEach(f -> f.setFavorited(favIds.contains(f.getId())));
                bestSellers.forEach(f -> f.setFavorited(favIds.contains(f.getId())));
            }

            req.setAttribute("categories", categories);
            req.setAttribute("featuredDishes", featured);
            req.setAttribute("bestSellers", bestSellers);
            req.setAttribute("offers", offers);
            req.setAttribute("testimonials", testimonials);
            req.getRequestDispatcher("/WEB-INF/views/home.jsp").forward(req, resp);
        } catch (Exception e) {
            req.setAttribute("dbError", "Unable to load menu data from MySQL: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/home.jsp").forward(req, resp);
        }
    }
}
