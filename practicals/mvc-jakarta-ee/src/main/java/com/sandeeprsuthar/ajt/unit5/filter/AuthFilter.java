package com.sandeeprsuthar.ajt.unit5.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * P07 / P08 - Link 2 of the chain: is the user logged in?
 * If not, this link HANDLES the request itself (redirect to login) and the chain stops.
 * If yes, it passes the request to the next link.
 *
 * @author sandeeprsuthar
 */
public class AuthFilter extends HttpFilter {

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        HttpSession session = req.getSession(false);
        boolean loggedIn = session != null && session.getAttribute("user") != null;

        if (!loggedIn) {
            String back = req.getRequestURI().substring(req.getContextPath().length())
                    + (req.getQueryString() == null ? "" : "?" + req.getQueryString());
            resp.sendRedirect(req.getContextPath() + "/p07/login?next=" + URLEncoder.encode(back, StandardCharsets.UTF_8));
            return;                                                      // chain STOPS here
        }
        ChainTrace.add(req, "2. AuthFilter: user is logged in - passed on");
        chain.doFilter(req, resp);
    }
}
