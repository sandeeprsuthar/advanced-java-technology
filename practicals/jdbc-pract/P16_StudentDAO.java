import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * P16 - Advanced: DAO (Data Access Object) design pattern with full CRUD.
 *
 *  Student     - model class (one row of the table)
 *  StudentDAO  - the ONLY class that talks to the database
 *  main()      - business code uses the DAO, never writes SQL itself
 *
 * This separation is how JDBC is used in real projects (and is the idea
 * behind Spring JDBC / Hibernate repositories).
 *
 * @author sandeeprsuthar
 */
public class P16_StudentDAO {

    // ---------------- Model ----------------
    static class Student {
        int rollNo; String name; String branch; double marks;

        Student(int rollNo, String name, String branch, double marks) {
            this.rollNo = rollNo; this.name = name; this.branch = branch; this.marks = marks;
        }

        @Override
        public String toString() {
            return String.format("Student[%d, %s, %s, %.1f]", rollNo, name, branch, marks);
        }
    }

    // ---------------- DAO ----------------
    static class StudentDAO {

        boolean add(Student s) throws SQLException {
            String sql = "INSERT INTO student VALUES (?, ?, ?, ?)";
            try (Connection con = DBUtil.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, s.rollNo); ps.setString(2, s.name);
                ps.setString(3, s.branch); ps.setDouble(4, s.marks);
                return ps.executeUpdate() == 1;
            }
        }

        Student findById(int rollNo) throws SQLException {
            String sql = "SELECT * FROM student WHERE roll_no = ?";
            try (Connection con = DBUtil.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, rollNo);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? map(rs) : null;
                }
            }
        }

        List<Student> findAll() throws SQLException {
            List<Student> list = new ArrayList<>();
            try (Connection con = DBUtil.getConnection();
                 PreparedStatement ps = con.prepareStatement("SELECT * FROM student ORDER BY roll_no");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
            return list;
        }

        boolean update(Student s) throws SQLException {
            String sql = "UPDATE student SET name = ?, branch = ?, marks = ? WHERE roll_no = ?";
            try (Connection con = DBUtil.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, s.name); ps.setString(2, s.branch);
                ps.setDouble(3, s.marks); ps.setInt(4, s.rollNo);
                return ps.executeUpdate() == 1;
            }
        }

        boolean delete(int rollNo) throws SQLException {
            try (Connection con = DBUtil.getConnection();
                 PreparedStatement ps = con.prepareStatement("DELETE FROM student WHERE roll_no = ?")) {
                ps.setInt(1, rollNo);
                return ps.executeUpdate() == 1;
            }
        }

        private Student map(ResultSet rs) throws SQLException {
            return new Student(rs.getInt("roll_no"), rs.getString("name"),
                               rs.getString("branch"), rs.getDouble("marks"));
        }
    }

    // ---------------- Demo ----------------
    public static void main(String[] args) {
        StudentDAO dao = new StudentDAO();
        try {
            dao.delete(200);   // clean up from a previous run

            System.out.println("Add     : " + dao.add(new Student(200, "Aarav", "CE", 70.0)));
            System.out.println("Find    : " + dao.findById(200));
            System.out.println("Update  : " + dao.update(new Student(200, "Aarav", "IT", 82.5)));
            System.out.println("After   : " + dao.findById(200));

            System.out.println("All students:");
            for (Student s : dao.findAll()) System.out.println("  " + s);

            System.out.println("Delete  : " + dao.delete(200));
            System.out.println("Find    : " + dao.findById(200));

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
}
