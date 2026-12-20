package com.foodiehub.controller;

import com.foodiehub.dao.AddressDAO;
import com.foodiehub.dao.CartDAO;
import com.foodiehub.dao.OrderDAO;
import com.foodiehub.model.Address;
import com.foodiehub.model.CartItem;
import com.foodiehub.model.Customer;
import com.foodiehub.model.Order;
import com.foodiehub.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Checkout Controller handling address selection, payment mode (COD / Simulated Online),
 * and atomic order placement in MySQL.
 */
@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {

    private final AddressDAO addressDAO = new AddressDAO();
    private final CartDAO cartDAO = new CartDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final CartServlet cartHelper = new CartServlet();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Customer customer = (Customer) req.getSession().getAttribute("sessionCustomer");
        try {
            List<CartItem> items = cartDAO.getCartItems(customer.getId());
            if (items.isEmpty()) {
                req.getSession().setAttribute("flashError", "Your cart is empty. Add delicious dishes before checkout.");
                resp.sendRedirect(req.getContextPath() + "/menu");
                return;
            }
            for (CartItem item : items) {
                if (!item.isAvailable()) {
                    req.getSession().setAttribute("flashError",
                            item.getFoodName() + " is currently out of stock. Please remove it from your cart.");
                    resp.sendRedirect(req.getContextPath() + "/cart");
                    return;
                }
            }

            cartHelper.populateCartViewAttributes(req, customer.getId());
            List<Address> addresses = addressDAO.findByCustomerId(customer.getId());
            req.setAttribute("addresses", addresses);
            req.getRequestDispatcher("/WEB-INF/views/customer/checkout.jsp").forward(req, resp);
        } catch (Exception e) {
            req.setAttribute("error", "Unable to prepare checkout: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/customer/checkout.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Customer customer = (Customer) req.getSession().getAttribute("sessionCustomer");
        int addressId = ValidationUtil.parsePositiveInt(req.getParameter("addressId"), 0);
        String paymentMethod = ValidationUtil.trimOrEmpty(req.getParameter("paymentMethod"));
        String paymentOutcome = ValidationUtil.trimOrEmpty(req.getParameter("paymentOutcome"));
        String specialInstructions = ValidationUtil.trimOrEmpty(req.getParameter("specialInstructions"));

        try {
            Address address = addressDAO.findByIdAndCustomer(addressId, customer.getId());
            if (address == null) {
                req.getSession().setAttribute("flashError", "Please select or add a valid delivery address.");
                resp.sendRedirect(req.getContextPath() + "/checkout");
                return;
            }

            if ("SIMULATED_ONLINE".equalsIgnoreCase(paymentMethod)) {
                if ("FAILED".equalsIgnoreCase(paymentOutcome)) {
                    req.getSession().setAttribute("flashError",
                            "Simulated payment failed. Your order was not placed and no real money was charged.");
                    resp.sendRedirect(req.getContextPath() + "/checkout");
                    return;
                }
                if (!"SUCCESS".equalsIgnoreCase(paymentOutcome)) {
                    req.getSession().setAttribute("flashError",
                            "Please complete or cancel the payment simulation before placing your order.");
                    resp.sendRedirect(req.getContextPath() + "/checkout");
                    return;
                }
            }

            if (specialInstructions.length() > 300) {
                specialInstructions = specialInstructions.substring(0, 300);
            }

            String couponCode = cartDAO.getAppliedCouponCode(customer.getId());
            Order createdOrder = orderDAO.placeOrder(
                    customer.getId(),
                    address,
                    paymentMethod,
                    couponCode,
                    specialInstructions
            );

            req.getSession().setAttribute("flashSuccess",
                    "Order " + createdOrder.getOrderNumber() + " placed successfully!");
            resp.sendRedirect(req.getContextPath() + "/order-track?orderNumber=" + createdOrder.getOrderNumber() + "&new=1");
        } catch (Exception e) {
            req.getSession().setAttribute("flashError", "Checkout failed: " + e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/checkout");
        }
    }
}
