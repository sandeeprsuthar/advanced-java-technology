import java.util.Arrays;
import java.util.List;

/**
 * O04 - Intermediate: Polymorphism ("many forms").
 *
 *  Compile-time (static)  : method OVERLOADING - same name, different parameters;
 *                           the compiler picks the version.
 *  Run-time (dynamic)     : method OVERRIDING - a parent reference calls the
 *                           child's version, chosen while the program runs
 *                           (dynamic method dispatch).
 *  Upcasting   : Child -> Parent reference (automatic, safe)
 *  Downcasting : Parent -> Child reference (needs a cast, check with instanceof)
 *
 * Real-world: one "Notify" button sends SMS, email or push depending on
 * the user's preference - the calling code is the same.
 *
 * @author sandeeprsuthar
 */
public class O04_Polymorphism {

    // ---------- Compile-time polymorphism: overloading ----------
    static class BillCalculator {
        double total(double price)                      { return price; }
        double total(double price, int qty)             { return price * qty; }
        double total(double price, int qty, double gst) { return price * qty * (1 + gst / 100); }
        String total(String couponCode)                 { return "Coupon " + couponCode + " applied"; }
    }

    // ---------- Run-time polymorphism: overriding ----------
    static abstract class Notification {
        protected final String to;
        Notification(String to) { this.to = to; }
        abstract void send(String msg);
        int cost() { return 0; }
    }

    static class Sms extends Notification {
        Sms(String to) { super(to); }
        void send(String msg) { System.out.println("  SMS   -> " + to + ": " + msg); }
        @Override int cost() { return 1; }
    }

    static class Email extends Notification {
        Email(String to) { super(to); }
        void send(String msg) { System.out.println("  EMAIL -> " + to + ": <h1>" + msg + "</h1>"); }
    }

    static class Push extends Notification {
        Push(String to) { super(to); }
        void send(String msg) { System.out.println("  PUSH  -> device of " + to + ": " + msg); }
        void vibrate() { System.out.println("          (phone vibrates)"); }
    }

    public static void main(String[] args) {
        System.out.println("Compile-time polymorphism (overloading):");
        BillCalculator b = new BillCalculator();
        System.out.println("  total(500)           = " + b.total(500));
        System.out.println("  total(500, 3)        = " + b.total(500, 3));
        System.out.println("  total(500, 3, 18)    = " + b.total(500, 3, 18));
        System.out.println("  total(\"FEST50\")      = " + b.total("FEST50"));

        System.out.println("\nRun-time polymorphism (overriding + dynamic dispatch):");
        List<Notification> list = Arrays.asList(            // upcasting: each child stored as Notification
                new Sms("9876543210"), new Email("amit@mail.com"), new Push("neha"));
        int cost = 0;
        for (Notification n : list) {
            n.send("Your order has shipped");                // which send()? decided at run time
            cost += n.cost();
            if (n instanceof Push) ((Push) n).vibrate();     // safe downcast
        }
        System.out.println("  Total cost: Rs." + cost);

        System.out.println("\nWrong downcast:");
        Notification n = new Email("x@mail.com");
        try {
            Push p = (Push) n;
            p.vibrate();
        } catch (ClassCastException e) {
            System.out.println("  ClassCastException: an Email is not a Push - always check with instanceof");
        }

        // Static methods and fields are NOT polymorphic (they are hidden, not overridden)
        System.out.println("\nRuntime class of n: " + n.getClass().getSimpleName() + " (reference type: Notification)");
    }
}
