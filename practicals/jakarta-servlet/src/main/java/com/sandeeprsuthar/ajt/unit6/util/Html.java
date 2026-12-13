package com.sandeeprsuthar.ajt.unit6.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;

/**
 * Small helper so every servlet can produce a complete, styled HTML page with one call.
 * In Unit 6 the servlets write HTML themselves (that is the point of the unit);
 * Unit 7 moves the HTML into JSP pages.
 *
 * @author sandeeprsuthar
 */
public final class Html {

    private Html() { }

    /** Writes a full page: header with navigation, the given body, and a footer. */
    public static void page(HttpServletRequest req, HttpServletResponse resp, String title, String body) throws IOException {
        resp.setContentType("text/html;charset=UTF-8");
        String ctx = req.getContextPath();
        HttpSession session = req.getSession(false);
        String user = session == null ? null : (String) session.getAttribute("userName");

        PrintWriter out = resp.getWriter();
        out.println("<!DOCTYPE html><html lang=\"en\"><head><meta charset=\"UTF-8\">");
        out.println("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">");
        out.println("<title>" + esc(title) + " | AJT Unit 6</title>");
        out.println("<link rel=\"stylesheet\" href=\"" + ctx + "/css/style.css\"></head><body>");
        out.println("<header><a class=\"brand\" href=\"" + ctx + "/\">AJT Unit 6 - Servlets</a><nav>");
        out.println("<a href=\"" + ctx + "/\">Practicals</a>");
        if (user != null) {
            out.println("<span>Hi, " + esc(user) + "</span><a href=\"" + ctx + "/s07/logout\">Logout</a>");
        } else {
            out.println("<a href=\"" + ctx + "/s07/login\">Login</a>");
        }
        out.println("</nav></header><main>");
        String flash = session == null ? null : (String) session.getAttribute("flash");
        if (flash != null) {
            out.println("<div class=\"msg " + session.getAttribute("flashType") + "\">" + esc(flash) + "</div>");
            session.removeAttribute("flash");
            session.removeAttribute("flashType");
        }
        out.println(body);
        out.println("</main><footer>Advanced Java Technology - Unit 6 practicals &middot; sandeeprsuthar</footer></body></html>");
    }

    /** Stores a one-time message shown on the next page (used after redirects). */
    public static void flash(HttpServletRequest req, String message, String type) {
        req.getSession().setAttribute("flash", message);
        req.getSession().setAttribute("flashType", type);
    }

    /** HTML-escapes user data before it is written into a page (prevents XSS). */
    public static String esc(Object value) {
        if (value == null) return "";
        String s = value.toString();
        StringBuilder sb = new StringBuilder(s.length() + 16);
        for (char c : s.toCharArray()) {
            switch (c) {
                case '<': sb.append("&lt;"); break;
                case '>': sb.append("&gt;"); break;
                case '&': sb.append("&amp;"); break;
                case '"': sb.append("&quot;"); break;
                case '\'': sb.append("&#39;"); break;
                default: sb.append(c);
            }
        }
        return sb.toString();
    }

    /** Builds a table row from cells (each cell is escaped). */
    public static String row(Object... cells) {
        StringBuilder sb = new StringBuilder("<tr>");
        for (Object c : cells) sb.append("<td>").append(esc(c)).append("</td>");
        return sb.append("</tr>").toString();
    }

    public static String rowRaw(String... cells) {
        StringBuilder sb = new StringBuilder("<tr>");
        for (String c : cells) sb.append("<td>").append(c).append("</td>");
        return sb.append("</tr>").toString();
    }
}
