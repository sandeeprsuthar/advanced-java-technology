package com.sandeeprsuthar.ajt.unit7.dao;

import com.sandeeprsuthar.ajt.unit7.bean.UserBean;
import com.sandeeprsuthar.ajt.unit7.util.DBUtil;
import com.sandeeprsuthar.ajt.unit7.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * J13 - Data access for user profiles.
 *
 * @author sandeeprsuthar
 */
public class ProfileDAO {

    public UserBean login(String username, String password) throws SQLException {
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM user_profile WHERE username = ?")) {
            ps.setString(1, username == null ? "" : username.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                boolean ok = rs.getString("password_hash").equalsIgnoreCase(PasswordUtil.hash(rs.getString("salt"), password == null ? "" : password));
                return ok ? map(rs) : null;
            }
        }
    }

    public UserBean findById(int id) throws SQLException {
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM user_profile WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        }
    }

    public boolean emailTakenByOther(String email, int id) throws SQLException {
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT 1 FROM user_profile WHERE email = ? AND id <> ?")) {
            ps.setString(1, email);
            ps.setInt(2, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    /** Updates ONLY the logged-in user's own row (id comes from the session, never from the form). */
    public void update(UserBean u) throws SQLException {
        String sql = "UPDATE user_profile SET full_name = ?, email = ?, phone = ?, city = ?, bio = ? WHERE id = ?";
        try (Connection con = DBUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getFullName()); ps.setString(2, u.getEmail()); ps.setString(3, u.getPhone());
            ps.setString(4, u.getCity()); ps.setString(5, u.getBio()); ps.setInt(6, u.getId());
            ps.executeUpdate();
        }
    }

    public boolean changePassword(int id, String oldPassword, String newPassword) throws SQLException {
        try (Connection con = DBUtil.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement("SELECT salt, password_hash FROM user_profile WHERE id = ?")) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next() || !rs.getString(2).equalsIgnoreCase(PasswordUtil.hash(rs.getString(1), oldPassword))) return false;
                }
            }
            String salt = PasswordUtil.newSalt();
            try (PreparedStatement ps = con.prepareStatement("UPDATE user_profile SET salt = ?, password_hash = ? WHERE id = ?")) {
                ps.setString(1, salt);
                ps.setString(2, PasswordUtil.hash(salt, newPassword));
                ps.setInt(3, id);
                return ps.executeUpdate() == 1;
            }
        }
    }

    private UserBean map(ResultSet rs) throws SQLException {
        UserBean u = new UserBean();
        u.setId(rs.getInt("id")); u.setUsername(rs.getString("username")); u.setFullName(rs.getString("full_name"));
        u.setEmail(rs.getString("email")); u.setPhone(rs.getString("phone")); u.setCity(rs.getString("city"));
        u.setBio(rs.getString("bio")); u.setUpdatedAt(rs.getTimestamp("updated_at"));
        return u;
    }
}
