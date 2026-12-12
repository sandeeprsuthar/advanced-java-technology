import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * P20 - Variation: Get AUTO_INCREMENT ids with getGeneratedKeys().
 * Useful when you insert a row and immediately need its new id
 * (for example, an order id to use in an order_items table).
 *
 * @author sandeeprsuthar
 */
public class P20_GeneratedKeys {

    public static void main(String[] args) {
        String[] names  = {"Keyboard", "Mouse", "Monitor"};
        double[] prices = {799.0, 499.0, 8999.0};

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO product (name, price) VALUES (?, ?)",
                     Statement.RETURN_GENERATED_KEYS)) {      // ask for the keys

            for (int i = 0; i < names.length; i++) {
                ps.setString(1, names[i]);
                ps.setDouble(2, prices[i]);
                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        System.out.println("Inserted " + names[i] + " with id = " + keys.getInt(1));
                    }
                }
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
