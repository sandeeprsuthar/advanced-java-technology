import javax.sql.rowset.CachedRowSet;
import javax.sql.rowset.JdbcRowSet;
import javax.sql.rowset.RowSetFactory;
import javax.sql.rowset.RowSetProvider;

/**
 * P15 - Advanced: RowSet (javax.sql.rowset).
 *
 *  JdbcRowSet   - connected: keeps the connection open, scrollable and
 *                 updatable by default, and is a JavaBean.
 *  CachedRowSet - disconnected: loads the data, closes the connection,
 *                 lets you work offline, and can sync changes back later.
 *
 * @author sandeeprsuthar
 */
public class P15_RowSetDemo {

    public static void main(String[] args) {
        try {
            RowSetFactory factory = RowSetProvider.newFactory();

            // ---- JdbcRowSet (connected) ----
            try (JdbcRowSet jrs = factory.createJdbcRowSet()) {
                jrs.setUrl(DBUtil.URL);
                jrs.setUsername(DBUtil.USER);
                jrs.setPassword(DBUtil.PASSWORD);
                jrs.setCommand("SELECT roll_no, name FROM student WHERE branch = ?");
                jrs.setString(1, "CE");
                jrs.execute();

                System.out.println("JdbcRowSet - CE students:");
                while (jrs.next()) {
                    System.out.println("  " + jrs.getInt(1) + " " + jrs.getString(2));
                }
            }

            // ---- CachedRowSet (disconnected) ----
            try (CachedRowSet crs = factory.createCachedRowSet()) {
                crs.setUrl(DBUtil.URL);
                crs.setUsername(DBUtil.USER);
                crs.setPassword(DBUtil.PASSWORD);
                crs.setCommand("SELECT roll_no, name, marks FROM student ORDER BY marks DESC");
                crs.execute();          // connection opens, data is copied, connection closes

                System.out.println("\nCachedRowSet - " + crs.size() + " rows held in memory (no open connection):");
                while (crs.next()) {
                    System.out.println("  " + crs.getString("name") + " : " + crs.getDouble("marks"));
                }
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
