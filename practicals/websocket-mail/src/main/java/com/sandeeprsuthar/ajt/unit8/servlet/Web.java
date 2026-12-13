package com.sandeeprsuthar.ajt.unit8.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Small helpers shared by the servlets (forward to a view, flash message, trimmed parameter).
 *
 * @author sandeeprsuthar
 */
final class Web {

    static final String EMAIL_REGEX = "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$";

    private Web() { }

    static void view(HttpServletRequest req, HttpServletResponse resp, String jsp) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/" + jsp).forward(req, resp);
    }

    /** A message shown once on the next page (survives the redirect because it is in the session). */
    static void flash(HttpServletRequest req, String type, String msg) {
        req.getSession().setAttribute("flash", msg);
        req.getSession().setAttribute("flashType", type);
    }

    static String param(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }

    static boolean isEmail(String s) {
        return s != null && s.length() <= 100 && s.matches(EMAIL_REGEX);
    }

    static void redirect(HttpServletRequest req, HttpServletResponse resp, String path) throws IOException {
        resp.sendRedirect(req.getContextPath() + path);
    }
}
