import java.util.Arrays;
import java.util.List;

/**
 * DP02 - Basic: O of SOLID - Open/Closed Principle (OCP).
 *
 * "Software should be OPEN for extension but CLOSED for modification."
 * Add new behaviour by adding new classes, not by editing old, tested code.
 *
 * BAD : a discount method with if/else on customer type - every new
 *       customer type means editing (and retesting) that method.
 * GOOD: each customer type is a class implementing an interface. A new
 *       type is a new class; the checkout code never changes.
 *
 * @author sandeeprsuthar
 */
public class DP02_OpenClosed {

    // ===================== BAD =====================
    static double badDiscount(String type, double amount) {
        if (type.equals("REGULAR")) return amount * 0.0;
        else if (type.equals("SILVER")) return amount * 0.05;
        else if (type.equals("GOLD")) return amount * 0.10;
        // adding PLATINUM means editing this method again...
        return 0;
    }

    // ===================== GOOD =====================
    interface Customer {
        String name();
        double discount(double amount);
    }

    static class Regular implements Customer {
        public String name() { return "Regular"; }
        public double discount(double amount) { return 0; }
    }

    static class Silver implements Customer {
        public String name() { return "Silver"; }
        public double discount(double amount) { return amount * 0.05; }
    }

    static class Gold implements Customer {
        public String name() { return "Gold"; }
        public double discount(double amount) { return amount * 0.10; }
    }

    // Added LATER - no existing class was modified
    static class Platinum implements Customer {
        public String name() { return "Platinum"; }
        public double discount(double amount) { return Math.min(amount * 0.15, 2000) + 100; }  // 15% capped + Rs.100 bonus
    }

    static class Checkout {                         // CLOSED: never needs to change
        double pay(Customer c, double amount) { return amount - c.discount(amount); }
    }

    public static void main(String[] args) {
        System.out.println("BAD (if/else): GOLD pays " + (5000 - badDiscount("GOLD", 5000)));

        Checkout checkout = new Checkout();
        List<Customer> customers = Arrays.asList(new Regular(), new Silver(), new Gold(), new Platinum());
        System.out.println("\nGOOD (polymorphism) - bill of Rs.5000:");
        for (Customer c : customers) {
            System.out.printf("  %-9s discount %7.2f  pays %8.2f%n", c.name(), c.discount(5000), checkout.pay(c, 5000));
        }

        System.out.println("\nPlatinum was added without touching Checkout, Regular, Silver or Gold.");
    }
}
