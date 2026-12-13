package com.sandeeprsuthar.ajt.unit5.filter;

import com.sandeeprsuthar.ajt.unit5.pattern.CapturingResponseWrapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * P06 - Decorates the RESPONSE of /p06/* pages without touching the JSP:
 *   1. masks blocked words (a simple profanity filter)
 *   2. adds a banner with the time taken to build the page
 *   3. adds an X-Render-Time-Ms response header and the correct Content-Length
 *
 * @author sandeeprsuthar
 */
public class ResponseDecoratorFilter extends HttpFilter {

    private static final String[] BLOCKED = {"stupid", "idiot", "useless"};

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        long start = System.nanoTime();
        CapturingResponseWrapper wrapper = new CapturingResponseWrapper(resp);

        chain.doFilter(req, wrapper);                     // servlet + JSP write into the wrapper

        String html = wrapper.getCapturedText();
        if (resp.getContentType() != null && resp.getContentType().startsWith("text/html")) {
            for (String w : BLOCKED) html = html.replaceAll("(?i)\\b" + w + "\\b", "*".repeat(w.length()));
            long ms = (System.nanoTime() - start) / 1_000_000;
            String banner = "<div class=\"msg info\">Decorated by ResponseDecoratorFilter: page built in "
                    + ms + " ms, blocked words masked.</div>";
            html = html.replace("</main>", banner + "</main>");
            resp.setHeader("X-Render-Time-Ms", String.valueOf(ms));
        }
        byte[] out = html.getBytes(StandardCharsets.UTF_8);
        resp.setContentLength(out.length);
        resp.getOutputStream().write(out);
    }
}
