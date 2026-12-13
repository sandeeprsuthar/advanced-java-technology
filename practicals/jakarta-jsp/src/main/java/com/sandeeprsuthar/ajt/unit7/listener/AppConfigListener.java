package com.sandeeprsuthar.ajt.unit7.listener;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Loads db.properties once at start-up and stores it in APPLICATION scope as "db",
 * so JSP pages can read ${applicationScope.db['db.url']} for <sql:setDataSource> (J11).
 * The password is kept on the server; it is never written into a page.
 *
 * @author sandeeprsuthar
 */
@WebListener
public class AppConfigListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        Properties p = new Properties();
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) p.load(in);
        } catch (IOException e) {
            sce.getServletContext().log("Could not read db.properties", e);
        }
        Map<String, String> db = new HashMap<>();
        for (String k : p.stringPropertyNames()) db.put(k, p.getProperty(k));
        sce.getServletContext().setAttribute("db", db);
        sce.getServletContext().setAttribute("appName", "AJT Unit 7 - JSP & JSTL");
    }
}
