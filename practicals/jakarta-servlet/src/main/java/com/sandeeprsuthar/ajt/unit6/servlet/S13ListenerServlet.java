package com.sandeeprsuthar.ajt.unit6.servlet;

import com.sandeeprsuthar.ajt.unit6.listener.AppEvents;
import com.sandeeprsuthar.ajt.unit6.util.Html;
import jakarta.servlet.ServletContext;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * S13 - Shows what the three listeners collected.
 *   /s13/listeners          statistics and event log
 *   /s13/listeners?slow=1   a deliberately slow request (to trigger the slow-request log)
 *
 * @author sandeeprsuthar
 */
@WebServlet("/s13/listeners")
public class S13ListenerServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (req.getParameter("slow") != null) {
            try { Thread.sleep(700); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        }
        ServletContext ctx = getServletContext();
        StringBuilder events = new StringBuilder();
        for (String e : AppEvents.list(ctx)) events.append(Html.esc(e)).append('\n');

        String body = "<div class='card'><h1>S13 - Servlet events and listeners</h1><table>"
                + Html.row("Application started (ServletContextListener)", ctx.getAttribute("appStartedAt"))
                + Html.row("Database check at start-up", ctx.getAttribute("dbStatus"))
                + Html.row("Users online now (HttpSessionListener)", ctx.getAttribute("onlineUsers"))
                + Html.row("Requests since start (ServletRequestListener)", ctx.getAttribute("totalRequests"))
                + "</table><p><a class='btn small' href='?slow=1'>Make a slow request</a> "
                + "<a class='btn small' href='" + req.getContextPath() + "/s07/login'>Log in (attribute event)</a></p>"
                + "<h2>Latest events</h2><pre>" + events + "</pre>"
                + "<table><tr><th>Listener</th><th>Events</th><th>Real use</th></tr>"
                + Html.row("ServletContextListener", "app start / stop", "load config, open pools, start schedulers")
                + Html.row("HttpSessionListener", "session created / destroyed", "online users, clean temporary data")
                + Html.row("HttpSessionAttributeListener", "attribute added / removed / replaced", "audit logins, cart changes")
                + Html.row("ServletRequestListener", "request start / end", "timing, request counting")
                + Html.row("ServletContextAttributeListener", "application attribute changes", "react to settings changes")
                + "</table></div>";
        Html.page(req, resp, "S13 Listeners", body);
    }
}
