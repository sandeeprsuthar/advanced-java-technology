package com.sandeeprsuthar.ajt.unit7.dao;

import com.sandeeprsuthar.ajt.unit7.bean.ResultBean;
import com.sandeeprsuthar.ajt.unit7.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * J14 - Loads marksheets from MySQL and ranks the class by SGPA.
 *
 * @author sandeeprsuthar
 */
public class ResultDAO {

    public ResultBean find(String enrollment) throws SQLException {
        try (Connection con = DBUtil.getConnection()) {
            ResultBean r;
            try (PreparedStatement ps = con.prepareStatement("SELECT * FROM result_student WHERE enrollment = ?")) {
                ps.setString(1, enrollment == null ? "" : enrollment.trim().toUpperCase());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) return null;
                    r = new ResultBean();
                    r.setEnrollment(rs.getString("enrollment")); r.setName(rs.getString("name"));
                    r.setBranch(rs.getString("branch")); r.setSemester(rs.getInt("semester"));
                }
            }
            String sql = "SELECT s.code, s.name, s.credits, m.internal, m.external FROM mark m JOIN subject s ON s.code = m.subject_code "
                       + "WHERE m.enrollment = ? ORDER BY s.code";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, r.getEnrollment());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) r.getSubjects().add(new ResultBean.SubjectRow(rs.getString(1), rs.getString(2), rs.getInt(3), rs.getInt(4), rs.getInt(5)));
                }
            }
            return r;
        }
    }

    /** All students of the class, best SGPA first, with rank set. */
    public List<ResultBean> classRanking() throws SQLException {
        List<String> ids = new ArrayList<>();
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT enrollment FROM result_student ORDER BY enrollment");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) ids.add(rs.getString(1));
        }
        List<ResultBean> all = new ArrayList<>();
        for (String id : ids) all.add(find(id));
        all.sort(Comparator.comparing(ResultBean::isPassed).reversed().thenComparing(Comparator.comparingDouble(ResultBean::getSgpa).reversed()));
        for (int i = 0; i < all.size(); i++) all.get(i).setRank(i + 1);
        return all;
    }
}
