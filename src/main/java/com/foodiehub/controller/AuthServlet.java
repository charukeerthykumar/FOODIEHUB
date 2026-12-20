package com.foodiehub.controller;

import com.foodiehub.dao.CustomerDAO;
import com.foodiehub.model.Customer;
import com.foodiehub.util.CookieUtil;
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
 * Handles Customer Registration, Login, Remember-Me Cookie, and Logout.
 */
@WebServlet(urlPatterns = {"/login", "/register", "/logout"})
public class AuthServlet extends HttpServlet {

    private final CustomerDAO customerDAO = new CustomerDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();

        if ("/logout".equals(path)) {
            handleLogout(req, resp);
            return;
        }

        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("sessionCustomer") != null) {
            resp.sendRedirect(req.getContextPath() + "/menu");
            return;
        }

        if ("/register".equals(path)) {
            req.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(req, resp);
        } else {
            String rememberedEmail = CookieUtil.getCookieValue(req, "fh_last_email");
            if (rememberedEmail != null) {
                req.setAttribute("rememberedEmail", rememberedEmail);
            }
            req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        if ("/register".equals(path)) {
            handleRegister(req, resp);
        } else if ("/login".equals(path)) {
            handleLogin(req, resp);
        } else {
            handleLogout(req, resp);
        }
    }

    private void handleLogin(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = ValidationUtil.trimOrEmpty(req.getParameter("email")).toLowerCase();
        String password = req.getParameter("password");
        boolean rememberMe = "on".equals(req.getParameter("rememberMe")) || "true".equals(req.getParameter("rememberMe"));
        String next = req.getParameter("next");

        if (!ValidationUtil.isValidEmail(email) || ValidationUtil.isBlank(password)) {
            req.setAttribute("error", "Please enter a valid email and password.");
            req.setAttribute("rememberedEmail", email);
            req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
            return;
        }

        try {
            Customer customer = customerDAO.findByEmail(email);
            if (customer == null || !PasswordUtil.verify(password, customer.getPasswordHash())) {
                req.setAttribute("error", "Invalid email or password.");
                req.setAttribute("rememberedEmail", email);
                req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
                return;
            }
            if (!customer.isActive()) {
                req.setAttribute("error", "Your account has been deactivated. Please contact support.");
                req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
                return;
            }

            // Regenerate session on login to prevent session fixation
            HttpSession oldSession = req.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }
            HttpSession session = req.getSession(true);
            session.setAttribute("sessionCustomer", customer);
            session.setAttribute("flashSuccess", "Welcome back, " + customer.getFullName() + "!");

            String ctxPath = req.getContextPath().isEmpty() ? "/" : req.getContextPath();
            CookieUtil.addCookie(resp, "fh_last_email", email, 30 * 24 * 3600, ctxPath);

            if (rememberMe) {
                String signedToken = CookieUtil.createSignedToken(customer.getId(), 14L * 24 * 3600);
                CookieUtil.addCookie(resp, "fh_remember", signedToken, 14 * 24 * 3600, ctxPath);
            } else {
                CookieUtil.deleteCookie(resp, "fh_remember", ctxPath);
            }

            if (next != null && next.startsWith(req.getContextPath() + "/") && !next.contains("//")) {
                resp.sendRedirect(next);
            } else {
                resp.sendRedirect(req.getContextPath() + "/menu");
            }
        } catch (Exception e) {
            req.setAttribute("error", "Login failed due to a database error: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
        }
    }

    private void handleRegister(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String fullName = ValidationUtil.trimOrEmpty(req.getParameter("fullName"));
        String email = ValidationUtil.trimOrEmpty(req.getParameter("email")).toLowerCase();
        String phone = ValidationUtil.trimOrEmpty(req.getParameter("phone"));
        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");

        req.setAttribute("formFullName", fullName);
        req.setAttribute("formEmail", email);
        req.setAttribute("formPhone", phone);

        if (fullName.length() < 2 || fullName.length() > 100) {
            req.setAttribute("error", "Full name must be between 2 and 100 characters.");
            req.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(req, resp);
            return;
        }
        if (!ValidationUtil.isValidEmail(email)) {
            req.setAttribute("error", "Please provide a valid email address.");
            req.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(req, resp);
            return;
        }
        if (!ValidationUtil.isValidPhone(phone)) {
            req.setAttribute("error", "Please provide a valid phone number.");
            req.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(req, resp);
            return;
        }
        if (!ValidationUtil.isStrongPassword(password)) {
            req.setAttribute("error", "Password must be 6 to 72 characters long.");
            req.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(req, resp);
            return;
        }
        if (!password.equals(confirmPassword)) {
            req.setAttribute("error", "Passwords do not match.");
            req.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(req, resp);
            return;
        }

        try {
            if (customerDAO.findByEmail(email) != null) {
                req.setAttribute("error", "An account with this email already exists.");
                req.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(req, resp);
                return;
            }

            Customer customer = new Customer();
            customer.setFullName(fullName);
            customer.setEmail(email);
            customer.setPhone(phone);
            customer.setPasswordHash(PasswordUtil.hash(password));
            customer.setActive(true);

            int newId = customerDAO.create(customer);
            if (newId > 0) {
                HttpSession oldSession = req.getSession(false);
                if (oldSession != null) {
                    oldSession.invalidate();
                }
                HttpSession session = req.getSession(true);
                session.setAttribute("sessionCustomer", customer);
                session.setAttribute("flashSuccess", "Account created! Welcome to FoodieHub, " + fullName + ".");
                resp.sendRedirect(req.getContextPath() + "/menu");
            } else {
                req.setAttribute("error", "Unable to create account. Please try again.");
                req.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(req, resp);
            }
        } catch (Exception e) {
            req.setAttribute("error", "Registration failed: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(req, resp);
        }
    }

    private void handleLogout(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        String ctxPath = req.getContextPath().isEmpty() ? "/" : req.getContextPath();
        CookieUtil.deleteCookie(resp, "fh_remember", ctxPath);

        HttpSession fresh = req.getSession(true);
        fresh.setAttribute("flashSuccess", "You have been logged out safely.");
        resp.sendRedirect(req.getContextPath() + "/login");
    }
}
