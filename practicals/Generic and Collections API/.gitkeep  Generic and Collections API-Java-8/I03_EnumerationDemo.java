import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.StringTokenizer;
import java.util.Vector;

/**
 * I03 - Intermediate: Enumeration (legacy) vs Iterator.
 *
 * Enumeration is the original (Java 1.0) cursor used by Vector, Hashtable
 * and StringTokenizer. It can only read forward:
 *   hasMoreElements()  ~  hasNext()
 *   nextElement()      ~  next()
 *
 *                   Enumeration           Iterator
 *  Introduced       Java 1.0              Java 1.2
 *  Works with       legacy classes        all collections
 *  remove()         No                    Yes
 *  Fail-fast        No                    Yes
 *
 * @author sandeeprsuthar
 */
public class I03_EnumerationDemo {

    public static void main(String[] args) {
        // 1) Vector.elements()
        Vector<String> v = new Vector<>(Arrays.asList("Red", "Green", "Blue"));
        Enumeration<String> e = v.elements();
        System.out.print("Vector enumeration     : ");
        while (e.hasMoreElements()) System.out.print(e.nextElement() + " ");
        System.out.println();

        // 2) Hashtable keys() and elements()
        Hashtable<Integer, String> roll = new Hashtable<>();
        roll.put(1, "Amit"); roll.put(2, "Neha"); roll.put(3, "Ravi");
        Enumeration<Integer> keys = roll.keys();
        System.out.print("Hashtable keys/values  : ");
        while (keys.hasMoreElements()) {
            Integer k = keys.nextElement();
            System.out.print(k + "=" + roll.get(k) + " ");
        }
        System.out.println();

        // 3) StringTokenizer is also an Enumeration
        StringTokenizer st = new StringTokenizer("Generics,Collections,Streams", ",");
        System.out.print("StringTokenizer tokens : ");
        while (st.hasMoreTokens()) System.out.print("[" + st.nextToken() + "] ");
        System.out.println();

        // 4) Not fail-fast: changing the Vector during enumeration does not throw
        Enumeration<String> en = v.elements();
        while (en.hasMoreElements()) {
            String c = en.nextElement();
            if (c.equals("Red")) v.add("Yellow");          // no exception
        }
        System.out.println("Modified during enum   : " + v + "  (no exception)");

        // 5) Converting between the two
        List<String> list = new ArrayList<>(Arrays.asList("A", "B", "C"));
        Enumeration<String> fromList = Collections.enumeration(list);      // Iterator world -> Enumeration
        System.out.print("Collections.enumeration: ");
        while (fromList.hasMoreElements()) System.out.print(fromList.nextElement() + " ");
        System.out.println();

        // Enumeration -> Iterator: a small adapter (the Adapter design pattern)
        final Enumeration<String> source = v.elements();
        Iterator<String> fromEnum = new Iterator<String>() {
            public boolean hasNext() { return source.hasMoreElements(); }
            public String next()     { return source.nextElement(); }
        };
        System.out.print("Enumeration -> Iterator: ");
        fromEnum.forEachRemaining(s -> System.out.print(s + " "));
        System.out.println();

        List<String> copy = Collections.list(v.elements());               // Enumeration -> ArrayList
        System.out.println("Collections.list       : " + copy);
    }
}
