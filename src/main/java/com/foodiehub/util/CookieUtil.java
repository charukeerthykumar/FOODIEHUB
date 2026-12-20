package com.foodiehub.util;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

/**
 * Utility for secure HTTP Cookie creation, retrieval, and HMAC-SHA256 signing.
 */
public final class CookieUtil {

    private static final String SECRET = System.getenv("FOODIEHUB_COOKIE_SECRET") != null
            ? System.getenv("FOODIEHUB_COOKIE_SECRET")
            : "FoodieHub-Dev-Secret-Key-Change-In-Prod-2026";

    private CookieUtil() {
    }

    public static String getCookieValue(HttpServletRequest req, String name) {
        Cookie[] cookies = req.getCookies();
        if (cookies == null) return null;
        for (Cookie c : cookies) {
            if (name.equals(c.getName())) {
                return c.getValue();
            }
        }
        return null;
    }

    public static void addCookie(HttpServletResponse resp, String name, String value, int maxAgeSeconds, String path) {
        Cookie cookie = new Cookie(name, value);
        cookie.setMaxAge(maxAgeSeconds);
        cookie.setPath(path != null && !path.isEmpty() ? path : "/");
        cookie.setHttpOnly(true);
        resp.addCookie(cookie);
    }

    public static void deleteCookie(HttpServletResponse resp, String name, String path) {
        Cookie cookie = new Cookie(name, "");
        cookie.setMaxAge(0);
        cookie.setPath(path != null && !path.isEmpty() ? path : "/");
        cookie.setHttpOnly(true);
        resp.addCookie(cookie);
    }

    public static String createSignedToken(int customerId, long ttlSeconds) {
        long expiresAt = (System.currentTimeMillis() / 1000L) + ttlSeconds;
        String payload = customerId + ":" + expiresAt;
        String sig = hmacSha256(payload);
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString((payload + ":" + sig).getBytes(StandardCharsets.UTF_8));
    }

    public static Integer verifySignedToken(String token) {
        if (token == null || token.trim().isEmpty()) return null;
        try {
            String decoded = new String(Base64.getUrlDecoder().decode(token), StandardCharsets.UTF_8);
            String[] parts = decoded.split(":");
            if (parts.length != 3) return null;
            int customerId = Integer.parseInt(parts[0]);
            long expiresAt = Long.parseLong(parts[1]);
            if (System.currentTimeMillis() / 1000L > expiresAt) return null;
            String expectedSig = hmacSha256(parts[0] + ":" + parts[1]);
            if (MessageDigest.isEqual(expectedSig.getBytes(StandardCharsets.UTF_8),
                    parts[2].getBytes(StandardCharsets.UTF_8))) {
                return customerId;
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private static String hmacSha256(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] raw = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(raw);
        } catch (Exception e) {
            throw new IllegalStateException("HMAC calculation failed", e);
        }
    }
}
