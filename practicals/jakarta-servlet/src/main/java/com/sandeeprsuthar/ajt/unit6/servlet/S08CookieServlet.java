package com.sandeeprsuthar.ajt.unit6.servlet;

import com.sandeeprsuthar.ajt.unit6.util.Html;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * S08 - Intermediate: cookies (site preferences, "remember me", last visit).
 *
 * A cookie is a small name=value pair the SERVER asks the BROWSER to store and send back
 * with every later request. Unlike a session, the data lives in the browser.
 *
 *   new Cookie(name, value)  setMaxAge(seconds)  -> persistent; -1 -> until the browser closes; 0 -> delete
 *   setHttpOnly(true)        -> JavaScript cannot read it (protects against XSS theft)
 *   setPath("/...")          -> which URLs it is sent to
 *   response.addCookie(c)    -> send;   request.getCookies() -> read
 *
 * Never store passwords or other secrets in cookies.
 *
 * @author sandeeprsuthar
 */
@WebServlet("/s08/preferences")
public class S08CookieServlet extends HttpServlet {

    private static final DateTimeFormatter F = DateTimeFormatter.ofPattern("dd-MMM-yyyy_hh:mm_a");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String theme = cookie(req, "theme", "light");
        String lang = cookie(req, "lang", "English");
        String remembered = cookie(req, "rememberName", "");
        String lastVisit = cookie(req, "lastVisit", null);

        // Update "last visit" on every request (30 days)
        Cookie visit = new Cookie("lastVisit", LocalDateTime.now().format(F));
        visit.setMaxAge(30 * 24 * 3600);
        visit.setPath(req.getContextPath());
        visit.setHttpOnly(true);
        resp.addCookie(visit);

        StringBuilder all = new StringBuilder();
        if (req.getCookies() != null) {
            for (Cookie c : req.getCookies()) all.append(Html.row(c.getName(), decode(c.getValue())));
        }

        String greet = remembered.isEmpty() ? "Welcome, visitor!" : (lang.equals("Hindi") ? "Namaste, " : lang.equals("Gujarati") ? "Kem cho, " : "Hello, ") + remembered + "!";
        String style = theme.equals("dark") ? "background:#111827;color:#f9fafb" : "";
        String body = "<div class='card' style='" + style + "'><h1>S08 - Cookies</h1>"
                + "<div class='msg info'>" + Html.esc(greet) + (lastVisit == null ? " This is your first visit." : " Your last visit: " + Html.esc(lastVisit.replace('_', ' '))) + "</div>"
                + "<form method='post' action='" + req.getContextPath() + "/s08/preferences'><div class='row'>"
                + "<div><label>Remember my name</label><input name='name' value='" + Html.esc(remembered) + "'></div>"
                + "<div><label>Theme</label><select name='theme'><option" + sel(theme, "light") + ">light</option><option" + sel(theme, "dark") + ">dark</option></select></div>"
                + "<div><label>Language</label><select name='lang'><option" + sel(lang, "English") + ">English</option><option" + sel(lang, "Hindi") + ">Hindi</option><option" + sel(lang, "Gujarati") + ">Gujarati</option></select></div>"
                + "</div><button>Save preferences (cookies, 7 days)</button> "
                + "<button name='action' value='clear' class='danger'>Delete my cookies</button></form>"
                + "<h2>Cookies your browser sent with this request</h2><table><tr><th>Name</th><th>Value</th></tr>"
                + (all.length() == 0 ? "<tr><td colspan='2'>none</td></tr>" : all.toString()) + "</table>"
                + "<p class='muted'>Close and reopen the browser: the preferences stay (persistent cookies). "
                + "JSESSIONID is a session cookie with no max-age - it disappears when the browser closes.</p></div>";
        Html.page(req, resp, "S08 Cookies", body);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        boolean clear = "clear".equals(req.getParameter("action"));
        for (String[] kv : new String[][]{{"rememberName", req.getParameter("name")}, {"theme", req.getParameter("theme")},
                {"lang", req.getParameter("lang")}, {"lastVisit", ""}}) {
            if (!clear && kv[0].equals("lastVisit")) continue;
            Cookie c = new Cookie(kv[0], clear ? "" : encode(kv[1]));
            c.setMaxAge(clear ? 0 : 7 * 24 * 3600);            // 0 tells the browser to delete it
            c.setPath(req.getContextPath());
            c.setHttpOnly(true);
            resp.addCookie(c);
        }
        Html.flash(req, clear ? "Cookies deleted (max-age 0)" : "Preferences saved in cookies for 7 days", clear ? "info" : "ok");
        resp.sendRedirect(req.getContextPath() + "/s08/preferences");
    }

    private static String cookie(HttpServletRequest req, String name, String def) {
        if (req.getCookies() == null) return def;
        for (Cookie c : req.getCookies()) if (c.getName().equals(name) && !c.getValue().isEmpty()) return decode(c.getValue());
        return def;
    }

    // Cookie values cannot contain spaces, commas or semicolons, so they are URL-encoded
    private static String encode(String v) { return v == null ? "" : URLEncoder.encode(v.trim(), StandardCharsets.UTF_8); }
    private static String decode(String v) { return URLDecoder.decode(v, StandardCharsets.UTF_8); }
    private static String sel(String a, String b) { return a.equals(b) ? " selected" : ""; }
}
