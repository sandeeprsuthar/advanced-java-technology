import java.util.Arrays;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * F04 - Advanced: Function composition and currying.
 *
 *  f.andThen(g)   -> first f, then g        g(f(x))
 *  f.compose(g)   -> first g, then f        f(g(x))
 *  Function.identity() -> returns its input unchanged
 *
 * Currying turns a function of two arguments into a chain of
 * one-argument functions:  (a, b) -> r   becomes   a -> (b -> r)
 *
 * @author sandeeprsuthar
 */
public class F04_FunctionComposition {

    public static void main(String[] args) {
        Function<Integer, Integer> doubleIt = x -> x * 2;
        Function<Integer, Integer> addTen = x -> x + 10;

        System.out.println("doubleIt.andThen(addTen)(5) = " + doubleIt.andThen(addTen).apply(5) + "   (5*2)+10");
        System.out.println("doubleIt.compose(addTen)(5) = " + doubleIt.compose(addTen).apply(5) + "   (5+10)*2");
        System.out.println("identity()(\"same\")          = " + Function.<String>identity().apply("same"));

        // A text-cleaning pipeline built from small functions
        Function<String, String> trim = String::trim;
        Function<String, String> lower = String::toLowerCase;
        Function<String, String> singleSpaces = s -> s.replaceAll("\\s+", " ");
        Function<String, String> capitalise = s -> s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);

        Function<String, String> clean = trim.andThen(lower).andThen(singleSpaces).andThen(capitalise);
        System.out.println("\nclean(\"   JAVA    Is   FUN  \") = \"" + clean.apply("   JAVA    Is   FUN  ") + "\"");

        // Compose a list of functions into one with reduce
        List<Function<Double, Double>> priceRules = Arrays.asList(
                p -> p * 0.90,            // 10% discount
                p -> p + 50,              // delivery charge
                p -> p * 1.18);           // 18% GST
        Function<Double, Double> finalPrice = priceRules.stream()
                .reduce(Function.identity(), Function::andThen);
        System.out.printf("%nPrice 1000 after discount, delivery and GST = %.2f%n", finalPrice.apply(1000.0));

        // Currying
        BiFunction<Integer, Integer, Integer> multiply = (a, b) -> a * b;
        Function<Integer, Function<Integer, Integer>> curried = a -> b -> a * b;
        Function<Integer, Integer> triple = curried.apply(3);       // partially applied
        System.out.println("\nmultiply.apply(3, 7)      = " + multiply.apply(3, 7));
        System.out.println("curried.apply(3).apply(7) = " + curried.apply(3).apply(7));
        System.out.println("triple(9)                 = " + triple.apply(9));

        // Three-level currying: build a greeting step by step
        Function<String, Function<String, Function<String, String>>> greeting =
                hello -> name -> mark -> hello + ", " + name + mark;
        System.out.println("greeting(\"Hello\")(\"Sandeep\")(\"!\") = " + greeting.apply("Hello").apply("Sandeep").apply("!"));

        // Memoisation: remember results of a slow function
        java.util.Map<Integer, Long> cache = new java.util.HashMap<>();
        Function<Integer, Long> slowSquare = n -> { sleep(); return (long) n * n; };
        Function<Integer, Long> fastSquare = n -> cache.computeIfAbsent(n, slowSquare);
        fastSquare.apply(12); fastSquare.apply(12); fastSquare.apply(12);
        System.out.println("\nMemoised square(12) called 3 times, the slow 200 ms work ran once. Cache: " + cache);

        Supplier<String> note = () -> "Composition builds big behaviour from small, tested functions.";
        System.out.println("\n" + note.get());
    }

    static void sleep() {
        try { Thread.sleep(200); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
