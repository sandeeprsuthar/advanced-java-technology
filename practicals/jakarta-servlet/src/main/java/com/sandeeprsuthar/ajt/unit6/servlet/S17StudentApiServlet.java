package com.sandeeprsuthar.ajt.unit6.servlet;

import com.sandeeprsuthar.ajt.unit6.dao.StudentDAO;
import com.sandeeprsuthar.ajt.unit6.model.Student;
import com.sandeeprsuthar.ajt.unit6.util.Json;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * S17 - Real world: a small JSON REST API (the kind a mobile app or React front end calls).
 *
 *   GET /api/students              200 + JSON array   (optional ?branch=IT)
 *   GET /api/students/5            200 + JSON object, or 404 + error JSON
 *   GET /api/students/abc          400 + error JSON
 *   any other method               405 + Allow header
 *
 * Response headers: Content-Type application/json, CORS (Access-Control-Allow-Origin),
 * and the rate-limit headers added by RateLimitFilter.
 * Passwords and mobile numbers are never included in the output.
 *
 * @author sandeeprsuthar
 */
@WebServlet("/api/students/*")
public class S17StudentApiServlet extends HttpServlet {

    private final StudentDAO dao = new StudentDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        resp.setHeader("Access-Control-Allow-Origin", "*");
        String path = req.getPathInfo();
        try {
            if (path == null || path.equals("/")) {
                String branch = req.getParameter("branch");
                List<Object> out = new ArrayList<>();
                for (Student s : dao.findAll()) if (branch == null || branch.equalsIgnoreCase(s.getBranch())) out.add(s.toMap());
                Map<String, Object> body = new LinkedHashMap<>();
                body.put("count", out.size());
                body.put("students", out);
                resp.getWriter().write(Json.write(body));
                return;
            }
            int id;
            try {
                id = Integer.parseInt(path.substring(1));
            } catch (NumberFormatException e) {
                error(resp, 400, "Id must be a number");
                return;
            }
            Student s = dao.findById(id);
            if (s == null) { error(resp, 404, "No student with id " + id); return; }
            resp.getWriter().write(Json.write(s.toMap()));
        } catch (SQLException e) {
            error(resp, 500, "Database error");
            log("API database error", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException { notAllowed(resp); }
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException { notAllowed(resp); }
    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException { notAllowed(resp); }

    private void notAllowed(HttpServletResponse resp) throws IOException {
        resp.setHeader("Allow", "GET");
        error(resp, 405, "This API is read-only; use GET");
    }

    private void error(HttpServletResponse resp, int status, String message) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json;charset=UTF-8");
        Map<String, Object> e = new LinkedHashMap<>();
        e.put("status", status);
        e.put("error", message);
        resp.getWriter().write(Json.write(e));
    }
}
