import java.util.ArrayList;
import java.util.Arrays;
import java.util.ConcurrentModificationException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * I01 - Basic: Iterator.
 *
 * Iterator is the standard way to walk through ANY collection:
 *   hasNext()  - is there another element?
 *   next()     - return it and move forward
 *   remove()   - safely remove the element just returned
 *
 * Iterators of ArrayList, HashMap etc. are FAIL-FAST: if the collection is
 * changed in any other way during the loop, they throw
 * ConcurrentModificationException.
 *
 * @author sandeeprsuthar
 */
public class I01_IteratorDemo {

    public static void main(String[] args) {
        List<Integer> nums = new ArrayList<>(Arrays.asList(5, 12, 7, 20, 3, 18));
        System.out.println("List                  : " + nums);

        // 1) Basic loop
        Iterator<Integer> it = nums.iterator();
        System.out.print("Iterator loop         : ");
        while (it.hasNext()) System.out.print(it.next() + " ");
        System.out.println();

        // 2) Safe removal with iterator.remove()
        it = nums.iterator();
        while (it.hasNext()) {
            if (it.next() < 10) it.remove();
        }
        System.out.println("After removing < 10   : " + nums);

        // 3) The WRONG way: removing via the list inside for-each
        List<String> names = new ArrayList<>(Arrays.asList("Amit", "Bhavin", "Chirag", "Deep"));
        try {
            for (String n : names) {
                if (n.startsWith("B")) names.remove(n);
            }
        } catch (ConcurrentModificationException e) {
            System.out.println("list.remove in for-each: ConcurrentModificationException (fail-fast)");
        }

        // 4) Modern alternative: removeIf
        names.removeIf(n -> n.startsWith("C"));
        System.out.println("removeIf(C*)          : " + names);

        // 5) Fail-safe iterator: CopyOnWriteArrayList iterates over a snapshot
        List<String> cow = new CopyOnWriteArrayList<>(Arrays.asList("X", "Y"));
        for (String s : cow) cow.add(s + "!");     // no exception
        System.out.println("CopyOnWriteArrayList  : " + cow + "  (fail-safe, no exception)");

        // 6) Iterating a Map through its entrySet iterator
        Map<String, Integer> stock = new HashMap<>();
        stock.put("Pen", 0);
        stock.put("Book", 5);
        stock.put("Bag", 0);
        stock.put("Ruler", 2);
        Iterator<Map.Entry<String, Integer>> mit = stock.entrySet().iterator();
        while (mit.hasNext()) {
            if (mit.next().getValue() == 0) mit.remove();   // remove out-of-stock items
        }
        System.out.println("Map after removing 0s : " + stock);

        // 7) forEachRemaining (Java 8)
        Iterator<Integer> rest = nums.iterator();
        rest.next();                                      // skip the first
        System.out.print("forEachRemaining      : ");
        rest.forEachRemaining(n -> System.out.print(n + " "));
        System.out.println();
    }
}
