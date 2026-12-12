import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * G05 - Advanced: Wildcards (?).
 *
 *  List<?>               unbounded   - any type, read as Object
 *  List<? extends Number> upper bound - Number or subclass; good for READING (producer)
 *  List<? super Integer>  lower bound - Integer or superclass; good for WRITING (consumer)
 *
 * Rule of thumb, PECS: "Producer Extends, Consumer Super".
 *
 * Note: List<Integer> is NOT a subtype of List<Number>, even though
 * Integer is a subtype of Number. Wildcards solve this.
 *
 * @author sandeeprsuthar
 */
public class G05_Wildcards {

    // Unbounded: print a list of anything
    static void printAll(List<?> list) {
        for (Object o : list) System.out.print(o + " ");
        System.out.println();
    }

    // Upper bounded: read numbers from any List of Integer, Double, Long ...
    static double sum(List<? extends Number> list) {
        double s = 0;
        for (Number n : list) s += n.doubleValue();
        // list.add(10);   // COMPILE error: cannot add, the exact type is unknown
        return s;
    }

    // Lower bounded: add Integers into a List<Integer>, List<Number> or List<Object>
    static void addNumbers(List<? super Integer> list, int count) {
        for (int i = 1; i <= count; i++) list.add(i);
    }

    // PECS in action: copy from a producer into a consumer
    static <T> void copy(List<? extends T> source, List<? super T> destination) {
        for (T item : source) destination.add(item);
    }

    public static void main(String[] args) {
        List<Integer> ints    = Arrays.asList(1, 2, 3);
        List<Double>  doubles = Arrays.asList(1.5, 2.5);
        List<String>  words   = Arrays.asList("A", "B", "C");

        System.out.print("printAll(ints)   : "); printAll(ints);
        System.out.print("printAll(words)  : "); printAll(words);

        System.out.println("sum(ints)        = " + sum(ints));
        System.out.println("sum(doubles)     = " + sum(doubles));
        // sum(words);   // COMPILE error: String is not a Number

        List<Number> numbers = new ArrayList<>();
        List<Object> objects = new ArrayList<>();
        addNumbers(numbers, 3);
        addNumbers(objects, 2);
        System.out.println("List<Number> after addNumbers: " + numbers);
        System.out.println("List<Object> after addNumbers: " + objects);

        List<Object> target = new ArrayList<>();
        copy(words, target);
        copy(ints, target);
        System.out.println("copy() into List<Object>      : " + target);
    }
}
