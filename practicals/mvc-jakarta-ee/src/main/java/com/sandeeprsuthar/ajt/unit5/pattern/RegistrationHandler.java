package com.sandeeprsuthar.ajt.unit5.pattern;

import com.sandeeprsuthar.ajt.unit5.dao.UserDAO;

import java.sql.SQLException;
import java.util.Map;

/**
 * P07 - CHAIN OF RESPONSIBILITY written by hand: registration validation.
 *
 * Each handler checks ONE rule. If the rule fails it returns an error and the chain
 * stops; otherwise it passes the form to the next handler. The order is set when the
 * chain is built, and handlers can be added, removed or reordered without changing
 * the others.
 *
 *   RequiredFields -> UsernameFormat -> Email -> PasswordStrength -> PasswordsMatch -> UniqueUsername
 *
 * @author sandeeprsuthar
 */
public abstract class RegistrationHandler {

    private RegistrationHandler next;

    /** Links the next handler and returns it, so chains can be written fluently. */
    public RegistrationHandler then(RegistrationHandler next) {
        this.next = next;
        return next;
    }

    /** Returns null when every handler passed, otherwise "HandlerName: message". */
    public String handle(Map<String, String> form) throws SQLException {
        String error = check(form);
        if (error != null) return getClass().getSimpleName() + ": " + error;   // handled -> stop
        return next == null ? null : next.handle(form);                         // pass on
    }

    protected abstract String check(Map<String, String> form) throws SQLException;

    /** Builds the standard chain. */
    public static RegistrationHandler standardChain(UserDAO dao) {
        RegistrationHandler head = new RequiredFields();
        head.then(new UsernameFormat())
            .then(new EmailFormat())
            .then(new PasswordStrength())
            .then(new PasswordsMatch())
            .then(new UniqueUsername(dao));
        return head;
    }

    // ---------------- concrete handlers ----------------

    public static class RequiredFields extends RegistrationHandler {
        protected String check(Map<String, String> f) {
            for (String k : new String[]{"username", "fullName", "email", "password", "confirm"}) {
                String v = f.get(k);
                if (v == null || v.trim().isEmpty()) return k + " is required";
            }
            return null;
        }
    }

    public static class UsernameFormat extends RegistrationHandler {
        protected String check(Map<String, String> f) {
            return f.get("username").matches("[a-z][a-z0-9_]{3,19}") ? null
                    : "username must be 4-20 lowercase letters, digits or _ and start with a letter";
        }
    }

    public static class EmailFormat extends RegistrationHandler {
        protected String check(Map<String, String> f) {
            return f.get("email").matches("^[\\w.+-]+@[\\w-]+\\.[\\w.]+$") ? null : "email is not valid";
        }
    }

    public static class PasswordStrength extends RegistrationHandler {
        protected String check(Map<String, String> f) {
            String p = f.get("password");
            if (p.length() < 8) return "password needs at least 8 characters";
            if (!p.matches(".*\\d.*")) return "password needs a digit";
            if (!p.matches(".*[A-Z].*")) return "password needs an uppercase letter";
            return null;
        }
    }

    public static class PasswordsMatch extends RegistrationHandler {
        protected String check(Map<String, String> f) {
            return f.get("password").equals(f.get("confirm")) ? null : "passwords do not match";
        }
    }

    public static class UniqueUsername extends RegistrationHandler {
        private final UserDAO dao;
        public UniqueUsername(UserDAO dao) { this.dao = dao; }
        protected String check(Map<String, String> f) throws SQLException {      // runs last: only hits the DB if all else passed
            return dao.usernameExists(f.get("username")) ? "username '" + f.get("username") + "' is taken" : null;
        }
    }
}
