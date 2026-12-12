import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * P09 - Advanced: Transaction management (commit / rollback).
 *
 * A bank transfer needs two updates: debit one account, credit another.
 * Either BOTH must happen or NEITHER. We turn off auto-commit, do the work,
 * and commit only if everything succeeded; otherwise we roll back.
 *
 * @author sandeeprsuthar
 */
public class P09_Transaction {

    static void transfer(Connection con, int from, int to, double amount) throws SQLException {
        String debit  = "UPDATE account SET balance = balance - ? WHERE acc_no = ?";
        String credit = "UPDATE account SET balance = balance + ? WHERE acc_no = ?";
        String check  = "SELECT balance FROM account WHERE acc_no = ?";

        con.setAutoCommit(false);                 // start transaction
        try (PreparedStatement d = con.prepareStatement(debit);
             PreparedStatement c = con.prepareStatement(credit);
             PreparedStatement ch = con.prepareStatement(check)) {

            d.setDouble(1, amount); d.setInt(2, from); d.executeUpdate();
            c.setDouble(1, amount); c.setInt(2, to);   c.executeUpdate();

            ch.setInt(1, from);
            try (ResultSet rs = ch.executeQuery()) {
                if (rs.next() && rs.getDouble(1) < 0) {
                    throw new SQLException("Insufficient balance");
                }
            }

            con.commit();                         // make both changes permanent
            System.out.println("Transferred Rs." + amount + " from " + from + " to " + to);
        } catch (SQLException e) {
            con.rollback();                       // undo everything since setAutoCommit(false)
            System.out.println("Transfer of Rs." + amount + " FAILED (" + e.getMessage() + "). Rolled back.");
        } finally {
            con.setAutoCommit(true);
        }
    }

    static void showBalances(Connection con) throws SQLException {
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM account")) {
            while (rs.next()) {
                System.out.println("  " + rs.getInt(1) + " " + rs.getString(2) + " : Rs." + rs.getDouble(3));
            }
        }
    }

    public static void main(String[] args) {
        try (Connection con = DBUtil.getConnection()) {
            try (Statement st = con.createStatement()) {      // reset demo data
                st.executeUpdate("UPDATE account SET balance = 5000 WHERE acc_no = 101");
                st.executeUpdate("UPDATE account SET balance = 3000 WHERE acc_no = 102");
            }
            System.out.println("Before:"); showBalances(con);

            transfer(con, 101, 102, 1000);    // succeeds
            transfer(con, 101, 102, 10000);   // fails -> rollback

            System.out.println("After:"); showBalances(con);
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
