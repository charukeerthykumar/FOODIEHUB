package com.foodiehub.controller.admin;

import com.foodiehub.dao.FoodItemDAO;
import com.foodiehub.dao.ReviewDAO;
import com.foodiehub.model.Review;
import com.foodiehub.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Admin Review Moderation Controller.
 */
@WebServlet("/admin/reviews")
public class AdminReviewServlet extends HttpServlet {

    private final ReviewDAO reviewDAO = new ReviewDAO();
    private final FoodItemDAO foodItemDAO = new FoodItemDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            List<Review> reviews = reviewDAO.findAll();
            req.setAttribute("reviews", reviews);
            req.getRequestDispatcher("/WEB-INF/views/admin/reviews.jsp").forward(req, resp);
        } catch (Exception e) {
            req.setAttribute("error", "Unable to load reviews: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/admin/reviews.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int reviewId = ValidationUtil.parsePositiveInt(req.getParameter("id"), 0);
        try {
            if (reviewId > 0) {
                int foodId = reviewDAO.delete(reviewId);
                if (foodId > 0) {
                    foodItemDAO.recalculateRating(foodId);
                    req.getSession().setAttribute("flashSuccess", "Review removed and dish rating recalculated.");
                }
            }
        } catch (Exception e) {
            req.getSession().setAttribute("flashError", "Failed to delete review: " + e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/admin/reviews");
    }
}
