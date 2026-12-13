package com.sandeeprsuthar.ajt.unit6.dao;

import com.sandeeprsuthar.ajt.unit6.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * S15 - Metadata of uploaded files (the bytes are stored on disk, not in the database).
 *
 * @author sandeeprsuthar
 */
public class UploadDAO {

    public void save(String original, String stored, String type, long size, String user) throws SQLException {
        String sql = "INSERT INTO uploaded_file (original_name, stored_name, content_type, size_bytes, uploaded_by) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, original); ps.setString(2, stored); ps.setString(3, type); ps.setLong(4, size); ps.setString(5, user);
            ps.executeUpdate();
        }
    }

    public List<Map<String, Object>> byUser(String user) throws SQLException {
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM uploaded_file WHERE uploaded_by = ? ORDER BY id DESC")) {
            ps.setString(1, user);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(row(rs)); }
        }
        return list;
    }

    public Map<String, Object> find(int id, String user) throws SQLException {
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM uploaded_file WHERE id = ? AND uploaded_by = ?")) {
            ps.setInt(1, id); ps.setString(2, user);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? row(rs) : null; }
        }
    }

    private Map<String, Object> row(ResultSet rs) throws SQLException {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", rs.getInt("id")); m.put("original", rs.getString("original_name")); m.put("stored", rs.getString("stored_name"));
        m.put("type", rs.getString("content_type")); m.put("size", rs.getLong("size_bytes")); m.put("at", rs.getTimestamp("uploaded_at"));
        return m;
    }
}
