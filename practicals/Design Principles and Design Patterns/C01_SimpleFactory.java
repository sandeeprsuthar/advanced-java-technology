import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * C01 - Basic: Simple Factory (the starting point for Factory patterns).
 *
 * Problem : client code is full of  'if (type == ...) new X() else new Y()'.
 *           Every place that creates objects must change when a type is added.
 * Solution: ONE factory class creates the objects. Clients ask the factory
 *           for "SMS" or "EMAIL" and only know the Notification interface.
 *
 * Shown in two versions: a classic switch, and a registry of Suppliers
 * (new types are registered without editing the factory).
 *
 * @author sandeeprsuthar
 */
public class C01_SimpleFactory {

    interface Notification { void send(String to, String msg); }

    static class SmsNotification implements Notification {
        public void send(String to, String msg) { System.out.println("  SMS to " + to + ": " + msg); }
    }
    static class EmailNotification implements Notification {
        public void send(String to, String msg) { System.out.println("  EMAIL to " + to + ": " + msg); }
    }
    static class PushNotification implements Notification {
        public void send(String to, String msg) { System.out.println("  PUSH to " + to + ": " + msg); }
    }
    static class WhatsAppNotification implements Notification {
        public void send(String to, String msg) { System.out.println("  WHATSAPP to " + to + ": " + msg); }
    }

    // ---------- Version 1: classic simple factory ----------
    static class NotificationFactory {
        static Notification create(String channel) {
            switch (channel.toUpperCase()) {
                case "SMS":   return new SmsNotification();
                case "EMAIL": return new EmailNotification();
                case "PUSH":  return new PushNotification();
                default: throw new IllegalArgumentException("Unknown channel: " + channel);
            }
        }
    }

    // ---------- Version 2: registry-based factory (open for extension) ----------
    static class NotificationRegistry {
        private static final Map<String, Supplier<Notification>> REGISTRY = new HashMap<>();
        static {
            register("SMS", SmsNotification::new);
            register("EMAIL", EmailNotification::new);
            register("PUSH", PushNotification::new);
        }
        static void register(String channel, Supplier<Notification> maker) { REGISTRY.put(channel, maker); }
        static Notification create(String channel) {
            Supplier<Notification> s = REGISTRY.get(channel.toUpperCase());
            if (s == null) throw new IllegalArgumentException("Unknown channel: " + channel);
            return s.get();
        }
    }

    public static void main(String[] args) {
        // User preferences come from a database or settings screen as plain strings
        String[][] users = {{"Amit", "sms"}, {"Neha", "email"}, {"Ravi", "push"}, {"Pooja", "fax"}};

        System.out.println("Classic factory:");
        for (String[] u : users) {
            try {
                NotificationFactory.create(u[1]).send(u[0], "OTP is 4821");
            } catch (IllegalArgumentException e) {
                System.out.println("  " + u[0] + ": " + e.getMessage());
            }
        }

        System.out.println("\nRegistry factory - WhatsApp added at run time without editing the factory:");
        NotificationRegistry.register("WHATSAPP", WhatsAppNotification::new);
        NotificationRegistry.create("whatsapp").send("Karan", "Your parcel is out for delivery");
        NotificationRegistry.create("email").send("Isha", "Welcome!");

        System.out.println("\nJava examples: NumberFormat.getInstance(), Calendar.getInstance(), DriverManager.getConnection()");
    }
}
