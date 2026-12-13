package com.sandeeprsuthar.ajt.unit8.servlet;

import com.sandeeprsuthar.ajt.unit8.dao.UserDAO;
import com.sandeeprsuthar.ajt.unit8.mail.Email;
import com.sandeeprsuthar.ajt.unit8.mail.MailService;
import com.sandeeprsuthar.ajt.unit8.model.AppUser;
import com.sandeeprsuthar.ajt.unit8.util.PasswordUtil;
import com.sandeeprsuthar.ajt.unit8.util.TokenUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.LinkedHashMap;
import java.util.Map;

import static com.sandeeprsuthar.ajt.unit8.util.TokenUtil.html;

/**
 * M03 - Lab experiment 12: integrate Jakarta Mail into an existing web application.
 * The "existing app" is this unit's portal (chat + poll); e-mail is added to its accounts:
 *
 *   /m03/register  sign up  -> account is created as NOT verified and a verification link is e-mailed
 *   /m03/verify    ?token=  -> link from the e-mail; marks the account verified (valid 24 hours, one use)
 *   /m03/resend    sends a new link (max 3 per 15 minutes)
 *   /m03/login     only verified accounts can log in
 *   /m03/home      member page (links to chat and poll with your name)
 *   /m03/logout
 *
 * The e-mail is sent in a background thread (MailService.sendAsync), so sign-up is fast even
 * when the SMTP server is slow.
 *
 * @author sandeeprsuthar
 */
@WebServlet({"/m03/register", "/m03/verify", "/m03/resend", "/m03/login", "/m03/logout", "/m03/home"})
public class M03AccountServlet extends HttpServlet {

