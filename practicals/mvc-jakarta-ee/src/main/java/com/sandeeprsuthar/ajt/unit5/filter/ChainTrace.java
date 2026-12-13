package com.sandeeprsuthar.ajt.unit5.filter;

import jakarta.servlet.ServletRequest;

import java.util.ArrayList;
import java.util.List;

/**
 * P07 - Records which links of the filter chain a request passed through,
 * so the page can display the chain.
 *
 * @author sandeeprsuthar
 */
public final class ChainTrace {

    private ChainTrace() { }

    @SuppressWarnings("unchecked")
    public static void add(ServletRequest req, String step) {
        List<String> trace = (List<String>) req.getAttribute("chainTrace");
        if (trace == null) {
            trace = new ArrayList<>();
            req.setAttribute("chainTrace", trace);
        }
        trace.add(step);
    }
}
