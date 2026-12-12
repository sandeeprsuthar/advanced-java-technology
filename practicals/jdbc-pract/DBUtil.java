import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Helper class that holds the connection details in ONE place.
 * Change USER / PASSWORD here to match your MySQL installation.
 * Programs P02 onwards use DBUtil.getConnection().
 *
 * @author sandeeprsuthar
 */
public class DBUtil {

    public static final String DRIVER   = "com.mysql.cj.jdbc.Driver";
    public static final String URL      = "jdbc:mysql://localhost:3306/ajt_db";
    public static final String USER     = "root";
    public static final String PASSWORD = "root";

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName(DRIVER);          // optional since JDBC 4.0, kept for clarity
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL driver not found. Add mysql-connector-j.jar to the classpath.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
