/**
 * SR03 - Basic: Decorator pattern (GoF structural).
 *
 * Intent: attach extra responsibilities to an object DYNAMICALLY by
 * wrapping it, instead of creating a subclass for every combination.
 *
 * Problem: a coffee shop with 4 add-ons would need 2^4 = 16 subclasses
 * (CoffeeWithMilk, CoffeeWithMilkAndCaramel, ...).
 * Solution: each add-on is a decorator that WRAPS a Beverage and adds its
 * own cost and description. Wrap as many times as needed, in any order.
 *
 *   Component           Beverage
 *   Concrete component  Espresso, MasalaChai, ColdCoffee
 *   Decorator           AddOn (implements Beverage, HAS-A Beverage)
 *   Concrete decorators Milk, Caramel, WhippedCream, ExtraShot, Sugarfree
 *
 * @author sandeeprsuthar
 */
public class SR03_Decorator {

    interface Beverage {
        String description();
        double cost();
    }

    // ---------- Base drinks ----------
    static class Espresso implements Beverage {
        public String description() { return "Espresso"; }
        public double cost() { return 120; }
    }
    static class MasalaChai implements Beverage {
        public String description() { return "Masala Chai"; }
        public double cost() { return 40; }
    }
    static class ColdCoffee implements Beverage {
        public String description() { return "Cold Coffee"; }
        public double cost() { return 150; }
    }

    // ---------- Decorator base ----------
    static abstract class AddOn implements Beverage {
        protected final Beverage inner;                     // the wrapped object
        AddOn(Beverage inner) { this.inner = inner; }
    }

    static class Milk extends AddOn {
        Milk(Beverage b) { super(b); }
        public String description() { return inner.description() + " + Milk"; }
        public double cost() { return inner.cost() + 25; }
    }
    static class Caramel extends AddOn {
        Caramel(Beverage b) { super(b); }
        public String description() { return inner.description() + " + Caramel"; }
        public double cost() { return inner.cost() + 40; }
    }
    static class WhippedCream extends AddOn {
        WhippedCream(Beverage b) { super(b); }
        public String description() { return inner.description() + " + Whipped Cream"; }
        public double cost() { return inner.cost() + 35; }
    }
    static class ExtraShot extends AddOn {
        ExtraShot(Beverage b) { super(b); }
        public String description() { return inner.description() + " + Extra Shot"; }
        public double cost() { return inner.cost() + 50; }
    }
    static class LargeSize extends AddOn {                  // changes the total, not just adds
        LargeSize(Beverage b) { super(b); }
        public String description() { return "LARGE " + inner.description(); }
        public double cost() { return inner.cost() * 1.3; }
    }

    static void order(Beverage b) { System.out.printf("  %-58s Rs.%6.2f%n", b.description(), b.cost()); }

    public static void main(String[] args) {
        System.out.println("Cafe orders:");
        order(new Espresso());
        order(new Milk(new Espresso()));                                        // latte-like
        order(new WhippedCream(new Caramel(new Milk(new Espresso()))));         // caramel macchiato-like
        order(new ExtraShot(new ExtraShot(new Espresso())));                    // same decorator twice
        order(new LargeSize(new Caramel(new ColdCoffee())));
        order(new Milk(new MasalaChai()));

        // Decorators can be added at run time from user choices
        Beverage custom = new ColdCoffee();
        for (String choice : new String[]{"cream", "shot", "large"}) {
            switch (choice) {
                case "cream": custom = new WhippedCream(custom); break;
                case "shot":  custom = new ExtraShot(custom); break;
                case "large": custom = new LargeSize(custom); break;
            }
        }
        System.out.println("\nBuilt from the app's checkboxes:");
        order(custom);

        System.out.println("\nWith inheritance this menu would need a subclass for every combination;"
                + "\nwith decorators it needs 5 small classes.");
    }
}
