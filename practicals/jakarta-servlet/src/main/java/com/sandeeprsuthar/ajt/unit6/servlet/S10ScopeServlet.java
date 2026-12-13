package com.sandeeprsuthar.ajt.unit6.servlet;

import com.sandeeprsuthar.ajt.unit6.model.CounterBean;
import com.sandeeprsuthar.ajt.unit6.util.Html;
import jakarta.servlet.ServletContext;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * S10 - Intermediate: variable scopes using a JavaBean (CounterBean).
 *
 *   Scope        Object            Lives until                 Shared with
 *   request      HttpServletRequest the response is sent        this request only (and forwards)
 *   session      HttpSession        logout / timeout            one user (one browser)
 *   application  ServletContext     the app is stopped          EVERY user
 *
 * Refresh this page, then open it in a second browser (or a private window):
 * request resets every time, session is per browser, application is shared by all.
 *
 * @author sandeeprsuthar
 */
@WebServlet("/s10/scopes")
public class S10ScopeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // request scope: a new bean every time
        CounterBean reqBean = new CounterBean("request");
        req.setAttribute("counter", reqBean);
        reqBean.increment();

        // session scope: one bean per user
        HttpSession session = req.getSession();
        CounterBean sesBean = (CounterBean) session.getAttribute("counter");
        if (sesBean == null) { sesBean = new CounterBean("session"); session.setAttribute("counter", sesBean); }
        sesBean.increment();

        // application scope: one bean for everybody (synchronized so two first visitors cannot create two)
        ServletContext app = getServletContext();
        CounterBean appBean;
        synchronized (app) {
            appBean = (CounterBean) app.getAttribute("counter");
            if (appBean == null) { appBean = new CounterBean("application"); app.setAttribute("counter", appBean); }
        }
        appBean.increment();

        String body = "<div class='card'><h1>S10 - Request, session and application scope</h1>"
                + "<table><tr><th>Scope</th><th>Stored with</th><th>Count</th><th>Meaning</th></tr>"
                + Html.rowRaw("request", "<code>request.setAttribute()</code>", "<b>" + reqBean.getCount() + "</b>", "always 1 - a new bean for every request")
                + Html.rowRaw("session", "<code>session.setAttribute()</code>", "<b>" + sesBean.getCount() + "</b>", "your visits in this browser session")
                + Html.rowRaw("application", "<code>servletContext.setAttribute()</code>", "<b>" + appBean.getCount() + "</b>", "visits by everyone since the app started")
                + "</table><p class='muted'>Session id: " + Html.esc(session.getId()) + "</p>"
                + "<p>Real-world uses: <b>request</b> - search results passed to a view; <b>session</b> - logged-in user, cart; "
                + "<b>application</b> - site-wide settings, visitor counter, cached product categories.</p></div>";
        Html.page(req, resp, "S10 Scopes", body);
    }
}
