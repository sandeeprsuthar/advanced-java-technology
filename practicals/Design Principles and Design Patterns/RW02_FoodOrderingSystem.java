import java.util.ArrayList;
import java.util.List;

/**
 * RW02 - Real world: Food ordering system (Swiggy / Zomato style).
 *
 * Patterns working together:
 *   Factory     MenuFactory creates the right base dish from a menu code
 *   Decorator   add-ons (extra cheese, double patty, combo meal) wrap a dish
 *   Builder     Order.Builder assembles customer, items, address, instructions
 *   Singleton   OrderIdGenerator gives unique, increasing order ids
 *   Facade      FoodApp.checkout() hides kitchen, payment and delivery services
 *   Strategy    delivery-fee rule chosen by membership
 *
 * @author sandeeprsuthar
 */
public class RW02_FoodOrderingSystem {

    // ---------- Component + Factory ----------
    interface Dish { String name(); double price(); }

    static Dish dish(String name, double price) {
        return new Dish() {
            public String name() { return name; }
            public double price() { return price; }
        };
    }

    static class MenuFactory {
        static Dish create(String code) {
            switch (code) {
                case "B1": return dish("Veg Burger", 129);
                case "P1": return dish("Margherita Pizza", 249);
                case "W1": return dish("Paneer Wrap", 159);
                default: throw new IllegalArgumentException("No such menu item " + code);
            }
        }
    }

    // ---------- Decorators ----------
    static abstract class AddOn implements Dish {
        protected final Dish inner;
        AddOn(Dish inner) { this.inner = inner; }
    }
    static class ExtraCheese extends AddOn {
        ExtraCheese(Dish d) { super(d); }
        public String name() { return inner.name() + " +cheese"; }
        public double price() { return inner.price() + 30; }
    }
    static class DoublePatty extends AddOn {
        DoublePatty(Dish d) { super(d); }
        public String name() { return inner.name() + " +double patty"; }
        public double price() { return inner.price() + 60; }
    }
    static class MakeItCombo extends AddOn {
        MakeItCombo(Dish d) { super(d); }
        public String name() { return inner.name() + " (combo: fries + coke)"; }
        public double price() { return inner.price() + 99; }
    }

    // ---------- Singleton ----------
    enum OrderIdGenerator {
        INSTANCE;
        private int next = 50001;
        synchronized String nextId() { return "FD" + next++; }
    }

    // ---------- Strategy ----------
    interface DeliveryFee { double fee(double orderValue, double km); }
    static final DeliveryFee REGULAR = (v, km) -> v >= 399 ? 0 : 25 + km * 5;
    static final DeliveryFee GOLD_MEMBER = (v, km) -> 0;

    // ---------- Builder ----------
    static final class Order {
        final String id, customer, address, instructions; final List<Dish> items; final boolean gold; final double km;
        private Order(Builder b) {
            id = OrderIdGenerator.INSTANCE.nextId(); customer = b.customer; address = b.address;
            instructions = b.instructions; items = b.items; gold = b.gold; km = b.km;
        }
        static Builder forCustomer(String c) { return new Builder(c); }
        static final class Builder {
            private final String customer; private String address, instructions = "none";
            private final List<Dish> items = new ArrayList<>(); private boolean gold; private double km = 3;
            Builder(String c) { customer = c; }
            Builder add(Dish d)            { items.add(d); return this; }
            Builder deliverTo(String a, double km) { address = a; this.km = km; return this; }
            Builder note(String n)         { instructions = n; return this; }
            Builder goldMember()           { gold = true; return this; }
            Order build() {
                if (items.isEmpty()) throw new IllegalStateException("cart is empty");
                if (address == null) throw new IllegalStateException("delivery address missing");
                return new Order(this);
            }
        }
    }

    // ---------- Subsystems + Facade ----------
    static class Kitchen   { void prepare(Order o) { System.out.println("    [kitchen] preparing " + o.items.size() + " item(s), note: " + o.instructions); } }
    static class Payments  { boolean pay(String c, double amt) { System.out.printf("    [payment] %s paid Rs.%.2f via UPI%n", c, amt); return true; } }
    static class Delivery  { String assign(Order o) { String rider = o.km > 5 ? "Ravi (bike)" : "Neha (cycle)"; System.out.println("    [delivery] rider " + rider + " -> " + o.address); return rider; } }

    static class FoodApp {
        private final Kitchen kitchen = new Kitchen();
        private final Payments payments = new Payments();
        private final Delivery delivery = new Delivery();

        void checkout(Order o) {
            System.out.println("  Order " + o.id + " for " + o.customer);
            double items = 0;
            for (Dish d : o.items) {
                System.out.printf("    %-50s Rs.%6.2f%n", d.name(), d.price());
                items += d.price();
            }
            double fee = (o.gold ? GOLD_MEMBER : REGULAR).fee(items, o.km);
            double gst = items * 0.05;
            double total = items + fee + gst;
            System.out.printf("    items %.2f + GST %.2f + delivery %.2f = Rs.%.2f%n", items, gst, fee, total);
            if (payments.pay(o.customer, total)) {
                kitchen.prepare(o);
                delivery.assign(o);
            }
        }
    }

    public static void main(String[] args) {
        FoodApp app = new FoodApp();

        Order o1 = Order.forCustomer("Amit")
                .add(new MakeItCombo(new DoublePatty(new ExtraCheese(MenuFactory.create("B1")))))
                .add(MenuFactory.create("W1"))
                .deliverTo("Navrangpura, Ahmedabad", 2.5)
                .note("less spicy")
                .build();
        app.checkout(o1);

        System.out.println();
        Order o2 = Order.forCustomer("Neha")
                .add(new ExtraCheese(MenuFactory.create("P1")))
                .deliverTo("Vesu, Surat", 7)
                .goldMember()
                .build();
        app.checkout(o2);

        System.out.println();
        try { Order.forCustomer("Ravi").deliverTo("Pune", 3).build(); }
        catch (IllegalStateException e) { System.out.println("  Builder rejected order: " + e.getMessage()); }
        try { MenuFactory.create("X9"); }
        catch (IllegalArgumentException e) { System.out.println("  Factory rejected item: " + e.getMessage()); }
    }
}
