import java.util.ConcurrentModificationException;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * M04 - Advanced: HashMap vs Hashtable vs ConcurrentHashMap.
 *
 *                     HashMap        Hashtable          ConcurrentHashMap
 *  Thread-safe        No             Yes (whole map)    Yes (fine-grained)
 *  null key / value   1 / many       Not allowed        Not allowed
 *  Iterator           fail-fast      fail-fast*         weakly consistent
 *  Speed              fastest        slow (legacy)      fast with many threads
 *
 * (* Hashtable's Enumeration is not fail-fast; its Iterator is.)
 *
 * @author sandeeprsuthar
 */
public class M04_HashtableAndConcurrentMap {

    static int countWithThreads(Map<Integer, Integer> map) throws InterruptedException {
        Runnable task = () -> {
            try {
                for (int i = 0; i < 10_000; i++) map.merge(i % 100, 1, Integer::sum);
            } catch (RuntimeException e) {
                // an unsafe HashMap can even throw when two threads change it at once
            }
        };
        Thread a = new Thread(task), b = new Thread(task);
        a.start(); b.start();
        a.join(); b.join();
        int total = 0;
        for (int v : map.values()) total += v;
        return total;
    }

    public static void main(String[] args) throws InterruptedException {
        // 1) null handling
        Map<String, String> hashMap = new HashMap<>();
        hashMap.put(null, "ok");
        System.out.println("HashMap null key           : allowed -> " + hashMap);

        Map<String, String> table = new Hashtable<>();
        try { table.put(null, "x"); }
        catch (NullPointerException e) { System.out.println("Hashtable null key         : NullPointerException"); }

        Map<String, String> chm = new ConcurrentHashMap<>();
        try { chm.put("k", null); }
        catch (NullPointerException e) { System.out.println("ConcurrentHashMap null val : NullPointerException"); }

        // 2) Two threads each add 10,000 counts -> expected total 20,000
        System.out.println("\nTwo threads updating the same map (expected 20000):");
        System.out.println("  HashMap           : " + countWithThreads(new HashMap<>()) + "  (may be wrong - not thread-safe)");
        System.out.println("  Hashtable         : " + countWithThreads(new Hashtable<>()));
        System.out.println("  ConcurrentHashMap : " + countWithThreads(new ConcurrentHashMap<>()));

        // 3) Modifying while iterating
        Map<Integer, String> hm = new HashMap<>();
        hm.put(1, "a"); hm.put(2, "b"); hm.put(3, "c");
        try {
            for (Integer k : hm.keySet()) hm.put(k + 10, "new");
        } catch (ConcurrentModificationException e) {
            System.out.println("\nHashMap modified during loop           : ConcurrentModificationException");
        }

        Map<Integer, String> cm = new ConcurrentHashMap<>();
        cm.put(1, "a"); cm.put(2, "b"); cm.put(3, "c");
        for (Integer k : cm.keySet()) {
            if (k < 10) cm.put(k + 10, "new");
        }
        System.out.println("ConcurrentHashMap modified during loop : no exception -> " + cm.size() + " entries");
    }
}
