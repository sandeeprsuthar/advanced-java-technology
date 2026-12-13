package com.sandeeprsuthar.ajt.unit7.controller;

import com.sandeeprsuthar.ajt.unit7.bean.UserBean;
import com.sandeeprsuthar.ajt.unit7.dao.ProfileDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

/**
 * J13 - Lab experiment 10: a JSP-based MVC web application that lets the user
 * view and edit his/her own database information.
 *
 *   Controller : this servlet          Model : UserBean + ProfileDAO          View : j13-*.jsp
 *
 *   /j13/login            GET form, POST check password
 *   /j13/profile          view my profile
 *   /j13/profile/edit     GET form filled from the DB, POST validate and save
 *   /j13/profile/password POST change password
 *   /j13/logout
 *
 * Security: the user id always comes from the SESSION, never from the form, so nobody can
 * edit another person's row by changing a hidden field.
 *
 * @author sandeeprsuthar
 */
@WebServlet({"/j13/login", "/j13/logout", "/j13/profile", "/j13/profile/edit", "/j13/profile/password"})
public class ProfileController extends HttpServlet {

    private final ProfileDAO dao = new ProfileDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        if (path.equals("/j13/login")) { view(req, resp, "j13-login.jsp"); return; }
        if (path.equals("/j13/logout")) {
            HttpSession s = req.getSession(false);
            if (s != null) s.invalidate();
            flash(req, "Logged out", "info");
            resp.sendRedirect(req.getContextPath() + "/j13/login");
            return;
        }
        UserBean me = currentUser(req, resp);
        if (me == null) return;
        try {
            UserBean fresh = dao.findById(me.getId());               // always show the latest data from MySQL
            req.setAttribute("profile", fresh);
            view(req, resp, path.endsWith("/edit") ? "j13-edit.jsp" : "j13-profile.jsp");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String path = req.getServletPath();
        try {
            if (path.equals("/j13/login")) {
                UserBean u = dao.login(req.getParameter("username"), req.getParameter("password"));
                if (u == null) { req.setAttribute("error", "Wrong username or password"); view(req, resp, "j13-login.jsp"); return; }
                req.getSession();
                req.changeSessionId();
                req.getSession().setAttribute("user", u);
                flash(req, "Welcome back, " + u.getFullName(), "ok");
                resp.sendRedirect(req.getContextPath() + "/j13/profile");
                return;
            }

            UserBean me = currentUser(req, resp);
            if (me == null) return;

            if (path.endsWith("/password")) {
                String np = req.getParameter("newPassword");
                if (np == null || np.length() < 6 || !np.equals(req.getParameter("confirm"))) {
                    flash(req, "New password must have 6+ characters and match the confirmation", "err");
                } else if (dao.changePassword(me.getId(), req.getParameter("oldPassword"), np)) {
                    flash(req, "Password changed", "ok");
                } else {
                    flash(req, "Current password is wrong", "err");
                }
                resp.sendRedirect(req.getContextPath() + "/j13/profile/edit");
                return;
            }

            // Edit profile: build the bean from the form, but take id/username from the session
            UserBean u = new UserBean();
            u.setId(me.getId());
            u.setUsername(me.getUsername());
            u.setFullName(req.getParameter("fullName"));
            u.setEmail(req.getParameter("email"));
            u.setPhone(req.getParameter("phone"));
            u.setCity(req.getParameter("city"));
            u.setBio(req.getParameter("bio"));

            Map<String, String> errors = u.validate();
            if (errors.isEmpty() && dao.emailTakenByOther(u.getEmail(), u.getId())) errors.put("email", "Another account uses this email");
            if (!errors.isEmpty()) {
                req.setAttribute("profile", u);
                req.setAttribute("errors", errors);
                view(req, resp, "j13-edit.jsp");
                return;
            }
            dao.update(u);
            req.getSession().setAttribute("user", dao.findById(u.getId()));    // keep the header name up to date
            flash(req, "Profile saved to MySQL", "ok");
            resp.sendRedirect(req.getContextPath() + "/j13/profile");
        } catch (SQLException e) {
            throw new ServletException("Database error - check db.properties and run setup.sql", e);
        }
    }

    private UserBean currentUser(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession s = req.getSession(false);
        UserBean u = s == null ? null : (UserBean) s.getAttribute("user");
        if (u == null) {
            flash(req, "Please log in first", "info");
            resp.sendRedirect(req.getContextPath() + "/j13/login");
        }
        return u;
    }

    private void view(HttpServletRequest req, HttpServletResponse resp, String jsp) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/" + jsp).forward(req, resp);
    }

    private void flash(HttpServletRequest req, String msg, String type) {
        req.getSession().setAttribute("flash", msg);
        req.getSession().setAttribute("flashType", type);
    }
}
