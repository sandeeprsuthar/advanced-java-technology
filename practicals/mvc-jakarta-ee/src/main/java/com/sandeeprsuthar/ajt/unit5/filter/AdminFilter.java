package com.sandeeprsuthar.ajt.unit5.filter;

import com.sandeeprsuthar.ajt.unit5.model.User;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * P07 - Link 3 of the chain (only for /p07/secure/admin/*): is the user an ADMIN?
 * A normal user is stopped here with 403 Forbidden.
 *
 * @author sandeeprsuthar
 */
public class AdminFilter extends HttpFilter {

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        User user = (User) req.getSession().getAttribute("user");
        if (user == null || !user.isAdmin()) {
            ChainTrace.add(req, "3. AdminFilter: role " + (user == null ? "none" : user.getRole()) + " - STOPPED with 403");
            req.setAttribute("reason", "Only ADMIN users can open this page.");
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            req.getRequestDispatcher("/WEB-INF/views/p07-forbidden.jsp").forward(req, resp);
            return;
        }
        ChainTrace.add(req, "3. AdminFilter: role ADMIN - passed on");
        chain.doFilter(req, resp);
    }
}
