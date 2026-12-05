package com.onlinebanking.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * Helper methods for flash messages and safe session attribute retrieval in servlets.
 */
public final class ServletHelper {

    public static final String FLASH_SUCCESS = "flashSuccess";
    public static final String FLASH_ERROR = "flashError";

    private ServletHelper() {
    }

    public static long getSessionUserId(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("userId") instanceof Long id) {
            return id;
        }
        throw new IllegalStateException("Authenticated userId missing from session.");
    }

    public static String getSessionUsername(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("username") instanceof String username) {
            return username;
        }
        return "";
    }

    public static void setFlashSuccess(HttpServletRequest req, String message) {
        HttpSession session = req.getSession(true);
        session.setAttribute(FLASH_SUCCESS, message);
    }

    public static void setFlashError(HttpServletRequest req, String message) {
        HttpSession session = req.getSession(true);
        session.setAttribute(FLASH_ERROR, message);
    }

    public static void consumeFlashMessages(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return;
        }
        Object success = session.getAttribute(FLASH_SUCCESS);
        if (success != null) {
            req.setAttribute("successMessage", success);
            session.removeAttribute(FLASH_SUCCESS);
        }
        Object error = session.getAttribute(FLASH_ERROR);
        if (error != null) {
            req.setAttribute("errorMessage", error);
            session.removeAttribute(FLASH_ERROR);
        }
    }
}
