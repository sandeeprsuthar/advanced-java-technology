package com.sandeeprsuthar.ajt.unit5.controller;

import com.sandeeprsuthar.ajt.unit5.dao.UserDAO;
import com.sandeeprsuthar.ajt.unit5.model.User;
import com.sandeeprsuthar.ajt.unit5.pattern.RegistrationHandler;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * P07 - Login, logout and registration controller.
 *
 *   /p07/login     GET form, POST check password and store User in the session
 *   /p07/logout    invalidate the session
 *   /p07/register  GET form, POST run the validation CHAIN, then save
 *
 * @author sandeeprsuthar
 */
@WebServlet({"/p07/login", "/p07/logout", "/p07/register"})
public class AuthController extends HttpServlet {

    private final UserDAO dao = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        switch (req.getServletPath()) {
            case "/p07/logout":
                HttpSession s = req.getSession(false);
                if (s != null) s.invalidate();
                req.getSession().setAttribute("flash", "You have been logged out");
                req.getSession().setAttribute("flashType", "info");
                resp.sendRedirect(req.getContextPath() + "/p07/login");
                break;
            case "/p07/register":
                req.getRequestDispatcher("/WEB-INF/views/p07-register.jsp").forward(req, resp);
                break;
            default:
                req.getRequestDispatcher("/WEB-INF/views/p07-login.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        try {
            if ("/p07/register".equals(req.getServletPath())) register(req, resp);
            else login(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Database error - did you run setup.sql?", e);
        }
    }

    private void login(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException, SQLException {
        User user = dao.authenticate(req.getParameter("username"), req.getParameter("password"));
        if (user == null) {
            req.setAttribute("error", "Wrong username or password");
            req.getRequestDispatcher("/WEB-INF/views/p07-login.jsp").forward(req, resp);
            return;
        }
        req.getSession();                                   // make sure a session exists, then
        req.changeSessionId();                              // give it a new id after login (prevents session fixation)
        req.getSession().setAttribute("user", user);
        req.getSession().setAttribute("flash", "Welcome, " + user.getFullName());
        req.getSession().setAttribute("flashType", "ok");

        String next = req.getParameter("next");
        boolean safe = next != null && next.startsWith("/") && !next.startsWith("//");   // no open redirects
        resp.sendRedirect(req.getContextPath() + (safe ? next : "/p07/secure/dashboard"));
    }

    private void register(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException, SQLException {
        Map<String, String> form = new LinkedHashMap<>();
        for (String k : new String[]{"username", "fullName", "email", "password", "confirm"}) {
            String v = req.getParameter(k);
            form.put(k, v == null ? null : v.trim());
        }

        String error = RegistrationHandler.standardChain(dao).handle(form);
        if (error != null) {
            req.setAttribute("error", error);
            req.setAttribute("form", form);
            req.getRequestDispatcher("/WEB-INF/views/p07-register.jsp").forward(req, resp);
            return;
        }
        dao.register(form.get("username"), form.get("password"), form.get("fullName"), form.get("email"));
        req.getSession().setAttribute("flash", "Account created for " + form.get("username") + ". Please log in.");
        req.getSession().setAttribute("flashType", "ok");
        resp.sendRedirect(req.getContextPath() + "/p07/login");
    }
}
