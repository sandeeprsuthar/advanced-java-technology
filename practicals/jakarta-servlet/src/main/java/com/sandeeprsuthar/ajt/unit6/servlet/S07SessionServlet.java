package com.sandeeprsuthar.ajt.unit6.servlet;

import com.sandeeprsuthar.ajt.unit6.dao.StudentDAO;
import com.sandeeprsuthar.ajt.unit6.model.Student;
import com.sandeeprsuthar.ajt.unit6.util.Html;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;

/**
 * S07 - Lab experiment 7: a web application that uses session management (HttpSession).
 *
 *   /s07/login                  log in with enrollment + password (accounts from S06)
 *   /s07/secure/dashboard       protected by AuthFilter (S14); shows everything about the session
 *   /s07/secure/course?c=...    "view a course" - stored in a per-user "recently viewed" list
 *   /s07/logout                 session.invalidate()
 *
 * HTTP is stateless: the server forgets you after each request. HttpSession fixes this:
 * the container gives the browser a JSESSIONID cookie and keeps a Map of attributes
 * on the server for that id.
 *
 * @author sandeeprsuthar
 */
@WebServlet({"/s07/login", "/s07/logout", "/s07/secure/dashboard", "/s07/secure/course"})
public class S07SessionServlet extends HttpServlet {

    private static final String[] COURSES = {"Advanced Java", "DBMS", "Operating Systems", "Computer Networks", "Software Engineering"};
    private final StudentDAO dao = new StudentDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        switch (req.getServletPath()) {
            case "/s07/logout": logout(req, resp); break;
            case "/s07/secure/dashboard": dashboard(req, resp); break;
            case "/s07/secure/course": viewCourse(req, resp); break;
            default: loginForm(req, resp, null);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            Student s = dao.login(req.getParameter("enrollment"), req.getParameter("password"));
            if (s == null) { loginForm(req, resp, "Wrong enrollment number or password"); return; }

            HttpSession session = req.getSession();          // create (or get) the session
            req.changeSessionId();                           // new id after login: stops session-fixation attacks
            session.setAttribute("userId", s.getId());
            session.setAttribute("userName", s.getFullName());
            session.setAttribute("enrollment", s.getEnrollment());
            session.setAttribute("role", s.getRole());
            session.setAttribute("loginTime", new Date());
            session.setAttribute("recentCourses", new LinkedList<String>());
            session.setMaxInactiveInterval(15 * 60);         // log out after 15 idle minutes
            Html.flash(req, "Logged in. Session id changed to stop session fixation.", "ok");

            String next = req.getParameter("next");
            boolean safe = next != null && next.startsWith("/") && !next.startsWith("//");
            resp.sendRedirect(req.getContextPath() + (safe ? next : "/s07/secure/dashboard"));
        } catch (SQLException e) {
            throw new ServletException("Database error - did you run setup.sql?", e);
        }
    }

    private void loginForm(HttpServletRequest req, HttpServletResponse resp, String error) throws IOException {
        String next = req.getParameter("next") == null ? "" : req.getParameter("next");
        String body = "<div class='card' style='max-width:460px;margin:auto'><h1>S07 - Student login</h1>"
                + (error == null ? "" : "<div class='msg err'>" + Html.esc(error) + "</div>")
                + (next.isEmpty() ? "" : "<div class='msg info'>Please log in to continue to " + Html.esc(next) + "</div>")
                + "<form method='post' action='" + req.getContextPath() + "/s07/login'>"
                + "<input type='hidden' name='next' value='" + Html.esc(next) + "'>"
                + "<label>Enrollment no</label><input name='enrollment' value='" + Html.esc(req.getParameter("enrollment")) + "'>"
                + "<label>Password</label><input type='password' name='password'><button>Login</button></form>"
                + "<p class='muted'>Demo: <b>22IT001 / Student@123</b>, admin <b>ADMIN001 / Admin@123</b>, or register in S06.</p></div>";
        Html.page(req, resp, "S07 Login", body);
    }

    @SuppressWarnings("unchecked")
    private void dashboard(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession s = req.getSession(false);
        Integer visits = (Integer) s.getAttribute("dashboardVisits");
        visits = visits == null ? 1 : visits + 1;
        s.setAttribute("dashboardVisits", visits);

        SimpleDateFormat f = new SimpleDateFormat("dd MMM yyyy, hh:mm:ss a");
        List<String> recent = (List<String>) s.getAttribute("recentCourses");
        StringBuilder courses = new StringBuilder();
        for (String c : COURSES) courses.append("<a class='btn small secondary' href='").append(req.getContextPath())
                .append("/s07/secure/course?c=").append(c.replace(" ", "+")).append("'>").append(c).append("</a> ");

        String body = "<div class='card'><h1>Welcome, " + Html.esc(s.getAttribute("userName")) + "</h1>"
                + "<p>Enrollment <b>" + Html.esc(s.getAttribute("enrollment")) + "</b>, role " + Html.esc(s.getAttribute("role"))
                + ". You have opened this dashboard <b>" + visits + "</b> time(s) in this session.</p>"
                + "<h2>Session details</h2><table>"
                + Html.row("Session id (JSESSIONID cookie)", s.getId())
                + Html.row("Created", f.format(new Date(s.getCreationTime())))
                + Html.row("Last accessed", f.format(new Date(s.getLastAccessedTime())))
                + Html.row("Logged in at", f.format((Date) s.getAttribute("loginTime")))
                + Html.row("Idle timeout", s.getMaxInactiveInterval() / 60 + " minutes")
                + Html.row("isNew()", s.isNew() + " (false: the browser already sent the cookie back)")
                + "</table>"
                + "<h2>Courses</h2><p>" + courses + "</p>"
                + "<p>Recently viewed (stored in the session): <b>" + (recent == null || recent.isEmpty() ? "none yet" : String.join("  &rarr;  ", escapeAll(recent))) + "</b></p>"
                + "<a class='btn danger' href='" + req.getContextPath() + "/s07/logout'>Logout (invalidate session)</a></div>";
        Html.page(req, resp, "S07 Dashboard", body);
    }

    private static List<String> escapeAll(List<String> items) {
        List<String> out = new ArrayList<>();
        for (String i : items) out.add(Html.esc(i));
        return out;
    }

    @SuppressWarnings("unchecked")
    private void viewCourse(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String c = req.getParameter("c");
        HttpSession s = req.getSession(false);
        List<String> recent = (List<String>) s.getAttribute("recentCourses");
        if (recent == null) { recent = new LinkedList<>(); s.setAttribute("recentCourses", recent); }
        if (c != null && !c.isEmpty()) {
            recent.remove(c);
            recent.add(0, c);                                  // newest first
            while (recent.size() > 3) recent.remove(recent.size() - 1);
            s.setAttribute("recentCourses", new ArrayList<>(recent));   // re-set so clustered servers replicate it
        }
        Html.flash(req, "You viewed " + c, "info");
        resp.sendRedirect(req.getContextPath() + "/s07/secure/dashboard");
    }

    private void logout(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession s = req.getSession(false);
        if (s != null) s.invalidate();                          // remove every attribute and the session itself
        Html.flash(req, "Logged out. Your session was invalidated.", "info");
        resp.sendRedirect(req.getContextPath() + "/s07/login");
    }
}
