import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * F01 - Basic: Imperative vs functional style.
 *
 * Imperative : tell the computer HOW to do it, step by step (loops, if, a
 *              variable that keeps changing).
 * Functional : say WHAT you want (filter, map, sum) and pass behaviour as
 *              functions. No changing variables, fewer bugs, easy to read.
 *
 * Task: from a list of marks, take the passing marks (>= 40), add 5 grace
 * marks to each, and find their total.
 *
 * @author sandeeprsuthar
 */
public class F01_ImperativeVsFunctional {

    public static void main(String[] args) {
        List<Integer> marks = Arrays.asList(35, 72, 18, 90, 40, 55, 39);

        // ---------- Imperative ----------
        List<Integer> passed = new ArrayList<>();
        int total = 0;
        for (int m : marks) {
            if (m >= 40) {
                int withGrace = m + 5;
                passed.add(withGrace);
                total += withGrace;
            }
        }
        System.out.println("Imperative -> " + passed + " total = " + total);

        // ---------- Functional ----------
        List<Integer> passedF = marks.stream()
                .filter(m -> m >= 40)          // WHAT to keep
                .map(m -> m + 5)               // HOW to change each
                .collect(Collectors.toList());
        int totalF = marks.stream()
                .filter(m -> m >= 40)
                .mapToInt(m -> m + 5)
                .sum();
        System.out.println("Functional -> " + passedF + " total = " + totalF);

        // Behaviour passed as a parameter: the same method does different jobs
        System.out.println("\nPassing behaviour as data:");
        System.out.println("  count where m >= 40 : " + countWhere(marks, m -> m >= 40));
        System.out.println("  count where m < 40  : " + countWhere(marks, m -> m < 40));
        System.out.println("  count even marks    : " + countWhere(marks, m -> m % 2 == 0));

        System.out.println("\nKey ideas of functional programming:");
        System.out.println("  1. Functions are values: store them, pass them, return them");
        System.out.println("  2. Pure functions: same input -> same output, no side effects");
        System.out.println("  3. Immutability: create new data instead of changing old data");
        System.out.println("  4. Declarative: describe the result, not the loop");
    }

    // A higher-order method: it takes a function (Predicate) as a parameter
    static long countWhere(List<Integer> list, java.util.function.Predicate<Integer> condition) {
        return list.stream().filter(condition).count();
    }
}
