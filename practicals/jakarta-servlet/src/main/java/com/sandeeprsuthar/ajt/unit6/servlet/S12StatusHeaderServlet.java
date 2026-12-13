package com.sandeeprsuthar.ajt.unit6.servlet;

import com.sandeeprsuthar.ajt.unit6.dao.StudentDAO;
import com.sandeeprsuthar.ajt.unit6.model.Student;
import com.sandeeprsuthar.ajt.unit6.util.Html;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * S12 - Advanced: status codes, errors and response headers.
 *
 *   /s12/status?code=404     sendError(code, msg) -> the container shows the error page from web.xml
 *   /s12/crash               an uncaught exception -> <exception-type> error page (500)
 *   /s12/download            Content-Type text/csv + Content-Disposition: attachment -> file download
 *   /s12/countdown?n=5       Refresh header -> the page reloads itself every second
 *   /s12/maintenance         503 Service Unavailable + Retry-After header
 *   /s12/nocache             Cache-Control / Pragma / Expires: never cache (bank pages)
 *
 * @author sandeeprsuthar
 */
@WebServlet({"/s12/status", "/s12/crash", "/s12/download", "/s12/countdown", "/s12/maintenance", "/s12/nocache"})
public class S12StatusHeaderServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        switch (req.getServletPath()) {
            case "/s12/crash":
                throw new IllegalStateException("Simulated bug: division by zero in fee calculation");
            case "/s12/download": download(req, resp); return;
            case "/s12/countdown": countdown(req, resp); return;
            case "/s12/maintenance":
                resp.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);          // 503
                resp.setHeader("Retry-After", "120");                                 // seconds
                Html.page(req, resp, "Maintenance", "<div class='card'><h1>503 - Under maintenance</h1><p>Results are being uploaded. "
                        + "Please try again in 2 minutes.</p><p class='muted'>Sent with status 503 and header Retry-After: 120, "
                        + "so search engines and clients know it is temporary.</p></div>");
                return;
            case "/s12/nocache":
                resp.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
                resp.setHeader("Pragma", "no-cache");
                resp.setDateHeader("Expires", 0);
                resp.setHeader("X-Content-Type-Options", "nosniff");
                resp.setHeader("X-Frame-Options", "DENY");
                Html.page(req, resp, "No cache", "<div class='card'><h1>Account balance: Rs. 12,450.00</h1><p>This page sent headers telling the browser "
                        + "never to store it, so the Back button after logout cannot show it. Open developer tools &gt; Network to see them.</p></div>");
                return;
            default: status(req, resp);
        }
    }

    private void status(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String code = req.getParameter("code");
        if (code != null) {
            int c = Integer.parseInt(code);
            switch (c) {
                case 400: resp.sendError(c, "Bad request: enrollment number is missing"); return;
                case 401: resp.setHeader("WWW-Authenticate", "Basic realm=\"AJT\""); resp.sendError(c, "Please log in"); return;
                case 403: resp.sendError(c, "Only the exam cell can publish results"); return;
                case 404: resp.sendError(c, "No student with enrollment 99XX999"); return;
                case 405: resp.sendError(c, "Use POST to submit the form"); return;
                default: resp.sendError(c);
                return;
            }
        }
        String ctx = req.getContextPath() + "/s12/";
        Html.page(req, resp, "S12 Status and headers", "<div class='card'><h1>S12 - Status codes, errors and response headers</h1>"
                + "<h2>Status codes (each shows the custom error page from web.xml)</h2><p>"
                + link(ctx + "status?code=400", "400 Bad Request") + link(ctx + "status?code=401", "401 Unauthorized")
                + link(ctx + "status?code=403", "403 Forbidden") + link(ctx + "status?code=404", "404 Not Found")
                + link(ctx + "status?code=405", "405 Method Not Allowed") + link(ctx + "crash", "500 (uncaught exception)") + "</p>"
                + "<h2>Response headers</h2><p>" + link(ctx + "download", "Download students as CSV")
                + link(ctx + "countdown?n=5", "Auto-refresh countdown") + link(ctx + "maintenance", "503 + Retry-After")
                + link(ctx + "nocache", "No-cache bank page") + "</p>"
                + "<table><tr><th>Range</th><th>Meaning</th><th>Examples</th></tr>"
                + Html.row("1xx", "Information", "100 Continue") + Html.row("2xx", "Success", "200 OK, 201 Created, 204 No Content")
                + Html.row("3xx", "Redirection", "301 Moved Permanently, 302 Found, 304 Not Modified")
                + Html.row("4xx", "Client error", "400, 401, 403, 404, 405, 429 Too Many Requests")
                + Html.row("5xx", "Server error", "500 Internal Server Error, 503 Service Unavailable") + "</table></div>");
    }

    private void download(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            resp.setContentType("text/csv;charset=UTF-8");
            resp.setHeader("Content-Disposition", "attachment; filename=\"students-" + LocalDate.now() + ".csv\"");
            PrintWriter out = resp.getWriter();
            out.println("Enrollment,Name,Email,Branch,Semester,Skills");
            for (Student s : new StudentDAO().findAll()) {
                out.println(String.join(",", s.getEnrollment(), csv(s.getFullName()), s.getEmail(), s.getBranch(),
                        String.valueOf(s.getSemester()), csv(s.getSkills())));
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private void countdown(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int n;
        try { n = Integer.parseInt(req.getParameter("n")); } catch (Exception e) { n = 5; }
        if (n > 0) resp.setHeader("Refresh", "1; URL=" + req.getContextPath() + "/s12/countdown?n=" + (n - 1));
        Html.page(req, resp, "Countdown", "<div class='card' style='text-align:center'><h1 style='font-size:64px'>"
                + (n > 0 ? n : "Exam started!") + "</h1><p class='muted'>Header sent: <code>Refresh: 1; URL=...?n=" + (n - 1)
                + "</code> - like an online exam countdown or a payment page that redirects after a few seconds.</p></div>");
    }

    private static String csv(String v) { return v == null ? "" : "\"" + v.replace("\"", "\"\"") + "\""; }
    private static String link(String href, String text) { return "<a class='btn small' href='" + href + "'>" + text + "</a> "; }
}
