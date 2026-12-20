package com.foodiehub.controller.admin;

import com.foodiehub.dao.AdminDAO;
import com.foodiehub.model.Admin;
import com.foodiehub.util.PasswordUtil;
import com.foodiehub.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Admin Authentication Controller.
 */
@WebServlet(urlPatterns = {"/admin/login", "/admin/logout"})
public class AdminAuthServlet extends HttpServlet {

    private final AdminDAO adminDAO = new AdminDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if ("/admin/logout".equals(req.getServletPath())) {
            HttpSession session = req.getSession(false);
            if (session != null) {
                session.removeAttribute("sessionAdmin");
                session.invalidate();
            }
            resp.sendRedirect(req.getContextPath() + "/admin/login?loggedOut=1");
            return;
        }

        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("sessionAdmin") != null) {
            resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
            return;
        }
        req.getRequestDispatcher("/WEB-INF/views/admin/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String identifier = ValidationUtil.trimOrEmpty(req.getParameter("username"));
        String password = req.getParameter("password");

        if (ValidationUtil.isBlank(identifier) || ValidationUtil.isBlank(password)) {
            req.setAttribute("error", "Please enter admin username/email and password.");
            req.getRequestDispatcher("/WEB-INF/views/admin/login.jsp").forward(req, resp);
            return;
        }

        try {
            Admin admin = adminDAO.findByUsernameOrEmail(identifier);
            if (admin == null || !PasswordUtil.verify(password, admin.getPasswordHash())) {
                req.setAttribute("error", "Invalid administrator credentials.");
                req.getRequestDispatcher("/WEB-INF/views/admin/login.jsp").forward(req, resp);
                return;
            }

            HttpSession oldSession = req.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }
            HttpSession session = req.getSession(true);
            session.setAttribute("sessionAdmin", admin);
            resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
        } catch (Exception e) {
            req.setAttribute("error", "Admin authentication failed: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/admin/login.jsp").forward(req, resp);
        }
    }
}
