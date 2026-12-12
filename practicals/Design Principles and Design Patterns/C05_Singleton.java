import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CountDownLatch;

/**
 * C05 - Intermediate: Singleton pattern - six ways to write it.
 *
 * Intent: a class has EXACTLY ONE instance and a global access point to it.
 * Recipe: private constructor + static instance + static getInstance().
 *
 *  1. Eager            - created when the class loads (simple, thread-safe)
 *  2. Lazy             - created on first use (NOT thread-safe)
 *  3. Synchronized     - thread-safe, but every call pays for locking
 *  4. Double-checked   - thread-safe and fast; needs 'volatile'
 *  5. Bill Pugh holder - lazy + thread-safe using a static inner class (recommended)
 *  6. Enum             - simplest; safe against reflection and serialization
 *
 * The program starts 50 threads at the same moment to show that the
 * unsafe lazy version can create more than one object.
 *
 * @author sandeeprsuthar
 */
public class C05_Singleton {

    // 1) Eager
    static class EagerSingleton {
        private static final EagerSingleton INSTANCE = new EagerSingleton();
        private EagerSingleton() { }
        static EagerSingleton getInstance() { return INSTANCE; }
    }

    // 2) Lazy - NOT thread-safe
    static class LazySingleton {
        private static LazySingleton instance;
        private LazySingleton() { slowInit(); }
        static LazySingleton getInstance() {
            if (instance == null) instance = new LazySingleton();   // two threads can both see null
            return instance;
        }
    }

    // 3) Synchronized method
    static class SyncSingleton {
        private static SyncSingleton instance;
        private SyncSingleton() { slowInit(); }
        static synchronized SyncSingleton getInstance() {
            if (instance == null) instance = new SyncSingleton();
            return instance;
        }
    }

    // 4) Double-checked locking
    static class DclSingleton {
        private static volatile DclSingleton instance;               // volatile is essential
        private DclSingleton() { slowInit(); }
        static DclSingleton getInstance() {
            if (instance == null) {                                  // 1st check, no lock
                synchronized (DclSingleton.class) {
                    if (instance == null) instance = new DclSingleton();   // 2nd check, with lock
                }
            }
            return instance;
        }
    }

    // 5) Bill Pugh / initialization-on-demand holder
    static class HolderSingleton {
        private HolderSingleton() { slowInit(); }
        private static class Holder { static final HolderSingleton INSTANCE = new HolderSingleton(); }
        static HolderSingleton getInstance() { return Holder.INSTANCE; }   // Holder loads on first call
    }

    // 6) Enum
    enum AppConfig {
        INSTANCE;
        private final String appName = "ShopKart";
        private int maxLoginAttempts = 3;
        String getAppName() { return appName; }
        int getMaxLoginAttempts() { return maxLoginAttempts; }
        void setMaxLoginAttempts(int n) { maxLoginAttempts = n; }
    }

    static void slowInit() {
        try { Thread.sleep(5); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    interface Getter { Object get(); }

    // Start many threads together and count how many different objects they received
    static int distinctInstances(Getter g) throws InterruptedException {
        Set<Integer> ids = Collections.synchronizedSet(new HashSet<>());
        CountDownLatch start = new CountDownLatch(1);
        Thread[] threads = new Thread[50];
        for (int i = 0; i < threads.length; i++) {
            threads[i] = new Thread(() -> {
                try { start.await(); } catch (InterruptedException e) { return; }
                ids.add(System.identityHashCode(g.get()));
            });
            threads[i].start();
        }
        start.countDown();                                           // release all threads at once
        for (Thread t : threads) t.join();
        return ids.size();
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("Same object every time? " + (EagerSingleton.getInstance() == EagerSingleton.getInstance()));

        System.out.println("\n50 threads call getInstance() at the same moment - distinct objects created:");
        System.out.println("  Lazy (unsafe)        : " + distinctInstances(LazySingleton::getInstance) + "  <- more than 1 means it is broken");
        System.out.println("  Synchronized         : " + distinctInstances(SyncSingleton::getInstance));
        System.out.println("  Double-checked       : " + distinctInstances(DclSingleton::getInstance));
        System.out.println("  Bill Pugh holder     : " + distinctInstances(HolderSingleton::getInstance));
        System.out.println("  Enum                 : " + distinctInstances(() -> AppConfig.INSTANCE));

        System.out.println("\nEnum singleton as app-wide configuration:");
        AppConfig.INSTANCE.setMaxLoginAttempts(5);
        System.out.println("  " + AppConfig.INSTANCE.getAppName() + " max login attempts = " + AppConfig.INSTANCE.getMaxLoginAttempts());

        System.out.println("\nUse for: configuration, logger, cache, connection pool, thread pool."
                + "\nAvoid for: ordinary objects - singletons are global state and make testing harder."
                + "\nJava examples: Runtime.getRuntime(), Desktop.getDesktop()");
    }
}
