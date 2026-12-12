import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;

/**
 * P13 - Advanced: DatabaseMetaData and ResultSetMetaData.
 *  - DatabaseMetaData  : information about the database and driver.
 *  - ResultSetMetaData : information about the columns of a query result.
 * Useful for writing generic code that works with any table.
 *
 * @author sandeeprsuthar
 */
public class P13_MetaData {

    public static void main(String[] args) {
        try (Connection con = DBUtil.getConnection()) {

            DatabaseMetaData db = con.getMetaData();
            System.out.println("=== DatabaseMetaData ===");
            System.out.println("Product : " + db.getDatabaseProductName() + " " + db.getDatabaseProductVersion());
            System.out.println("Driver  : " + db.getDriverName() + " " + db.getDriverVersion());
            System.out.println("User    : " + db.getUserName());
            System.out.println("Tables in ajt_db:");
            try (ResultSet t = db.getTables("ajt_db", null, "%", new String[]{"TABLE"})) {
                while (t.next()) System.out.println("  - " + t.getString("TABLE_NAME"));
            }

            System.out.println("\n=== ResultSetMetaData (student) ===");
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery("SELECT * FROM student")) {
                ResultSetMetaData md = rs.getMetaData();
                int cols = md.getColumnCount();
                System.out.println("Column count: " + cols);
                for (int i = 1; i <= cols; i++) {
                    System.out.printf("  %d. %-8s %-10s size=%d nullable=%s%n",
                            i, md.getColumnName(i), md.getColumnTypeName(i),
                            md.getColumnDisplaySize(i),
                            md.isNullable(i) == ResultSetMetaData.columnNullable ? "yes" : "no");
                }
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
