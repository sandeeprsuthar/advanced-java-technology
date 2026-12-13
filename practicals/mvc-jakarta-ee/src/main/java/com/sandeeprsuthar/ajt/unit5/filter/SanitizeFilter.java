package com.sandeeprsuthar.ajt.unit5.filter;

import com.sandeeprsuthar.ajt.unit5.pattern.SanitizingRequestWrapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * P06 / P08 - Wraps (decorates) every request so all form input is cleaned.
 * Mapped in web.xml to /p06/* and /p08/*.
 *
 * @author sandeeprsuthar
 */
public class SanitizeFilter extends HttpFilter {

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        req.setCharacterEncoding("UTF-8");
        chain.doFilter(new SanitizingRequestWrapper(req), resp);     // pass the DECORATED request on
    }
}
