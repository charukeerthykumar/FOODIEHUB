package com.foodiehub.controller;

import com.foodiehub.dao.FoodItemDAO;
import com.foodiehub.dao.ReviewDAO;
import com.foodiehub.model.Customer;
import com.foodiehub.model.Review;
import com.foodiehub.util.ValidationUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Handles customer food rating and review submissions.
 */
@WebServlet("/review")
public class ReviewServlet extends HttpServlet {

    private final ReviewDAO reviewDAO = new ReviewDAO();
    private final FoodItemDAO foodItemDAO = new FoodItemDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Customer customer = (Customer) req.getSession().getAttribute("sessionCustomer");
        int foodId = ValidationUtil.parsePositiveInt(req.getParameter("foodId"), 0);
        int rating = ValidationUtil.parsePositiveInt(req.getParameter("rating"), 0);
        String comment = ValidationUtil.trimOrEmpty(req.getParameter("comment"));

        if (foodId <= 0 || rating < 1 || rating > 5 || comment.length() < 3 || comment.length() > 500) {
            req.getSession().setAttribute("flashError", "Please select a rating (1-5) and write a review (3-500 characters).");
            resp.sendRedirect(req.getContextPath() + (foodId > 0 ? "/food?id=" + foodId : "/menu"));
            return;
        }

        try {
            Review review = new Review();
            review.setCustomerId(customer.getId());
            review.setFoodItemId(foodId);
            review.setRating(rating);
            review.setComment(comment);

            reviewDAO.create(review);
            foodItemDAO.recalculateRating(foodId);
            req.getSession().setAttribute("flashSuccess", "Thank you! Your review has been published.");
        } catch (Exception e) {
            req.getSession().setAttribute("flashError", "Could not submit review: " + e.getMessage());
        }

        resp.sendRedirect(req.getContextPath() + "/food?id=" + foodId);
    }
}
