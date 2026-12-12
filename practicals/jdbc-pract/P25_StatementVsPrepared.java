import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;

/**
 * P25 - Variation: Compare the speed of Statement, PreparedStatement
 * and PreparedStatement + batch for inserting the same 1000 rows.
 * Each method runs inside one transaction so only the JDBC style differs.
 *
 * @author sandeeprsuthar
 */
public class P25_StatementVsPrepared {

    static final int N = 1000;

    public static void main(String[] args) {
        try (Connection con = DBUtil.getConnection();
             Statement st = con.createStatement()) {

            st.executeUpdate("DROP TABLE IF EXISTS speed_test");
            st.executeUpdate("CREATE TABLE speed_test (id INT PRIMARY KEY, val VARCHAR(20))");
            con.setAutoCommit(false);

            // 1) Statement: the SQL text is different every time, so it is parsed every time
            long t = System.currentTimeMillis();
            for (int i = 1; i <= N; i++) {
                st.executeUpdate("INSERT INTO speed_test VALUES (" + i + ", 'row" + i + "')");
            }
            con.commit();
            long statementTime = System.currentTimeMillis() - t;
            st.executeUpdate("DELETE FROM speed_test"); con.commit();

            // 2) PreparedStatement: parsed once, values change
            t = System.currentTimeMillis();
            try (PreparedStatement ps = con.prepareStatement("INSERT INTO speed_test VALUES (?, ?)")) {
                for (int i = 1; i <= N; i++) {
                    ps.setInt(1, i); ps.setString(2, "row" + i);
                    ps.executeUpdate();
                }
            }
            con.commit();
            long preparedTime = System.currentTimeMillis() - t;
            st.executeUpdate("DELETE FROM speed_test"); con.commit();

            // 3) PreparedStatement + batch: one round trip
            t = System.currentTimeMillis();
            try (PreparedStatement ps = con.prepareStatement("INSERT INTO speed_test VALUES (?, ?)")) {
                for (int i = 1; i <= N; i++) {
                    ps.setInt(1, i); ps.setString(2, "row" + i);
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            con.commit();
            long batchTime = System.currentTimeMillis() - t;

            con.setAutoCommit(true);
            st.executeUpdate("DROP TABLE speed_test");

            System.out.println("Inserting " + N + " rows:");
            System.out.println("  Statement                 : " + statementTime + " ms");
            System.out.println("  PreparedStatement         : " + preparedTime + " ms");
            System.out.println("  PreparedStatement + batch : " + batchTime + " ms");
            System.out.println("(Add ?rewriteBatchedStatements=true to the MySQL URL to make batches even faster.)");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
