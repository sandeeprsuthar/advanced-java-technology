package com.sandeeprsuthar.ajt.unit5.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * P07 - Link 1 of the CHAIN OF RESPONSIBILITY: log every request and its duration.
 * It never stops the request; it always calls chain.doFilter() (the next link).
 *
 * @author sandeeprsuthar
 */
public class RequestLogFilter extends HttpFilter {

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        long start = System.currentTimeMillis();
        ChainTrace.add(req, "1. RequestLogFilter: " + req.getMethod() + " " + req.getRequestURI() + " - passed on");
        chain.doFilter(req, resp);                                   // hand over to the next link
        getServletContext().log("[P07] " + req.getMethod() + " " + req.getRequestURI() + " -> "
                + resp.getStatus() + " in " + (System.currentTimeMillis() - start) + " ms");
    }
}
