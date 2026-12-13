package com.sandeeprsuthar.ajt.unit6.servlet;

import com.sandeeprsuthar.ajt.unit6.util.Html;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * S02 - Basic: the servlet life cycle.
 *
 *   1. Loading + instantiation : the container creates ONE object of the class
 *   2. init(ServletConfig)     : called ONCE, before the first request (here at start-up: loadOnStartup = 1)
 *   3. service() -> doGet()... : called for EVERY request, each on its own thread
 *   4. destroy()               : called ONCE, when the app is stopped or redeployed
 *
 * Because one object serves many threads, instance fields are shared:
 * use AtomicInteger (or synchronized) for counters, never a plain int.
 *
 * @author sandeeprsuthar
 */
@WebServlet(urlPatterns = "/s02/lifecycle", loadOnStartup = 1)
public class S02LifecycleServlet extends HttpServlet {

    private static final DateTimeFormatter F = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm:ss");
    private final List<String> events = Collections.synchronizedList(new ArrayList<>());
    private final AtomicInteger requests = new AtomicInteger();
    private String initTime;

    public S02LifecycleServlet() {
        events.add(now() + "  constructor - container created the object");
    }

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);                                   // keep the ServletConfig
        initTime = now();
        events.add(initTime + "  init() - called once (loadOnStartup = 1, so at deployment)");
        log("S02 init() called");
    }

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int n = requests.incrementAndGet();
        if (n <= 5) events.add(now() + "  service() - request #" + n + " on thread " + Thread.currentThread().getName());
        super.service(req, resp);                             // dispatches to doGet / doPost ...
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        StringBuilder log = new StringBuilder();
        synchronized (events) { for (String e : events) log.append(Html.esc(e)).append('\n'); }

        String body = "<div class='card'><h1>S02 - Servlet life cycle</h1>"
                + "<table>"
                + Html.row("Servlet object (identity hash)", Integer.toHexString(System.identityHashCode(this)) + " - the same on every refresh")
                + Html.row("init() ran at", initTime)
                + Html.row("Requests served by this object", requests.get())
                + Html.row("This request's thread", Thread.currentThread().getName() + " - may change on refresh")
                + "</table>"
                + "<h2>Events</h2><pre>" + log + "</pre>"
                + "<p class='muted'>Refresh a few times: the object stays the same, the counter grows, threads vary. "
                + "Stop or redeploy the app and check the server log for <code>S02 destroy()</code>.</p>"
                + "<pre>Container: load class -> new S02LifecycleServlet() -> init() -> service() x N -> destroy() -> garbage collected</pre></div>";
        Html.page(req, resp, "S02 Life cycle", body);
    }

    @Override
    public void destroy() {
        log("S02 destroy() called after " + requests.get() + " requests - release resources here");
    }

    private static String now() { return LocalDateTime.now().format(F); }
}
