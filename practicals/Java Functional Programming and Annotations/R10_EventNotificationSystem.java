import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * R10 - Real world: Event notification system (publish / subscribe with lambdas).
 *
 * Services subscribe to event types with a Consumer<Event>, optionally with
 * a filter (Predicate). When an event is published, every matching
 * subscriber is called. Consumers can be chained with andThen(), e.g.
 * "send SMS, then write an audit log".
 *
 * This is the Observer pattern; frameworks like Spring events, Kafka
 * consumers and Android listeners work the same way.
 *
 * @author sandeeprsuthar
 */
public class R10_EventNotificationSystem {

    enum Type { ORDER_PLACED, PAYMENT_FAILED, ORDER_SHIPPED, LOW_STOCK }

    static class Event {
        final Type type; final String user; final double amount; final String detail;
        Event(Type type, String user, double amount, String detail) { this.type = type; this.user = user; this.amount = amount; this.detail = detail; }
    }

    static class EventBus {
        private final Map<Type, List<Consumer<Event>>> subscribers = new EnumMap<>(Type.class);
        private final List<String> auditLog = new ArrayList<>();

        void subscribe(Type type, Consumer<Event> handler) {
            subscribers.computeIfAbsent(type, t -> new ArrayList<>()).add(handler);
        }

        // Subscribe only to events that match a condition
        void subscribe(Type type, Predicate<Event> filter, Consumer<Event> handler) {
            subscribe(type, e -> { if (filter.test(e)) handler.accept(e); });
        }

        void publish(Event e) {
            System.out.println("\n>> " + e.type + " (" + e.user + ", Rs." + (long) e.amount + ", " + e.detail + ")");
            List<Consumer<Event>> list = subscribers.getOrDefault(e.type, new ArrayList<>());
            if (list.isEmpty()) System.out.println("   (no subscribers)");
            list.forEach(h -> h.accept(e));
        }

        Consumer<Event> audit(String service) { return e -> auditLog.add(service + " handled " + e.type + " for " + e.user); }
        List<String> getAuditLog() { return auditLog; }
    }

    public static void main(String[] args) {
        EventBus bus = new EventBus();

        Consumer<Event> email = e -> System.out.println("   EMAIL   to " + e.user + ": " + e.detail);
        Consumer<Event> sms = e -> System.out.println("   SMS     to " + e.user + ": " + e.detail);
        Consumer<Event> push = e -> System.out.println("   PUSH    to " + e.user + ": " + e.detail);
        Consumer<Event> warehouse = e -> System.out.println("   WAREHOUSE: pack order for " + e.user);
        Consumer<Event> purchase = e -> System.out.println("   PURCHASE TEAM: reorder " + e.detail);
        Consumer<Event> fraudTeam = e -> System.out.println("   FRAUD TEAM: check high-value failure Rs." + (long) e.amount);

        // Chained consumers: do the action, then write an audit entry
        bus.subscribe(Type.ORDER_PLACED, email.andThen(bus.audit("email")));
        bus.subscribe(Type.ORDER_PLACED, warehouse.andThen(bus.audit("warehouse")));
        bus.subscribe(Type.ORDER_PLACED, e -> e.amount >= 10000, sms.andThen(bus.audit("sms")));   // SMS only for big orders
        bus.subscribe(Type.PAYMENT_FAILED, push.andThen(email).andThen(bus.audit("retry-notice")));
        bus.subscribe(Type.PAYMENT_FAILED, e -> e.amount > 50000, fraudTeam.andThen(bus.audit("fraud")));
        bus.subscribe(Type.ORDER_SHIPPED, sms.andThen(push).andThen(bus.audit("shipping")));
        bus.subscribe(Type.LOW_STOCK, purchase.andThen(bus.audit("purchase")));

        bus.publish(new Event(Type.ORDER_PLACED, "Amit", 899, "Order #101 confirmed"));
        bus.publish(new Event(Type.ORDER_PLACED, "Neha", 54999, "Order #102 confirmed"));
        bus.publish(new Event(Type.PAYMENT_FAILED, "Ravi", 72000, "Payment for #103 failed, please retry"));
        bus.publish(new Event(Type.ORDER_SHIPPED, "Amit", 899, "Order #101 shipped, arriving Monday"));
        bus.publish(new Event(Type.LOW_STOCK, "system", 0, "iPhone 15 - only 3 left"));

        System.out.println("\nAudit log:");
        bus.getAuditLog().forEach(l -> System.out.println("   " + l));
    }
}
