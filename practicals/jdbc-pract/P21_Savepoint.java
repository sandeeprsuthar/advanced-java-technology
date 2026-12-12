import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Savepoint;
import java.sql.Statement;

/**
 * P21 - Variation: Savepoints (partial rollback inside a transaction).
 * rollback(savepoint) undoes only the work done AFTER that savepoint;
 * earlier work in the same transaction is kept and committed.
 *
 * @author sandeeprsuthar
 */
public class P21_Savepoint {

    public static void main(String[] args) {
        try (Connection con = DBUtil.getConnection();
             Statement st = con.createStatement()) {

            st.executeUpdate("DELETE FROM student WHERE roll_no IN (301, 302, 303)");

            con.setAutoCommit(false);

            st.executeUpdate("INSERT INTO student VALUES (301, 'Nikhil', 'CE', 75)");
            st.executeUpdate("INSERT INTO student VALUES (302, 'Pooja',  'IT', 80)");

            Savepoint sp = con.setSavepoint("afterTwo");
            System.out.println("Savepoint set after 2 inserts.");

            st.executeUpdate("INSERT INTO student VALUES (303, 'Wrong', 'XX', 0)");
            System.out.println("Inserted a wrong record (303). Rolling back to savepoint...");

            con.rollback(sp);      // undoes only roll 303
            con.commit();          // 301 and 302 are saved
            con.setAutoCommit(true);

            try (ResultSet rs = st.executeQuery(
                    "SELECT roll_no, name FROM student WHERE roll_no BETWEEN 301 AND 303")) {
                System.out.println("Saved rows:");
                while (rs.next()) System.out.println("  " + rs.getInt(1) + " " + rs.getString(2));
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
