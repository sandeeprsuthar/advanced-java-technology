import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;

/**
 * C01 - Basic: The Collection interface.
 *
 * Collection is the ROOT interface of List, Set and Queue. Every method
 * shown here works on any of them. Notice the variables are declared as
 * Collection<String>: the code does not care which class is underneath.
 *
 * Hierarchy:
 *   Iterable
 *     Collection
 *       List   -> ArrayList, LinkedList, Vector, Stack
 *       Set    -> HashSet, LinkedHashSet, TreeSet
 *       Queue  -> PriorityQueue, ArrayDeque, LinkedList
 *   Map (separate) -> HashMap, LinkedHashMap, TreeMap, Hashtable
 *
 * @author sandeeprsuthar
 */
public class C01_CollectionInterface {

    static void demo(String title, Collection<String> c) {
        System.out.println("===== " + title + " (" + c.getClass().getSimpleName() + ") =====");

        c.add("Java");                                     // add one
        c.add("Python");
        c.add("Java");                                     // duplicate
        c.addAll(Arrays.asList("C", "C++", "Go"));         // add many
        System.out.println("After adds        : " + c + "  size=" + c.size());

        System.out.println("contains(\"Go\")    : " + c.contains("Go"));
        System.out.println("containsAll       : " + c.containsAll(Arrays.asList("C", "Java")));

        c.remove("C");                                     // remove one
        System.out.println("After remove(C)   : " + c);

        c.removeIf(s -> s.startsWith("P"));                // remove by condition (Java 8)
        System.out.println("After removeIf(P*): " + c);

        Collection<String> keep = Arrays.asList("Java", "Go");
        c.retainAll(keep);                                 // keep only the common ones
        System.out.println("After retainAll   : " + c);

        Object[] arr = c.toArray();                        // convert to array
        System.out.println("toArray length    : " + arr.length);

        long count = c.stream().filter(s -> s.length() > 2).count();
        System.out.println("stream count >2   : " + count);

        c.clear();
        System.out.println("After clear       : " + c + "  isEmpty=" + c.isEmpty() + "\n");
    }

    public static void main(String[] args) {
        demo("List allows duplicates", new ArrayList<>());
        demo("Set removes duplicates", new HashSet<>());
    }
}
