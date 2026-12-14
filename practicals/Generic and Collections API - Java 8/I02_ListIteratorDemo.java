import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.ListIterator;

/**
 * I02 - Intermediate: ListIterator.
 *
 * A more powerful iterator that works only with Lists:
 *   - moves FORWARD and BACKWARD (hasPrevious, previous)
 *   - knows the position (nextIndex, previousIndex)
 *   - can REPLACE (set) and INSERT (add) elements while iterating
 *
 * @author sandeeprsuthar
 */
public class I02_ListIteratorDemo {

    public static void main(String[] args) {
        List<String> subjects = new ArrayList<>(Arrays.asList("java", "dbms", "os", "cn"));
        System.out.println("Original : " + subjects);

        ListIterator<String> li = subjects.listIterator();

        // Forward pass: show indexes, upper-case each item, insert after "dbms"
        System.out.println("\nForward:");
        while (li.hasNext()) {
            int index = li.nextIndex();
            String s = li.next();
            System.out.println("  index " + index + " -> " + s);
            li.set(s.toUpperCase());                 // replace the current element
            if (s.equals("dbms")) li.add("SQL");      // insert after it
        }
        System.out.println("After set/add : " + subjects);

        // Backward pass from the end
        System.out.print("\nBackward : ");
        while (li.hasPrevious()) {
            System.out.print(li.previous() + " ");
        }
        System.out.println();

        // Start at a given position
        ListIterator<String> fromTwo = subjects.listIterator(2);
        System.out.print("From index 2   : ");
        while (fromTwo.hasNext()) System.out.print(fromTwo.next() + " ");
        System.out.println();

        // Remove while going backwards
        ListIterator<String> back = subjects.listIterator(subjects.size());
        while (back.hasPrevious()) {
            if (back.previous().length() <= 2) back.remove();
        }
        System.out.println("Removed items of length <= 2: " + subjects);

        System.out.println("\nIterator vs ListIterator:");
        System.out.println("  Iterator     - any Collection, forward only, remove()");
        System.out.println("  ListIterator - List only, both directions, remove() + set() + add() + indexes");
    }
}
