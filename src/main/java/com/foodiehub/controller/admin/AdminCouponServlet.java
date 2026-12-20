package com.foodiehub.controller.admin;

import com.foodiehub.dao.CouponDAO;
import com.foodiehub.model.Coupon;
import com.foodiehub.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;

/**
 * Admin Coupon Management Controller.
 */
@WebServlet("/admin/coupons")
public class AdminCouponServlet extends HttpServlet {

    private final CouponDAO couponDAO = new CouponDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            List<Coupon> coupons = couponDAO.findAll();
            req.setAttribute("coupons", coupons);
            req.getRequestDispatcher("/WEB-INF/views/admin/coupons.jsp").forward(req, resp);
        } catch (Exception e) {
            req.setAttribute("error", "Unable to load coupons: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/admin/coupons.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = ValidationUtil.trimOrEmpty(req.getParameter("action"));
        try {
            if ("create".equals(action)) {
                String code = ValidationUtil.trimOrEmpty(req.getParameter("code")).toUpperCase();
                String description = ValidationUtil.trimOrEmpty(req.getParameter("description"));
                String discountType = "FLAT".equalsIgnoreCase(req.getParameter("discountType")) ? "FLAT" : "PERCENTAGE";
                BigDecimal discountValue = ValidationUtil.parsePositiveDecimal(req.getParameter("discountValue"));
                BigDecimal minOrder = ValidationUtil.parsePositiveDecimal(req.getParameter("minOrderAmount"));
                BigDecimal maxDiscount = ValidationUtil.parsePositiveDecimal(req.getParameter("maxDiscountAmount"));
                int usageLimit = ValidationUtil.parsePositiveInt(req.getParameter("usageLimit"), 500);
                String validUntilStr = ValidationUtil.trimOrEmpty(req.getParameter("validUntil"));

                if (code.length() < 3 || description.isEmpty() || discountValue == null) {
                    req.getSession().setAttribute("flashError", "Please provide valid coupon code, description, and discount value.");
                    resp.sendRedirect(req.getContextPath() + "/admin/coupons");
                    return;
                }

                Timestamp validFrom = new Timestamp(System.currentTimeMillis() - 60000L);
                Timestamp validUntil = validUntilStr.isEmpty()
                        ? Timestamp.valueOf(LocalDate.now().plusMonths(6).atTime(23, 59, 59))
                        : Timestamp.valueOf(LocalDate.parse(validUntilStr).atTime(23, 59, 59));

                Coupon c = new Coupon();
                c.setCode(code);
                c.setDescription(description);
                c.setDiscountType(discountType);
                c.setDiscountValue(discountValue);
                c.setMinOrderAmount(minOrder != null ? minOrder : BigDecimal.ZERO);
                c.setMaxDiscountAmount(maxDiscount);
                c.setValidFrom(validFrom);
                c.setValidUntil(validUntil);
                c.setUsageLimit(usageLimit);
                c.setActive(true);

                couponDAO.create(c);
                req.getSession().setAttribute("flashSuccess", "Coupon '" + code + "' created.");
            } else if ("toggle".equals(action)) {
                int id = ValidationUtil.parsePositiveInt(req.getParameter("id"), 0);
                boolean active = "true".equals(req.getParameter("active"));
                couponDAO.toggleActive(id, active);
                req.getSession().setAttribute("flashSuccess", "Coupon status updated.");
            } else if ("delete".equals(action)) {
                int id = ValidationUtil.parsePositiveInt(req.getParameter("id"), 0);
                couponDAO.delete(id);
                req.getSession().setAttribute("flashSuccess", "Coupon deleted.");
            }
        } catch (Exception e) {
            req.getSession().setAttribute("flashError", "Coupon operation failed: " + e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/admin/coupons");
    }
}
