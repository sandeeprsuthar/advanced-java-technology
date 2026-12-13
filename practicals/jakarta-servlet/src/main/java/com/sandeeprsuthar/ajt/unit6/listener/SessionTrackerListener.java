package com.sandeeprsuthar.ajt.unit6.listener;

import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionAttributeListener;
import jakarta.servlet.http.HttpSessionBindingEvent;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * S13 - HttpSessionListener + HttpSessionAttributeListener.
 *   sessionCreated / sessionDestroyed  -> "users online" counter
 *   attributeAdded / attributeRemoved  -> notice logins and logouts (the "userName" attribute)
 *
 * @author sandeeprsuthar
 */
@WebListener
public class SessionTrackerListener implements HttpSessionListener, HttpSessionAttributeListener {

    @Override
    public void sessionCreated(HttpSessionEvent se) {
        AtomicInteger online = (AtomicInteger) se.getSession().getServletContext().getAttribute("onlineUsers");
        if (online != null) online.incrementAndGet();
        AppEvents.add(se.getSession().getServletContext(), "sessionCreated: " + shortId(se.getSession().getId()));
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        AtomicInteger online = (AtomicInteger) se.getSession().getServletContext().getAttribute("onlineUsers");
        if (online != null && online.get() > 0) online.decrementAndGet();
        AppEvents.add(se.getSession().getServletContext(), "sessionDestroyed: " + shortId(se.getSession().getId()) + " (logout or timeout)");
    }

    @Override
    public void attributeAdded(HttpSessionBindingEvent e) {
        if ("userName".equals(e.getName())) AppEvents.add(e.getSession().getServletContext(), "attributeAdded: " + e.getValue() + " logged in");
    }

    @Override
    public void attributeRemoved(HttpSessionBindingEvent e) {
        if ("userName".equals(e.getName())) AppEvents.add(e.getSession().getServletContext(), "attributeRemoved: " + e.getValue() + " logged out");
    }

    private static String shortId(String id) { return id.length() > 8 ? id.substring(0, 8) + "..." : id; }
}
