package com.foodiehub.controller;

import com.foodiehub.dao.CategoryDAO;
import com.foodiehub.dao.FavoriteDAO;
import com.foodiehub.dao.FoodItemDAO;
import com.foodiehub.model.Category;
import com.foodiehub.model.Customer;
import com.foodiehub.model.FoodItem;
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
 * Dynamic Food Menu Controller supporting Search, Category Filter,
 * Veg/Non-Veg Filter, Sorting (Popularity, Price, Rating), and Pagination.
 */
@WebServlet("/menu")
public class MenuServlet extends HttpServlet {

    private static final int PAGE_SIZE = 9;
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final FoodItemDAO foodItemDAO = new FoodItemDAO();
    private final FavoriteDAO favoriteDAO = new FavoriteDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int categoryIdVal = ValidationUtil.parsePositiveInt(req.getParameter("category"), 0);
        Integer categoryId = categoryIdVal > 0 ? categoryIdVal : null;
        String search = ValidationUtil.trimOrEmpty(req.getParameter("q"));
        String diet = ValidationUtil.trimOrEmpty(req.getParameter("diet"));
        String sort = ValidationUtil.trimOrEmpty(req.getParameter("sort"));
        if (sort.isEmpty()) sort = "popularity";
        int page = ValidationUtil.parsePositiveInt(req.getParameter("page"), 1);

        try {
            List<Category> categories = categoryDAO.findAllActive();
            int totalItems = foodItemDAO.countFiltered(categoryId, search, diet, false);
            int totalPages = Math.max(1, (int) Math.ceil((double) totalItems / PAGE_SIZE));
            if (page > totalPages) page = totalPages;

            List<FoodItem> items = foodItemDAO.findFiltered(categoryId, search, diet, sort, false, page, PAGE_SIZE);

            HttpSession session = req.getSession(false);
            if (session != null && session.getAttribute("sessionCustomer") != null) {
                Customer c = (Customer) session.getAttribute("sessionCustomer");
                Set<Integer> favIds = favoriteDAO.findFavoriteFoodIds(c.getId());
                items.forEach(item -> item.setFavorited(favIds.contains(item.getId())));
            }

            req.setAttribute("categories", categories);
            req.setAttribute("foodItems", items);
            req.setAttribute("selectedCategory", categoryId);
            req.setAttribute("searchQuery", search);
            req.setAttribute("selectedDiet", diet);
            req.setAttribute("selectedSort", sort);
            req.setAttribute("currentPage", page);
            req.setAttribute("totalPages", totalPages);
            req.setAttribute("totalItems", totalItems);

            req.getRequestDispatcher("/WEB-INF/views/menu.jsp").forward(req, resp);
        } catch (Exception e) {
            req.setAttribute("error", "Unable to load menu: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/menu.jsp").forward(req, resp);
        }
    }
}
