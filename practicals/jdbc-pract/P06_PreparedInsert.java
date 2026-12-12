import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.Scanner;

/**
 * P06 - Intermediate: Insert user input with PreparedStatement.
 *
 * Why PreparedStatement instead of Statement?
 *  - The query is compiled once and reused with different values (faster).
 *  - Values are sent separately with setXxx(), which prevents SQL injection.
 *
 * @author sandeeprsuthar
 */
public class P06_PreparedInsert {

    public static void main(String[] args) {
        String sql = "INSERT INTO student (roll_no, name, branch, marks) VALUES (?, ?, ?, ?)";

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             Scanner sc = new Scanner(System.in)) {

            System.out.print("How many students to add? ");
            int n = sc.nextInt();

            for (int i = 1; i <= n; i++) {
                System.out.println("\nStudent " + i);
                System.out.print("Roll no : "); int roll = sc.nextInt();
                System.out.print("Name    : "); String name = sc.next();
                System.out.print("Branch  : "); String branch = sc.next();
                System.out.print("Marks   : "); double marks = sc.nextDouble();

                ps.setInt(1, roll);          // 1st ?
                ps.setString(2, name);       // 2nd ?
                ps.setString(3, branch);     // 3rd ?
                ps.setDouble(4, marks);      // 4th ?

                int rows = ps.executeUpdate();
                System.out.println(rows + " record inserted.");
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
