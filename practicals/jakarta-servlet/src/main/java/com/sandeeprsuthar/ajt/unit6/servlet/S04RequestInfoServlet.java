package com.sandeeprsuthar.ajt.unit6.servlet;

import com.sandeeprsuthar.ajt.unit6.util.Html;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.Map;

/**
 * S04 - Basic: everything the HttpServletRequest tells you.
 * Real-world use: "What is my browser / IP" pages, logging, analytics, device detection.
 *
 * Try: /s04/request-info/extra/path?city=Nadiad&skill=Java&skill=SQL
 *
 * @author sandeeprsuthar
 */
@WebServlet("/s04/request-info/*")
public class S04RequestInfoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        StringBuilder urlParts = new StringBuilder()
                .append(Html.row("Method", req.getMethod()))
                .append(Html.row("Request URL", req.getRequestURL()))
                .append(Html.row("Request URI", req.getRequestURI()))
                .append(Html.row("Context path", req.getContextPath()))
                .append(Html.row("Servlet path", req.getServletPath()))
                .append(Html.row("Path info", req.getPathInfo()))
                .append(Html.row("Query string", req.getQueryString()))
                .append(Html.row("Protocol / scheme", req.getProtocol() + " / " + req.getScheme()))
                .append(Html.row("Server name : port", req.getServerName() + " : " + req.getServerPort()))
                .append(Html.row("Client IP (remote address)", req.getRemoteAddr()))
                .append(Html.row("Preferred locale", req.getLocale()))
                .append(Html.row("Secure (HTTPS)?", req.isSecure()));

        StringBuilder params = new StringBuilder();
        for (Map.Entry<String, String[]> e : req.getParameterMap().entrySet()) {
            params.append(Html.row(e.getKey(), Arrays.toString(e.getValue()) + (e.getValue().length > 1 ? "  (multi-valued: use getParameterValues)" : "")));
        }

        StringBuilder headers = new StringBuilder();
        for (String h : Collections.list(req.getHeaderNames())) headers.append(Html.row(h, req.getHeader(h)));

        String ua = req.getHeader("User-Agent") == null ? "" : req.getHeader("User-Agent");
        String browser = ua.contains("Edg/") ? "Microsoft Edge" : ua.contains("Chrome/") ? "Google Chrome"
                : ua.contains("Firefox/") ? "Mozilla Firefox" : ua.contains("Safari/") ? "Safari" : ua.contains("curl") ? "curl" : "Unknown";
        String device = ua.contains("Mobile") || ua.contains("Android") || ua.contains("iPhone") ? "Mobile" : "Desktop";

        String body = "<div class='card'><h1>S04 - Request information</h1>"
                + "<div class='msg info'>You are using <b>" + browser + "</b> on a <b>" + device + "</b> from IP <b>" + Html.esc(req.getRemoteAddr()) + "</b></div>"
                + "<p><a href='" + req.getContextPath() + "/s04/request-info/extra/path?city=Nadiad&amp;skill=Java&amp;skill=SQL'>Try with path info and parameters</a></p>"
                + "<h2>URL parts</h2><table>" + urlParts + "</table>"
                + "<h2>Parameters</h2><table>" + (params.length() == 0 ? "<tr><td>none</td></tr>" : params.toString()) + "</table>"
                + "<h2>Headers sent by your browser</h2><table>" + headers + "</table></div>";
        Html.page(req, resp, "S04 Request info", body);
    }
}
