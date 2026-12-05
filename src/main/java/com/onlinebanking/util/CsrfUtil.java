package com.onlinebanking.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Generates and verifies per-session CSRF tokens using constant-time comparison.
 */
public final class CsrfUtil {

    public static final String CSRF_SESSION_ATTR = "csrfToken";
    public static final String CSRF_PARAM_NAME = "_csrf";
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private CsrfUtil() {
    }

    public static String getOrCreateToken(HttpSession session) {
        Object existing = session.getAttribute(CSRF_SESSION_ATTR);
        if (existing instanceof String token && !token.isEmpty()) {
            return token;
        }
        String fresh = generateToken();
        session.setAttribute(CSRF_SESSION_ATTR, fresh);
        return fresh;
    }

    public static String rotateToken(HttpSession session) {
        String fresh = generateToken();
        session.setAttribute(CSRF_SESSION_ATTR, fresh);
        return fresh;
    }

    public static boolean isValidToken(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }
        Object expectedObj = session.getAttribute(CSRF_SESSION_ATTR);
        if (!(expectedObj instanceof String expected) || expected.isEmpty()) {
            return false;
        }
        String provided = request.getParameter(CSRF_PARAM_NAME);
        if (provided == null || provided.isEmpty()) {
            provided = request.getHeader("X-CSRF-Token");
        }
        if (provided == null || provided.isEmpty()) {
            return false;
        }
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                provided.getBytes(StandardCharsets.UTF_8)
        );
    }

    private static String generateToken() {
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
