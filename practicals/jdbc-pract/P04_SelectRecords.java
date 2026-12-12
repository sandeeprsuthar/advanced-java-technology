import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * P04 - Basic: Read records with executeQuery() and loop through the ResultSet.
 * Columns can be read by name (getString("name")) or by index (getInt(1)).
 *
 * @author sandeeprsuthar
 */
public class P04_SelectRecords {

    public static void main(String[] args) {
        try (Connection con = DBUtil.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM student ORDER BY roll_no")) {

            System.out.printf("%-8s %-10s %-8s %-6s%n", "Roll", "Name", "Branch", "Marks");
            System.out.println("------------------------------------");

            while (rs.next()) {                       // moves cursor to next row
                System.out.printf("%-8d %-10s %-8s %-6.1f%n",
                        rs.getInt("roll_no"),
                        rs.getString("name"),
                        rs.getString("branch"),
                        rs.getDouble("marks"));
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
