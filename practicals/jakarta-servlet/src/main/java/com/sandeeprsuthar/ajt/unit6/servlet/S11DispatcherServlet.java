package com.sandeeprsuthar.ajt.unit6.servlet;

import com.sandeeprsuthar.ajt.unit6.util.Html;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;

/**
 * S11 - Intermediate: RequestDispatcher forward() vs include() vs sendRedirect().
 *
 *   forward(req, resp)   server-side; the browser URL does NOT change; request attributes survive;
 *                        the target servlet produces the whole response
 *   include(req, resp)   server-side; the target's output is inserted into ours (header/footer pieces)
 *   sendRedirect(url)    tells the BROWSER to make a NEW request (302); URL changes; attributes are lost
 *
 * Try: /s11/dispatch?mode=forward | include | redirect
 *
 * @author sandeeprsuthar
 */
@WebServlet({"/s11/dispatch", "/s11/target", "/s11/banner"})
public class S11DispatcherServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // During include(), getServletPath() still returns the ORIGINAL servlet's path;
        // the included path is available in the request attribute jakarta.servlet.include.servlet_path
        String included = (String) req.getAttribute(RequestDispatcher.INCLUDE_SERVLET_PATH);
        String path = included != null ? included : req.getServletPath();
        switch (path) {
            case "/s11/target": target(req, resp); return;
            case "/s11/banner": banner(req, resp); return;
            default: dispatch(req, resp);
        }
    }

    private void dispatch(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String mode = req.getParameter("mode") == null ? "" : req.getParameter("mode");
        req.setAttribute("orderId", "ORD-2026-1458");            // a request attribute to see what survives

        switch (mode) {
            case "forward": {
                RequestDispatcher rd = req.getRequestDispatcher("/s11/target");
                rd.forward(req, resp);                             // nothing may be written before this
                return;
            }
            case "redirect":
                resp.sendRedirect(req.getContextPath() + "/s11/target?via=redirect");
                return;
            case "include": {
                resp.setContentType("text/html;charset=UTF-8");
                PrintWriter out = resp.getWriter();
                out.println("<html><head><link rel='stylesheet' href='" + req.getContextPath() + "/css/style.css'></head><body><main>");
                req.getRequestDispatcher("/s11/banner?part=top").include(req, resp);     // piece 1
                out.println("<div class='card'><h1>S11 - include()</h1><p>This card was written by <b>/s11/dispatch</b>. "
                        + "The banners above and below were written by <b>/s11/banner</b> and included into this response.</p>"
                        + "<p><a href='" + req.getContextPath() + "/s11/dispatch'>Back</a></p></div>");
                req.getRequestDispatcher("/s11/banner?part=bottom").include(req, resp);  // piece 2
                out.println("</main></body></html>");
                return;
            }
            default:
                String ctx = req.getContextPath();
                Html.page(req, resp, "S11 Dispatcher", "<div class='card'><h1>S11 - forward, include and redirect</h1><ul>"
                        + "<li><a href='" + ctx + "/s11/dispatch?mode=forward'>forward()</a> - watch the address bar: it stays on /s11/dispatch</li>"
                        + "<li><a href='" + ctx + "/s11/dispatch?mode=include'>include()</a> - one page built by two servlets</li>"
                        + "<li><a href='" + ctx + "/s11/dispatch?mode=redirect'>sendRedirect()</a> - the address bar changes to /s11/target</li></ul>"
                        + "<table><tr><th></th><th>forward</th><th>include</th><th>sendRedirect</th></tr>"
                        + Html.row("Where it happens", "Server", "Server", "Browser makes a 2nd request")
                        + Html.row("Address bar changes", "No", "No", "Yes")
                        + Html.row("Request attributes kept", "Yes", "Yes", "No")
                        + Html.row("Can go to another site", "No", "No", "Yes")
                        + Html.row("Typical use", "Controller -> view (MVC)", "Common header/footer", "After a POST (PRG), after login/logout")
                        + "</table></div>");
        }
    }

    private void target(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Object orderId = req.getAttribute("orderId");
        String via = req.getParameter("via") != null ? "sendRedirect (a brand-new request)" : "forward";
        String body = "<div class='card'><h1>/s11/target</h1>"
                + "<table>" + Html.row("Reached by", via)
                + Html.row("Request attribute orderId", orderId == null ? "null - lost, because redirect starts a new request" : orderId + " - survived the forward")
                + Html.row("getRequestURI()", req.getRequestURI())
                + Html.row("Original URI (forward attribute)", req.getAttribute(RequestDispatcher.FORWARD_REQUEST_URI))
                + "</table><p><a href='" + req.getContextPath() + "/s11/dispatch'>Back</a></p></div>";
        Html.page(req, resp, "S11 Target", body);
    }

    private void banner(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // Included servlets share the response; they must not set status or headers
        String query = (String) req.getAttribute(RequestDispatcher.INCLUDE_QUERY_STRING);   // "part=top"
        String part = query != null && query.contains("part=top") ? "top" : "bottom";
        resp.getWriter().println("<div class='msg info'>[" + ("top".equals(part) ? "Header" : "Footer")
                + " included from /s11/banner &middot; orderId seen here: " + req.getAttribute("orderId") + "]</div>");
    }
}
