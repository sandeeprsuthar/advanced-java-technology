package com.sandeeprsuthar.ajt.unit5.dao;

import com.sandeeprsuthar.ajt.unit5.model.User;
import com.sandeeprsuthar.ajt.unit5.util.DBUtil;
import com.sandeeprsuthar.ajt.unit5.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * P07 - User data access: login check, registration and listing.
 *
 * @author sandeeprsuthar
 */
public class UserDAO {

    /** Returns the user if the username and password match, otherwise null. */
    public User authenticate(String username, String password) throws SQLException {
        String sql = "SELECT * FROM app_user WHERE username = ?";
        try (Connection con = DBUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                String expected = rs.getString("password_hash");
                String actual = PasswordUtil.hash(rs.getString("salt"), password);
                return expected.equalsIgnoreCase(actual) ? map(rs) : null;
            }
        }
    }

    public boolean usernameExists(String username) throws SQLException {
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT 1 FROM app_user WHERE username = ?")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    public void register(String username, String password, String fullName, String email) throws SQLException {
        String salt = PasswordUtil.newSalt();
        String sql = "INSERT INTO app_user (username, salt, password_hash, full_name, email, role) VALUES (?, ?, ?, ?, ?, 'USER')";
        try (Connection con = DBUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username); ps.setString(2, salt); ps.setString(3, PasswordUtil.hash(salt, password));
            ps.setString(4, fullName); ps.setString(5, email);
            ps.executeUpdate();
        }
    }

    public List<User> findAll() throws SQLException {
        List<User> list = new ArrayList<>();
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM app_user ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    private User map(ResultSet rs) throws SQLException {
        return new User(rs.getInt("id"), rs.getString("username"), rs.getString("full_name"),
                rs.getString("email"), rs.getString("role"));
    }
}
