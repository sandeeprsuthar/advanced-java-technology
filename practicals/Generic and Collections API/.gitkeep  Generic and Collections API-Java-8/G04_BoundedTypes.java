import java.util.Arrays;
import java.util.List;

/**
 * G04 - Intermediate: Bounded type parameters.
 *
 *  <T extends Number>                  T must be Number or a subclass (Integer, Double ...)
 *  <T extends Comparable<T>>           T must be comparable, so compareTo() can be used
 *  <T extends Number & Comparable<T>>  multiple bounds (class first, then interfaces)
 *
 * @author sandeeprsuthar
 */
public class G04_BoundedTypes {

    // Upper bound: only numbers allowed, so doubleValue() is available
    static class Calculator<T extends Number> {
        private final List<T> values;

        Calculator(List<T> values) { this.values = values; }

        double sum() {
            double total = 0;
            for (T v : values) total += v.doubleValue();
            return total;
        }

        double average() { return values.isEmpty() ? 0 : sum() / values.size(); }
    }

    // Bounded generic method: works for any Comparable type
    public static <T extends Comparable<T>> T findMax(T[] array) {
        T max = array[0];
        for (T item : array) {
            if (item.compareTo(max) > 0) max = item;
        }
        return max;
    }

    // Multiple bounds
    public static <T extends Number & Comparable<T>> T clamp(T value, T min, T max) {
        if (value.compareTo(min) < 0) return min;
        if (value.compareTo(max) > 0) return max;
        return value;
    }

    public static void main(String[] args) {
        Calculator<Integer> ic = new Calculator<>(Arrays.asList(10, 20, 30, 40));
        Calculator<Double>  dc = new Calculator<>(Arrays.asList(2.5, 3.5, 4.0));
        System.out.println("Integer sum = " + ic.sum() + ", average = " + ic.average());
        System.out.println("Double  sum = " + dc.sum() + ", average = " + dc.average());
        // Calculator<String> sc;   // COMPILE error: String is not a Number

        System.out.println("\nMax Integer  : " + findMax(new Integer[]{4, 19, 7, 12}));
        System.out.println("Max String   : " + findMax(new String[]{"Mango", "Apple", "Kiwi"}));
        System.out.println("Max Character: " + findMax(new Character[]{'d', 'z', 'a'}));

        System.out.println("\nclamp(150, 0, 100) = " + clamp(150, 0, 100));
        System.out.println("clamp(-5, 0, 100)  = " + clamp(-5, 0, 100));
        System.out.println("clamp(42, 0, 100)  = " + clamp(42, 0, 100));
    }
}
