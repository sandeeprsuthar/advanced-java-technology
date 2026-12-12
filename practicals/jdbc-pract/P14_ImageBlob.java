import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * P14 - Advanced: Store and retrieve an image (BLOB).
 *
 * Usage:  java P14_ImageBlob photo.jpg
 * The image is saved in the 'photo' table, then read back and written
 * to a new file named copy_of_<file>.
 *
 * @author sandeeprsuthar
 */
public class P14_ImageBlob {

    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Usage: java P14_ImageBlob <image-file>");
            return;
        }
        File src = new File(args[0]);

        try (Connection con = DBUtil.getConnection()) {

            // Store
            try (PreparedStatement ps = con.prepareStatement(
                     "REPLACE INTO photo (id, name, image) VALUES (?, ?, ?)");
                 FileInputStream fis = new FileInputStream(src)) {
                ps.setInt(1, 1);
                ps.setString(2, src.getName());
                ps.setBinaryStream(3, fis, src.length());
                ps.executeUpdate();
                System.out.println("Stored " + src.getName() + " (" + src.length() + " bytes)");
            }

            // Retrieve
            try (PreparedStatement ps = con.prepareStatement(
                     "SELECT name, image FROM photo WHERE id = ?")) {
                ps.setInt(1, 1);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        File out = new File("copy_of_" + rs.getString("name"));
                        try (InputStream in = rs.getBinaryStream("image");
                             FileOutputStream fos = new FileOutputStream(out)) {
                            byte[] buf = new byte[4096];
                            int n;
                            while ((n = in.read(buf)) != -1) fos.write(buf, 0, n);
                        }
                        System.out.println("Retrieved and saved as " + out.getName()
                                + " (" + out.length() + " bytes)");
                    }
                }
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
