package com.foodiehub.controller.admin;

import com.foodiehub.dao.CustomerDAO;
import com.foodiehub.model.Customer;
import com.foodiehub.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Admin Customer Management Controller.
 */
@WebServlet("/admin/customers")
public class AdminCustomerServlet extends HttpServlet {

    private final CustomerDAO customerDAO = new CustomerDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            List<Customer> customers = customerDAO.findAllWithOrderSummary();
            req.setAttribute("customers", customers);
            req.getRequestDispatcher("/WEB-INF/views/admin/customers.jsp").forward(req, resp);
        } catch (Exception e) {
            req.setAttribute("error", "Unable to load customers: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/admin/customers.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int id = ValidationUtil.parsePositiveInt(req.getParameter("id"), 0);
        boolean active = "true".equals(req.getParameter("active"));
        try {
            if (id > 0 && customerDAO.toggleActive(id, active)) {
                req.getSession().setAttribute("flashSuccess", "Customer account status updated.");
            }
        } catch (Exception e) {
            req.getSession().setAttribute("flashError", "Unable to update customer: " + e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/admin/customers");
    }
}
