import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;

/**
 * P10 - Advanced: Batch processing.
 * addBatch() collects many statements; executeBatch() sends them to the
 * database in one trip, which is much faster than one-by-one inserts.
 *
 * @author sandeeprsuthar
 */
public class P10_BatchInsert {

    public static void main(String[] args) {
        String[] names    = {"Arjun", "Meera", "Rohan", "Isha", "Dev"};
        String[] branches = {"CE", "IT", "ME", "CE", "EC"};
        double[] marks    = {81.0, 74.5, 69.0, 88.0, 77.5};

        try (Connection con = DBUtil.getConnection()) {

            try (Statement st = con.createStatement()) {
                st.executeUpdate("DELETE FROM student WHERE roll_no BETWEEN 101 AND 105");
            }

            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO student VALUES (?, ?, ?, ?)")) {

                for (int i = 0; i < names.length; i++) {
                    ps.setInt(1, 101 + i);
                    ps.setString(2, names[i]);
                    ps.setString(3, branches[i]);
                    ps.setDouble(4, marks[i]);
                    ps.addBatch();                       // queue it
                }

                int[] results = ps.executeBatch();       // run all at once
                con.commit();
                System.out.println(results.length + " records inserted in one batch.");
            } catch (Exception e) {
                con.rollback();
                throw e;
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
