package com.sandeeprsuthar.ajt.unit5.dao;

import com.sandeeprsuthar.ajt.unit5.model.StudentBean;
import com.sandeeprsuthar.ajt.unit5.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * P03 / P04 - Data Access Object: the ONLY class that writes SQL for students.
 * Controllers call these methods and never touch JDBC directly.
 *
 * @author sandeeprsuthar
 */
public class StudentDAO {

    public List<StudentBean> findAll(String search, String branch) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT * FROM student WHERE 1=1");
        List<String> params = new ArrayList<>();
        if (search != null && !search.trim().isEmpty()) {
            sql.append(" AND (name LIKE ? OR roll_no LIKE ? OR email LIKE ?)");
            String like = "%" + search.trim() + "%";
            params.add(like); params.add(like); params.add(like);
        }
        if (branch != null && !branch.isEmpty()) {
            sql.append(" AND branch = ?");
            params.add(branch);
        }
        sql.append(" ORDER BY roll_no");

        List<StudentBean> list = new ArrayList<>();
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setString(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public StudentBean findById(int id) throws SQLException {
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM student WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public boolean rollNoExists(String rollNo, int exceptId) throws SQLException {
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT 1 FROM student WHERE roll_no = ? AND id <> ?")) {
            ps.setString(1, rollNo);
            ps.setInt(2, exceptId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    public void insert(StudentBean s) throws SQLException {
        String sql = "INSERT INTO student (roll_no, name, email, branch, cgpa) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, s.getRollNo()); ps.setString(2, s.getName()); ps.setString(3, s.getEmail());
            ps.setString(4, s.getBranch()); ps.setDouble(5, s.getCgpa());
            ps.executeUpdate();
        }
    }

    public void update(StudentBean s) throws SQLException {
        String sql = "UPDATE student SET roll_no = ?, name = ?, email = ?, branch = ?, cgpa = ? WHERE id = ?";
        try (Connection con = DBUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, s.getRollNo()); ps.setString(2, s.getName()); ps.setString(3, s.getEmail());
            ps.setString(4, s.getBranch()); ps.setDouble(5, s.getCgpa()); ps.setInt(6, s.getId());
            ps.executeUpdate();
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM student WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    private StudentBean map(ResultSet rs) throws SQLException {
        return new StudentBean(rs.getInt("id"), rs.getString("roll_no"), rs.getString("name"),
                rs.getString("email"), rs.getString("branch"), rs.getDouble("cgpa"));
    }
}
