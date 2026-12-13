package com.sandeeprsuthar.ajt.unit5.controller;

import com.sandeeprsuthar.ajt.unit5.model.EmiCalculator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * P02 - Model 2 (MVC) version of the EMI calculator.
 *
 *   Controller (this servlet) : reads and validates input, calls the model, picks the view
 *   Model (EmiCalculator)     : does the calculation
 *   View (p02-emi.jsp)        : only displays data, no Java code
 *
 * Compare with p02-model1.jsp, where one JSP does everything.
 *
 * @author sandeeprsuthar
 */
@WebServlet("/p02/emi")
public class EmiController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String amount = req.getParameter("amount");
        if (amount != null) {
            try {
                EmiCalculator calc = new EmiCalculator(
                        Double.parseDouble(amount),
                        Double.parseDouble(req.getParameter("rate")),
                        Integer.parseInt(req.getParameter("months")));
                req.setAttribute("loan", calc);                   // model -> request scope
            } catch (IllegalArgumentException e) {               // also catches NumberFormatException
                req.setAttribute("error", "Please enter valid positive numbers. " + e.getMessage());
            }
        }
        req.getRequestDispatcher("/WEB-INF/views/p02-emi.jsp").forward(req, resp);   // view
    }
}
