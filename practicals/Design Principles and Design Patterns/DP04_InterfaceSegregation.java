/**
 * DP04 - Intermediate: I of SOLID - Interface Segregation Principle (ISP).
 *
 * "Clients should not be forced to depend on methods they do not use."
 * Prefer several small, focused interfaces over one big "fat" interface.
 *
 * BAD : one Machine interface with print, scan, fax and staple. A simple
 *       printer must implement fax() and scan() just to throw errors.
 * GOOD: Printer, Scanner, Fax ... each device implements only what it can do.
 *
 * @author sandeeprsuthar
 */
public class DP04_InterfaceSegregation {

    // ===================== BAD: fat interface =====================
    interface Machine {
        void print(String doc);
        void scan(String doc);
        void fax(String doc);
        void staple(String doc);
    }

    static class CheapPrinter implements Machine {
        public void print(String doc)  { System.out.println("  printing " + doc); }
        public void scan(String doc)   { throw new UnsupportedOperationException("cannot scan"); }
        public void fax(String doc)    { throw new UnsupportedOperationException("cannot fax"); }
        public void staple(String doc) { throw new UnsupportedOperationException("cannot staple"); }
    }

    // ===================== GOOD: small interfaces =====================
    interface Printer { void print(String doc); }
    interface Scanner { String scan(String doc); }
    interface Fax     { void fax(String doc, String number); }

    static class InkjetPrinter implements Printer {
        public void print(String doc) { System.out.println("  Inkjet printing " + doc); }
    }

    static class OfficeAllInOne implements Printer, Scanner, Fax {
        public void print(String doc)              { System.out.println("  AllInOne printing " + doc); }
        public String scan(String doc)             { System.out.println("  AllInOne scanning " + doc); return doc + ".pdf"; }
        public void fax(String doc, String number) { System.out.println("  AllInOne faxing " + doc + " to " + number); }
    }

    static class MobileScannerApp implements Scanner {
        public String scan(String doc) { System.out.println("  Phone camera scanning " + doc); return doc + ".jpg"; }
    }

    // Client code depends only on the ability it needs
    static void printReport(Printer p) { p.print("Report.docx"); }
    static void digitise(Scanner s)    { System.out.println("  -> saved " + s.scan("Aadhaar card")); }

    public static void main(String[] args) {
        System.out.println("BAD - fat interface:");
        Machine m = new CheapPrinter();
        m.print("Notes.pdf");
        try { m.scan("Photo"); } catch (UnsupportedOperationException e) { System.out.println("  ERROR: " + e.getMessage()); }

        System.out.println("\nGOOD - segregated interfaces:");
        printReport(new InkjetPrinter());
        printReport(new OfficeAllInOne());
        digitise(new OfficeAllInOne());
        digitise(new MobileScannerApp());
        new OfficeAllInOne().fax("Contract.pdf", "079-2630000");

        System.out.println("\nReal Java example: java.util.List does not force you to implement Comparable,"
                + "\nRunnable has only run(), AutoCloseable has only close().");
    }
}
