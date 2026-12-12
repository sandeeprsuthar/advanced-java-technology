import java.util.ArrayList;
import java.util.List;

/**
 * D03 - Advanced: Evolving an API with default methods (real-world).
 *
 * Version 1 of a PaymentGateway interface is used by three companies'
 * classes. In version 2 the bank adds refunds, fee calculation and
 * logging. With default methods the OLD classes keep compiling and get
 * sensible behaviour; new classes can override for something better.
 * Default methods can also call the abstract methods (template method).
 *
 * @author sandeeprsuthar
 */
public class D03_DefaultMethodsRealWorld {

    interface PaymentGateway {
        // ----- version 1 -----
        String name();
        boolean pay(String user, double amount);

        // ----- version 2: added later without breaking anyone -----
        default double feePercent() { return 2.0; }

        default double totalWithFee(double amount) {
            return amount + amount * feePercent() / 100;
        }

        default boolean refund(String user, double amount) {
            System.out.println("    " + name() + ": refunds not supported online, contact support");
            return false;
        }

        // Template method: fixed steps, calling abstract and default methods
        default boolean checkout(String user, double amount) {
            double total = totalWithFee(amount);
            log("START " + user + " Rs." + total);
            boolean ok = pay(user, total);
            log(ok ? "SUCCESS" : "FAILED");
            return ok;
        }

        default void log(String msg) { System.out.println("    [" + name() + "] " + msg); }

        static PaymentGateway forMethod(String method) {
            switch (method) {
                case "UPI":  return new UpiGateway();
                case "CARD": return new CardGateway();
                default:     return new WalletGateway();
            }
        }
    }

    // Written for version 1: does not know about refunds or fees
    static class WalletGateway implements PaymentGateway {
        private double balance = 500;
        public String name() { return "Wallet"; }
        public boolean pay(String user, double amount) {
            if (amount > balance) return false;
            balance -= amount;
            return true;
        }
    }

    // Updated for version 2: overrides some defaults
    static class UpiGateway implements PaymentGateway {
        private final List<String> history = new ArrayList<>();
        public String name() { return "UPI"; }
        public boolean pay(String user, double amount) { history.add(user + ":" + amount); return true; }
        @Override public double feePercent() { return 0; }          // UPI is free
        @Override public boolean refund(String user, double amount) {
            System.out.println("    UPI: refunded Rs." + amount + " to " + user + " instantly");
            return true;
        }
    }

    static class CardGateway implements PaymentGateway {
        public String name() { return "Card"; }
        public boolean pay(String user, double amount) { return amount < 100000; }
        @Override public double feePercent() { return 1.8; }
    }

    public static void main(String[] args) {
        String[] methods = {"UPI", "CARD", "WALLET"};
        for (String m : methods) {
            PaymentGateway g = PaymentGateway.forMethod(m);
            System.out.printf("%s (fee %.1f%%): pay Rs.400 -> total Rs.%.2f%n", g.name(), g.feePercent(), g.totalWithFee(400));
            g.checkout("Sandeep", 400);
            g.refund("Sandeep", 400);
            System.out.println();
        }
    }
}
