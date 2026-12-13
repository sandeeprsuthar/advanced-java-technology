package com.sandeeprsuthar.ajt.unit5.dao;

import com.sandeeprsuthar.ajt.unit5.model.Product;
import com.sandeeprsuthar.ajt.unit5.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * P05 - Product data access.
 *
 * @author sandeeprsuthar
 */
public class ProductDAO {

    public List<Product> findAll(String category) throws SQLException {
        boolean filter = category != null && !category.isEmpty();
        String sql = "SELECT * FROM product" + (filter ? " WHERE category = ?" : "") + " ORDER BY category, name";
        List<Product> list = new ArrayList<>();
        try (Connection con = DBUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            if (filter) ps.setString(1, category);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public Product findById(int id) throws SQLException {
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM product WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        }
    }

    public List<String> categories() throws SQLException {
        List<String> list = new ArrayList<>();
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT DISTINCT category FROM product ORDER BY category");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(rs.getString(1));
        }
        return list;
    }

    private Product map(ResultSet rs) throws SQLException {
        return new Product(rs.getInt("id"), rs.getString("name"), rs.getString("category"),
                rs.getDouble("price"), rs.getInt("stock"), rs.getString("description"));
    }
}
