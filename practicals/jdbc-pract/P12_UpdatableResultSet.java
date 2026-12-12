import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * P12 - Advanced: Updatable ResultSet.
 * With CONCUR_UPDATABLE you can change, insert and delete rows directly
 * through the ResultSet, without writing UPDATE/INSERT/DELETE SQL.
 * (The query must select from one table and include the primary key.)
 *
 * @author sandeeprsuthar
 */
public class P12_UpdatableResultSet {

    public static void main(String[] args) {
        try (Connection con = DBUtil.getConnection();
             Statement st = con.createStatement(
                     ResultSet.TYPE_SCROLL_SENSITIVE, ResultSet.CONCUR_UPDATABLE);
             ResultSet rs = st.executeQuery("SELECT roll_no, name, branch, marks FROM student")) {

            // 1) Update: give every IT student 2 extra marks
            while (rs.next()) {
                if ("IT".equals(rs.getString("branch"))) {
                    rs.updateDouble("marks", rs.getDouble("marks") + 2);
                    rs.updateRow();
                }
            }
            System.out.println("IT students updated.");

            // 2) Insert a new row
            rs.moveToInsertRow();
            rs.updateInt("roll_no", 50);
            rs.updateString("name", "Tanvi");
            rs.updateString("branch", "ME");
            rs.updateDouble("marks", 80.0);
            rs.insertRow();
            rs.moveToCurrentRow();
            System.out.println("Inserted roll no 50.");

            // 3) Delete that row again
            rs.beforeFirst();
            while (rs.next()) {
                if (rs.getInt("roll_no") == 50) {
                    rs.deleteRow();
                    System.out.println("Deleted roll no 50.");
                    break;
                }
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
