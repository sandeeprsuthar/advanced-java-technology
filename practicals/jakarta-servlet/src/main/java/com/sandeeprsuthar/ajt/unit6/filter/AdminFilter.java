package com.sandeeprsuthar.ajt.unit6.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * S14 - Filter 4: authorisation. Runs AFTER AuthenticationFilter (order in web.xml),
 * so a user is already known; only role ADMIN may continue to /s14/admin/*.
 *
 * Authentication = who are you?   Authorisation = what may you do?
 *
 * @author sandeeprsuthar
 */
public class AdminFilter extends HttpFilter {

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain chain) throws IOException, ServletException {
        Object role = req.getSession().getAttribute("role");
        if (!"ADMIN".equals(role)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Admin area: your role is " + role);
            return;
        }
        chain.doFilter(req, resp);
    }
}
