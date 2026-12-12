import java.util.Arrays;
import java.util.List;

/**
 * O01 - Basic: Interfaces.
 *
 * An interface is a CONTRACT: it says WHAT a class can do, not HOW.
 *  - Methods are public abstract by default (Java 8 adds default and static methods).
 *  - Fields are public static final constants.
 *  - A class can implement MANY interfaces (multiple inheritance of type).
 *  - Code written against the interface works with every implementation.
 *
 * Real-world: every UPI app (GPay, PhonePe, Paytm) follows the same UPI
 * contract, so a shop's QR code works with all of them.
 *
 * @author sandeeprsuthar
 */
public class O01_Interface {

    interface PaymentMethod {
        double MAX_LIMIT = 100000;                      // public static final

        boolean pay(String to, double amount);          // public abstract
        String name();
    }

    interface Refundable {
        void refund(String to, double amount);
    }

    interface RewardEarning {
        int rewardPoints(double amount);
    }

    static class UpiPayment implements PaymentMethod, Refundable, RewardEarning {
        private final String upiId;
        UpiPayment(String upiId) { this.upiId = upiId; }
        public String name() { return "UPI (" + upiId + ")"; }
        public boolean pay(String to, double amount) {
            if (amount > MAX_LIMIT) return false;
            System.out.println("    UPI collect request sent to " + upiId + " for Rs." + amount + " -> " + to);
            return true;
        }
        public void refund(String to, double amount) { System.out.println("    UPI refund Rs." + amount + " to " + upiId); }
        public int rewardPoints(double amount) { return (int) (amount / 100); }
    }

    static class CardPayment implements PaymentMethod, Refundable {
        private final String last4;
        CardPayment(String last4) { this.last4 = last4; }
        public String name() { return "Card **** " + last4; }
        public boolean pay(String to, double amount) {
            System.out.println("    OTP verified, card **** " + last4 + " charged Rs." + amount + " -> " + to);
            return true;
        }
        public void refund(String to, double amount) { System.out.println("    Card refund in 5-7 days: Rs." + amount); }
    }

    static class CashOnDelivery implements PaymentMethod {
        public String name() { return "Cash on Delivery"; }
        public boolean pay(String to, double amount) {
            System.out.println("    Collect Rs." + amount + " in cash at the door for " + to);
            return amount <= 50000;
        }
    }

    // Works with ANY PaymentMethod - the checkout never needs to change
    static void checkout(PaymentMethod method, double amount) {
        System.out.println("  Paying with " + method.name());
        boolean ok = method.pay("ShopKart", amount);
        System.out.println("    status: " + (ok ? "SUCCESS" : "FAILED"));
        if (method instanceof RewardEarning) {
            System.out.println("    reward points earned: " + ((RewardEarning) method).rewardPoints(amount));
        }
    }

    public static void main(String[] args) {
        List<PaymentMethod> methods = Arrays.asList(
                new UpiPayment("sandeep@okaxis"), new CardPayment("4321"), new CashOnDelivery());
        for (PaymentMethod m : methods) checkout(m, 2499);

        System.out.println("\nRefund only where supported:");
        for (PaymentMethod m : methods) {
            if (m instanceof Refundable) ((Refundable) m).refund("customer", 2499);
            else System.out.println("    " + m.name() + ": not refundable online");
        }
        System.out.println("\nInterface constant MAX_LIMIT = " + PaymentMethod.MAX_LIMIT);
    }
}
