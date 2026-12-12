import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * L04 - Advanced: ArrayList vs LinkedList performance, and immutable lists.
 *
 *  Operation             ArrayList     LinkedList
 *  get(index)            O(1) fast     O(n) slow
 *  add/remove at start   O(n) slow     O(1) fast
 *  add at end            O(1)*         O(1)
 *  memory per element    low           higher (two links per node)
 *
 * Timings vary between computers; compare the relative sizes.
 *
 * @author sandeeprsuthar
 */
public class L04_ArrayListVsLinkedList {

    static final int N = 50_000;

    static long timeAddFirst(List<Integer> list) {
        long t = System.nanoTime();
        for (int i = 0; i < N; i++) list.add(0, i);
        return (System.nanoTime() - t) / 1_000_000;
    }

    static long timeRandomGet(List<Integer> list) {
        long t = System.nanoTime();
        long sum = 0;
        for (int i = 0; i < N; i++) sum += list.get((i * 31) % list.size());
        if (sum == -1) System.out.println();     // keeps the JIT from removing the loop
        return (System.nanoTime() - t) / 1_000_000;
    }

    public static void main(String[] args) {
        List<Integer> array  = new ArrayList<>();
        List<Integer> linked = new LinkedList<>();

        System.out.println("Operation (" + N + " times)   ArrayList   LinkedList");
        System.out.printf("add(0, x) at the start     %6d ms   %6d ms%n", timeAddFirst(array), timeAddFirst(linked));
        System.out.printf("get(i) random access       %6d ms   %6d ms%n", timeRandomGet(array), timeRandomGet(linked));
        System.out.println("-> ArrayList wins at get(i); LinkedList wins at inserting at the start.\n");

        // ---- Fixed-size and immutable lists ----
        List<String> fixed = Arrays.asList("A", "B", "C");
        fixed.set(0, "Z");                            // allowed: changes an element
        System.out.println("Arrays.asList after set : " + fixed);
        try { fixed.add("D"); }
        catch (UnsupportedOperationException e) { System.out.println("Arrays.asList add()     : UnsupportedOperationException (fixed size)"); }

        List<String> immutable = List.of("X", "Y");   // Java 9+
        try { immutable.set(0, "Q"); }
        catch (UnsupportedOperationException e) { System.out.println("List.of set()           : UnsupportedOperationException (immutable)"); }

        List<String> readOnly = Collections.unmodifiableList(new ArrayList<>(fixed));
        System.out.println("unmodifiableList        : " + readOnly + " (read-only view)");

        List<String> copy = new ArrayList<>(fixed);   // a normal, changeable copy
        copy.add("D");
        System.out.println("new ArrayList<>(list)   : " + copy + " (fully changeable)");
    }
}
