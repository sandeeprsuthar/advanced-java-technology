package com.sandeeprsuthar.ajt.unit8.dao;

import com.sandeeprsuthar.ajt.unit8.mail.Email;
import com.sandeeprsuthar.ajt.unit8.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * Stores every e-mail in mail_log and reads it back for the outbox page.
 *
 * @author sandeeprsuthar
 */
public class MailLogDAO {

    private static final Logger LOG = Logger.getLogger(MailLogDAO.class.getName());

    /** Returns the new row id, or 0 if the database is not available (sending must not fail because of logging). */
    public int log(Email e, String mode, String status, String error, String raw) {
        String sql = "INSERT INTO mail_log (to_addr, cc, bcc, subject, attachments, mode, status, error, raw_eml) VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection con = DBUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cut(e.getTo(), 500));
            ps.setString(2, cut(e.getCc(), 500));
            ps.setString(3, cut(e.getBcc(), 500));
            ps.setString(4, cut(e.getSubject() == null ? "(none)" : e.getSubject().replaceAll("[\\r\\n]", " "), 200));
            ps.setString(5, cut(e.getAttachments().stream().map(Email.Attachment::getFileName).collect(Collectors.joining(", ")), 300));
            ps.setString(6, mode);
            ps.setString(7, status);
            ps.setString(8, cut(error, 500));
            ps.setString(9, raw);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) { return rs.next() ? rs.getInt(1) : 0; }
        } catch (SQLException ex) {
            LOG.warning("mail_log insert failed: " + ex.getMessage());
            return 0;
        }
    }

    public List<Map<String, Object>> latest(int limit) throws SQLException {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT id, to_addr, cc, bcc, subject, attachments, mode, status, error, created_at FROM mail_log ORDER BY id DESC LIMIT ?";
        try (Connection con = DBUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(row(rs, false)); }
        }
        return list;
    }

    public Map<String, Object> find(int id) throws SQLException {
        try (Connection con = DBUtil.getConnection(); PreparedStatement ps = con.prepareStatement("SELECT * FROM mail_log WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? row(rs, true) : null; }
        }
    }

    private Map<String, Object> row(ResultSet rs, boolean withRaw) throws SQLException {
        Map<String, Object> m = new LinkedHashMap<>();
        for (String c : new String[]{"id", "to_addr", "cc", "bcc", "subject", "attachments", "mode", "status", "error", "created_at"}) m.put(c, rs.getObject(c));
        if (withRaw) m.put("raw_eml", rs.getString("raw_eml"));
        return m;
    }

    private static String cut(String s, int max) { return s == null ? null : s.length() <= max ? s : s.substring(0, max); }
}
