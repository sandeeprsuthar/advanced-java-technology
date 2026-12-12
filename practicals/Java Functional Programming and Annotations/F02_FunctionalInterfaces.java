import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BinaryOperator;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntBinaryOperator;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import java.util.function.UnaryOperator;

/**
 * F02 - Basic: Functional interfaces.
 *
 * A functional interface has exactly ONE abstract method, so a lambda can
 * implement it. Java 8 gives ready-made ones in java.util.function:
 *
 *   Interface          Method              Takes -> Returns
 *   Predicate<T>       test(T)             T -> boolean
 *   Function<T,R>      apply(T)            T -> R
 *   Consumer<T>        accept(T)           T -> nothing
 *   Supplier<T>        get()               nothing -> T
 *   UnaryOperator<T>   apply(T)            T -> T
 *   BinaryOperator<T>  apply(T, T)         T, T -> T
 *   BiFunction<T,U,R>  apply(T, U)         T, U -> R
 *   BiConsumer<T,U>    accept(T, U)        T, U -> nothing
 * Primitive versions (IntPredicate, ToIntFunction, IntBinaryOperator ...)
 * avoid boxing int to Integer.
 *
 * @author sandeeprsuthar
 */
public class F02_FunctionalInterfaces {

    // Our own functional interface. The annotation makes the compiler check
    // that there is exactly one abstract method.
    @FunctionalInterface
    interface Calculator {
        double calculate(double a, double b);

        // default and static methods are allowed and do not count
        default void show(double a, double b) { System.out.println("  result = " + calculate(a, b)); }
    }

    public static void main(String[] args) {
        System.out.println("Custom functional interface:");
        Calculator add = (a, b) -> a + b;
        Calculator power = Math::pow;
        add.show(5, 3);
        power.show(2, 10);

        System.out.println("\nBuilt-in functional interfaces:");
        Predicate<String> isLong = s -> s.length() > 5;
        System.out.println("Predicate        isLong(\"Lambda\")   : " + isLong.test("Lambda"));

        Function<String, Integer> length = String::length;
        System.out.println("Function         length(\"Stream\")   : " + length.apply("Stream"));

        Consumer<String> greet = name -> System.out.println("Consumer         Hello, " + name + "!");
        greet.accept("Sandeep");

        Supplier<Double> random = Math::random;
        System.out.println("Supplier         random() < 1       : " + (random.get() < 1));

        UnaryOperator<String> upper = String::toUpperCase;
        System.out.println("UnaryOperator    upper(\"java\")      : " + upper.apply("java"));

        BinaryOperator<Integer> max = BinaryOperator.maxBy(Integer::compare);
        System.out.println("BinaryOperator   max(14, 9)         : " + max.apply(14, 9));

        BiFunction<String, Integer, String> repeat = (s, n) -> {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < n; i++) sb.append(s);
            return sb.toString();
        };
        System.out.println("BiFunction       repeat(\"ab\", 3)    : " + repeat.apply("ab", 3));

        BiConsumer<String, Double> printPrice = (item, price) ->
                System.out.println("BiConsumer       " + item + " costs Rs." + price);
        printPrice.accept("Pen", 10.0);

        ToIntFunction<String> wordCount = s -> s.trim().split("\\s+").length;
        System.out.println("ToIntFunction    words in sentence  : " + wordCount.applyAsInt("Java is fun to learn"));

        IntBinaryOperator gcd = (a, b) -> { while (b != 0) { int t = b; b = a % b; a = t; } return a; };
        System.out.println("IntBinaryOperator gcd(48, 18)       : " + gcd.applyAsInt(48, 18));
    }
}
