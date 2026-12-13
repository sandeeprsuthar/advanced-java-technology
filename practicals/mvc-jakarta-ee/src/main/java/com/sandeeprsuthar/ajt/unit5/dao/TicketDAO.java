package com.sandeeprsuthar.ajt.unit5.dao;

import com.sandeeprsuthar.ajt.unit5.model.Ticket;
import com.sandeeprsuthar.ajt.unit5.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * P08 - Help-desk ticket data access.
 *
 * @author sandeeprsuthar
 */
public class TicketDAO {

    public int create(Ticket t) throws SQLException {
        String sql = "INSERT INTO ticket (title, description, category, priority, status, raised_by, assigned_to, sla_hours) "
                   + "VALUES (?, ?, ?, ?, 'OPEN', ?, ?, ?)";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, t.getTitle()); ps.setString(2, t.getDescription()); ps.setString(3, t.getCategory());
            ps.setString(4, t.getPriority()); ps.setString(5, t.getRaisedBy()); ps.setString(6, t.getAssignedTo());
            ps.setInt(7, t.getSlaHours());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) { return keys.next() ? keys.getInt(1) : 0; }
        }
    }

    /** Users see their own tickets; agents and admins see all (or only those assigned to a queue). */
    public List<Ticket> find(String raisedBy, String status) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT * FROM ticket WHERE 1=1");
        List<String> params = new ArrayList<>();
        if (raisedBy != null) { sql.append(" AND raised_by = ?"); params.add(raisedBy); }
        if (status != null && !status.isEmpty()) { sql.append(" AND status = ?"); params.add(status); }
        sql.append(" ORDER BY FIELD(priority,'CRITICAL','HIGH','MEDIUM','LOW'), id DESC");
        List<Ticket> list = new ArrayList<>();
        try (Connection con = DBUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setString(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        }
        return list;
    }

    public Ticket findById(int id) throws SQLException {
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM ticket WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        }
    }

    public void updateStatus(int id, String status) throws SQLException {
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE ticket SET status = ? WHERE id = ?")) {
            ps.setString(1, status);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public Map<String, Integer> countByStatus() throws SQLException {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (String s : new String[]{"OPEN", "IN_PROGRESS", "RESOLVED", "CLOSED"}) counts.put(s, 0);
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT status, COUNT(*) FROM ticket GROUP BY status");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) counts.put(rs.getString(1), rs.getInt(2));
        }
        return counts;
    }

    private Ticket map(ResultSet rs) throws SQLException {
        Ticket t = new Ticket();
        t.setId(rs.getInt("id")); t.setTitle(rs.getString("title")); t.setDescription(rs.getString("description"));
        t.setCategory(rs.getString("category")); t.setPriority(rs.getString("priority")); t.setStatus(rs.getString("status"));
        t.setRaisedBy(rs.getString("raised_by")); t.setAssignedTo(rs.getString("assigned_to")); t.setSlaHours(rs.getInt("sla_hours"));
        t.setCreatedAt(rs.getTimestamp("created_at")); t.setUpdatedAt(rs.getTimestamp("updated_at"));
        return t;
    }
}
