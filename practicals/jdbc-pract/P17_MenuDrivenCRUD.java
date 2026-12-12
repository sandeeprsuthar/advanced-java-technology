import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

/**
 * P17 - Variation: Menu-driven student management (all CRUD in one program).
 * Keeps one connection open and loops until the user chooses Exit.
 *
 * @author sandeeprsuthar
 */
public class P17_MenuDrivenCRUD {

    public static void main(String[] args) {
        try (Connection con = DBUtil.getConnection();
             Scanner sc = new Scanner(System.in)) {

            int choice;
            do {
                System.out.println("\n===== STUDENT MENU =====");
                System.out.println("1. Insert  2. View all  3. Search  4. Update marks  5. Delete  0. Exit");
                System.out.print("Enter choice: ");
                choice = sc.nextInt();

                switch (choice) {
                    case 1: {
                        System.out.print("Roll, Name, Branch, Marks: ");
                        try (PreparedStatement ps = con.prepareStatement(
                                "INSERT INTO student VALUES (?, ?, ?, ?)")) {
                            ps.setInt(1, sc.nextInt());
                            ps.setString(2, sc.next());
                            ps.setString(3, sc.next());
                            ps.setDouble(4, sc.nextDouble());
                            System.out.println(ps.executeUpdate() + " record inserted.");
                        }
                        break;
                    }
                    case 2: {
                        try (PreparedStatement ps = con.prepareStatement(
                                "SELECT * FROM student ORDER BY roll_no");
                             ResultSet rs = ps.executeQuery()) {
                            while (rs.next()) {
                                System.out.printf("%-5d %-10s %-5s %.1f%n", rs.getInt(1),
                                        rs.getString(2), rs.getString(3), rs.getDouble(4));
                            }
                        }
                        break;
                    }
                    case 3: {
                        System.out.print("Roll no: ");
                        try (PreparedStatement ps = con.prepareStatement(
                                "SELECT * FROM student WHERE roll_no = ?")) {
                            ps.setInt(1, sc.nextInt());
                            try (ResultSet rs = ps.executeQuery()) {
                                if (rs.next()) {
                                    System.out.println(rs.getString("name") + ", "
                                            + rs.getString("branch") + ", " + rs.getDouble("marks"));
                                } else {
                                    System.out.println("Not found.");
                                }
                            }
                        }
                        break;
                    }
                    case 4: {
                        System.out.print("Roll no and new marks: ");
                        try (PreparedStatement ps = con.prepareStatement(
                                "UPDATE student SET marks = ? WHERE roll_no = ?")) {
                            int roll = sc.nextInt();
                            ps.setDouble(1, sc.nextDouble());
                            ps.setInt(2, roll);
                            System.out.println(ps.executeUpdate() + " record updated.");
                        }
                        break;
                    }
                    case 5: {
                        System.out.print("Roll no: ");
                        try (PreparedStatement ps = con.prepareStatement(
                                "DELETE FROM student WHERE roll_no = ?")) {
                            ps.setInt(1, sc.nextInt());
                            System.out.println(ps.executeUpdate() + " record deleted.");
                        }
                        break;
                    }
                    case 0:
                        System.out.println("Bye!");
                        break;
                    default:
                        System.out.println("Invalid choice.");
                }
            } while (choice != 0);

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
