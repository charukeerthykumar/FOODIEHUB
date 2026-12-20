package com.foodiehub.controller;

import com.foodiehub.dao.FavoriteDAO;
import com.foodiehub.dao.FoodItemDAO;
import com.foodiehub.dao.ReviewDAO;
import com.foodiehub.model.Customer;
import com.foodiehub.model.FoodItem;
import com.foodiehub.model.Review;
import com.foodiehub.util.ValidationUtil;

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
 * Displays complete details, nutrition info, availability, and customer reviews for a dish.
 */
@WebServlet("/food")
public class FoodDetailServlet extends HttpServlet {

    private final FoodItemDAO foodItemDAO = new FoodItemDAO();
    private final ReviewDAO reviewDAO = new ReviewDAO();
    private final FavoriteDAO favoriteDAO = new FavoriteDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int id = ValidationUtil.parsePositiveInt(req.getParameter("id"), 0);
        if (id <= 0) {
            resp.sendRedirect(req.getContextPath() + "/menu");
            return;
        }

        try {
            FoodItem item = foodItemDAO.findById(id);
            if (item == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            HttpSession session = req.getSession(false);
            if (session != null && session.getAttribute("sessionCustomer") != null) {
                Customer c = (Customer) session.getAttribute("sessionCustomer");
                Set<Integer> favIds = favoriteDAO.findFavoriteFoodIds(c.getId());
                item.setFavorited(favIds.contains(item.getId()));
            }

            List<Review> reviews = reviewDAO.findByFoodItemId(id);
            List<FoodItem> related = foodItemDAO.findFiltered(item.getCategoryId(), null, null, "popularity", true, 1, 4);
            related.removeIf(f -> f.getId() == item.getId());

            req.setAttribute("food", item);
            req.setAttribute("reviews", reviews);
            req.setAttribute("relatedDishes", related);
            req.getRequestDispatcher("/WEB-INF/views/food-detail.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new ServletException("Error loading food details", e);
        }
    }
}
