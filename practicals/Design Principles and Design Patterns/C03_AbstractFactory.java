/**
 * C03 - Advanced: Abstract Factory pattern (GoF creational).
 *
 * Intent: create FAMILIES of related objects without naming their
 * concrete classes, and make sure the objects of one family are used together.
 *
 * Real-world 1 - App themes: a Light theme must use a light Button, light
 *   TextBox and light Dialog. Mixing a dark button into a light screen is a bug.
 * Real-world 2 - Database vendors: MySQL and Oracle each need a matching
 *   Connection, QueryBuilder and BackupTool.
 *
 * Factory Method = one product, chosen by a subclass.
 * Abstract Factory = a whole family of products, chosen by picking one factory.
 *
 * @author sandeeprsuthar
 */
public class C03_AbstractFactory {

    // =============== Family 1: UI components ===============
    interface Button  { String render(String label); }
    interface TextBox { String render(String hint); }
    interface Dialog  { String render(String msg); }

    interface ThemeFactory {                         // the abstract factory
        Button createButton();
        TextBox createTextBox();
        Dialog createDialog();
    }

    static class LightThemeFactory implements ThemeFactory {
        public Button createButton()   { return l -> "[ " + l + " ] (white bg, black text)"; }
        public TextBox createTextBox() { return h -> "|_" + h + "____| (light grey border)"; }
        public Dialog createDialog()   { return m -> "+-- " + m + " --+ (white popup)"; }
    }

    static class DarkThemeFactory implements ThemeFactory {
        public Button createButton()   { return l -> "[ " + l + " ] (black bg, neon text)"; }
        public TextBox createTextBox() { return h -> "|_" + h + "____| (dark grey border)"; }
        public Dialog createDialog()   { return m -> "+-- " + m + " --+ (dark popup)"; }
    }

    static class HighContrastFactory implements ThemeFactory {       // accessibility, added later
        public Button createButton()   { return l -> "[[ " + l.toUpperCase() + " ]] (yellow on black, large)"; }
        public TextBox createTextBox() { return h -> "||_" + h.toUpperCase() + "___|| (thick border)"; }
        public Dialog createDialog()   { return m -> "### " + m.toUpperCase() + " ### (large font)"; }
    }

    // Client: builds a login screen using ONLY the abstract types
    static void renderLoginScreen(ThemeFactory f) {
        System.out.println("  " + f.createTextBox().render("username"));
        System.out.println("  " + f.createTextBox().render("password"));
        System.out.println("  " + f.createButton().render("Login"));
        System.out.println("  " + f.createDialog().render("Welcome back!"));
    }

    // =============== Family 2: database vendor tools ===============
    interface Connection   { String connect(); }
    interface QueryBuilder { String limit(String table, int n); }
    interface BackupTool   { String backup(String db); }

    interface DatabaseFactory { Connection connection(); QueryBuilder queries(); BackupTool backup(); }

    static class MySqlFactory implements DatabaseFactory {
        public Connection connection() { return () -> "jdbc:mysql://localhost:3306/ajt_db"; }
        public QueryBuilder queries()  { return (t, n) -> "SELECT * FROM " + t + " LIMIT " + n; }
        public BackupTool backup()     { return db -> "mysqldump " + db + " > " + db + ".sql"; }
    }

    static class OracleFactory implements DatabaseFactory {
        public Connection connection() { return () -> "jdbc:oracle:thin:@localhost:1521:XE"; }
        public QueryBuilder queries()  { return (t, n) -> "SELECT * FROM " + t + " FETCH FIRST " + n + " ROWS ONLY"; }
        public BackupTool backup()     { return db -> "expdp " + db + " DIRECTORY=backup_dir"; }
    }

    static ThemeFactory themeFor(String setting) {
        switch (setting) {
            case "dark": return new DarkThemeFactory();
            case "high-contrast": return new HighContrastFactory();
            default: return new LightThemeFactory();
        }
    }

    public static void main(String[] args) {
        for (String setting : new String[]{"light", "dark", "high-contrast"}) {
            System.out.println("Theme setting = " + setting);
            renderLoginScreen(themeFor(setting));
            System.out.println();
        }

        System.out.println("Database families:");
        for (DatabaseFactory db : new DatabaseFactory[]{new MySqlFactory(), new OracleFactory()}) {
            System.out.println("  " + db.getClass().getSimpleName());
            System.out.println("    connect : " + db.connection().connect());
            System.out.println("    top 5   : " + db.queries().limit("student", 5));
            System.out.println("    backup  : " + db.backup().backup("ajt_db"));
        }
    }
}
