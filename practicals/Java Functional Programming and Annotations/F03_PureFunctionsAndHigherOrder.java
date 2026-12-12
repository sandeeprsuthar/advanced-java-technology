import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

/**
 * F03 - Intermediate: Pure functions, immutability and higher-order functions.
 *
 *  Pure function      - result depends only on its inputs and it changes
 *                       nothing outside itself. Easy to test and to run in parallel.
 *  Impure function    - reads or changes outside state (a field, the console, a file).
 *  Immutability       - never change data; return a new copy instead.
 *  Higher-order func. - takes a function as input or returns a function.
 *
 * @author sandeeprsuthar
 */
public class F03_PureFunctionsAndHigherOrder {

    static int counter = 0;

    // PURE: same input always gives the same output
    static int square(int x) { return x * x; }

    // IMPURE: depends on and changes a field
    static int addToCounter(int x) { counter += x; return counter; }

    // Immutable update: returns a NEW list, the original is untouched
    static List<String> withItem(List<String> list, String item) {
        List<String> copy = new ArrayList<>(list);
        copy.add(item);
        return Collections.unmodifiableList(copy);
    }

    // Higher-order: takes a function and applies it twice
    static <T> T applyTwice(UnaryOperator<T> f, T value) {
        return f.apply(f.apply(value));
    }

    // Higher-order: RETURNS a function (a function factory)
    static Function<Double, Double> discountOf(double percent) {
        return price -> price - price * percent / 100;
    }

    // Higher-order: wraps any function with logging
    static <T, R> Function<T, R> logged(String name, Function<T, R> f) {
        return input -> {
            R out = f.apply(input);
            System.out.println("    [log] " + name + "(" + input + ") = " + out);
            return out;
        };
    }

    // Lazy value: work is done only if get() is called
    static String expensiveReport() {
        System.out.println("    (building report...)");
        return "REPORT";
    }

    public static void main(String[] args) {
        System.out.println("Pure  : square(4) = " + square(4) + ", again = " + square(4));
        System.out.println("Impure: addToCounter(4) = " + addToCounter(4) + ", again = " + addToCounter(4)
                + "  <- different result for the same input");

        List<String> cart = Collections.unmodifiableList(Arrays.asList("Pen", "Book"));
        List<String> newCart = withItem(cart, "Bag");
        System.out.println("\nImmutable: original " + cart + ", new " + newCart);

        System.out.println("\napplyTwice(x -> x * 3, 5)      = " + applyTwice(x -> x * 3, 5));
        System.out.println("applyTwice(s -> s + \"!\", \"Hi\") = " + applyTwice(s -> s + "!", "Hi"));

        Function<Double, Double> festive = discountOf(20);
        Function<Double, Double> student = discountOf(10);
        System.out.println("\nFunction factory: 20% off 1000 = " + festive.apply(1000.0)
                + ", 10% off 1000 = " + student.apply(1000.0));

        System.out.println("\nDecorating a function with logging:");
        Function<Integer, Integer> loggedSquare = logged("square", F03_PureFunctionsAndHigherOrder::square);
        loggedSquare.apply(7);

        System.out.println("\nLazy evaluation with Supplier:");
        boolean needReport = false;
        Supplier<String> report = F03_PureFunctionsAndHigherOrder::expensiveReport;
        System.out.println("  needReport = false -> " + (needReport ? report.get() : "skipped, nothing built"));
        System.out.println("  needReport = true  -> " + report.get());
    }
}
