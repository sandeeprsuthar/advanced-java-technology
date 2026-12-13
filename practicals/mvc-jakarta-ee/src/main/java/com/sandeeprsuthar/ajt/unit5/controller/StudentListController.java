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
import java.util.List;

/**
 * P03 - First database MVC page: list, search and filter students.
 *
 *   Browser -> StudentListController -> StudentDAO -> MySQL
 *                         |
 *                         +-> request.setAttribute("students", list) -> p03-students.jsp
 *
 * @author sandeeprsuthar
 */
@WebServlet("/p03/students")
public class StudentListController extends HttpServlet {

    private final StudentDAO dao = new StudentDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String q = req.getParameter("q");
        String branch = req.getParameter("branch");
        try {
            List<StudentBean> students = dao.findAll(q, branch);
            double avg = students.stream().mapToDouble(StudentBean::getCgpa).average().orElse(0);
            req.setAttribute("students", students);
            req.setAttribute("avgCgpa", avg);
        } catch (SQLException e) {
            req.setAttribute("error", "Database error: " + e.getMessage() + " (did you run database/setup.sql?)");
        }
        req.getRequestDispatcher("/WEB-INF/views/p03-students.jsp").forward(req, resp);
    }
}
