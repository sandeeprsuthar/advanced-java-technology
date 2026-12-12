import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/**
 * P26 - Variation: Swing GUI connected to the database.
 * A form to add, update and delete students, with a JTable that shows
 * all records. Click a row in the table to load it into the form.
 *
 * @author sandeeprsuthar
 */
public class P26_SwingStudentForm extends JFrame {

    private final JTextField txtRoll   = new JTextField();
    private final JTextField txtName   = new JTextField();
    private final JTextField txtBranch = new JTextField();
    private final JTextField txtMarks  = new JTextField();
    private final DefaultTableModel model =
            new DefaultTableModel(new String[]{"Roll", "Name", "Branch", "Marks"}, 0);

    public P26_SwingStudentForm() {
        super("Student Management - JDBC + Swing");

        JPanel form = new JPanel(new GridLayout(4, 2, 5, 5));
        form.add(new JLabel("Roll No:")); form.add(txtRoll);
        form.add(new JLabel("Name:"));    form.add(txtName);
        form.add(new JLabel("Branch:"));  form.add(txtBranch);
        form.add(new JLabel("Marks:"));   form.add(txtMarks);

        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnClear = new JButton("Clear");
        JPanel buttons = new JPanel();
        buttons.add(btnAdd); buttons.add(btnUpdate); buttons.add(btnDelete); buttons.add(btnClear);

        JTable table = new JTable(model);
        table.getSelectionModel().addListSelectionListener(e -> {
            int r = table.getSelectedRow();
            if (r >= 0) {
                txtRoll.setText(model.getValueAt(r, 0).toString());
                txtName.setText(model.getValueAt(r, 1).toString());
                txtBranch.setText(model.getValueAt(r, 2).toString());
                txtMarks.setText(model.getValueAt(r, 3).toString());
            }
        });

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnAdd.addActionListener(e -> save("INSERT INTO student (name, branch, marks, roll_no) VALUES (?, ?, ?, ?)", "added"));
        btnUpdate.addActionListener(e -> save("UPDATE student SET name = ?, branch = ?, marks = ? WHERE roll_no = ?", "updated"));
        btnDelete.addActionListener(e -> delete());
        btnClear.addActionListener(e -> clear());

        setSize(520, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        loadTable();
    }

    /** Used by both Add and Update: the parameter order is the same in both queries. */
    private void save(String sql, String action) {
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, txtName.getText().trim());
            ps.setString(2, txtBranch.getText().trim());
            ps.setDouble(3, Double.parseDouble(txtMarks.getText().trim()));
            ps.setInt(4, Integer.parseInt(txtRoll.getText().trim()));
            int n = ps.executeUpdate();
            JOptionPane.showMessageDialog(this, n > 0 ? "Record " + action + "." : "No record found.");
            loadTable();
            clear();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Roll no and marks must be numbers.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void delete() {
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM student WHERE roll_no = ?")) {
            ps.setInt(1, Integer.parseInt(txtRoll.getText().trim()));
            int n = ps.executeUpdate();
            JOptionPane.showMessageDialog(this, n > 0 ? "Record deleted." : "No record found.");
            loadTable();
            clear();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void loadTable() {
        model.setRowCount(0);
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM student ORDER BY roll_no");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                model.addRow(new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3), rs.getDouble(4)});
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void clear() {
        txtRoll.setText(""); txtName.setText(""); txtBranch.setText(""); txtMarks.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new P26_SwingStudentForm().setVisible(true));
    }
}
