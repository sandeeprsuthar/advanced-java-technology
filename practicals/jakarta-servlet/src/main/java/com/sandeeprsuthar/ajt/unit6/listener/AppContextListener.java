package com.sandeeprsuthar.ajt.unit6.listener;

import com.sandeeprsuthar.ajt.unit6.util.DBUtil;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.sql.Connection;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * S13 - ServletContextListener: runs code when the application STARTS and STOPS.
 * Real uses: load configuration, check the database, start/stop background jobs,
 * create a connection pool, warm a cache.
 *
 * @author sandeeprsuthar
 */
@WebListener
public class AppContextListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext ctx = sce.getServletContext();
        ctx.setAttribute("appStartedAt", LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm:ss a")));
        ctx.setAttribute("onlineUsers", new AtomicInteger());
        ctx.setAttribute("totalRequests", new AtomicInteger());

        String db;
        try (Connection con = DBUtil.getConnection()) {
            db = "connected to " + con.getMetaData().getDatabaseProductName() + " " + con.getMetaData().getDatabaseProductVersion();
        } catch (Exception e) {
            db = "NOT reachable - " + e.getMessage() + " (check db.properties / run setup.sql)";
        }
        ctx.setAttribute("dbStatus", db);
        AppEvents.add(ctx, "contextInitialized: application started, database " + db);
        ctx.log("[S13] Application started; database " + db);
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        sce.getServletContext().log("[S13] Application stopping after "
                + sce.getServletContext().getAttribute("totalRequests") + " requests - close pools and threads here");
    }
}
