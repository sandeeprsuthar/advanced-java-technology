import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * M03 - Advanced: Real-world uses of Map.
 *
 *  1. Word frequency counter          Map<String, Integer>
 *  2. Character frequency             Map<Character, Integer>
 *  3. Grouping                        Map<String, List<String>>
 *  4. LRU cache                       LinkedHashMap + removeEldestEntry
 *
 * @author sandeeprsuthar
 */
public class M03_MapApplications {

    // A cache that keeps only the most recently used 'capacity' entries
    static class LRUCache<K, V> extends LinkedHashMap<K, V> {
        private static final long serialVersionUID = 1L;
        private final int capacity;

        LRUCache(int capacity) {
            super(16, 0.75f, true);            // true = access order
            this.capacity = capacity;
        }

        @Override
        protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
            return size() > capacity;          // evict when over capacity
        }
    }

    public static void main(String[] args) {
        // 1) Word frequency
        String text = "java is easy and java is powerful and java is everywhere";
        Map<String, Integer> freq = new TreeMap<>();
        for (String w : text.split("\\s+")) {
            freq.merge(w, 1, Integer::sum);     // same as: freq.put(w, freq.getOrDefault(w, 0) + 1)
        }
        System.out.println("1) Word frequency : " + freq);

        // 2) Character frequency, first non-repeating character
        String word = "programming";
        Map<Character, Integer> chars = new LinkedHashMap<>();
        for (char c : word.toCharArray()) chars.merge(c, 1, Integer::sum);
        System.out.println("2) Char frequency : " + chars);
        for (Map.Entry<Character, Integer> e : chars.entrySet()) {
            if (e.getValue() == 1) {
                System.out.println("   First non-repeating char in \"" + word + "\": " + e.getKey());
                break;
            }
        }

        // 3) Grouping students by branch
        String[][] students = {{"Rahul", "CE"}, {"Priya", "IT"}, {"Karan", "CE"},
                               {"Sneha", "EC"}, {"Vikram", "IT"}, {"Isha", "CE"}};
        Map<String, List<String>> byBranch = new TreeMap<>();
        for (String[] s : students) {
            byBranch.computeIfAbsent(s[1], k -> new ArrayList<>()).add(s[0]);
        }
        System.out.println("3) Grouped by branch:");
        byBranch.forEach((branch, names) ->
                System.out.println("   " + branch + " (" + names.size() + ") -> " + names));

        // 4) LRU cache of size 3
        LRUCache<Integer, String> cache = new LRUCache<>(3);
        cache.put(1, "Page-1");
        cache.put(2, "Page-2");
        cache.put(3, "Page-3");
        System.out.println("4) LRU cache       : " + cache.keySet());
        cache.get(1);                           // 1 becomes most recently used
        System.out.println("   after get(1)   : " + cache.keySet());
        cache.put(4, "Page-4");                 // evicts 2, the least recently used
        System.out.println("   after put(4)   : " + cache.keySet() + "  (2 was evicted)");
    }
}
