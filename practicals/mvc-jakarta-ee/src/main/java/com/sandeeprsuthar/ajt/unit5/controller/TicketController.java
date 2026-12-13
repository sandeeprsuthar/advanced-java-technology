package com.sandeeprsuthar.ajt.unit5.controller;

import com.sandeeprsuthar.ajt.unit5.dao.TicketDAO;
import com.sandeeprsuthar.ajt.unit5.model.Ticket;
import com.sandeeprsuthar.ajt.unit5.model.User;
import com.sandeeprsuthar.ajt.unit5.pattern.TicketRouter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

/**
 * P08 - Help-desk ticket system (capstone for Unit 5).
 *
 *   MVC        TicketController (controller), Ticket/TicketDAO (model), p08-*.jsp (views)
 *   Chain      AuthFilter protects /p08/* ; TicketRouter chain assigns team + SLA
 *   Decorator  SanitizeFilter cleans every form field before this servlet reads it
 *
 *   GET  /p08/tickets                 list (users: own tickets, agents/admin: all)
 *   GET  /p08/tickets?action=new      form
 *   GET  /p08/tickets?action=view&id= details
 *   POST action=create                route through the chain and save
 *   POST action=status                agents/admin change status
 *
 * @author sandeeprsuthar
 */
@WebServlet("/p08/tickets")
public class TicketController extends HttpServlet {

    private static final List<String> CATEGORIES = Arrays.asList("TECHNICAL", "BILLING", "ACCOUNT", "OTHER");
    private static final List<String> PRIORITIES = Arrays.asList("LOW", "MEDIUM", "HIGH", "CRITICAL");
    private static final List<String> STATUSES = Arrays.asList("OPEN", "IN_PROGRESS", "RESOLVED", "CLOSED");

    private final TicketDAO dao = new TicketDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");      // AuthFilter guarantees a user
        String action = req.getParameter("action") == null ? "list" : req.getParameter("action");
        req.setAttribute("categories", CATEGORIES);
        req.setAttribute("priorities", PRIORITIES);
        req.setAttribute("statuses", STATUSES);
        try {
            switch (action) {
                case "new":
                    forward(req, resp, "p08-form.jsp");
                    break;
                case "view":
                    Ticket t = dao.findById(Integer.parseInt(req.getParameter("id")));
                    if (t == null || (!user.isAgent() && !t.getRaisedBy().equals(user.getUsername()))) {
                        resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Ticket not found");
                        return;
                    }
                    req.setAttribute("ticket", t);
                    forward(req, resp, "p08-view.jsp");
                    break;
                default:
                    req.setAttribute("tickets", dao.find(user.isAgent() ? null : user.getUsername(), req.getParameter("status")));
                    req.setAttribute("counts", dao.countByStatus());
                    forward(req, resp, "p08-list.jsp");
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        String base = req.getContextPath() + "/p08/tickets";
        try {
            if ("status".equals(req.getParameter("action"))) {
                if (!user.isAgent()) { resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Only agents can change status"); return; }
                int id = Integer.parseInt(req.getParameter("id"));
                String status = req.getParameter("status");
                if (STATUSES.contains(status)) dao.updateStatus(id, status);
                flash(req, "Ticket #" + id + " is now " + status);
                resp.sendRedirect(base + "?action=view&id=" + id);
                return;
            }

            Ticket t = new Ticket();
            t.setTitle(req.getParameter("title"));
            t.setDescription(req.getParameter("description"));
            t.setCategory(req.getParameter("category"));
            t.setPriority(req.getParameter("priority"));
            t.setRaisedBy(user.getUsername());

            if (t.getTitle() == null || t.getTitle().length() < 5 || t.getDescription() == null || t.getDescription().length() < 10
                    || !CATEGORIES.contains(t.getCategory()) || !PRIORITIES.contains(t.getPriority())) {
                req.setAttribute("error", "Title (5+ chars), description (10+ chars), category and priority are required");
                req.setAttribute("ticket", t);
                doGetForm(req, resp);
                return;
            }

            TicketRouter.defaultChain().route(t);                  // Chain of Responsibility decides the team
            int id = dao.create(t);
            flash(req, "Ticket #" + id + " created and routed to " + t.getAssignedTo() + " (SLA " + t.getSlaHours() + " h)");
            resp.sendRedirect(base + "?action=view&id=" + id);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private void doGetForm(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("categories", CATEGORIES);
        req.setAttribute("priorities", PRIORITIES);
        forward(req, resp, "p08-form.jsp");
    }

    private void forward(HttpServletRequest req, HttpServletResponse resp, String jsp) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/" + jsp).forward(req, resp);
    }

    private void flash(HttpServletRequest req, String msg) {
        req.getSession().setAttribute("flash", msg);
        req.getSession().setAttribute("flashType", "ok");
    }
}
