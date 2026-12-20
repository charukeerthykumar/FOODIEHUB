package com.foodiehub.controller.admin;

import com.foodiehub.dao.CategoryDAO;
import com.foodiehub.model.Category;
import com.foodiehub.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Admin Category Management Controller (Create, Edit, Delete).
 */
@WebServlet("/admin/categories")
public class AdminCategoryServlet extends HttpServlet {

    private final CategoryDAO categoryDAO = new CategoryDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            List<Category> categories = categoryDAO.findAll();
            int editId = ValidationUtil.parsePositiveInt(req.getParameter("edit"), 0);
            if (editId > 0) {
                req.setAttribute("editCategory", categoryDAO.findById(editId));
            }
            req.setAttribute("categories", categories);
            req.getRequestDispatcher("/WEB-INF/views/admin/categories.jsp").forward(req, resp);
        } catch (Exception e) {
            req.setAttribute("error", "Unable to load categories: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/admin/categories.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = ValidationUtil.trimOrEmpty(req.getParameter("action"));
        try {
            if ("delete".equals(action)) {
                int id = ValidationUtil.parsePositiveInt(req.getParameter("id"), 0);
                if (id > 0 && categoryDAO.delete(id)) {
                    req.getSession().setAttribute("flashSuccess", "Category deleted.");
                } else {
                    req.getSession().setAttribute("flashError", "Category could not be deleted.");
                }
            } else if ("save".equals(action)) {
                int id = ValidationUtil.parsePositiveInt(req.getParameter("id"), 0);
                String name = ValidationUtil.trimOrEmpty(req.getParameter("name"));
                String description = ValidationUtil.trimOrEmpty(req.getParameter("description"));
                String imageUrl = ValidationUtil.trimOrEmpty(req.getParameter("imageUrl"));
                int displayOrder = ValidationUtil.parsePositiveInt(req.getParameter("displayOrder"), 1);
                boolean active = "on".equals(req.getParameter("active")) || "true".equals(req.getParameter("active"));

                if (name.length() < 2) {
                    req.getSession().setAttribute("flashError", "Category name must be at least 2 characters.");
                    resp.sendRedirect(req.getContextPath() + "/admin/categories");
                    return;
                }

                Category cat = new Category();
                cat.setId(id);
                cat.setName(name);
                cat.setSlug(ValidationUtil.toSlug(name));
                cat.setDescription(description);
                cat.setImageUrl(imageUrl.isEmpty() ? "assets/images/food/pizza.svg" : imageUrl);
                cat.setDisplayOrder(displayOrder);
                cat.setActive(active);

                if (id > 0) {
                    categoryDAO.update(cat);
                    req.getSession().setAttribute("flashSuccess", "Category '" + name + "' updated.");
                } else {
                    categoryDAO.create(cat);
                    req.getSession().setAttribute("flashSuccess", "Category '" + name + "' created.");
                }
            }
        } catch (Exception e) {
            req.getSession().setAttribute("flashError", "Category error (ensure no food items depend on it before deleting): " + e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/admin/categories");
    }
}
