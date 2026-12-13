package com.sandeeprsuthar.ajt.unit5.controller;

import com.sandeeprsuthar.ajt.unit5.dao.StudentDAO;
import com.sandeeprsuthar.ajt.unit5.model.StudentBean;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

/**
 * P04 - Complete MVC CRUD (Create, Read, Update, Delete) for students.
 *
 *   GET  /p04/students                  -> list
 *   GET  /p04/students?action=new       -> empty form
 *   GET  /p04/students?action=edit&id=3 -> form filled from the database
 *   POST /p04/students  action=save     -> insert or update, then redirect (Post/Redirect/Get)
 *   POST /p04/students  action=delete   -> delete, then redirect
 *
 * Validation lives in the model (StudentBean.validate()); on errors the form is shown
 * again with the user's input and messages. Success messages use a "flash" attribute.
 *
 * @author sandeeprsuthar
 */
@WebServlet("/p04/students")
public class StudentController extends HttpServlet {

    private final StudentDAO dao = new StudentDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action") == null ? "list" : req.getParameter("action");
        try {
            switch (action) {
                case "new":
                    req.setAttribute("student", new StudentBean());
                    view(req, resp, "p04-form.jsp");
                    break;
                case "edit":
                    StudentBean s = dao.findById(Integer.parseInt(req.getParameter("id")));
                    if (s == null) { flash(req, "Student not found", "err"); resp.sendRedirect(req.getContextPath() + "/p04/students"); return; }
                    req.setAttribute("student", s);
                    view(req, resp, "p04-form.jsp");
                    break;
                default:
                    req.setAttribute("students", dao.findAll(req.getParameter("q"), null));
                    view(req, resp, "p04-list.jsp");
            }
        } catch (SQLException e) {
            throw new ServletException("Database error - check db.properties and run setup.sql", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");
        try {
            if ("delete".equals(action)) {
                boolean ok = dao.delete(Integer.parseInt(req.getParameter("id")));
                flash(req, ok ? "Student deleted" : "Nothing deleted", ok ? "ok" : "err");
                resp.sendRedirect(req.getContextPath() + "/p04/students");
                return;
            }

            // Fill the bean from the form (the controller's job)
            StudentBean s = new StudentBean();
            s.setId(parseInt(req.getParameter("id")));
            s.setRollNo(req.getParameter("rollNo"));
            s.setName(req.getParameter("name"));
            s.setEmail(req.getParameter("email"));
            s.setBranch(req.getParameter("branch"));
            s.setCgpa(parseDouble(req.getParameter("cgpa")));

            Map<String, String> errors = s.validate();              // the model's job
            if (errors.isEmpty() && dao.rollNoExists(s.getRollNo(), s.getId())) {
                errors.put("rollNo", "Roll no " + s.getRollNo() + " already exists");
            }
            if (!errors.isEmpty()) {
                req.setAttribute("student", s);
                req.setAttribute("errors", errors);
                view(req, resp, "p04-form.jsp");                     // show the form again
                return;
            }

            if (s.getId() == 0) { dao.insert(s); flash(req, "Student " + s.getRollNo() + " added", "ok"); }
            else                { dao.update(s); flash(req, "Student " + s.getRollNo() + " updated", "ok"); }
            resp.sendRedirect(req.getContextPath() + "/p04/students");   // PRG: refresh will not re-submit
        } catch (SQLException e) {
            throw new ServletException("Database error", e);
        }
    }

    private void view(HttpServletRequest req, HttpServletResponse resp, String jsp) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/" + jsp).forward(req, resp);
    }

    private void flash(HttpServletRequest req, String msg, String type) {
        req.getSession().setAttribute("flash", msg);
        req.getSession().setAttribute("flashType", type);
    }

    private int parseInt(String v) { try { return Integer.parseInt(v); } catch (Exception e) { return 0; } }
    private double parseDouble(String v) { try { return Double.parseDouble(v); } catch (Exception e) { return -1; } }
}
