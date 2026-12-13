package com.sandeeprsuthar.ajt.unit6.servlet;

import com.sandeeprsuthar.ajt.unit6.util.Html;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * S05 - Basic: handling GET and POST requests (BMI calculator).
 *
 * The same form is submitted twice: once with method="get", once with method="post".
 *   doGet  - data travels in the URL (?weight=70&height=175): visible, bookmarkable, cached, length-limited
 *   doPost - data travels in the request BODY: hidden from the URL, used for logins, payments, uploads
 *
 * @author sandeeprsuthar
 */
@WebServlet("/s05/bmi")
public class S05GetPostServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        handle(req, resp, "GET");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        handle(req, resp, "POST");
    }

    private void handle(HttpServletRequest req, HttpServletResponse resp, String method) throws IOException {
        String w = req.getParameter("weight"), h = req.getParameter("height");
        String result = "";
        if (w != null && h != null) {
            try {
                double kg = Double.parseDouble(w), cm = Double.parseDouble(h);
                if (kg <= 0 || cm <= 0) throw new NumberFormatException();
                double bmi = kg / Math.pow(cm / 100, 2);
                String cat = bmi < 18.5 ? "Underweight" : bmi < 25 ? "Normal" : bmi < 30 ? "Overweight" : "Obese";
                result = String.format("<div class='msg ok'>Received by <b>do%s()</b>: BMI = <b>%.1f</b> (%s)</div>",
                        method.charAt(0) + method.substring(1).toLowerCase(), bmi, cat);
            } catch (NumberFormatException e) {
                result = "<div class='msg err'>Weight and height must be positive numbers.</div>";
            }
        }
        String action = req.getContextPath() + "/s05/bmi";
        String form = "<div class='row'><div><label>Weight (kg)</label><input name='weight' value='70'></div>"
                + "<div><label>Height (cm)</label><input name='height' value='175'></div></div>";
        String body = "<div class='card'><h1>S05 - GET vs POST (BMI calculator)</h1>" + result
                + "<p>Current URL query string: <code>" + Html.esc(req.getQueryString() == null ? "(empty)" : req.getQueryString()) + "</code></p>"
                + "<div class='row'><form method='get' action='" + action + "' class='card'><h2>method=\"get\"</h2>" + form + "<button>Submit with GET</button></form>"
                + "<form method='post' action='" + action + "' class='card'><h2>method=\"post\"</h2>" + form + "<button>Submit with POST</button></form></div>"
                + "<table><tr><th></th><th>GET</th><th>POST</th></tr>"
                + Html.row("Where is the data?", "In the URL", "In the request body")
                + Html.row("Bookmark / share link", "Yes", "No")
                + Html.row("Browser history and server logs", "Stored, so never for passwords", "Not in the URL")
                + Html.row("Size limit", "About 2,000-8,000 characters", "Large (files too)")
                + Html.row("Refresh / back button", "Silently repeats", "Browser asks to resend")
                + Html.row("Use for", "Search, filters, pagination", "Login, registration, payment, upload")
                + "</table></div>";
        Html.page(req, resp, "S05 GET vs POST", body);
    }
}
