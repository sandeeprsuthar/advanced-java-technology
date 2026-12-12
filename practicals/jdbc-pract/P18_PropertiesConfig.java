import java.io.FileInputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Properties;

/**
 * P18 - Variation: Read connection details from a properties file.
 * Username and password are not hard-coded in the program, so you can
 * change the database without recompiling. Uses db.properties.
 *
 * @author sandeeprsuthar
 */
public class P18_PropertiesConfig {

    public static void main(String[] args) {
        Properties p = new Properties();

        try (FileInputStream in = new FileInputStream("db.properties")) {
            p.load(in);
        } catch (Exception e) {
            System.out.println("Could not read db.properties: " + e.getMessage());
            return;
        }

        try {
            Class.forName(p.getProperty("db.driver"));
            try (Connection con = DriverManager.getConnection(
                         p.getProperty("db.url"), p.getProperty("db.user"), p.getProperty("db.password"));
                 Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM student")) {

                System.out.println("Connected using db.properties -> " + p.getProperty("db.url"));
                if (rs.next()) System.out.println("Total students: " + rs.getInt(1));
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
