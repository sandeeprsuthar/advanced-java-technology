package com.sandeeprsuthar.ajt.unit6.filter;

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
 * S14 - Filter 3: authentication for protected URLs (see <filter-mapping> in web.xml):
 * /s07/secure/*, /s14/admin/*, /s15/*, /s16/checkout and /s16/orders.
 *
 * One filter protects many pages - no servlet has to repeat the "is the user logged in?" check.
 * It also stops the browser caching protected pages, so Back after logout shows nothing.
 *
 * @author sandeeprsuthar
 */
public class AuthenticationFilter extends HttpFilter {

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain chain) throws IOException, ServletException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            String target = req.getRequestURI().substring(req.getContextPath().length())
                    + (req.getQueryString() == null ? "" : "?" + req.getQueryString());
            resp.sendRedirect(req.getContextPath() + "/s07/login?next=" + URLEncoder.encode(target, StandardCharsets.UTF_8));
            return;                                                // do NOT call chain.doFilter: the request stops here
        }
        resp.setHeader("Cache-Control", "no-store");
        chain.doFilter(req, resp);
    }
}
