import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * P23 - Variation: Pagination with LIMIT and OFFSET.
 * Shows records page by page, the way websites show "Page 1 of 4".
 *
 * @author sandeeprsuthar
 */
public class P23_Pagination {

    public static void main(String[] args) {
        int pageSize = 3;

        try (Connection con = DBUtil.getConnection()) {

            int total;
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM student")) {
                rs.next();
                total = rs.getInt(1);
            }
            int pages = (int) Math.ceil(total / (double) pageSize);

            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT roll_no, name FROM student ORDER BY roll_no LIMIT ? OFFSET ?")) {

                for (int page = 1; page <= pages; page++) {
                    ps.setInt(1, pageSize);
                    ps.setInt(2, (page - 1) * pageSize);

                    System.out.println("--- Page " + page + " of " + pages + " ---");
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            System.out.println("  " + rs.getInt(1) + " " + rs.getString(2));
                        }
                    }
                }
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
