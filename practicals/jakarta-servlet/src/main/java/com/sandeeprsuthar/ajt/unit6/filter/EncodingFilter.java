package com.sandeeprsuthar.ajt.unit6.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;

import java.io.IOException;

/**
 * S14 - Filter 1 (all URLs): decodes every request body as UTF-8 so Gujarati and Hindi
 * text, or names with accents, submitted in forms are never garbled. (Text responses set
 * their own charset in setContentType("text/html;charset=UTF-8"); binary downloads such as
 * images must not get a charset, so the response is left alone.) The encoding comes from an
 * <init-param> in web.xml (FilterConfig).
 *
 * Implements the classic Filter interface: init() -> doFilter() for each request -> destroy().
 *
 * @author sandeeprsuthar
 */
public class EncodingFilter implements Filter {

    private String encoding = "UTF-8";

    @Override
    public void init(FilterConfig config) {
        if (config.getInitParameter("encoding") != null) encoding = config.getInitParameter("encoding");
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain) throws IOException, ServletException {
        if (req.getCharacterEncoding() == null) req.setCharacterEncoding(encoding);
        chain.doFilter(req, resp);                     // continue to the next filter / servlet
    }
}
