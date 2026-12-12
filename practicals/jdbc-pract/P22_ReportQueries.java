import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * P22 - Variation: Reports with aggregate functions, GROUP BY and LIKE.
 *
 * @author sandeeprsuthar
 */
public class P22_ReportQueries {

    public static void main(String[] args) {
        try (Connection con = DBUtil.getConnection();
             Statement st = con.createStatement()) {

            // 1) Overall statistics
            try (ResultSet rs = st.executeQuery(
                    "SELECT COUNT(*), AVG(marks), MAX(marks), MIN(marks) FROM student")) {
                if (rs.next()) {
                    System.out.printf("Total: %d | Average: %.2f | Highest: %.1f | Lowest: %.1f%n",
                            rs.getInt(1), rs.getDouble(2), rs.getDouble(3), rs.getDouble(4));
                }
            }

            // 2) Branch-wise report
            System.out.println("\nBranch   Count   Average");
            try (ResultSet rs = st.executeQuery(
                    "SELECT branch, COUNT(*) AS total, AVG(marks) AS avg_marks "
                  + "FROM student GROUP BY branch ORDER BY avg_marks DESC")) {
                while (rs.next()) {
                    System.out.printf("%-8s %-7d %.2f%n",
                            rs.getString("branch"), rs.getInt("total"), rs.getDouble("avg_marks"));
                }
            }

            // 3) Topper
            try (ResultSet rs = st.executeQuery(
                    "SELECT name, marks FROM student ORDER BY marks DESC LIMIT 1")) {
                if (rs.next()) System.out.println("\nTopper: " + rs.getString(1) + " (" + rs.getDouble(2) + ")");
            }

            // 4) Names starting with a letter (LIKE with a parameter)
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT name FROM student WHERE name LIKE ? ORDER BY name")) {
                ps.setString(1, "R%");
                System.out.print("\nNames starting with 'R': ");
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) System.out.print(rs.getString(1) + " ");
                }
                System.out.println();
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
