package com.foodiehub.util;

import com.foodiehub.model.Coupon;
import com.foodiehub.model.FoodItem;
import com.foodiehub.model.Order;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class SecurityAndValidationTest {

    @Test
    void passwordHashingAndVerificationWorks() {
        String hash = PasswordUtil.hash("Customer@123");
        assertNotNull(hash);
        assertNotEquals("Customer@123", hash);
        assertTrue(PasswordUtil.verify("Customer@123", hash));
        assertFalse(PasswordUtil.verify("WrongPass", hash));
    }

    @Test
    void cookieSigningRejectsTampering() {
        String token = CookieUtil.createSignedToken(42, 3600);
        assertEquals(42, CookieUtil.verifySignedToken(token));

        String tampered = token.substring(0, token.length() - 2) + "XX";
        assertNull(CookieUtil.verifySignedToken(tampered));
    }

    @Test
    void validationAndHtmlEscapingWorkCorrectly() {
        assertTrue(ValidationUtil.isValidEmail("ananya@foodiehub.local"));
        assertFalse(ValidationUtil.isValidEmail("not-an-email"));
        assertTrue(ValidationUtil.isValidPhone("+91 98765 43210"));
        assertEquals("truffle-margherita-pizza", ValidationUtil.toSlug("Truffle Margherita Pizza!"));

        String escaped = EscapeUtil.html("<script>alert('xss')</script>");
        assertFalse(escaped.contains("<script>"));
        assertTrue(escaped.contains("&lt;script&gt;"));
    }

    @Test
    void couponPercentageCapAndFlatDiscountWork() {
        Coupon pct = new Coupon();
        pct.setDiscountType("PERCENTAGE");
        pct.setDiscountValue(new BigDecimal("20.00"));
        pct.setMinOrderAmount(new BigDecimal("299.00"));
        pct.setMaxDiscountAmount(new BigDecimal("120.00"));

        assertEquals(new BigDecimal("80.00"), pct.computeDiscount(new BigDecimal("400.00")));
        assertEquals(new BigDecimal("120.00"), pct.computeDiscount(new BigDecimal("1000.00")));
        assertEquals(BigDecimal.ZERO, pct.computeDiscount(new BigDecimal("200.00")));

        Coupon flat = new Coupon();
        flat.setDiscountType("FLAT");
        flat.setDiscountValue(new BigDecimal("100.00"));
        flat.setMinOrderAmount(new BigDecimal("500.00"));
        assertEquals(new BigDecimal("100.00"), flat.computeDiscount(new BigDecimal("600.00")));
    }

    @Test
    void foodDiscountAndOrderLifecycleHelpersWork() {
        FoodItem f = new FoodItem();
        f.setOriginalPrice(new BigDecimal("400.00"));
        f.setPrice(new BigDecimal("300.00"));
        assertEquals(25, f.getDiscountPercentage());

        Order order = new Order();
        order.setOrderStatus("PLACED");
        assertTrue(order.isCancellableByCustomer());
        assertEquals(1, order.getProgressStep());

        order.setOrderStatus("PREPARING");
        assertFalse(order.isCancellableByCustomer());
        assertEquals(3, order.getProgressStep());

        order.setOrderStatus("DELIVERED");
        assertEquals(5, order.getProgressStep());
    }
}
