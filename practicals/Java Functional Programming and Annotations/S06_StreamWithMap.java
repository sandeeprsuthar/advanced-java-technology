import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * S06 - Intermediate: Streams with Map.
 *
 * A Map is not a Collection, so we stream one of its views:
 *   map.entrySet().stream()  /  map.keySet().stream()  /  map.values().stream()
 *
 * Covers: filter a map, sort by key and by value, top-N by value,
 * Collectors.toMap (with merge function and map type), invert a map,
 * and merge two maps.
 *
 * @author sandeeprsuthar
 */
public class S06_StreamWithMap {

    public static void main(String[] args) {
        Map<String, Integer> sales = new HashMap<>();
        sales.put("Laptop", 45);
        sales.put("Mouse", 320);
        sales.put("Monitor", 60);
        sales.put("Keyboard", 210);
        sales.put("Webcam", 18);
        System.out.println("sales: " + new TreeMap<>(sales));

        // Filter entries
        Map<String, Integer> bestSellers = sales.entrySet().stream()
                .filter(e -> e.getValue() >= 100)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        System.out.println("\nvalue >= 100              : " + new TreeMap<>(bestSellers));

        // Sort by key, and by value (LinkedHashMap keeps the sorted order)
        Map<String, Integer> byKey = sales.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));
        Map<String, Integer> byValueDesc = sales.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));
        System.out.println("sorted by key             : " + byKey);
        System.out.println("sorted by value (desc)    : " + byValueDesc);

        // Top 2 products
        List<String> top2 = sales.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(2).map(Map.Entry::getKey).collect(Collectors.toList());
        System.out.println("top 2 products            : " + top2);

        // Keys, values, totals
        System.out.println("total units sold          : " + sales.values().stream().mapToInt(Integer::intValue).sum());
        System.out.println("product with max sales    : " + Collections.max(sales.entrySet(), Map.Entry.comparingByValue()).getKey());
        System.out.println("names starting with M     : " + sales.keySet().stream().filter(k -> k.startsWith("M")).sorted().collect(Collectors.toList()));

        // Transform values
        Map<String, String> labels = sales.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey,
                        e -> e.getValue() >= 100 ? "HOT" : "normal", (a, b) -> a, TreeMap::new));
        System.out.println("labels (mapped values)    : " + labels);

        // List -> Map with toMap
        List<String> words = Arrays.asList("apple", "banana", "cherry", "avocado");
        Map<String, Integer> wordLength = words.stream()
                .collect(Collectors.toMap(Function.identity(), String::length));
        System.out.println("\nword -> length            : " + new TreeMap<>(wordLength));

        // Duplicate keys need a merge function, otherwise IllegalStateException
        try {
            words.stream().collect(Collectors.toMap(w -> w.charAt(0), w -> w));
        } catch (IllegalStateException e) {
            System.out.println("toMap duplicate key       : IllegalStateException");
        }
        Map<Character, String> byFirstLetter = words.stream()
                .collect(Collectors.toMap(w -> w.charAt(0), w -> w, (a, b) -> a + "|" + b, TreeMap::new));
        System.out.println("with merge function       : " + byFirstLetter);

        // Invert a map (value -> key)
        Map<Integer, String> inverted = sales.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getValue, Map.Entry::getKey, (a, b) -> a, TreeMap::new));
        System.out.println("inverted (units -> item)  : " + inverted);

        // Merge two branch maps, adding values for the same key
        Map<String, Integer> branch2 = new HashMap<>();
        branch2.put("Laptop", 30);
        branch2.put("Webcam", 22);
        branch2.put("Printer", 9);
        Map<String, Integer> combined = new TreeMap<>(sales);
        branch2.forEach((k, v) -> combined.merge(k, v, Integer::sum));
        System.out.println("merged with branch 2      : " + combined);
    }
}
