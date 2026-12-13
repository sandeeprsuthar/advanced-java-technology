package com.sandeeprsuthar.ajt.unit7.controller;

import com.sandeeprsuthar.ajt.unit7.bean.ResultBean;
import com.sandeeprsuthar.ajt.unit7.dao.ResultDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * J14 - Real world: university result portal (MVC; the view uses only EL + JSTL).
 *   /j14/result                     search form + class ranking
 *   /j14/result?enrollment=22IT001  marksheet
 *
 * @author sandeeprsuthar
 */
@WebServlet("/j14/result")
public class ResultController extends HttpServlet {

    private final ResultDAO dao = new ResultDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            List<ResultBean> ranking = dao.classRanking();
            req.setAttribute("ranking", ranking);
            String e = req.getParameter("enrollment");
            if (e != null && !e.trim().isEmpty()) {
                ResultBean r = dao.find(e);
                if (r == null) {
                    req.setAttribute("error", "No result found for " + e.trim().toUpperCase());
                } else {
                    for (ResultBean x : ranking) if (x.getEnrollment().equals(r.getEnrollment())) r.setRank(x.getRank());
                    req.setAttribute("result", r);
                }
            }
        } catch (SQLException ex) {
            throw new ServletException("Database error - run database/setup.sql", ex);
        }
        req.getRequestDispatcher("/WEB-INF/views/j14-result.jsp").forward(req, resp);
    }
}
