package com.foodiehub.filter;

import com.foodiehub.dao.CartDAO;
import com.foodiehub.dao.CustomerDAO;
import com.foodiehub.model.Customer;
import com.foodiehub.util.CookieUtil;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Ensures UTF-8 request/response encoding, basic security headers,
 * and automatic Remember-Me session restoration + live cart badge count.
 */
@WebFilter("/*")
public class EncodingFilter implements Filter {

    private final CustomerDAO customerDAO = new CustomerDAO();
    private final CartDAO cartDAO = new CartDAO();

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        resp.setHeader("X-Content-Type-Options", "nosniff");
        resp.setHeader("X-Frame-Options", "SAMEORIGIN");

        String uri = req.getRequestURI();
        if (!uri.contains("/assets/")) {
            HttpSession session = req.getSession(false);
            if (session == null || session.getAttribute("sessionCustomer") == null) {
                String token = CookieUtil.getCookieValue(req, "fh_remember");
                Integer customerId = CookieUtil.verifySignedToken(token);
                if (customerId != null) {
                    try {
                        Customer c = customerDAO.findById(customerId);
                        if (c != null && c.isActive()) {
                            HttpSession newSession = req.getSession(true);
                            newSession.setAttribute("sessionCustomer", c);
                            session = newSession;
                        }
                    } catch (Exception ignored) {
                    }
                }
            }

            if (session != null && session.getAttribute("sessionCustomer") != null) {
                Customer customer = (Customer) session.getAttribute("sessionCustomer");
                try {
                    req.setAttribute("cartItemCount", cartDAO.getTotalItemCount(customer.getId()));
                } catch (Exception ignored) {
                    req.setAttribute("cartItemCount", 0);
                }
            } else {
                req.setAttribute("cartItemCount", 0);
            }
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
    }
}
