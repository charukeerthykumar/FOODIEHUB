package com.foodiehub.controller;

import com.foodiehub.dao.AddressDAO;
import com.foodiehub.dao.CustomerDAO;
import com.foodiehub.model.Address;
import com.foodiehub.model.Customer;
import com.foodiehub.util.PasswordUtil;
import com.foodiehub.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

/**
 * Customer Profile, Password Change, and Delivery Address Management Controller.
 */
@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {

    private final CustomerDAO customerDAO = new CustomerDAO();
    private final AddressDAO addressDAO = new AddressDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Customer customer = (Customer) req.getSession().getAttribute("sessionCustomer");
        try {
            Customer fresh = customerDAO.findById(customer.getId());
            if (fresh != null) {
                req.getSession().setAttribute("sessionCustomer", fresh);
                customer = fresh;
            }
            List<Address> addresses = addressDAO.findByCustomerId(customer.getId());
            req.setAttribute("addresses", addresses);
            req.getRequestDispatcher("/WEB-INF/views/customer/profile.jsp").forward(req, resp);
        } catch (Exception e) {
            req.setAttribute("error", "Unable to load profile: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/customer/profile.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        Customer customer = (Customer) session.getAttribute("sessionCustomer");
        String action = ValidationUtil.trimOrEmpty(req.getParameter("action"));

        try {
            switch (action) {
                case "updateProfile":
                    updateProfile(req, session, customer);
                    break;
                case "changePassword":
                    changePassword(req, session, customer);
                    break;
                case "addAddress":
                    addAddress(req, session, customer);
                    break;
                case "setDefaultAddress":
                    int defaultId = ValidationUtil.parsePositiveInt(req.getParameter("addressId"), 0);
                    if (defaultId > 0 && addressDAO.setDefault(defaultId, customer.getId())) {
                        session.setAttribute("flashSuccess", "Default delivery address updated.");
                    }
                    break;
                case "deleteAddress":
                    int delId = ValidationUtil.parsePositiveInt(req.getParameter("addressId"), 0);
                    if (delId > 0 && addressDAO.delete(delId, customer.getId())) {
                        session.setAttribute("flashSuccess", "Address removed.");
                    }
                    break;
                default:
                    session.setAttribute("flashError", "Unknown action.");
            }
        } catch (Exception e) {
            session.setAttribute("flashError", "Operation failed: " + e.getMessage());
        }

        String redirectBack = req.getParameter("redirect");
        if ("checkout".equals(redirectBack)) {
            resp.sendRedirect(req.getContextPath() + "/checkout");
        } else {
            resp.sendRedirect(req.getContextPath() + "/profile");
        }
    }

    private void updateProfile(HttpServletRequest req, HttpSession session, Customer customer) throws Exception {
        String fullName = ValidationUtil.trimOrEmpty(req.getParameter("fullName"));
        String phone = ValidationUtil.trimOrEmpty(req.getParameter("phone"));

        if (fullName.length() < 2 || !ValidationUtil.isValidPhone(phone)) {
            session.setAttribute("flashError", "Please provide a valid full name and phone number.");
            return;
        }
        if (customerDAO.updateProfile(customer.getId(), fullName, phone)) {
            customer.setFullName(fullName);
            customer.setPhone(phone);
            session.setAttribute("sessionCustomer", customer);
            session.setAttribute("flashSuccess", "Profile details updated successfully.");
        }
    }

    private void changePassword(HttpServletRequest req, HttpSession session, Customer customer) throws Exception {
        String currentPassword = req.getParameter("currentPassword");
        String newPassword = req.getParameter("newPassword");
        String confirmPassword = req.getParameter("confirmPassword");

        Customer dbCustomer = customerDAO.findById(customer.getId());
        if (dbCustomer == null || !PasswordUtil.verify(currentPassword, dbCustomer.getPasswordHash())) {
            session.setAttribute("flashError", "Current password is incorrect.");
            return;
        }
        if (!ValidationUtil.isStrongPassword(newPassword)) {
            session.setAttribute("flashError", "New password must be 6 to 72 characters.");
            return;
        }
        if (!newPassword.equals(confirmPassword)) {
            session.setAttribute("flashError", "New passwords do not match.");
            return;
        }
        String newHash = PasswordUtil.hash(newPassword);
        if (customerDAO.updatePassword(customer.getId(), newHash)) {
            dbCustomer.setPasswordHash(newHash);
            session.setAttribute("sessionCustomer", dbCustomer);
            session.setAttribute("flashSuccess", "Password changed securely.");
        }
    }

    private void addAddress(HttpServletRequest req, HttpSession session, Customer customer) throws Exception {
        String label = ValidationUtil.trimOrEmpty(req.getParameter("label"));
        String recipient = ValidationUtil.trimOrEmpty(req.getParameter("recipientName"));
        String phone = ValidationUtil.trimOrEmpty(req.getParameter("phone"));
        String street = ValidationUtil.trimOrEmpty(req.getParameter("streetAddress"));
        String landmark = ValidationUtil.trimOrEmpty(req.getParameter("landmark"));
        String city = ValidationUtil.trimOrEmpty(req.getParameter("city"));
        String state = ValidationUtil.trimOrEmpty(req.getParameter("state"));
        String postal = ValidationUtil.trimOrEmpty(req.getParameter("postalCode"));
        boolean isDefault = "on".equals(req.getParameter("isDefault")) || "true".equals(req.getParameter("isDefault"));

        if (ValidationUtil.isBlank(recipient) || !ValidationUtil.isValidPhone(phone) ||
                ValidationUtil.isBlank(street) || ValidationUtil.isBlank(city) ||
                ValidationUtil.isBlank(state) || ValidationUtil.isBlank(postal)) {
            session.setAttribute("flashError", "Please complete all required address fields.");
            return;
        }

        Address addr = new Address();
        addr.setCustomerId(customer.getId());
        addr.setLabel(label.isEmpty() ? "Home" : label);
        addr.setRecipientName(recipient);
        addr.setPhone(phone);
        addr.setStreetAddress(street);
        addr.setLandmark(landmark);
        addr.setCity(city);
        addr.setState(state);
        addr.setPostalCode(postal);
        addr.setDefaultAddress(isDefault);

        addressDAO.create(addr);
        session.setAttribute("flashSuccess", "Delivery address saved.");
    }
}
