package com.sandeeprsuthar.ajt.unit6.servlet;

import com.sandeeprsuthar.ajt.unit6.util.Html;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * S09 - Intermediate: the other two session-tracking techniques.
 *
 * 1) HIDDEN FORM FIELDS - a 3-step internship application. Data from earlier steps
 *    is carried forward in <input type="hidden">; the server stores nothing.
 *    Works without cookies, but only through form submissions, and the user can edit it.
 *
 * 2) URL REWRITING - response.encodeURL(url) appends ;jsessionid=... to links when the
 *    browser does not accept cookies, so the session still works.
 *
 * Session tracking options: Cookies (S08) | HttpSession (S07) | Hidden fields | URL rewriting
 *
 * @author sandeeprsuthar
 */
@WebServlet("/s09/apply")
public class S09HiddenFieldUrlRewritingServlet extends HttpServlet {

    private static final String[] FIELDS = {"name", "email", "college", "cgpa", "domain", "why"};

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        render(req, resp, 1, null);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        int step = Integer.parseInt(req.getParameter("step"));
        String error = null;
        if (step == 1 && (blank(req, "name") || blank(req, "email"))) error = "Name and email are required";
        if (step == 2 && (blank(req, "college") || blank(req, "cgpa"))) error = "College and CGPA are required";
        if (step == 3 && blank(req, "domain")) error = "Choose a domain";
        render(req, resp, error == null ? step + 1 : step, error);
    }

    private void render(HttpServletRequest req, HttpServletResponse resp, int step, String error) throws IOException {
        String action = resp.encodeURL(req.getContextPath() + "/s09/apply");     // URL rewriting if needed
        StringBuilder hidden = new StringBuilder();
        StringBuilder b = new StringBuilder("<div class='card' style='max-width:720px;margin:auto'><h1>S09 - Internship application (step "
                + Math.min(step, 4) + " of 4)</h1>");
        if (error != null) b.append("<div class='msg err'>").append(error).append("</div>");

        // Carry every value entered so far as hidden fields, except those on the current step
        for (String f : FIELDS) {
            if (!onStep(f, step) && req.getParameter(f) != null) {
                hidden.append("<input type='hidden' name='").append(f).append("' value='").append(Html.esc(req.getParameter(f))).append("'>\n");
            }
        }

        if (step <= 3) {
            b.append("<form method='post' action='").append(action).append("'><input type='hidden' name='step' value='").append(step).append("'>");
            b.append(hidden);
            if (step == 1) b.append(input("Full name", "name", req)).append(input("Email", "email", req));
            if (step == 2) b.append(input("College", "college", req)).append(input("CGPA", "cgpa", req));
            if (step == 3) {
                b.append("<label>Domain</label><select name='domain'>");
                for (String d : new String[]{"Java Full Stack", "Data Science", "Cloud and DevOps", "Cyber Security"}) b.append("<option>").append(d).append("</option>");
                b.append("</select>").append(input("Why should we select you?", "why", req));
            }
            b.append("<button>").append(step == 3 ? "Review" : "Next").append(" &rarr;</button></form>");
            b.append("<h2>Hidden fields in this page's HTML (view source)</h2><pre>")
             .append(hidden.length() == 0 ? "(none yet)" : Html.esc(hidden.toString())).append("</pre>");
        } else {
            b.append("<div class='msg ok'>Application complete. Every value travelled through hidden fields - nothing was stored on the server.</div><table>");
            for (String f : FIELDS) b.append(Html.row(f, req.getParameter(f)));
            b.append("</table><a class='btn' href='").append(action).append("'>Start again</a>");
        }

        req.getSession();                                  // encodeURL only rewrites when a session exists
        String rewritten = resp.encodeURL(req.getContextPath() + "/s07/secure/dashboard");
        b.append("<h2>URL rewriting</h2><p><code>response.encodeURL(\"/s07/secure/dashboard\")</code> returned:<br><code>")
         .append(Html.esc(rewritten)).append("</code></p><p class='muted'>On the first visit the server does not yet know whether your browser accepts cookies, ")
         .append("so it adds <code>;jsessionid=...</code>. Once the browser sends the JSESSIONID cookie back, encodeURL() leaves URLs unchanged.</p></div>");
        Html.page(req, resp, "S09 Hidden fields", b.toString());
    }

    private static boolean onStep(String field, int step) {
        return (step == 1 && (field.equals("name") || field.equals("email")))
                || (step == 2 && (field.equals("college") || field.equals("cgpa")))
                || (step == 3 && (field.equals("domain") || field.equals("why")));
    }

    private static String input(String label, String name, HttpServletRequest req) {
        return "<label>" + label + "</label><input name='" + name + "' value='" + Html.esc(req.getParameter(name)) + "'>";
    }

    private static boolean blank(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null || v.trim().isEmpty();
    }
}
