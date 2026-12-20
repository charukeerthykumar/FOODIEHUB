package com.foodiehub.controller.admin;

import com.foodiehub.dao.CategoryDAO;
import com.foodiehub.dao.FoodItemDAO;
import com.foodiehub.model.Category;
import com.foodiehub.model.FoodItem;
import com.foodiehub.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

/**
 * Admin Food Item CRUD Controller supporting image upload and preset image selection.
 */
@WebServlet("/admin/foods")
@MultipartConfig(
        fileSizeThreshold = 1024 * 512,
        maxFileSize = 1024 * 1024 * 5,
        maxRequestSize = 1024 * 1024 * 10
)
public class AdminFoodServlet extends HttpServlet {

    private final FoodItemDAO foodItemDAO = new FoodItemDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            List<FoodItem> foods = foodItemDAO.findAllForAdmin();
            List<Category> categories = categoryDAO.findAll();
            int editId = ValidationUtil.parsePositiveInt(req.getParameter("edit"), 0);
            if (editId > 0) {
                req.setAttribute("editFood", foodItemDAO.findById(editId));
            }
            req.setAttribute("foods", foods);
            req.setAttribute("categories", categories);
            req.getRequestDispatcher("/WEB-INF/views/admin/foods.jsp").forward(req, resp);
        } catch (Exception e) {
            req.setAttribute("error", "Unable to load food catalog: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/admin/foods.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        String action = ValidationUtil.trimOrEmpty(req.getParameter("action"));
        try {
            if ("delete".equals(action)) {
                int id = ValidationUtil.parsePositiveInt(req.getParameter("id"), 0);
                if (id > 0 && foodItemDAO.delete(id)) {
                    req.getSession().setAttribute("flashSuccess", "Dish deleted successfully.");
                } else {
                    req.getSession().setAttribute("flashError", "Unable to delete dish.");
                }
                resp.sendRedirect(req.getContextPath() + "/admin/foods");
                return;
            }

            if ("save".equals(action)) {
                int id = ValidationUtil.parsePositiveInt(req.getParameter("id"), 0);
                int categoryId = ValidationUtil.parsePositiveInt(req.getParameter("categoryId"), 0);
                String name = ValidationUtil.trimOrEmpty(req.getParameter("name"));
                String description = ValidationUtil.trimOrEmpty(req.getParameter("description"));
                BigDecimal price = ValidationUtil.parsePositiveDecimal(req.getParameter("price"));
                BigDecimal originalPrice = ValidationUtil.parsePositiveDecimal(req.getParameter("originalPrice"));
                int prepTime = ValidationUtil.parsePositiveInt(req.getParameter("prepTimeMins"), 20);
                int caloriesVal = ValidationUtil.parsePositiveInt(req.getParameter("calories"), 0);
                Integer calories = caloriesVal > 0 ? caloriesVal : null;

                boolean veg = "on".equals(req.getParameter("veg")) || "true".equals(req.getParameter("veg"));
                boolean available = "on".equals(req.getParameter("available")) || "true".equals(req.getParameter("available"));
                boolean featured = "on".equals(req.getParameter("featured")) || "true".equals(req.getParameter("featured"));
                boolean bestseller = "on".equals(req.getParameter("bestseller")) || "true".equals(req.getParameter("bestseller"));

                if (categoryId <= 0 || name.length() < 2 || description.isEmpty() || price == null) {
                    req.getSession().setAttribute("flashError", "Please complete category, dish name, description, and valid price.");
                    resp.sendRedirect(req.getContextPath() + "/admin/foods" + (id > 0 ? "?edit=" + id : ""));
                    return;
                }

                String imageUrl = resolveImageUrl(req);
                if (imageUrl.isEmpty() && id > 0) {
                    FoodItem existing = foodItemDAO.findById(id);
                    if (existing != null) imageUrl = existing.getImageUrl();
                }
                if (imageUrl.isEmpty()) {
                    imageUrl = "assets/images/foods/truffle-margherita-pizza.jpg";
                }

                FoodItem item = new FoodItem();
                item.setId(id);
                item.setCategoryId(categoryId);
                item.setName(name);
                item.setSlug(ValidationUtil.toSlug(name) + (id > 0 ? "-" + id : "-" + (System.currentTimeMillis() % 10000)));
                item.setDescription(description);
                item.setPrice(price);
                item.setOriginalPrice(originalPrice);
                item.setImageUrl(imageUrl);
                item.setVeg(veg);
                item.setAvailable(available);
                item.setFeatured(featured);
                item.setBestseller(bestseller);
                item.setPrepTimeMins(prepTime);
                item.setCalories(calories);

                if (id > 0) {
                    foodItemDAO.update(item);
                    req.getSession().setAttribute("flashSuccess", "Dish '" + name + "' updated.");
                } else {
                    foodItemDAO.create(item);
                    req.getSession().setAttribute("flashSuccess", "Dish '" + name + "' added to menu.");
                }
            }
        } catch (Exception e) {
            req.getSession().setAttribute("flashError", "Food save error: " + e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/admin/foods");
    }

    private String resolveImageUrl(HttpServletRequest req) throws IOException, ServletException {
        Part filePart = null;
        try {
            filePart = req.getPart("imageFile");
        } catch (Exception ignored) {
        }
        if (filePart != null && filePart.getSize() > 0 && filePart.getSubmittedFileName() != null) {
            String submitted = Paths.get(filePart.getSubmittedFileName()).getFileName().toString();
            String lower = submitted.toLowerCase();
            if (lower.endsWith(".png") || lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".webp") || lower.endsWith(".svg")) {
                String ext = lower.substring(lower.lastIndexOf('.'));
                String fileName = "dish-" + UUID.randomUUID().toString().substring(0, 8) + ext;
                String uploadRoot = getServletContext().getRealPath("/assets/uploads");
                if (uploadRoot != null) {
                    File dir = new File(uploadRoot);
                    if (!dir.exists()) dir.mkdirs();
                    filePart.write(new File(dir, fileName).getAbsolutePath());
                    return "assets/uploads/" + fileName;
                }
            }
        }
        return ValidationUtil.trimOrEmpty(req.getParameter("imageUrl"));
    }
}
