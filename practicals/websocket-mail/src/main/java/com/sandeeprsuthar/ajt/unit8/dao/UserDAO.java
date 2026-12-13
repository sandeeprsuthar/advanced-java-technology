package com.sandeeprsuthar.ajt.unit8.dao;

import com.sandeeprsuthar.ajt.unit8.model.AppUser;
import com.sandeeprsuthar.ajt.unit8.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

/**
 * M03/M04 - Users and their one-time tokens (verification links and OTPs).
 *
 * @author sandeeprsuthar
 */
public class UserDAO {

    /** A token row: what is needed to check a link or an OTP. */
    public static final class Token {
        public int id, userId, attempts;
        public String tokenHash;
        public Timestamp expiresAt;
    }

    public AppUser findByEmail(String email) throws SQLException {
        return findOne("SELECT * FROM app_user WHERE email = ?", email == null ? "" : email.trim().toLowerCase());
    }

    public AppUser findById(int id) throws SQLException {
        return findOne("SELECT * FROM app_user WHERE id = ?", id);
    }

    public int create(String fullName, String email, String passwordHash) throws SQLException {
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement("INSERT INTO app_user (full_name, email, password_hash) VALUES (?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, fullName);
            ps.setString(2, email);
            ps.setString(3, passwordHash);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) { rs.next(); return rs.getInt(1); }
        }
    }

    public void markVerified(int userId) throws SQLException {
        update("UPDATE app_user SET verified = 1 WHERE id = ?", userId);
    }

    public void updatePassword(int userId, String hash) throws SQLException {
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE app_user SET password_hash = ? WHERE id = ?")) {
            ps.setString(1, hash);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    // ------------------------------------------------------------------ tokens

    /** Saves a new token and cancels older unused tokens of the same purpose (only the newest link/OTP works). */
    public void saveToken(int userId, String purpose, String tokenHash, Timestamp expiresAt) throws SQLException {
        try (Connection con = DBUtil.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement("UPDATE user_token SET used = 1 WHERE user_id = ? AND purpose = ? AND used = 0")) {
                ps.setInt(1, userId);
                ps.setString(2, purpose);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = con.prepareStatement("INSERT INTO user_token (user_id, purpose, token_hash, expires_at) VALUES (?, ?, ?, ?)")) {
                ps.setInt(1, userId);
                ps.setString(2, purpose);
                ps.setString(3, tokenHash);
                ps.setTimestamp(4, expiresAt);
                ps.executeUpdate();
            }
        }
    }

    /** VERIFY links: find an unused, unexpired token by its hash. */
    public Token findValidByHash(String purpose, String tokenHash, Timestamp now) throws SQLException {
        String sql = "SELECT id, user_id, token_hash, expires_at, attempts FROM user_token WHERE purpose = ? AND token_hash = ? AND used = 0 AND expires_at > ?";
        try (Connection con = DBUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, purpose);
            ps.setString(2, tokenHash);
            ps.setTimestamp(3, now);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? token(rs) : null; }
        }
    }

    /** RESET OTPs: the user's newest active OTP. */
    public Token findActive(int userId, String purpose, Timestamp now) throws SQLException {
        String sql = "SELECT id, user_id, token_hash, expires_at, attempts FROM user_token WHERE user_id = ? AND purpose = ? AND used = 0 AND expires_at > ? ORDER BY id DESC LIMIT 1";
        try (Connection con = DBUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, purpose);
            ps.setTimestamp(3, now);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? token(rs) : null; }
        }
    }

    /** How many tokens of this purpose were created for the user in the last N minutes (limits resend spam).
     *  NOW() is the database clock, the same clock that filled created_at. */
    public int countRecent(int userId, String purpose, int minutes) throws SQLException {
        String sql = "SELECT COUNT(*) FROM user_token WHERE user_id = ? AND purpose = ? AND created_at > NOW() - INTERVAL ? MINUTE";
        try (Connection con = DBUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, purpose);
            ps.setInt(3, minutes);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
        }
    }

    public void addAttempt(int tokenId) throws SQLException { update("UPDATE user_token SET attempts = attempts + 1 WHERE id = ?", tokenId); }

    public void markUsed(int tokenId) throws SQLException { update("UPDATE user_token SET used = 1 WHERE id = ?", tokenId); }

    // ------------------------------------------------------------------ helpers

    private AppUser findOne(String sql, Object param) throws SQLException {
        try (Connection con = DBUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                AppUser u = new AppUser();
                u.setId(rs.getInt("id"));
                u.setFullName(rs.getString("full_name"));
                u.setEmail(rs.getString("email"));
                u.setPasswordHash(rs.getString("password_hash"));
                u.setVerified(rs.getBoolean("verified"));
                return u;
            }
        }
    }

    private void update(String sql, int id) throws SQLException {
        try (Connection con = DBUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Token token(ResultSet rs) throws SQLException {
        Token t = new Token();
        t.id = rs.getInt("id");
        t.userId = rs.getInt("user_id");
        t.tokenHash = rs.getString("token_hash");
        t.expiresAt = rs.getTimestamp("expires_at");
        t.attempts = rs.getInt("attempts");
        return t;
    }
}
