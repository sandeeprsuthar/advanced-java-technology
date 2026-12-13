package com.sandeeprsuthar.ajt.unit6.dao;

import com.sandeeprsuthar.ajt.unit6.util.DBUtil;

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
 * S16 - Products and orders. placeOrder() runs as ONE transaction: stock is reduced,
 * the order and its items are inserted, and if anything fails everything is rolled back.
 *
 * @author sandeeprsuthar
 */
public class ShopDAO {

    public Map<Integer, Map<String, Object>> products() throws SQLException {
        Map<Integer, Map<String, Object>> map = new LinkedHashMap<>();
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM product ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> p = new LinkedHashMap<>();
                p.put("id", rs.getInt("id")); p.put("name", rs.getString("name"));
                p.put("price", rs.getDouble("price")); p.put("stock", rs.getInt("stock"));
                map.put(rs.getInt("id"), p);
            }
        }
        return map;
    }

    /** cart: productId -> quantity. Returns the new order id. */
    public int placeOrder(String customer, Map<Integer, Integer> cart) throws SQLException {
        try (Connection con = DBUtil.getConnection()) {
            con.setAutoCommit(false);
            try {
                double total = 0;
                Map<Integer, Double> prices = new LinkedHashMap<>();
                for (Map.Entry<Integer, Integer> e : cart.entrySet()) {
                    // Reduce stock only if enough is left (prevents overselling when two users buy at once)
                    try (PreparedStatement ps = con.prepareStatement("UPDATE product SET stock = stock - ? WHERE id = ? AND stock >= ?")) {
                        ps.setInt(1, e.getValue()); ps.setInt(2, e.getKey()); ps.setInt(3, e.getValue());
                        if (ps.executeUpdate() == 0) throw new SQLException("Not enough stock for product " + e.getKey());
                    }
                    try (PreparedStatement ps = con.prepareStatement("SELECT price FROM product WHERE id = ?")) {
                        ps.setInt(1, e.getKey());
                        try (ResultSet rs = ps.executeQuery()) { rs.next(); prices.put(e.getKey(), rs.getDouble(1)); }
                    }
                    total += prices.get(e.getKey()) * e.getValue();
                }
                int orderId;
                try (PreparedStatement ps = con.prepareStatement("INSERT INTO customer_order (customer, total) VALUES (?, ?)", Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, customer); ps.setDouble(2, total);
                    ps.executeUpdate();
                    try (ResultSet k = ps.getGeneratedKeys()) { k.next(); orderId = k.getInt(1); }
                }
                try (PreparedStatement ps = con.prepareStatement("INSERT INTO order_item (order_id, product_id, quantity, price) VALUES (?, ?, ?, ?)")) {
                    for (Map.Entry<Integer, Integer> e : cart.entrySet()) {
                        ps.setInt(1, orderId); ps.setInt(2, e.getKey()); ps.setInt(3, e.getValue()); ps.setDouble(4, prices.get(e.getKey()));
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                con.commit();
                return orderId;
            } catch (SQLException e) {
                con.rollback();                                   // undo the stock changes too
                throw e;
            }
        }
    }

    public List<String[]> orders(String customer) throws SQLException {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT o.id, o.total, o.created_at, GROUP_CONCAT(CONCAT(p.name, ' x', i.quantity) SEPARATOR ', ') items "
                   + "FROM customer_order o JOIN order_item i ON i.order_id = o.id JOIN product p ON p.id = i.product_id "
                   + "WHERE o.customer = ? GROUP BY o.id, o.total, o.created_at ORDER BY o.id DESC";
        try (Connection con = DBUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, customer);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(new String[]{rs.getString("id"), rs.getString("items"),
                        String.format("%.2f", rs.getDouble("total")), rs.getString("created_at")});
            }
        }
        return list;
    }
}
