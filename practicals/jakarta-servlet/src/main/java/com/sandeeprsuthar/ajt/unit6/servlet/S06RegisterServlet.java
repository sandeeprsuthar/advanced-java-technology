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
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * S06 - Lab experiment 6: a servlet that lets students register.
 *
 *  GET  /s06/register  -> shows the form
 *  POST /s06/register  -> reads every kind of form field (text, radio, select, date,
 *                         checkbox group via getParameterValues), validates, checks for
 *                         duplicates, hashes the password with PBKDF2, saves to MySQL
 *  GET  /s06/students  -> list of registered students
 *
 * On errors the form is shown again with the user's values kept ("sticky form").
 *
 * @author sandeeprsuthar
 */
@WebServlet({"/s06/register", "/s06/students"})
public class S06RegisterServlet extends HttpServlet {

    private static final List<String> SKILLS = Arrays.asList("Java", "Python", "SQL", "HTML/CSS", "JavaScript", "Git");
    private final StudentDAO dao = new StudentDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (req.getServletPath().equals("/s06/students")) { list(req, resp); return; }
        showForm(req, resp, new Student(), Collections.emptyMap(), null);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        Student s = new Student();
        s.setEnrollment(req.getParameter("enrollment"));
        s.setFullName(req.getParameter("fullName"));
        s.setEmail(req.getParameter("email"));
        s.setMobile(req.getParameter("mobile"));
        s.setGender(req.getParameter("gender"));                       // radio button
        s.setBranch(req.getParameter("branch"));                       // select
        try { s.setSemester(Integer.parseInt(req.getParameter("semester"))); } catch (NumberFormatException e) { s.setSemester(0); }
        try { s.setDob(LocalDate.parse(req.getParameter("dob"))); } catch (DateTimeParseException | NullPointerException e) { s.setDob(null); }
        String[] skills = req.getParameterValues("skills");           // checkbox group -> several values
        s.setSkills(skills == null ? "" : String.join(",", skills));

        String password = req.getParameter("password"), confirm = req.getParameter("confirm");
        Map<String, String> errors = s.validate();
        if (password == null || !password.matches("(?=.*\\d)(?=.*[A-Z])(?=.*[^A-Za-z0-9]).{8,}")) {
            errors.put("password", "8+ characters with an uppercase letter, a digit and a symbol");
        } else if (!password.equals(confirm)) {
            errors.put("confirm", "Passwords do not match");
        }
        if (req.getParameter("terms") == null) errors.put("terms", "You must accept the rules");

