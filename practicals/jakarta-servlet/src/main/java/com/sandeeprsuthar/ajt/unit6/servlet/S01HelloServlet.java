package com.sandeeprsuthar.ajt.unit6.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * S01 - Basic: the first servlet.
 *
 *  1. Extend HttpServlet.
 *  2. Map it to a URL with @WebServlet (or in web.xml - see S03).
 *  3. Override doGet() for GET requests.
 *  4. Set the content type, get a PrintWriter, write HTML.
 *
 * Try:  /s01/hello   and   /s01/hello?name=Sandeep
 *
 * @author sandeeprsuthar
 */
@WebServlet(name = "S01HelloServlet", urlPatterns = {"/s01/hello"})
public class S01HelloServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String name = req.getParameter("name");
        int hour = LocalTime.now().getHour();
        String greeting = hour < 12 ? "Good morning" : hour < 17 ? "Good afternoon" : "Good evening";

        resp.setContentType("text/html;charset=UTF-8");        // tell the browser what we send
        PrintWriter out = resp.getWriter();                     // character stream to the browser

        out.println("<!DOCTYPE html><html><head><title>S01 Hello</title>");
        out.println("<link rel='stylesheet' href='" + req.getContextPath() + "/css/style.css'></head><body><main>");
        out.println("<div class='card'><h1>" + greeting + ", " + escape(name == null ? "Guest" : name) + "!</h1>");
        out.println("<p>This HTML was written line by line by <code>S01HelloServlet.doGet()</code> at "
                + LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm:ss a")) + ".</p>");
        out.println("<form><label>Your name</label><input name='name'><button>Say hello</button></form>");
        out.println("<p><a href='" + req.getContextPath() + "/'>Back to practicals</a></p></div></main></body></html>");
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
