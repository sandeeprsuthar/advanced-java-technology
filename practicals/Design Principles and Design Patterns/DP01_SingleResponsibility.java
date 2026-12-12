import java.util.ArrayList;
import java.util.List;

/**
 * DP01 - Basic: S of SOLID - Single Responsibility Principle (SRP).
 *
 * "A class should have only ONE reason to change."
 *
 * BAD : one Invoice class calculates totals, prints, saves to a database
 *       and sends email. A change in email rules, tax rules or the database
 *       all force changes to the same class.
 * GOOD: each job lives in its own small class.
 *
 * @author sandeeprsuthar
 */
public class DP01_SingleResponsibility {

    // ===================== BAD: does everything =====================
    static class GodInvoice {
        final String customer; final List<double[]> items = new ArrayList<>();
        GodInvoice(String customer) { this.customer = customer; }
        void add(double price, int qty) { items.add(new double[]{price, qty}); }

        double total()     { double t = 0; for (double[] i : items) t += i[0] * i[1]; return t * 1.18; }  // tax rule
        void print()       { System.out.println("  [bad] Invoice for " + customer + " = " + total()); }    // formatting
        void saveToDb()    { System.out.println("  [bad] INSERT INTO invoice ..."); }                        // database
        void sendEmail()   { System.out.println("  [bad] Emailing " + customer); }                           // email
    }

    // ===================== GOOD: one job per class =====================
    static class Invoice {                                    // holds data only
        final String customer; final List<double[]> items = new ArrayList<>();
        Invoice(String customer) { this.customer = customer; }
        void add(double price, int qty) { items.add(new double[]{price, qty}); }
    }

    static class TaxCalculator {                              // changes when tax rules change
        double total(Invoice inv) {
            double t = 0;
            for (double[] i : inv.items) t += i[0] * i[1];
            return t * 1.18;
        }
    }

    static class InvoicePrinter {                             // changes when layout changes
        void print(Invoice inv, double total) {
            System.out.printf("  [good] INVOICE  %-8s  Rs.%.2f%n", inv.customer, total);
        }
    }

    static class InvoiceRepository {                          // changes when database changes
        void save(Invoice inv) { System.out.println("  [good] saved invoice of " + inv.customer + " to database"); }
    }

    static class EmailService {                               // changes when email provider changes
        void send(String to, String msg) { System.out.println("  [good] email to " + to + ": " + msg); }
    }

    public static void main(String[] args) {
        System.out.println("Violating SRP (one class, four reasons to change):");
        GodInvoice bad = new GodInvoice("Amit");
        bad.add(500, 2);
        bad.print(); bad.saveToDb(); bad.sendEmail();

        System.out.println("\nFollowing SRP (small classes working together):");
        Invoice inv = new Invoice("Amit");
        inv.add(500, 2);
        double total = new TaxCalculator().total(inv);
        new InvoicePrinter().print(inv, total);
        new InvoiceRepository().save(inv);
        new EmailService().send(inv.customer, "Your invoice of Rs." + total + " is ready");

        System.out.println("\nBenefit: changing GST from 18% to 12% touches ONLY TaxCalculator;"
                + "\nswitching from MySQL to MongoDB touches ONLY InvoiceRepository.");
    }
}
