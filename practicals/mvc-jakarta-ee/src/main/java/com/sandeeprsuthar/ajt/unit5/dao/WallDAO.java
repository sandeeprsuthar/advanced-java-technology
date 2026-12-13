package com.sandeeprsuthar.ajt.unit5.dao;

import com.sandeeprsuthar.ajt.unit5.model.WallPost;
import com.sandeeprsuthar.ajt.unit5.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * P06 - Comment wall data access.
 *
 * @author sandeeprsuthar
 */
public class WallDAO {

    public void add(String author, String message) throws SQLException {
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement("INSERT INTO wall_post (author, message) VALUES (?, ?)")) {
            ps.setString(1, author);
            ps.setString(2, message);
            ps.executeUpdate();
        }
    }

    public List<WallPost> latest(int limit) throws SQLException {
        List<WallPost> list = new ArrayList<>();
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM wall_post ORDER BY id DESC LIMIT ?")) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(new WallPost(rs.getInt("id"), rs.getString("author"),
                        rs.getString("message"), rs.getTimestamp("created_at")));
            }
        }
        return list;
    }
}
