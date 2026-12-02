package com.hotel.util;

import com.hotel.beans.Utilisateur;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/** Utilitaires partagés entre les servlets (messages flash, session, pagination). */
public final class ServletUtil {
    private static final String FLASH_SUCCESS = "flashSuccess";
    private static final String FLASH_ERROR = "flashError";

    private ServletUtil() { }

    public static Utilisateur getCurrentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session != null ? (Utilisateur) session.getAttribute("user") : null;
    }

    public static void setFlashSuccess(HttpServletRequest req, String message) {
        req.getSession(true).setAttribute(FLASH_SUCCESS, message);
    }

    public static void setFlashError(HttpServletRequest req, String message) {
        req.getSession(true).setAttribute(FLASH_ERROR, message);
    }

    public static void consumeFlash(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) return;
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

    public static int parsePositiveInt(String raw, int defaultValue) {
        Integer parsed = ValidationUtil.parseInt(raw);
        return (parsed != null && parsed > 0) ? parsed : defaultValue;
    }

    public static int computeTotalPages(long totalItems, int pageSize) {
        if (totalItems <= 0) return 1;
        return (int) Math.ceil((double) totalItems / pageSize);
    }
}
