import java.sql.Connection;
import java.sql.Statement;

/**
 * P05 - Basic: UPDATE and DELETE using Statement.
 *
 * @author sandeeprsuthar
 */
public class P05_UpdateDelete {

    public static void main(String[] args) {
        try (Connection con = DBUtil.getConnection();
             Statement st = con.createStatement()) {

            int updated = st.executeUpdate(
                    "UPDATE student SET marks = marks + 5 WHERE branch = 'CE'");
            System.out.println(updated + " CE student(s) got 5 grace marks.");

            int deleted = st.executeUpdate("DELETE FROM student WHERE roll_no = 5");
            System.out.println(deleted + " record(s) deleted.");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
