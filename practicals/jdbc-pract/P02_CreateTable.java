import java.sql.Connection;
import java.sql.Statement;

/**
 * P02 - Basic: Create a table using Statement.executeUpdate() (DDL).
 * Also introduces try-with-resources, which closes objects automatically.
 *
 * @author sandeeprsuthar
 */
public class P02_CreateTable {

    public static void main(String[] args) {
        String sql = "CREATE TABLE IF NOT EXISTS student ("
                   + " roll_no INT PRIMARY KEY,"
                   + " name    VARCHAR(50) NOT NULL,"
                   + " branch  VARCHAR(30),"
                   + " marks   DOUBLE)";

        try (Connection con = DBUtil.getConnection();
             Statement st = con.createStatement()) {

            st.executeUpdate(sql);          // DDL returns 0
            System.out.println("Table 'student' is ready.");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
