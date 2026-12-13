package com.sandeeprsuthar.ajt.unit5.controller;

import com.sandeeprsuthar.ajt.unit5.dao.WallDAO;
import com.sandeeprsuthar.ajt.unit5.pattern.SanitizingRequestWrapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

/**
 * P06 - Comment wall. This servlet is ordinary code: it simply calls getParameter().
 * Because SanitizeFilter wrapped the request, the values it receives are already clean.
 *
 * @author sandeeprsuthar
 */
@WebServlet("/p06/wall")
public class WallController extends HttpServlet {

    private final WallDAO dao = new WallDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("posts", dao.latest(20));
        } catch (SQLException e) {
            req.setAttribute("error", "Database error: " + e.getMessage());
        }
        req.setAttribute("wrapperClass", req.getClass().getSimpleName());
        req.getRequestDispatcher("/WEB-INF/views/p06-wall.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String author = req.getParameter("author");          // already sanitised by the decorator
        String message = req.getParameter("message");
        if (author == null || author.isEmpty() || message == null || message.isEmpty()) {
            req.getSession().setAttribute("flash", "Name and message are required");
            req.getSession().setAttribute("flashType", "err");
        } else {
            try {
                dao.add(author, message);
                SanitizingRequestWrapper w = findWrapper(req);
                String raw = w == null ? message : w.getRawParameter("message");
                req.getSession().setAttribute("flash", raw.equals(message)
                        ? "Posted. Your text needed no cleaning."
                        : "Posted. The decorator cleaned your input before the servlet saw it.");
                req.getSession().setAttribute("flashType", "ok");
            } catch (SQLException e) {
                throw new ServletException(e);
            }
        }
        resp.sendRedirect(req.getContextPath() + "/p06/wall");
    }

    /** Walks through the wrapper layers to find our decorator (used only to compare raw vs clean). */
    private SanitizingRequestWrapper findWrapper(ServletRequest r) {
        while (r instanceof HttpServletRequestWrapper) {
            if (r instanceof SanitizingRequestWrapper) return (SanitizingRequestWrapper) r;
            r = ((HttpServletRequestWrapper) r).getRequest();
        }
        return null;
    }
}
