import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * P11 - Advanced: Scrollable ResultSet.
 * By default a ResultSet only moves forward. With TYPE_SCROLL_INSENSITIVE
 * we can jump to first(), last(), absolute(n), relative(n) and previous().
 *
 * @author sandeeprsuthar
 */
public class P11_ScrollableResultSet {

    static void print(String label, ResultSet rs) throws Exception {
        System.out.printf("%-14s -> row %d : %s%n", label, rs.getRow(), rs.getString("name"));
    }

    public static void main(String[] args) {
        try (Connection con = DBUtil.getConnection();
             Statement st = con.createStatement(
                     ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
             ResultSet rs = st.executeQuery("SELECT * FROM student ORDER BY roll_no")) {

            rs.last();        print("last()", rs);
            System.out.println("Total rows: " + rs.getRow());

            rs.first();       print("first()", rs);
            rs.absolute(3);   print("absolute(3)", rs);
            rs.relative(1);   print("relative(1)", rs);
            rs.previous();    print("previous()", rs);

            System.out.println("\nReverse order:");
            rs.afterLast();
            while (rs.previous()) {
                System.out.println("  " + rs.getInt("roll_no") + " " + rs.getString("name"));
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
