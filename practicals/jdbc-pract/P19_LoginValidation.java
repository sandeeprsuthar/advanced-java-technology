import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

/**
 * P19 - Variation: Login validation against the 'users' table.
 * Gives the user 3 attempts. Sample logins (from setup.sql):
 *   admin / admin123     sandeep / java@123
 *
 * Note: real applications store a HASH of the password (e.g. BCrypt),
 * never the plain password. Plain text is used here only to keep the
 * JDBC part simple.
 *
 * @author sandeeprsuthar
 */
public class P19_LoginValidation {

    static boolean isValid(Connection con, String user, String pass) throws Exception {
        String sql = "SELECT 1 FROM users WHERE username = ? AND password = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, user);
            ps.setString(2, pass);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();          // a row exists only if both match
            }
        }
    }

    public static void main(String[] args) {
        try (Connection con = DBUtil.getConnection();
             Scanner sc = new Scanner(System.in)) {

            for (int attempt = 1; attempt <= 3; attempt++) {
                System.out.print("Username: ");
                String user = sc.nextLine();
                System.out.print("Password: ");
                String pass = sc.nextLine();

                if (isValid(con, user, pass)) {
                    System.out.println("Login successful. Welcome, " + user + "!");
                    return;
                }
                System.out.println("Invalid username or password. Attempts left: " + (3 - attempt));
            }
            System.out.println("Account locked. Too many failed attempts.");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
