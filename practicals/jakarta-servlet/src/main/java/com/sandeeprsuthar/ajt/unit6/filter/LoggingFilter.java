package com.sandeeprsuthar.ajt.unit6.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.UUID;

/**
 * S14 - Filter 2 (all URLs): request logging.
 *   BEFORE the servlet: give the request an id (sent back as X-Request-Id header)
 *   AFTER the servlet : log method, URI, status, user and time taken
 *
 * Code before chain.doFilter() runs on the way IN, code after it runs on the way OUT.
 *
 * @author sandeeprsuthar
 */
public class LoggingFilter extends HttpFilter {

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain chain) throws IOException, ServletException {
        String id = UUID.randomUUID().toString().substring(0, 8);
        long start = System.currentTimeMillis();
        resp.setHeader("X-Request-Id", id);                       // headers must be set before the body is written

        chain.doFilter(req, resp);

        HttpSession s = req.getSession(false);
        Object user = s == null ? null : s.getAttribute("enrollment");
        if (!req.getRequestURI().contains("/css/")) {
            getServletContext().log(String.format("[S14] %s %s %s -> %d (%d ms) user=%s", id, req.getMethod(),
                    req.getRequestURI(), resp.getStatus(), System.currentTimeMillis() - start, user == null ? "guest" : user));
        }
    }
}
