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
import java.sql.SQLException;

/**
 * S14 - Lab experiment 8: a web application that demonstrates servlet filtering.
 *
 *   /s14/filters                   explains the filter chain (public)
 *   /s14/admin/registrations       Encoding -> Logging -> Authentication -> Admin -> this servlet
 *
 * @author sandeeprsuthar
 */
@WebServlet({"/s14/filters", "/s14/admin/registrations"})
public class S14FilterServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String ctx = req.getContextPath();
        if (req.getServletPath().startsWith("/s14/admin")) {
            try {
                StringBuilder rows = new StringBuilder();
                for (Student s : new StudentDAO().findAll()) rows.append(Html.row(s.getEnrollment(), s.getFullName(), s.getEmail(), s.getMobile(), s.getBranch()));
                Html.page(req, resp, "Admin", "<div class='card'><h1>Admin: all registrations</h1><div class='msg ok'>You passed Authentication AND Admin filters.</div>"
                        + "<table><tr><th>Enrollment</th><th>Name</th><th>Email</th><th>Mobile</th><th>Branch</th></tr>" + rows + "</table>"
                        + "<a class='btn' href='" + ctx + "/s12/download'>Export CSV</a></div>");
            } catch (SQLException e) {
                throw new ServletException(e);
            }
            return;
        }
        Html.page(req, resp, "S14 Filters", "<div class='card'><h1>S14 - Servlet filters</h1>"
                + "<p>This response carries an <code>X-Request-Id</code> header added by LoggingFilter; the server log has one line per request.</p>"
                + "<table><tr><th>Order</th><th>Filter</th><th>URL pattern</th><th>Job</th></tr>"
                + Html.row(1, "EncodingFilter", "/*", "UTF-8 decoding of form data (init-param)")
                + Html.row(2, "LoggingFilter", "/*", "request id, timing, status, user")
                + Html.row(3, "AuthenticationFilter", "/s07/secure/*, /s14/admin/*, /s15/*, /s16/checkout, /s16/orders", "redirect to login when not logged in")
                + Html.row(4, "AdminFilter", "/s14/admin/*", "403 unless role = ADMIN")
                + Html.row(5, "RateLimitFilter", "/api/*", "429 after 10 requests per minute per IP")
                + "</table><h2>Try it</h2><ol>"
                + "<li><a href='" + ctx + "/s14/admin/registrations'>Open the admin page</a> while logged out &rarr; AuthenticationFilter sends you to login</li>"
                + "<li>Log in as <b>22IT001 / Student@123</b> and open it again &rarr; AdminFilter answers 403</li>"
                + "<li>Log in as <b>ADMIN001 / Admin@123</b> &rarr; you reach the servlet</li>"
                + "<li>Open <a href='" + ctx + "/api/students'>/api/students</a> and refresh 11 times &rarr; 429 Too Many Requests</li></ol>"
                + "<pre>Request -> Encoding -> Logging -> Authentication -> Admin -> Servlet\nResponse <- Encoding <- Logging <- Authentication <- Admin <- Servlet</pre>"
                + "<p class='muted'>Filters are declared in web.xml because the order of &lt;filter-mapping&gt; elements is the order of the chain.</p></div>");
    }
}
