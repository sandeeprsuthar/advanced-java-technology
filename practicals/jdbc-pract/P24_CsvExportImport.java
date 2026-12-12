import java.io.BufferedReader;
import java.io.FileReader;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * P24 - Variation: Export a table to a CSV file and import it back.
 *  - Export: read rows with a ResultSet and write them with PrintWriter.
 *  - Import: read lines with BufferedReader and insert them with a batch.
 * The CSV file (students.csv) opens in Excel.
 *
 * @author sandeeprsuthar
 */
public class P24_CsvExportImport {

    static final String FILE = "students.csv";

    public static void main(String[] args) {
        try (Connection con = DBUtil.getConnection()) {

            // ---------- Export ----------
            int exported = 0;
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery("SELECT * FROM student ORDER BY roll_no");
                 PrintWriter out = new PrintWriter(FILE)) {

                out.println("roll_no,name,branch,marks");
                while (rs.next()) {
                    out.println(rs.getInt(1) + "," + rs.getString(2) + ","
                              + rs.getString(3) + "," + rs.getDouble(4));
                    exported++;
                }
            }
            System.out.println("Exported " + exported + " rows to " + FILE);

            // ---------- Import into a copy table ----------
            try (Statement st = con.createStatement()) {
                st.executeUpdate("DROP TABLE IF EXISTS student_copy");
                st.executeUpdate("CREATE TABLE student_copy LIKE student");
            }

            int imported = 0;
            try (BufferedReader in = new BufferedReader(new FileReader(FILE));
                 PreparedStatement ps = con.prepareStatement(
                         "INSERT INTO student_copy VALUES (?, ?, ?, ?)")) {

                in.readLine();                         // skip the header line
                String line;
                while ((line = in.readLine()) != null) {
                    String[] f = line.split(",");
                    ps.setInt(1, Integer.parseInt(f[0]));
                    ps.setString(2, f[1]);
                    ps.setString(3, f[2]);
                    ps.setDouble(4, Double.parseDouble(f[3]));
                    ps.addBatch();
                    imported++;
                }
                ps.executeBatch();
            }
            System.out.println("Imported " + imported + " rows into student_copy");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
