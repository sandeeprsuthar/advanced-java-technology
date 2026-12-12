import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

/**
 * P07 - Intermediate: Search with PreparedStatement and show why it is safe.
 *
 * Try entering:  CE' OR '1'='1
 * With Statement + string concatenation this would return EVERY row
 * (SQL injection). With PreparedStatement it is treated as plain text
 * and returns nothing.
 *
 * @author sandeeprsuthar
 */
public class P07_PreparedSearch {

    public static void main(String[] args) {
        String sql = "SELECT roll_no, name, marks FROM student WHERE branch = ? AND marks >= ?";

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             Scanner sc = new Scanner(System.in)) {

            System.out.print("Enter branch : ");
            String branch = sc.nextLine();
            System.out.print("Minimum marks: ");
            double min = Double.parseDouble(sc.nextLine().trim());

            ps.setString(1, branch);
            ps.setDouble(2, min);

            try (ResultSet rs = ps.executeQuery()) {
                boolean found = false;
                while (rs.next()) {
                    found = true;
                    System.out.println(rs.getInt(1) + "  " + rs.getString(2) + "  " + rs.getDouble(3));
                }
                if (!found) System.out.println("No matching students.");
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
