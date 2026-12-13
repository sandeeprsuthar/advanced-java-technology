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

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.SQLException;
import java.sql.Timestamp;

import static com.sandeeprsuthar.ajt.unit8.util.TokenUtil.html;

/**
 * M04 - Real world: "Forgot password?" with a 6-digit OTP sent by e-mail.
 *
 *   /m04/forgot  enter e-mail -> OTP e-mailed (valid 10 minutes)
 *   /m04/reset   enter OTP + new password
 *
 * Security rules used by real banks and portals:
 *   - the same message is shown whether or not the e-mail exists (no account discovery)
 *   - only the SHA-256 hash of the OTP is stored; it expires and works once
 *   - max 3 wrong attempts per OTP, max 3 OTPs per 15 minutes
 *   - a "your password was changed" alert is e-mailed afterwards
 *
 * @author sandeeprsuthar
 */
@WebServlet({"/m04/forgot", "/m04/reset"})
public class M04PasswordResetServlet extends HttpServlet {

    static final String RESET = "RESET";
    private static final int MAX_ATTEMPTS = 3, OTP_MINUTES = 10;
    private final UserDAO dao = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Web.view(req, resp, req.getServletPath().equals("/m04/forgot") ? "m04-forgot.jsp" : "m04-reset.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        try {
            if (req.getServletPath().equals("/m04/forgot")) forgot(req, resp);
            else reset(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Database error - check db.properties and run database/setup.sql", e);
        }
    }

    private void forgot(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException, SQLException {
        String email = Web.param(req, "email").toLowerCase();
        if (!Web.isEmail(email)) {
            req.setAttribute("error", "Enter a valid email");
            Web.view(req, resp, "m04-forgot.jsp");
            return;
        }
        AppUser u = dao.findByEmail(email);
        if (u != null && u.isVerified() && dao.countRecent(u.getId(), RESET, 15) < 3) {
            String otp = TokenUtil.newOtp();
            dao.saveToken(u.getId(), RESET, TokenUtil.sha256(otp), new Timestamp(System.currentTimeMillis() + OTP_MINUTES * 60_000L));
            MailService.get().sendAsync(Email.to(email)
                    .subject("Your password reset code: " + otp)
                    .text("Your one-time code is " + otp + "\nIt is valid for " + OTP_MINUTES + " minutes. Never share it with anyone.\n"
                            + "If you did not ask to reset your password, you can ignore this e-mail.")
                    .html("<div style='font-family:Arial,sans-serif'><p>Hi " + html(u.getFullName()) + ",</p><p>Your one-time code is</p>"
                            + "<p style='font-size:32px;letter-spacing:8px;font-weight:bold;color:#1e3a8a'>" + otp + "</p>"
                            + "<p>It is valid for <b>" + OTP_MINUTES + " minutes</b>. Never share it with anyone - our staff will never ask for it.</p>"
                            + "<p style='color:#6b7280;font-size:13px'>If you did not ask to reset your password, you can ignore this e-mail.</p></div>"));
        }
        req.getSession().setAttribute("resetEmail", email);
        Web.flash(req, "info", "If an account exists for that e-mail, a 6-digit code has been sent. It is valid for " + OTP_MINUTES + " minutes.");
        Web.redirect(req, resp, "/m04/reset");
    }

    private void reset(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException, SQLException {
        String email = Web.param(req, "email").toLowerCase(), otp = Web.param(req, "otp");
        String pw = req.getParameter("password") == null ? "" : req.getParameter("password");

        if (pw.length() < 8 || !pw.matches(".*[A-Za-z].*") || !pw.matches(".*\\d.*")) { fail(req, resp, "New password: at least 8 characters with a letter and a digit"); return; }
        if (!pw.equals(req.getParameter("confirm"))) { fail(req, resp, "Passwords do not match"); return; }
        if (!otp.matches("\\d{6}")) { fail(req, resp, "The code has 6 digits"); return; }

        AppUser u = dao.findByEmail(email);
        UserDAO.Token t = u == null ? null : dao.findActive(u.getId(), RESET, new Timestamp(System.currentTimeMillis()));
        if (t == null) { fail(req, resp, "The code is wrong or has expired. Request a new one."); return; }
        if (t.attempts >= MAX_ATTEMPTS) {
            dao.markUsed(t.id);
            fail(req, resp, "Too many wrong attempts. Request a new code.");
            return;
        }
        boolean match = MessageDigest.isEqual(TokenUtil.sha256(otp).getBytes(StandardCharsets.US_ASCII), t.tokenHash.getBytes(StandardCharsets.US_ASCII));
        if (!match) {
            dao.addAttempt(t.id);
            int left = MAX_ATTEMPTS - t.attempts - 1;
            if (left <= 0) dao.markUsed(t.id);
            fail(req, resp, left > 0 ? "Wrong code. " + left + " attempt(s) left." : "Wrong code. No attempts left - request a new code.");
            return;
        }

        dao.markUsed(t.id);
        dao.updatePassword(u.getId(), PasswordUtil.hash(pw));
        req.getSession().removeAttribute("resetEmail");
        MailService.get().sendAsync(Email.to(u.getEmail())
                .subject("Your password was changed")
                .text("Hi " + u.getFullName() + ",\n\nThe password of your account was changed just now.\n"
                        + "If this was not you, reset it again immediately and contact the administrator."));
        Web.flash(req, "ok", "Password changed. Log in with your new password.");
        Web.redirect(req, resp, "/m03/login");
    }

    private void fail(HttpServletRequest req, HttpServletResponse resp, String msg) throws ServletException, IOException {
        req.setAttribute("error", msg);
        Web.view(req, resp, "m04-reset.jsp");
    }
}
