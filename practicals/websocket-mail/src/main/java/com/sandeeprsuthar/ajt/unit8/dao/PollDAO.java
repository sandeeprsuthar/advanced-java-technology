package com.sandeeprsuthar.ajt.unit8.dao;

import com.sandeeprsuthar.ajt.unit8.util.DBUtil;
import com.sandeeprsuthar.ajt.unit8.util.Json;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * W04 - Poll votes in MySQL.
 *
 * @author sandeeprsuthar
 */
public class PollDAO {

    /** Adds one vote. Returns the option label, or null if the option does not belong to the poll. */
    public String vote(int pollId, int optionId) throws SQLException {
        try (Connection con = DBUtil.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement("UPDATE poll_option SET votes = votes + 1 WHERE id = ? AND poll_id = ?")) {
                ps.setInt(1, optionId);
                ps.setInt(2, pollId);
                if (ps.executeUpdate() == 0) return null;
            }
            try (PreparedStatement ps = con.prepareStatement("SELECT label FROM poll_option WHERE id = ?")) {
                ps.setInt(1, optionId);
                try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getString(1) : null; }
            }
        }
    }

    /** {"type":"results","question":"...","total":7,"options":[{"id":1,"label":"...","votes":3}, ...]} */
    public String resultsJson(int pollId) throws SQLException {
        String question = "";
        StringBuilder options = new StringBuilder("[");
        int total = 0;
        try (Connection con = DBUtil.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement("SELECT question FROM poll WHERE id = ?")) {
                ps.setInt(1, pollId);
                try (ResultSet rs = ps.executeQuery()) { if (rs.next()) question = rs.getString(1); }
            }
            try (PreparedStatement ps = con.prepareStatement("SELECT id, label, votes FROM poll_option WHERE poll_id = ? ORDER BY id")) {
                ps.setInt(1, pollId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        if (options.length() > 1) options.append(',');
                        options.append(Json.object("id", rs.getInt(1), "label", rs.getString(2), "votes", rs.getInt(3)));
                        total += rs.getInt(3);
                    }
                }
            }
        }
        return Json.object("type", "results", "question", question, "total", total, "options", Json.raw(options.append(']').toString()));
    }
}
