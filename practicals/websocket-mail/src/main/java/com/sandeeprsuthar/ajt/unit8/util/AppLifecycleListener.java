package com.sandeeprsuthar.ajt.unit8.util;

import com.sandeeprsuthar.ajt.unit8.mail.MailService;
import com.sandeeprsuthar.ajt.unit8.websocket.LiveScoreEndpoint;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/**
 * Starts the mail service when the app starts, and stops background threads (live score timer,
 * mail sender pool) when it stops, so Tomcat can undeploy the app cleanly.
 *
 * @author sandeeprsuthar
 */
@WebListener
public class AppLifecycleListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent e) {
        MailService mail = MailService.get();
        e.getServletContext().setAttribute("mailMode", mail.getMode());
        e.getServletContext().log("AJT Unit 8 started. Mail mode = " + mail.getMode());
    }

    @Override
    public void contextDestroyed(ServletContextEvent e) {
        LiveScoreEndpoint.shutdown();
        MailService.get().shutdown();
    }
}
