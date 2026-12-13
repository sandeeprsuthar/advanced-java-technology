package com.sandeeprsuthar.ajt.unit8.servlet;

import com.sandeeprsuthar.ajt.unit8.dao.MailLogDAO;
import jakarta.mail.BodyPart;
import jakarta.mail.MessagingException;
import jakarta.mail.Multipart;
import jakarta.mail.Part;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/**
 * Developer OUTBOX: every e-mail the application built, read back from mail_log.
 *
 *   /mail/outbox           list
 *   /mail/outbox/view?id=  one e-mail: headers, text, HTML preview, attachments
 *   /mail/outbox/eml?id=   download the raw .eml file (opens in Outlook / Thunderbird / Apple Mail)
 *
 * It also shows the other side of Jakarta Mail: PARSING a MIME message (new MimeMessage(session, in))
 * and walking through its parts.
 *
 * The outbox contains verification links and OTPs, so it only answers requests from this computer.
 *
 * @author sandeeprsuthar
 */
@WebServlet({"/mail/outbox", "/mail/outbox/view", "/mail/outbox/eml"})
public class OutboxServlet extends HttpServlet {

    private final MailLogDAO dao = new MailLogDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String ip = req.getRemoteAddr();
        if (!(ip.equals("127.0.0.1") || ip.equals("0:0:0:0:0:0:0:1") || ip.equals("::1"))) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "The outbox is only available on the developer's computer");
            return;
        }
        try {
            String path = req.getServletPath();
            if (path.equals("/mail/outbox")) {
                req.setAttribute("mails", dao.latest(50));
                Web.view(req, resp, "outbox.jsp");
                return;
            }
            int id;
            try { id = Integer.parseInt(Web.param(req, "id")); } catch (NumberFormatException e) { resp.sendError(400, "id must be a number"); return; }
            Map<String, Object> mail = dao.find(id);
            if (mail == null || mail.get("raw_eml") == null) { resp.sendError(404, "No such e-mail"); return; }
            String raw = (String) mail.get("raw_eml");

            if (path.endsWith("/eml")) {
                resp.setContentType("message/rfc822");
                resp.setHeader("Content-Disposition", "attachment; filename=\"mail-" + id + ".eml\"");
                resp.getOutputStream().write(raw.getBytes(StandardCharsets.UTF_8));
                return;
            }
            req.setAttribute("mail", mail);
            req.setAttribute("parsed", parse(raw));
            Web.view(req, resp, "outbox-view.jsp");
        } catch (SQLException e) {
            throw new ServletException("Database error - run database/setup.sql", e);
        }
    }

    /** Reads the .eml text back into a MimeMessage and collects its text, HTML and attachments. */
    static Map<String, Object> parse(String raw) throws IOException {
        Map<String, Object> out = new LinkedHashMap<>();
        List<String> files = new ArrayList<>();
        out.put("attachments", files);
        try {
            MimeMessage msg = new MimeMessage(Session.getInstance(new Properties()), new ByteArrayInputStream(raw.getBytes(StandardCharsets.UTF_8)));
            out.put("from", String.valueOf(msg.getFrom() == null ? "" : msg.getFrom()[0]));
            out.put("subject", msg.getSubject());
            out.put("date", msg.getSentDate());
            out.put("contentType", msg.getContentType());
            out.put("replyTo", msg.getHeader("Reply-To", ", "));
            walk(msg, out, files);
        } catch (MessagingException e) {
            out.put("error", e.getMessage());
        }
        return out;
    }

    private static void walk(Part p, Map<String, Object> out, List<String> files) throws MessagingException, IOException {
        if (Part.ATTACHMENT.equalsIgnoreCase(p.getDisposition()) || p.getFileName() != null) {
            int size;
            try (InputStream in = p.getInputStream()) { size = in.readAllBytes().length; }
            files.add(p.getFileName() + " (" + p.getContentType().split(";")[0] + ", " + size + " bytes)");
        } else if (p.isMimeType("text/plain") && !out.containsKey("text")) {
            out.put("text", p.getContent().toString());
        } else if (p.isMimeType("text/html") && !out.containsKey("html")) {
            out.put("html", p.getContent().toString());
        } else if (p.isMimeType("multipart/*")) {
            Multipart mp = (Multipart) p.getContent();
            for (int i = 0; i < mp.getCount(); i++) {
                BodyPart bp = mp.getBodyPart(i);
                walk(bp, out, files);
            }
        }
    }
}
