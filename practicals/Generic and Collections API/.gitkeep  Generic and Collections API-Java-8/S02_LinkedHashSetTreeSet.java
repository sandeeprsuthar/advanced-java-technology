import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * S02 - Intermediate: HashSet vs LinkedHashSet vs TreeSet, and NavigableSet.
 *
 *  HashSet        no order              O(1)      allows one null
 *  LinkedHashSet  insertion order       O(1)      allows one null
 *  TreeSet        sorted order          O(log n)  no null (needs comparison)
 *
 * TreeSet also implements NavigableSet: first, last, floor, ceiling,
 * higher, lower, headSet, tailSet, subSet, descendingSet.
 *
 * @author sandeeprsuthar
 */
public class S02_LinkedHashSetTreeSet {

    public static void main(String[] args) {
        List<String> input = Arrays.asList("Mango", "Apple", "Kiwi", "Banana", "Apple", "Cherry");
        System.out.println("Input         : " + input);
        System.out.println("HashSet       : " + new HashSet<>(input));
        System.out.println("LinkedHashSet : " + new LinkedHashSet<>(input));
        System.out.println("TreeSet       : " + new TreeSet<>(input));

        // NavigableSet methods
        TreeSet<Integer> marks = new TreeSet<>(Arrays.asList(45, 72, 88, 60, 95, 33, 72));
        System.out.println("\nMarks TreeSet : " + marks);
        System.out.println("first / last  : " + marks.first() + " / " + marks.last());
        System.out.println("floor(70)     : " + marks.floor(70) + "   (largest <= 70)");
        System.out.println("ceiling(70)   : " + marks.ceiling(70) + "   (smallest >= 70)");
        System.out.println("lower(60)     : " + marks.lower(60) + "   (largest < 60)");
        System.out.println("higher(88)    : " + marks.higher(88) + "   (smallest > 88)");
        System.out.println("headSet(60)   : " + marks.headSet(60) + "   (< 60, fail)");
        System.out.println("tailSet(60)   : " + marks.tailSet(60) + "   (>= 60, pass)");
        System.out.println("subSet(50,90) : " + marks.subSet(50, 90));
        System.out.println("descendingSet : " + marks.descendingSet());
        System.out.println("pollFirst()   : " + marks.pollFirst() + " -> " + marks);

        // TreeSet with a custom Comparator: by length, then alphabetically
        Set<String> byLength = new TreeSet<>(
                Comparator.comparing(String::length).thenComparing(Comparator.naturalOrder()));
        byLength.addAll(input);
        System.out.println("\nTreeSet by length then name: " + byLength);

        // TreeSet in reverse order
        Set<String> reverse = new TreeSet<>(Comparator.reverseOrder());
        reverse.addAll(input);
        System.out.println("TreeSet reverse order      : " + reverse);
    }
}