        try {
            if (errors.isEmpty() && dao.enrollmentExists(s.getEnrollment())) errors.put("enrollment", "This enrollment number is already registered");
            if (errors.isEmpty() && dao.emailExists(s.getEmail())) errors.put("email", "This email is already registered");
            if (!errors.isEmpty()) { showForm(req, resp, s, errors, "Please correct " + errors.size() + " error(s)"); return; }

            int id = dao.register(s, password);
            String body = "<div class='card'><h1>Registration successful</h1><div class='msg ok'>Welcome, " + Html.esc(s.getFullName())
                    + "! Your student id is <b>" + id + "</b>.</div><table>"
                    + Html.row("Enrollment", s.getEnrollment()) + Html.row("Email", s.getEmail()) + Html.row("Mobile", s.getMobile())
                    + Html.row("Gender", s.getGender()) + Html.row("Branch / Semester", s.getBranch() + " / " + s.getSemester())
                    + Html.row("Date of birth", s.getDob()) + Html.row("Skills", s.getSkills())
                    + Html.row("Password", "stored as a PBKDF2 hash, never as plain text") + "</table>"
                    + "<a class='btn' href='" + req.getContextPath() + "/s07/login?enrollment=" + s.getEnrollment() + "'>Log in now (S07)</a> "
                    + "<a class='btn secondary' href='" + req.getContextPath() + "/s06/students'>All students</a></div>";
            Html.page(req, resp, "Registered", body);
        } catch (SQLException e) {
            throw new ServletException("Database error - check db.properties and run setup.sql", e);
        }
    }

    private void showForm(HttpServletRequest req, HttpServletResponse resp, Student s, Map<String, String> err, String msg) throws IOException {
        StringBuilder b = new StringBuilder("<div class='card' style='max-width:780px;margin:auto'><h1>S06 - Student registration</h1>");
        if (msg != null) b.append("<div class='msg err'>").append(msg).append("</div>");
        b.append("<form method='post' action='").append(req.getContextPath()).append("/s06/register'><div class='row'>");
        b.append(field("Enrollment no", "enrollment", s.getEnrollment(), "text", "22IT045", err));
        b.append(field("Full name", "fullName", s.getFullName(), "text", "", err));
        b.append(field("Email", "email", s.getEmail(), "email", "", err));
        b.append(field("Mobile", "mobile", s.getMobile(), "text", "9876543210", err));
        b.append(field("Date of birth", "dob", s.getDob() == null ? "" : s.getDob().toString(), "date", "", err));

        b.append("<div><label>Branch</label><select name='branch'><option value=''>-- select --</option>");
        for (String br : new String[]{"IT", "CE", "EC", "ME", "CL"}) b.append("<option").append(br.equals(s.getBranch()) ? " selected" : "").append('>').append(br).append("</option>");
        b.append("</select>").append(error(err, "branch")).append("</div>");

        b.append("<div><label>Semester</label><select name='semester'>");
        for (int i = 1; i <= 8; i++) b.append("<option").append(i == s.getSemester() ? " selected" : "").append('>').append(i).append("</option>");
        b.append("</select>").append(error(err, "semester")).append("</div></div>");

        b.append("<label>Gender</label>");
        for (String g : new String[]{"Male", "Female", "Other"}) {
            b.append("<span style='margin-right:16px'><input type='radio' style='width:auto' name='gender' value='").append(g).append("'")
             .append(g.equals(s.getGender()) ? " checked" : "").append("> ").append(g).append("</span>");
        }
        b.append(error(err, "gender"));

        b.append("<label>Skills (choose any)</label>");
        List<String> chosen = s.getSkills() == null ? Collections.emptyList() : Arrays.asList(s.getSkills().split(","));
        for (String sk : SKILLS) {
            b.append("<span style='margin-right:16px'><input type='checkbox' style='width:auto' name='skills' value='").append(sk).append("'")
             .append(chosen.contains(sk) ? " checked" : "").append("> ").append(sk).append("</span>");
        }

        b.append("<div class='row'>").append(field("Password", "password", "", "password", "", err))
         .append(field("Confirm password", "confirm", "", "password", "", err)).append("</div>");
        b.append("<p><input type='checkbox' style='width:auto' name='terms' value='yes'> I accept the college IT rules ").append(error(err, "terms")).append("</p>");
        b.append("<button>Register</button></form></div>");
        Html.page(req, resp, "S06 Register", b.toString());
    }

    private void list(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            StringBuilder rows = new StringBuilder();
            for (Student s : dao.findAll()) rows.append(Html.row(s.getEnrollment(), s.getFullName(), s.getEmail(), s.getBranch(), s.getSemester(), s.getSkills()));
            Html.page(req, resp, "S06 Students", "<div class='card'><h1>Registered students</h1><table><tr><th>Enrollment</th><th>Name</th>"
                    + "<th>Email</th><th>Branch</th><th>Sem</th><th>Skills</th></tr>" + rows + "</table>"
                    + "<a class='btn' href='" + req.getContextPath() + "/s06/register'>Register another</a></div>");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private static String field(String label, String name, String value, String type, String hint, Map<String, String> err) {
        return "<div><label>" + label + "</label><input type='" + type + "' name='" + name + "' value='" + Html.esc(value)
                + "' placeholder='" + hint + "'>" + error(err, name) + "</div>";
    }

    private static String error(Map<String, String> err, String name) {
        return err.containsKey(name) ? "<span style='color:#b91c1c;font-size:13px'>" + Html.esc(err.get(name)) + "</span>" : "";
    }
}
