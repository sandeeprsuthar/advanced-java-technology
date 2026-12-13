package com.sandeeprsuthar.ajt.unit8.servlet;

import com.sandeeprsuthar.ajt.unit8.mail.Email;
import com.sandeeprsuthar.ajt.unit8.mail.MailService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

import static com.sandeeprsuthar.ajt.unit8.util.TokenUtil.html;

/**
 * M01 - "Contact us" form that e-mails the college office (plain-text e-mail).
 *
 * Two e-mails are sent:
 *   1. to the office (mail.admin) - plain text, with Reply-To = the visitor, so "Reply" goes to them
 *   2. to the visitor - a short HTML acknowledgement
 *
 * Also shows: validation, a hidden "honeypot" field that catches spam bots, and blocking of
 * line breaks in the subject (e-mail header injection).
 *
 * @author sandeeprsuthar
 */
@WebServlet("/m01/contact")
public class M01ContactServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Web.view(req, resp, "m01-contact.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String name = Web.param(req, "name"), email = Web.param(req, "email").toLowerCase(),
               subject = req.getParameter("subject") == null ? "" : req.getParameter("subject").trim(),
               message = Web.param(req, "message"), department = Web.param(req, "department");

        if (!Web.param(req, "website").isEmpty()) {             // honeypot: humans never see this field
            Web.flash(req, "ok", "Thank you! Your message has been sent.");
            Web.redirect(req, resp, "/m01/contact");
            return;
        }

        Map<String, String> errors = new LinkedHashMap<>();
        if (!name.matches("[A-Za-z .]{2,60}")) errors.put("name", "2-60 letters");
        if (!Web.isEmail(email)) errors.put("email", "Enter a valid email");
        if (subject.length() < 3 || subject.length() > 100) errors.put("subject", "3-100 characters");
        else if (subject.contains("\n") || subject.contains("\r")) errors.put("subject", "Subject must be one line");
        if (message.length() < 10 || message.length() > 2000) errors.put("message", "10-2000 characters");
        if (!department.matches("Admissions|Exams|Placement|Accounts")) errors.put("department", "Choose a department");
        if (!errors.isEmpty()) {
            req.setAttribute("errors", errors);
            Web.view(req, resp, "m01-contact.jsp");
            return;
        }

        MailService mail = MailService.get();
        MailService.Result toOffice = mail.send(Email.to(mail.getAdminAddress())
                .replyTo(email)
                .subject("[Website - " + department + "] " + subject)
                .text("New message from the website contact form\n\n"
                        + "Name       : " + name + "\n"
                        + "Email      : " + email + "\n"
                        + "Department : " + department + "\n\n"
                        + message + "\n\n-- Sent by AJT Unit 8 (M01)"));

        mail.send(Email.to(email)
                .subject("We received your message: " + subject)
                .text("Dear " + name + ",\n\nThank you for contacting the " + department + " office. We usually reply within 2 working days.\n\nYour message:\n" + message)
                .html("<div style='font-family:Arial,sans-serif'><p>Dear " + html(name) + ",</p>"
                        + "<p>Thank you for contacting the <b>" + html(department) + "</b> office. We usually reply within <b>2 working days</b>.</p>"
                        + "<blockquote style='border-left:4px solid #2563eb;padding-left:10px;color:#374151'>" + html(message).replace("\n", "<br>") + "</blockquote>"
                        + "<p style='color:#6b7280'>This is an automatic reply - please do not reply to this e-mail.</p></div>"));

        if (toOffice.isOk()) Web.flash(req, "ok", "Thank you! Your message has been sent" + modeNote(toOffice));
        else Web.flash(req, "err", "Sorry, the e-mail could not be sent: " + toOffice.getError());
        Web.redirect(req, resp, "/m01/contact");
    }

    static String modeNote(MailService.Result r) {
        return "LOGGED".equals(r.getStatus()) ? " (console mode: open the Outbox to read it)." : ".";
    }
}
