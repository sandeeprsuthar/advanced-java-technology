import java.util.HashMap;
import java.util.Map;

/**
 * M01 - Basic: HashMap.
 *
 * A Map stores KEY -> VALUE pairs. Keys are unique; putting an existing
 * key replaces its value. HashMap keeps no order, allows one null key and
 * null values, and get/put are O(1) on average.
 * Map is NOT a sub-interface of Collection.
 *
 * @author sandeeprsuthar
 */
public class M01_HashMapDemo {

    public static void main(String[] args) {
        Map<String, Integer> marks = new HashMap<>();

        marks.put("Rahul", 78);
        marks.put("Priya", 91);
        marks.put("Karan", 67);
        System.out.println("Map             : " + marks);

        Integer old = marks.put("Rahul", 82);               // returns the old value
        System.out.println("put(Rahul, 82)  : replaced " + old + " -> " + marks);

        System.out.println("get(Priya)      : " + marks.get("Priya"));
        System.out.println("get(Amit)       : " + marks.get("Amit") + "  (missing key -> null)");
        System.out.println("getOrDefault    : " + marks.getOrDefault("Amit", 0));
        System.out.println("containsKey     : " + marks.containsKey("Karan"));
        System.out.println("containsValue 91: " + marks.containsValue(91));

        marks.putIfAbsent("Karan", 100);                    // ignored, key exists
        marks.putIfAbsent("Sneha", 88);                     // added
        System.out.println("putIfAbsent     : " + marks);

        marks.remove("Karan");
        System.out.println("remove(Karan)   : " + marks);

        // Three ways to iterate
        System.out.println("\nkeySet()   : " + marks.keySet());
        System.out.println("values()   : " + marks.values());
        System.out.println("entrySet() :");
        for (Map.Entry<String, Integer> e : marks.entrySet()) {
            System.out.println("   " + e.getKey() + " -> " + e.getValue());
        }
        System.out.print("forEach    : ");
        marks.forEach((name, m) -> System.out.print(name + "=" + m + "  "));
        System.out.println();

        // Java 8 update methods
        marks.replace("Priya", 95);
        marks.computeIfPresent("Sneha", (k, v) -> v + 5);    // grace marks
        marks.computeIfAbsent("Isha", k -> 70);
        marks.merge("Rahul", 3, Integer::sum);               // add 3 to existing value
        System.out.println("\nAfter replace / compute / merge: " + marks);

        // null key and null value
        Map<String, String> m = new HashMap<>();
        m.put(null, "null key is allowed once");
        m.put("k", null);
        System.out.println("\nnull key -> " + m.get(null) + ", value for k -> " + m.get("k"));
    }
}
