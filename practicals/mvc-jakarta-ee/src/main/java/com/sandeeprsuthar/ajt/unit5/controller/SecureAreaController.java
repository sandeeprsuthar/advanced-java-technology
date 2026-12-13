package com.sandeeprsuthar.ajt.unit5.controller;

import com.sandeeprsuthar.ajt.unit5.dao.UserDAO;
import com.sandeeprsuthar.ajt.unit5.filter.ChainTrace;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

/**
 * P07 - Pages protected by the filter chain.
 *   /p07/secure/dashboard     RequestLogFilter -> AuthFilter -> this servlet
 *   /p07/secure/admin/users   RequestLogFilter -> AuthFilter -> AdminFilter -> this servlet
 *
 * @author sandeeprsuthar
 */
@WebServlet({"/p07/secure/dashboard", "/p07/secure/admin/users"})
public class SecureAreaController extends HttpServlet {

    private final UserDAO dao = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ChainTrace.add(req, "Final: " + getClass().getSimpleName() + " produced the page");
        boolean admin = req.getServletPath().endsWith("/users");
        if (admin) {
            try {
                req.setAttribute("users", dao.findAll());
            } catch (SQLException e) {
                throw new ServletException(e);
            }
        }
        req.setAttribute("adminPage", admin);
        req.getRequestDispatcher("/WEB-INF/views/p07-secure.jsp").forward(req, resp);
    }
}
