package com.sandeeprsuthar.ajt.unit6.listener;

import jakarta.servlet.ServletContext;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * S13 - Keeps the last 25 listener events in application scope so a page can show them.
 *
 * @author sandeeprsuthar
 */
public final class AppEvents {

    private static final String KEY = "appEvents";
    private static final DateTimeFormatter F = DateTimeFormatter.ofPattern("HH:mm:ss");

    private AppEvents() { }

    @SuppressWarnings("unchecked")
    public static void add(ServletContext ctx, String event) {
        synchronized (ctx) {
            Deque<String> d = (Deque<String>) ctx.getAttribute(KEY);
            if (d == null) { d = new ArrayDeque<>(); ctx.setAttribute(KEY, d); }
            d.addFirst(LocalTime.now().format(F) + "  " + event);
            while (d.size() > 25) d.removeLast();
        }
    }

    @SuppressWarnings("unchecked")
    public static List<String> list(ServletContext ctx) {
        synchronized (ctx) {
            Deque<String> d = (Deque<String>) ctx.getAttribute(KEY);
            return d == null ? new ArrayList<>() : new ArrayList<>(d);
        }
    }
}
