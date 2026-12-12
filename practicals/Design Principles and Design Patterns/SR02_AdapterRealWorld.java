import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * SR02 - Advanced (real world): Adapters for third-party payment gateways
 * and for legacy XML data.
 *
 * Scenario 1: an e-commerce site wants ONE PaymentGateway interface, but
 *   each provider's SDK is different: amounts in paise vs rupees, different
 *   method names, different status codes, Map-based responses ...
 *   One adapter per provider converts our call into theirs and their
 *   response into ours. Switching provider = changing one line.
 *
 * Scenario 2: an old system exports XML, the new reporting code expects
 *   Map<String, String> rows. A small adapter bridges them.
 *
 * (Provider SDKs below are simplified imitations for practice, not real APIs.)
 *
 * @author sandeeprsuthar
 */
public class SR02_AdapterRealWorld {

    // ================= Our interface (Target) =================
    static class PaymentResult {
        final boolean success; final String txnId; final String message;
        PaymentResult(boolean success, String txnId, String message) { this.success = success; this.txnId = txnId; this.message = message; }
        public String toString() { return (success ? "SUCCESS " : "FAILED  ") + txnId + " - " + message; }
    }

    interface PaymentGateway { PaymentResult charge(String orderId, double rupees, String customerEmail); }

    // ================= Third-party SDKs (Adaptees) =================
    static class RazorPaySdk {                                       // wants paise, returns a Map
        Map<String, Object> createPayment(long amountInPaise, String currency, String receipt) {
            Map<String, Object> res = new HashMap<>();
            res.put("id", "pay_" + Math.abs(receipt.hashCode() % 10000));
            res.put("status", amountInPaise <= 50_000_00 ? "captured" : "failed");
            return res;
        }
    }

    static class PayTmSdk {                                          // returns a numeric code
        int initiateTxn(String mid, String orderRef, String amount) {
            double a = Double.parseDouble(amount);
            return a <= 0 ? 227 : a > 100000 ? 330 : 1;                // 1 = success, 227 = invalid, 330 = limit exceeded
        }
        String lastTxnId() { return "PTM" + System.identityHashCode(this) % 100000; }
    }

    static class StripeSdk {                                         // throws exceptions on failure
        String charges_create(int amountInCents, String currency, String email) {
            if (amountInCents > 1_000_00) throw new IllegalStateException("card_declined: amount over limit");
            return "ch_" + Math.abs(email.hashCode() % 100000);
        }
    }

    // ================= Adapters =================
    static class RazorPayAdapter implements PaymentGateway {
        private final RazorPaySdk sdk = new RazorPaySdk();
        public PaymentResult charge(String orderId, double rupees, String email) {
            Map<String, Object> r = sdk.createPayment(Math.round(rupees * 100), "INR", orderId);   // rupees -> paise
            boolean ok = "captured".equals(r.get("status"));
            return new PaymentResult(ok, (String) r.get("id"), ok ? "Razorpay captured" : "Razorpay failed");
        }
    }

    static class PayTmAdapter implements PaymentGateway {
        private final PayTmSdk sdk = new PayTmSdk();
        public PaymentResult charge(String orderId, double rupees, String email) {
            int code = sdk.initiateTxn("SHOPKART_MID", orderId, String.format("%.2f", rupees));  // double -> String
            return new PaymentResult(code == 1, sdk.lastTxnId(), code == 1 ? "Paytm OK" : "Paytm error code " + code);
        }
    }

    static class StripeAdapter implements PaymentGateway {
        private static final double INR_PER_USD = 83.0;
        private final StripeSdk sdk = new StripeSdk();
        public PaymentResult charge(String orderId, double rupees, String email) {
            try {
                int cents = (int) Math.round(rupees / INR_PER_USD * 100);                       // INR -> USD cents
                return new PaymentResult(true, sdk.charges_create(cents, "usd", email), "Stripe charged " + cents + " cents");
            } catch (IllegalStateException e) {                                               // exception -> result
                return new PaymentResult(false, "-", "Stripe: " + e.getMessage());
            }
        }
    }

    // ================= Scenario 2: legacy XML -> rows =================
    interface RowSource { List<Map<String, String>> rows(); }

    static class LegacyXmlExporter {
        String export() { return "<students><s roll='1' name='Rahul' cgpa='7.8'/><s roll='2' name='Priya' cgpa='9.1'/></students>"; }
    }

    static class XmlToRowsAdapter implements RowSource {
        private final LegacyXmlExporter legacy;
        XmlToRowsAdapter(LegacyXmlExporter legacy) { this.legacy = legacy; }
        public List<Map<String, String>> rows() {
            List<Map<String, String>> out = new java.util.ArrayList<>();
            for (String tag : legacy.export().split("<s ")) {
                if (!tag.contains("roll=")) continue;
                Map<String, String> row = new LinkedHashMap<>();
                for (String attr : tag.replace("/>", "").replace("</students>", "").trim().split(" ")) {
                    String[] kv = attr.split("=");
                    row.put(kv[0], kv[1].replace("'", ""));
                }
                out.add(row);
            }
            return out;
        }
    }

    public static void main(String[] args) {
        List<PaymentGateway> gateways = Arrays.asList(new RazorPayAdapter(), new PayTmAdapter(), new StripeAdapter());
        double[] amounts = {2499.50, 120000};

        System.out.println("Checkout code calls ONE interface for every provider:");
        for (PaymentGateway g : gateways) {
            for (double amt : amounts) {
                System.out.printf("  %-16s Rs.%9.2f -> %s%n", g.getClass().getSimpleName(), amt, g.charge("ORD-77", amt, "amit@mail.com"));
            }
        }

        System.out.println("\nLegacy XML adapted to rows for the new report:");
        RowSource source = new XmlToRowsAdapter(new LegacyXmlExporter());
        source.rows().forEach(r -> System.out.println("  " + r));
    }
}
