import java.util.ArrayList;
import java.util.List;

/**
 * DP05 - Advanced: D of SOLID - Dependency Inversion Principle (DIP).
 *
 * "High-level modules should not depend on low-level modules.
 *  Both should depend on abstractions (interfaces)."
 *
 * BAD : OrderService creates a MySqlDatabase and an SmsSender with 'new'.
 *       It cannot switch to MongoDB or email, and cannot be unit-tested
 *       without a real database.
 * GOOD: OrderService receives interfaces through its constructor
 *       (Dependency Injection). We can plug in any implementation,
 *       including fakes for testing. Spring does this automatically.
 *
 * @author sandeeprsuthar
 */
public class DP05_DependencyInversion {

    // ===================== BAD =====================
    static class MySqlDatabase { void save(String o) { System.out.println("  [MySQL] saved " + o); } }
    static class SmsSender     { void send(String m) { System.out.println("  [SMS] " + m); } }

    static class BadOrderService {
        private final MySqlDatabase db = new MySqlDatabase();     // hard-wired
        private final SmsSender sms = new SmsSender();            // hard-wired
        void place(String order) { db.save(order); sms.send("Order placed: " + order); }
    }

    // ===================== GOOD: depend on abstractions =====================
    interface OrderRepository { void save(String order); }
    interface Notifier        { void notify(String message); }

    static class MySqlOrderRepository implements OrderRepository {
        public void save(String o) { System.out.println("  [MySQL] INSERT order " + o); }
    }

    static class MongoOrderRepository implements OrderRepository {
        public void save(String o) { System.out.println("  [MongoDB] insertOne({order: '" + o + "'})"); }
    }

    static class SmsNotifier implements Notifier {
        public void notify(String m) { System.out.println("  [SMS] " + m); }
    }

    static class EmailNotifier implements Notifier {
        public void notify(String m) { System.out.println("  [Email] " + m); }
    }

    // Fakes for unit testing: no database, no network
    static class InMemoryRepository implements OrderRepository {
        final List<String> saved = new ArrayList<>();
        public void save(String o) { saved.add(o); }
    }

    static class SilentNotifier implements Notifier {
        int count = 0;
        public void notify(String m) { count++; }
    }

    static class OrderService {                             // high-level business logic
        private final OrderRepository repo;
        private final Notifier notifier;

        OrderService(OrderRepository repo, Notifier notifier) {   // constructor injection
            this.repo = repo;
            this.notifier = notifier;
        }

        void place(String order) {
            if (order == null || order.isEmpty()) throw new IllegalArgumentException("empty order");
            repo.save(order);
            notifier.notify("Order placed: " + order);
        }
    }

    public static void main(String[] args) {
        System.out.println("BAD - hard-wired dependencies:");
        new BadOrderService().place("Laptop");

        System.out.println("\nGOOD - same OrderService, different plugs:");
        new OrderService(new MySqlOrderRepository(), new SmsNotifier()).place("Laptop");
        new OrderService(new MongoOrderRepository(), new EmailNotifier()).place("Phone");
        new OrderService(new MySqlOrderRepository(), m -> System.out.println("  [WhatsApp] " + m)).place("Tablet");

        System.out.println("\nUnit test with fakes:");
        InMemoryRepository fakeRepo = new InMemoryRepository();
        SilentNotifier fakeNotifier = new SilentNotifier();
        OrderService underTest = new OrderService(fakeRepo, fakeNotifier);
        underTest.place("Book");
        underTest.place("Pen");
        boolean ok = fakeRepo.saved.size() == 2 && fakeNotifier.count == 2;
        System.out.println("  saved=" + fakeRepo.saved + ", notifications=" + fakeNotifier.count + " -> TEST " + (ok ? "PASSED" : "FAILED"));
    }
}
