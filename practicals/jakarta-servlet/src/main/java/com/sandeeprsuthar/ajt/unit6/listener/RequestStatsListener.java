package com.sandeeprsuthar.ajt.unit6.listener;

import jakarta.servlet.ServletRequestEvent;
import jakarta.servlet.ServletRequestListener;
import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpServletRequest;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * S13 - ServletRequestListener: called at the start and end of EVERY request.
 * Counts requests and logs slow ones (over 500 ms) - basic performance monitoring.
 *
 * @author sandeeprsuthar
 */
@WebListener
public class RequestStatsListener implements ServletRequestListener {

    @Override
    public void requestInitialized(ServletRequestEvent sre) {
        sre.getServletRequest().setAttribute("startNanos", System.nanoTime());
        AtomicInteger total = (AtomicInteger) sre.getServletContext().getAttribute("totalRequests");
        if (total != null) total.incrementAndGet();
    }

    @Override
    public void requestDestroyed(ServletRequestEvent sre) {
        Object start = sre.getServletRequest().getAttribute("startNanos");
        if (start == null) return;
        long ms = (System.nanoTime() - (Long) start) / 1_000_000;
        if (ms > 500 && sre.getServletRequest() instanceof HttpServletRequest) {
            AppEvents.add(sre.getServletContext(), "SLOW request: " + ((HttpServletRequest) sre.getServletRequest()).getRequestURI() + " took " + ms + " ms");
        }
    }
}
