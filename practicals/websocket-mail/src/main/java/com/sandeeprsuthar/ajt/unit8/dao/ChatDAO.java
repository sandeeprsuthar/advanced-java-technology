package com.sandeeprsuthar.ajt.unit8.dao;

import com.sandeeprsuthar.ajt.unit8.model.ChatMessage;
import com.sandeeprsuthar.ajt.unit8.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * W03 - Saves chat messages and loads the latest ones for a room.
 *
 * @author sandeeprsuthar
 */
public class ChatDAO {

    public void save(String room, String user, String text) throws SQLException {
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement("INSERT INTO chat_message (room, username, message) VALUES (?, ?, ?)")) {
            ps.setString(1, room);
            ps.setString(2, user);
            ps.setString(3, text);
            ps.executeUpdate();
        }
    }

    /** The last n messages of a room, oldest first. */
    public List<ChatMessage> lastMessages(String room, int n) throws SQLException {
        List<ChatMessage> list = new ArrayList<>();
        String sql = "SELECT username, message, sent_at FROM chat_message WHERE room = ? ORDER BY id DESC LIMIT ?";
        SimpleDateFormat f = new SimpleDateFormat("dd MMM HH:mm");
        try (Connection con = DBUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, room);
            ps.setInt(2, n);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ChatMessage m = new ChatMessage(ChatMessage.Type.HISTORY, rs.getString(1), rs.getString(2));
                    m.setTime(f.format(rs.getTimestamp(3)));
                    list.add(m);
                }
            }
        }
        Collections.reverse(list);
        return list;
    }

    public int count(String room) throws SQLException {
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM chat_message WHERE room = ?")) {
            ps.setString(1, room);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
        }
    }
}