    static final String VERIFY = "VERIFY";
    private static final long VERIFY_VALID_MS = 24L * 60 * 60 * 1000;
    private final UserDAO dao = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            switch (req.getServletPath()) {
                case "/m03/register": Web.view(req, resp, "m03-register.jsp"); break;
                case "/m03/login": Web.view(req, resp, "m03-login.jsp"); break;
                case "/m03/resend": Web.view(req, resp, "m03-resend.jsp"); break;
                case "/m03/verify": verify(req, resp); break;
                case "/m03/logout":
                    HttpSession s = req.getSession(false);
                    if (s != null) s.invalidate();
                    Web.flash(req, "info", "You have been logged out.");
                    Web.redirect(req, resp, "/m03/login");
                    break;
                default:                                                   // /m03/home
                    if (req.getSession().getAttribute("user") == null) {
                        Web.flash(req, "info", "Please log in first.");
                        Web.redirect(req, resp, "/m03/login");
                    } else {
                        Web.view(req, resp, "m03-home.jsp");
                    }
            }
        } catch (SQLException e) {
            throw new ServletException("Database error - check db.properties and run database/setup.sql", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        try {
            switch (req.getServletPath()) {
                case "/m03/register": register(req, resp); break;
                case "/m03/login": login(req, resp); break;
                case "/m03/resend": resend(req, resp); break;
                default: resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            }
        } catch (SQLException e) {
            throw new ServletException("Database error - check db.properties and run database/setup.sql", e);
        }
    }

    private void register(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException, SQLException {
        String name = Web.param(req, "fullName"), email = Web.param(req, "email").toLowerCase();
        String pw = req.getParameter("password") == null ? "" : req.getParameter("password");
        Map<String, String> errors = new LinkedHashMap<>();
        if (!name.matches("[A-Za-z .]{3,60}")) errors.put("fullName", "3-60 letters, spaces or dots");
        if (!Web.isEmail(email)) errors.put("email", "Enter a valid email");
        if (pw.length() < 8 || !pw.matches(".*[A-Za-z].*") || !pw.matches(".*\\d.*")) errors.put("password", "At least 8 characters with a letter and a digit");
        else if (!pw.equals(req.getParameter("confirm"))) errors.put("confirm", "Passwords do not match");

        AppUser existing = errors.isEmpty() ? dao.findByEmail(email) : null;
        if (existing != null && existing.isVerified()) errors.put("email", "This email is already registered - log in or reset the password");
        if (!errors.isEmpty()) {
            req.setAttribute("errors", errors);
            Web.view(req, resp, "m03-register.jsp");
            return;
        }

        int userId;
        if (existing == null) {
            userId = dao.create(name, email, PasswordUtil.hash(pw));
        } else {                                                    // registered before but never verified: start again
            userId = existing.getId();
            dao.updatePassword(userId, PasswordUtil.hash(pw));
        }
        sendVerification(userId, name, email);
        req.setAttribute("email", email);
        Web.view(req, resp, "m03-check-email.jsp");
    }

    private void sendVerification(int userId, String name, String email) throws SQLException {
        String token = TokenUtil.newToken();                        // the e-mail gets the token, the DB gets its hash
        dao.saveToken(userId, VERIFY, TokenUtil.sha256(token), new Timestamp(System.currentTimeMillis() + VERIFY_VALID_MS));
        String link = MailService.get().getBaseUrl() + "/m03/verify?token=" + token;
        MailService.get().sendAsync(Email.to(email)
                .subject("Verify your e-mail address")
                .text("Hi " + name + ",\n\nPlease confirm your e-mail address by opening this link (valid for 24 hours):\n" + link
                        + "\n\nIf you did not create an account, ignore this e-mail.")
                .html("<div style='font-family:Arial,sans-serif;max-width:520px'><h2 style='color:#1e3a8a'>Welcome, " + html(name) + "!</h2>"
                        + "<p>Please confirm your e-mail address to activate your account.</p>"
                        + "<p><a href='" + html(link) + "' style='background:#2563eb;color:#fff;padding:12px 20px;border-radius:6px;text-decoration:none;display:inline-block'>Verify my e-mail</a></p>"
                        + "<p style='color:#6b7280;font-size:13px'>Or copy this link: " + html(link) + "<br>The link is valid for 24 hours and works once.</p>"
                        + "<p style='color:#6b7280;font-size:13px'>If you did not create an account, ignore this e-mail.</p></div>"));
    }

    private void verify(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException, SQLException {
        String token = Web.param(req, "token");
        UserDAO.Token t = token.isEmpty() ? null : dao.findValidByHash(VERIFY, TokenUtil.sha256(token), new Timestamp(System.currentTimeMillis()));
        if (t == null) {
            req.setAttribute("error", "This verification link is invalid, already used or expired. Request a new one below.");
            Web.view(req, resp, "m03-resend.jsp");
            return;
        }
        dao.markUsed(t.id);
        dao.markVerified(t.userId);
        AppUser u = dao.findById(t.userId);
        MailService.get().sendAsync(Email.to(u.getEmail())
                .subject("Your account is active")
                .text("Hi " + u.getFullName() + ",\n\nYour e-mail is verified. You can now log in and join the group chat.\n" + MailService.get().getBaseUrl() + "/m03/login"));
        Web.flash(req, "ok", "E-mail verified! You can log in now.");
        Web.redirect(req, resp, "/m03/login");
    }

    private void resend(HttpServletRequest req, HttpServletResponse resp) throws IOException, SQLException {
        String email = Web.param(req, "email").toLowerCase();
        AppUser u = Web.isEmail(email) ? dao.findByEmail(email) : null;
        if (u != null && !u.isVerified() && dao.countRecent(u.getId(), VERIFY, 15) < 3) sendVerification(u.getId(), u.getFullName(), u.getEmail());
        // Same answer in every case, so this page cannot be used to find out who has an account
        Web.flash(req, "info", "If that e-mail belongs to an unverified account, a new link has been sent.");
        Web.redirect(req, resp, "/m03/login");
    }

    private void login(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException, SQLException {
        String email = Web.param(req, "email").toLowerCase();
        AppUser u = dao.findByEmail(email);
        boolean ok = u != null && PasswordUtil.verify(req.getParameter("password") == null ? "" : req.getParameter("password"), u.getPasswordHash());
        if (!ok) {
            req.setAttribute("error", "Wrong e-mail or password");
            Web.view(req, resp, "m03-login.jsp");
            return;
        }
        if (!u.isVerified()) {
            req.setAttribute("error", "Please verify your e-mail first. Check your inbox (or the Outbox page in console mode).");
            req.setAttribute("unverified", true);
            Web.view(req, resp, "m03-login.jsp");
            return;
        }
        req.getSession();
        req.changeSessionId();                                     // prevents session fixation
        u.setPasswordHash(null);                                    // never keep the hash in the session
        req.getSession().setAttribute("user", u);
        Web.flash(req, "ok", "Welcome, " + u.getFullName() + "!");
        Web.redirect(req, resp, "/m03/home");
    }
}
