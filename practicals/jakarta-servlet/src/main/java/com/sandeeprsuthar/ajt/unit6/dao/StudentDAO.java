package com.sandeeprsuthar.ajt.unit6.dao;

import com.sandeeprsuthar.ajt.unit6.model.Student;
import com.sandeeprsuthar.ajt.unit6.util.DBUtil;
import com.sandeeprsuthar.ajt.unit6.util.PasswordUtil;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Student account data access for Unit 6.
 *
 * @author sandeeprsuthar
 */
public class StudentDAO {

    public boolean enrollmentExists(String enrollment) throws SQLException { return exists("enrollment", enrollment); }
    public boolean emailExists(String email) throws SQLException { return exists("email", email); }

    private boolean exists(String column, String value) throws SQLException {
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT 1 FROM student_account WHERE " + column + " = ?")) {
            ps.setString(1, value);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    public int register(Student s, String password) throws SQLException {
        String sql = "INSERT INTO student_account (enrollment, full_name, email, mobile, gender, branch, semester, dob, skills, password_hash) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, s.getEnrollment()); ps.setString(2, s.getFullName()); ps.setString(3, s.getEmail());
            ps.setString(4, s.getMobile()); ps.setString(5, s.getGender()); ps.setString(6, s.getBranch());
            ps.setInt(7, s.getSemester()); ps.setDate(8, Date.valueOf(s.getDob())); ps.setString(9, s.getSkills());
            ps.setString(10, PasswordUtil.hash(password));
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) { return k.next() ? k.getInt(1) : 0; }
        }
    }

    /** Returns the student when enrollment and password match, otherwise null. */
    public Student login(String enrollment, String password) throws SQLException {
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM student_account WHERE enrollment = ?")) {
            ps.setString(1, enrollment == null ? "" : enrollment.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && PasswordUtil.verify(password == null ? "" : password, rs.getString("password_hash"))) return map(rs);
                return null;
            }
        }
    }

    public List<Student> findAll() throws SQLException {
        List<Student> list = new ArrayList<>();
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM student_account WHERE role = 'STUDENT' ORDER BY enrollment");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public Student findById(int id) throws SQLException {
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM student_account WHERE id = ? AND role = 'STUDENT'")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        }
    }

    private Student map(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setId(rs.getInt("id")); s.setEnrollment(rs.getString("enrollment")); s.setFullName(rs.getString("full_name"));
        s.setEmail(rs.getString("email")); s.setMobile(rs.getString("mobile")); s.setGender(rs.getString("gender"));
        s.setBranch(rs.getString("branch")); s.setSemester(rs.getInt("semester")); s.setDob(rs.getDate("dob").toLocalDate());
        s.setSkills(rs.getString("skills")); s.setRole(rs.getString("role"));
        return s;
    }
}
