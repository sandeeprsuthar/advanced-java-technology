import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * C06 - Advanced (real world): Singletons that real applications use.
 *
 *  1. Logger            - every class writes to the same log
 *  2. ConnectionPool    - a fixed set of database connections shared by the whole app
 *  3. CacheManager      - one in-memory LRU cache so data is not loaded twice
 *
 * Each uses the thread-safe Bill Pugh holder idiom. The demo simulates
 * several "requests" that all share the same objects.
 *
 * @author sandeeprsuthar
 */
public class C06_SingletonRealWorld {

    // 1) Logger
    static final class Logger {
        private final List<String> lines = new ArrayList<>();
        private Logger() { }
        private static class Holder { static final Logger INSTANCE = new Logger(); }
        static Logger get() { return Holder.INSTANCE; }

        synchronized void log(String level, String source, String msg) {
            String line = String.format("[%-5s] %-14s %s", level, source, msg);
            lines.add(line);
            System.out.println("  " + line);
        }
        int count() { return lines.size(); }
    }

    // 2) Connection pool
    static final class ConnectionPool {
        static final int SIZE = 3;
        private final Deque<String> free = new ArrayDeque<>();
        private final List<String> inUse = new ArrayList<>();

        private ConnectionPool() {
            for (int i = 1; i <= SIZE; i++) free.push("conn-" + i);
            Logger.get().log("INFO", "ConnectionPool", "created " + SIZE + " connections (expensive, done once)");
        }
        private static class Holder { static final ConnectionPool INSTANCE = new ConnectionPool(); }
        static ConnectionPool get() { return Holder.INSTANCE; }

        synchronized String borrow(String who) {
            if (free.isEmpty()) {
                Logger.get().log("WARN", "ConnectionPool", who + " must wait: all " + SIZE + " connections busy");
                return null;
            }
            String c = free.pop();
            inUse.add(c);
            Logger.get().log("DEBUG", "ConnectionPool", who + " borrowed " + c + " (free " + free.size() + ")");
            return c;
        }

        synchronized void release(String who, String c) {
            inUse.remove(c);
            free.push(c);
            Logger.get().log("DEBUG", "ConnectionPool", who + " returned " + c + " (free " + free.size() + ")");
        }
    }

    // 3) Cache
    static final class CacheManager {
        private final Map<String, String> cache = new LinkedHashMap<String, String>(16, 0.75f, true) {
            private static final long serialVersionUID = 1L;
            @Override protected boolean removeEldestEntry(Map.Entry<String, String> e) { return size() > 3; }
        };
        private int hits, misses;
        private CacheManager() { }
        private static class Holder { static final CacheManager INSTANCE = new CacheManager(); }
        static CacheManager get() { return Holder.INSTANCE; }

        synchronized String getProduct(String id) {
            if (cache.containsKey(id)) { hits++; return cache.get(id) + " (cache)"; }
            misses++;
            String fromDb = "Product-" + id;                       // pretend: slow DB query
            cache.put(id, fromDb);
            return fromDb + " (database)";
        }
        String stats() { return "hits=" + hits + ", misses=" + misses + ", cached keys=" + cache.keySet(); }
    }

    // A "service" deep inside the app - it just calls get(), nothing is passed around
    static void handleRequest(String user, String productId) {
        Logger.get().log("INFO", "ProductService", user + " views product " + productId);
        String conn = ConnectionPool.get().borrow(user);
        String product = CacheManager.get().getProduct(productId);
        Logger.get().log("INFO", "ProductService", user + " got " + product);
        if (conn != null) ConnectionPool.get().release(user, conn);
    }

    public static void main(String[] args) {
        System.out.println("Requests:");
        handleRequest("Amit", "P1");
        handleRequest("Neha", "P2");
        handleRequest("Ravi", "P1");

        System.out.println("\nPool exhaustion (4 users hold connections at once, pool size 3):");
        ConnectionPool pool = ConnectionPool.get();
        String[] held = new String[4];
        String[] users = {"U1", "U2", "U3", "U4"};
        for (int i = 0; i < 4; i++) held[i] = pool.borrow(users[i]);
        for (int i = 0; i < 4; i++) if (held[i] != null) pool.release(users[i], held[i]);

        System.out.println("\nMore traffic for the LRU cache:");
        for (String id : new String[]{"P3", "P4", "P1", "P2"}) handleRequest("Guest", id);

        System.out.println("\nSummary:");
        System.out.println("  Logger lines written by everyone : " + Logger.get().count());
        System.out.println("  Cache                            : " + CacheManager.get().stats());
        System.out.println("  Same pool object everywhere?     : " + (pool == ConnectionPool.get()));
    }
}
