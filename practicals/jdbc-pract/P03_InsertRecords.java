import java.sql.Connection;
import java.sql.Statement;

/**
 * P03 - Basic: Insert records using Statement.
 * executeUpdate() returns the number of rows affected.
 *
 * @author sandeeprsuthar
 */
public class P03_InsertRecords {

    public static void main(String[] args) {
        try (Connection con = DBUtil.getConnection();
             Statement st = con.createStatement()) {

            st.executeUpdate("DELETE FROM student");   // start fresh each run

            int count = 0;
            count += st.executeUpdate("INSERT INTO student VALUES (1, 'Rahul',  'CE', 78.5)");
            count += st.executeUpdate("INSERT INTO student VALUES (2, 'Priya',  'IT', 85.0)");
            count += st.executeUpdate("INSERT INTO student VALUES (3, 'Karan',  'CE', 67.0)");
            count += st.executeUpdate("INSERT INTO student VALUES (4, 'Sneha',  'EC', 91.5)");
            count += st.executeUpdate("INSERT INTO student VALUES (5, 'Vikram', 'IT', 72.0)");

            System.out.println(count + " records inserted.");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
