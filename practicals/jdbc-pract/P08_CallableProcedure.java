import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Types;

/**
 * P08 - Intermediate: Call stored procedures with CallableStatement.
 * The procedures are created by setup.sql.
 *
 *   {call procedure_name(?, ?)}   <- JDBC escape syntax
 *
 * @author sandeeprsuthar
 */
public class P08_CallableProcedure {

    public static void main(String[] args) {
        try (Connection con = DBUtil.getConnection()) {

            // 1) Procedure with an IN parameter that returns a result set
            try (CallableStatement cs = con.prepareCall("{call get_student(?)}")) {
                cs.setInt(1, 2);
                try (ResultSet rs = cs.executeQuery()) {
                    if (rs.next()) {
                        System.out.println("Student 2 -> " + rs.getString("name")
                                + ", " + rs.getString("branch") + ", " + rs.getDouble("marks"));
                    }
                }
            }

            // 2) Procedure with IN and OUT parameters
            try (CallableStatement cs = con.prepareCall("{call count_by_branch(?, ?)}")) {
                cs.setString(1, "IT");                       // IN
                cs.registerOutParameter(2, Types.INTEGER);   // OUT must be registered
                cs.execute();
                System.out.println("Students in IT branch: " + cs.getInt(2));
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
