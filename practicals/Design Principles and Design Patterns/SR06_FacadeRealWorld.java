import java.util.HashMap;
import java.util.Map;

/**
 * SR06 - Advanced (real world): Order placement facade for an online store.
 *
 * Placing an order touches many services, in a strict order, with
 * rollback when a step fails:
 *
 *   InventoryService  -> check and reserve stock
 *   PricingService    -> price, coupon, GST
 *   PaymentService    -> charge the customer
 *   ShippingService   -> create shipment, tracking number
 *   NotificationService -> SMS / email
 *   (and release stock / refund if a later step fails)
 *
 * The web controller, the mobile app API and the admin panel all call
 * OrderFacade.placeOrder(...) instead of repeating this logic three times.
 *
 * @author sandeeprsuthar
 */
public class SR06_FacadeRealWorld {

    // ---------- Subsystems ----------
    static class InventoryService {
        private final Map<String, Integer> stock = new HashMap<>();
        InventoryService() { stock.put("LAPTOP", 2); stock.put("MOUSE", 50); stock.put("PHONE", 0); }
        boolean reserve(String sku, int qty) {
            int have = stock.getOrDefault(sku, 0);
            if (have < qty) { System.out.println("    [inventory] " + sku + " only " + have + " left"); return false; }
            stock.put(sku, have - qty);
            System.out.println("    [inventory] reserved " + qty + " x " + sku + " (left " + (have - qty) + ")");
            return true;
        }
        void release(String sku, int qty) { stock.merge(sku, qty, Integer::sum); System.out.println("    [inventory] released " + qty + " x " + sku); }
    }

    static class PricingService {
        private final Map<String, Double> price = new HashMap<>();
        PricingService() { price.put("LAPTOP", 55000.0); price.put("MOUSE", 499.0); price.put("PHONE", 18999.0); }
        double total(String sku, int qty, String coupon) {
            double sub = price.get(sku) * qty;
            double discount = "SAVE10".equals(coupon) ? sub * 0.10 : 0;
            double total = (sub - discount) * 1.18;
            System.out.printf("    [pricing] subtotal %.0f, discount %.0f, with GST %.2f%n", sub, discount, total);
            return total;
        }
    }

    static class PaymentService {
        private final Map<String, Double> wallet = new HashMap<>();
        PaymentService() { wallet.put("amit", 100000.0); wallet.put("neha", 300.0); }
        String charge(String user, double amount) {
            double bal = wallet.getOrDefault(user, 0.0);
            if (bal < amount) { System.out.println("    [payment] declined for " + user); return null; }
            wallet.put(user, bal - amount);
            String txn = "TXN" + (1000 + wallet.size() + (int) (amount % 97));
            System.out.printf("    [payment] charged %s Rs.%.2f (%s)%n", user, amount, txn);
            return txn;
        }
        void refund(String user, String txn, double amount) { wallet.merge(user, amount, Double::sum); System.out.println("    [payment] refunded " + txn); }
    }

    static class ShippingService {
        private int next = 5001;
        String ship(String user, String pincode, String sku) {
            if (!pincode.matches("\\d{6}")) { System.out.println("    [shipping] invalid pincode " + pincode); return null; }
            String awb = "AWB" + (next++);
            System.out.println("    [shipping] " + sku + " to " + pincode + ", tracking " + awb);
            return awb;
        }
    }

    static class NotificationService {
        void notify(String user, String msg) { System.out.println("    [notify] SMS + email to " + user + ": " + msg); }
    }

    // ---------- Facade ----------
    static class OrderFacade {
        private final InventoryService inventory = new InventoryService();
        private final PricingService pricing = new PricingService();
        private final PaymentService payment = new PaymentService();
        private final ShippingService shipping = new ShippingService();
        private final NotificationService notifier = new NotificationService();

        String placeOrder(String user, String sku, int qty, String coupon, String pincode) {
            System.out.println("  placeOrder(" + user + ", " + qty + " x " + sku + ", pin " + pincode + ")");
            if (!inventory.reserve(sku, qty)) return fail(user, "Out of stock");

            double amount = pricing.total(sku, qty, coupon);
            String txn = payment.charge(user, amount);
            if (txn == null) { inventory.release(sku, qty); return fail(user, "Payment failed"); }

            String awb = shipping.ship(user, pincode, sku);
            if (awb == null) { payment.refund(user, txn, amount); inventory.release(sku, qty); return fail(user, "Cannot deliver to this pincode"); }

            notifier.notify(user, "Order confirmed, tracking " + awb);
            return "CONFIRMED " + awb;
        }

        private String fail(String user, String reason) {
            notifier.notify(user, "Order failed - " + reason);
            return "FAILED (" + reason + ")";
        }
    }

    public static void main(String[] args) {
        OrderFacade shop = new OrderFacade();
        String[][] orders = {
                {"amit", "LAPTOP", "1", "SAVE10", "380009"},
                {"amit", "PHONE", "1", "", "380009"},
                {"neha", "MOUSE", "2", "", "395007"},
                {"amit", "MOUSE", "1", "", "ABC12"},
                {"amit", "LAPTOP", "1", "", "411001"}};
        for (String[] o : orders) {
            String result = shop.placeOrder(o[0], o[1], Integer.parseInt(o[2]), o[3], o[4]);
            System.out.println("  => " + result + "\n");
        }
    }
}
