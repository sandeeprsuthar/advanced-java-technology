import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * M02 - Intermediate: HashMap vs LinkedHashMap vs TreeMap, and NavigableMap.
 *
 *  HashMap        no order                 O(1)
 *  LinkedHashMap  insertion order          O(1)
 *  TreeMap        sorted by key            O(log n), no null key
 *
 * @author sandeeprsuthar
 */
public class M02_LinkedHashMapTreeMap {

    static void fill(Map<String, Integer> m) {
        m.put("Surat", 395003);
        m.put("Ahmedabad", 380001);
        m.put("Vadodara", 390001);
        m.put("Rajkot", 360001);
        m.put("Bhavnagar", 364001);
    }

    public static void main(String[] args) {
        Map<String, Integer> hash = new HashMap<>();
        Map<String, Integer> linked = new LinkedHashMap<>();
        Map<String, Integer> tree = new TreeMap<>();
        fill(hash); fill(linked); fill(tree);

        System.out.println("HashMap       : " + hash.keySet());
        System.out.println("LinkedHashMap : " + linked.keySet() + "  (insertion order)");
        System.out.println("TreeMap       : " + tree.keySet() + "  (sorted)");

        // NavigableMap methods on a grade table: minimum marks -> grade
        TreeMap<Integer, String> grades = new TreeMap<>();
        grades.put(0, "F");
        grades.put(40, "D");
        grades.put(50, "C");
        grades.put(60, "B");
        grades.put(75, "A");
        grades.put(90, "A+");

        System.out.println("\nGrade lookup with floorEntry (largest key <= marks):");
        for (int m : new int[]{35, 55, 74, 75, 98}) {
            System.out.println("  " + m + " marks -> grade " + grades.floorEntry(m).getValue());
        }

        System.out.println("\nfirstKey / lastKey : " + grades.firstKey() + " / " + grades.lastKey());
        System.out.println("ceilingKey(55)     : " + grades.ceilingKey(55));
        System.out.println("headMap(50)        : " + grades.headMap(50));
        System.out.println("tailMap(75)        : " + grades.tailMap(75));
        System.out.println("descendingMap      : " + grades.descendingMap());

        // TreeMap with a custom comparator (keys in reverse order)
        Map<String, Integer> reverse = new TreeMap<>(Comparator.reverseOrder());
        fill(reverse);
        System.out.println("\nTreeMap reverse order: " + reverse.keySet());

        // LinkedHashMap in ACCESS order: recently used entries move to the end
        Map<String, Integer> access = new LinkedHashMap<>(16, 0.75f, true);
        fill(access);
        access.get("Surat");
        access.get("Ahmedabad");
        System.out.println("Access-order after get(Surat), get(Ahmedabad): " + access.keySet());
    }
}
