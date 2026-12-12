import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * L04 - Intermediate: Lambdas with the Collection framework (Java 8 methods).
 *
 *  Iterable.forEach(Consumer)          List.replaceAll(UnaryOperator)
 *  Collection.removeIf(Predicate)      List.sort(Comparator)
 *  Map.forEach(BiConsumer)             Map.replaceAll(BiFunction)
 *  Map.computeIfAbsent / computeIfPresent / compute / merge / getOrDefault
 *
 * @author sandeeprsuthar
 */
public class L04_LambdaWithCollections {

    public static void main(String[] args) {
        List<String> cities = new ArrayList<>(Arrays.asList("surat", "ahmedabad", "rajkot", "pune", "vadodara", "goa"));

        System.out.print("forEach        : ");
        cities.forEach(c -> System.out.print(c + " "));

        cities.replaceAll(c -> Character.toUpperCase(c.charAt(0)) + c.substring(1));
        System.out.println("\nreplaceAll     : " + cities);

        cities.removeIf(c -> c.length() <= 4);
        System.out.println("removeIf(<=4)  : " + cities);

        cities.sort(Comparator.comparing(String::length).thenComparing(Comparator.reverseOrder()));
        System.out.println("sort by length : " + cities);

        // ---------- Map ----------
        Map<String, Integer> stock = new TreeMap<>();
        stock.put("Pen", 40);
        stock.put("Pencil", 0);
        stock.put("Eraser", 15);

        System.out.println("\nMap.forEach:");
        stock.forEach((item, qty) -> System.out.println("  " + item + " -> " + qty));

        stock.replaceAll((item, qty) -> qty == 0 ? 100 : qty);       // restock empty items
        System.out.println("replaceAll (restock 0 -> 100) : " + stock);

        stock.computeIfPresent("Pen", (k, v) -> v - 5);             // sold 5 pens
        stock.computeIfAbsent("Marker", k -> 25);                    // new item
        stock.compute("Eraser", (k, v) -> v == null ? 1 : v * 2);    // double it
        stock.merge("Pen", 10, Integer::sum);                        // add 10 more
        System.out.println("compute/merge                 : " + stock);
        System.out.println("getOrDefault(Stapler, 0)      : " + stock.getOrDefault("Stapler", 0));

        // Word count in one line per word using merge
        Map<String, Integer> count = new HashMap<>();
        Arrays.asList("red", "blue", "red", "green", "blue", "red").forEach(w -> count.merge(w, 1, Integer::sum));
        System.out.println("\nWord count with merge         : " + new TreeMap<>(count));

        // Grouping with computeIfAbsent
        Map<Integer, List<String>> byLength = new TreeMap<>();
        Arrays.asList("Java", "Go", "Kotlin", "Rust", "C", "Scala").forEach(
                lang -> byLength.computeIfAbsent(lang.length(), k -> new ArrayList<>()).add(lang));
        System.out.println("Group by length               : " + byLength);
    }
}
