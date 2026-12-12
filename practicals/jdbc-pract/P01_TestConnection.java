import java.sql.Connection;
import java.sql.DriverManager;

/**
 * P01 - Basic: The 5 steps of JDBC, written out in full.
 *
 *  1. Load / register the driver
 *  2. Create a connection
 *  3. Create a statement      (shown in later programs)
 *  4. Execute the query       (shown in later programs)
 *  5. Close the connection
 *
 * @author sandeeprsuthar
 */
public class P01_TestConnection {

    public static void main(String[] args) {
        Connection con = null;
        try {
            // Step 1: Load the driver class
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Step 2: Open a connection (URL, username, password)
            con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/ajt_db", "root", "root");

            if (con != null && !con.isClosed()) {
                System.out.println("Connected to the database successfully!");
                System.out.println("Database: " + con.getMetaData().getDatabaseProductName()
                        + " " + con.getMetaData().getDatabaseProductVersion());
            }
        } catch (ClassNotFoundException e) {
            System.out.println("Driver not found: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Connection failed: " + e.getMessage());
        } finally {
            // Step 5: Always close the connection
            try {
                if (con != null) con.close();
                System.out.println("Connection closed.");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
