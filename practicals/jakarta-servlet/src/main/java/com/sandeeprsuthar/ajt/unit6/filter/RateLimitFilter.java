package com.sandeeprsuthar.ajt.unit6.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * S14 - Filter 5 (/api/*): rate limiting, as public APIs do to stop abuse.
 * Each client IP may make at most N requests per window (init-params in web.xml).
 * Extra requests get 429 Too Many Requests with a Retry-After header, and the API
 * servlet is never called.
 *
 * @author sandeeprsuthar
 */
public class RateLimitFilter extends HttpFilter {

    private int limit = 10;
    private long windowMs = 60_000;
    private final Map<String, long[]> clients = new ConcurrentHashMap<>();    // ip -> {windowStart, count}

    @Override
    public void init(FilterConfig config) throws ServletException {
        super.init(config);
        if (config.getInitParameter("limit") != null) limit = Integer.parseInt(config.getInitParameter("limit"));
        if (config.getInitParameter("windowSeconds") != null) windowMs = Long.parseLong(config.getInitParameter("windowSeconds")) * 1000;
    }

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain chain) throws IOException, ServletException {
        long now = System.currentTimeMillis();
        long[] w = clients.compute(req.getRemoteAddr(), (ip, old) -> {
            if (old == null || now - old[0] > windowMs) return new long[]{now, 1};
            old[1]++;
            return old;
        });

        resp.setHeader("X-RateLimit-Limit", String.valueOf(limit));
        resp.setHeader("X-RateLimit-Remaining", String.valueOf(Math.max(0, limit - w[1])));
        if (w[1] > limit) {
            long retry = Math.max(1, (windowMs - (now - w[0])) / 1000);
            resp.setStatus(429);
            resp.setHeader("Retry-After", String.valueOf(retry));
            resp.setContentType("application/json;charset=UTF-8");
            resp.getWriter().write("{\"error\":\"Too many requests\",\"retryAfterSeconds\":" + retry + "}");
            return;
        }
        chain.doFilter(req, resp);
    }
}
