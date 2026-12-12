import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * R02 - Real world: Online shopping cart (like Amazon / Flipkart).
 *
 *   LinkedHashMap<Product, Integer>  - product -> quantity, kept in the order added
 *   Product overrides equals/hashCode so the same product is one cart line
 *   Comparator                       - sort the bill by line total
 *
 * Features: add / increase quantity, remove, stock check, coupon codes,
 * GST and an itemised bill.
 *
 * @author sandeeprsuthar
 */
public class R02_ShoppingCart {

    static class Product {
        final String id, name; final double price; int stock;
        Product(String id, String name, double price, int stock) {
            this.id = id; this.name = name; this.price = price; this.stock = stock;
        }
        @Override public boolean equals(Object o) { return o instanceof Product && ((Product) o).id.equals(id); }
        @Override public int hashCode() { return Objects.hash(id); }
        @Override public String toString() { return name; }
    }

    static class Cart {
        private final Map<Product, Integer> items = new LinkedHashMap<>();
        private final Map<String, Double> coupons = new HashMap<>();
        private double discountRate = 0;

        Cart() {
            coupons.put("SAVE10", 0.10);
            coupons.put("STUDENT15", 0.15);
        }

        void add(Product p, int qty) {
            int already = items.getOrDefault(p, 0);
            if (already + qty > p.stock) {
                System.out.println("  x Only " + p.stock + " " + p + " in stock");
                return;
            }
            items.merge(p, qty, Integer::sum);
            System.out.println("  + " + qty + " x " + p + "  (now " + items.get(p) + ")");
        }

        void remove(Product p) {
            if (items.remove(p) != null) System.out.println("  - Removed " + p);
        }

        void applyCoupon(String code) {
            Double rate = coupons.get(code.toUpperCase());
            if (rate == null) { System.out.println("  x Invalid coupon " + code); return; }
            discountRate = rate;
            System.out.println("  * Coupon " + code + " applied: " + (int) (rate * 100) + "% off");
        }

        void printBill() {
            List<Map.Entry<Product, Integer>> lines = new ArrayList<>(items.entrySet());
            lines.sort(Comparator.comparingDouble(
                    (Map.Entry<Product, Integer> e) -> e.getKey().price * e.getValue()).reversed());

            System.out.println("\n================ BILL ================");
            System.out.printf("%-14s %8s %4s %10s%n", "Item", "Price", "Qty", "Total");
            double subtotal = 0;
            for (Map.Entry<Product, Integer> e : lines) {
                double total = e.getKey().price * e.getValue();
                subtotal += total;
                System.out.printf("%-14s %8.2f %4d %10.2f%n", e.getKey().name, e.getKey().price, e.getValue(), total);
            }
            double discount = subtotal * discountRate;
            double gst = (subtotal - discount) * 0.18;
            System.out.println("--------------------------------------");
            System.out.printf("%-28s %10.2f%n", "Subtotal", subtotal);
            System.out.printf("%-28s %10.2f%n", "Discount", -discount);
            System.out.printf("%-28s %10.2f%n", "GST 18%", gst);
            System.out.printf("%-28s %10.2f%n", "GRAND TOTAL", subtotal - discount + gst);
            System.out.println("======================================");
        }
    }

    public static void main(String[] args) {
        Product laptop = new Product("P1", "Laptop", 55000, 2);
        Product mouse  = new Product("P2", "Mouse", 499, 10);
        Product bag    = new Product("P3", "Laptop Bag", 1299, 5);
        Product pen    = new Product("P4", "Pen Drive", 650, 3);

        Cart cart = new Cart();
        System.out.println("Cart activity:");
        cart.add(laptop, 1);
        cart.add(mouse, 2);
        cart.add(mouse, 1);                 // same product -> quantity increases
        cart.add(pen, 5);                   // not enough stock
        cart.add(pen, 2);
        cart.add(bag, 1);
        cart.remove(bag);
        cart.applyCoupon("FREE50");
        cart.applyCoupon("save10");
        cart.printBill();
    }
}
