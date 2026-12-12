import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.BiPredicate;
import java.util.function.IntPredicate;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * P01 - Basic: Predicate<T> - a function that answers true or false.
 *
 *  test(t)             run the condition
 *  and(other)          both must be true
 *  or(other)           either is true
 *  negate()            opposite
 *  Predicate.isEqual(x) true when equal to x (null-safe)
 *
 * Variants: BiPredicate<T, U> (two inputs), IntPredicate, LongPredicate,
 * DoublePredicate (primitives, no boxing).
 *
 * @author sandeeprsuthar
 */
public class P01_PredicateBasics {

    public static void main(String[] args) {
        Predicate<Integer> isEven = n -> n % 2 == 0;
        Predicate<Integer> isPositive = n -> n > 0;
        Predicate<Integer> isBig = n -> n > 50;

        System.out.println("isEven.test(10)                : " + isEven.test(10));
        System.out.println("isEven.negate().test(10)       : " + isEven.negate().test(10));
        System.out.println("isEven.and(isPositive)(-4)     : " + isEven.and(isPositive).test(-4));
        System.out.println("isEven.or(isPositive)(-4)      : " + isEven.or(isPositive).test(-4));
        System.out.println("even AND (positive OR big)(60) : " + isEven.and(isPositive.or(isBig)).test(60));

        List<Integer> nums = Arrays.asList(-10, -3, 0, 7, 12, 55, 64, 99);
        System.out.println("\nList                     : " + nums);
        System.out.println("filter(isEven)           : " + filter(nums, isEven));
        System.out.println("filter(isPositive.negate): " + filter(nums, isPositive.negate()));
        System.out.println("filter(even and big)     : " + filter(nums, isEven.and(isBig)));

        // Predicate.isEqual and null checks
        Predicate<String> isJava = Predicate.isEqual("Java");
        List<String> langs = Arrays.asList("Java", null, "Python", "Java", null, "Go");
        System.out.println("\ncount of \"Java\"   : " + langs.stream().filter(isJava).count());
        System.out.println("remove nulls      : " + langs.stream().filter(Objects::nonNull).collect(Collectors.toList()));

        // String predicates
        Predicate<String> notEmpty = s -> s != null && !s.trim().isEmpty();
        Predicate<String> startsWithCapital = s -> Character.isUpperCase(s.charAt(0));
        Predicate<String> validName = notEmpty.and(startsWithCapital);
        for (String name : new String[]{"Sandeep", "  ", "rahul", "Neha"}) {
            System.out.println("validName(\"" + name + "\") = " + validName.test(name));
        }

        // BiPredicate: two inputs
        BiPredicate<String, Integer> hasLength = (s, len) -> s.length() == len;
        System.out.println("\nBiPredicate hasLength(\"Java\", 4) : " + hasLength.test("Java", 4));

        // IntPredicate: no boxing
        IntPredicate isLeap = y -> (y % 4 == 0 && y % 100 != 0) || y % 400 == 0;
        System.out.println("IntPredicate isLeap 2024/1900/2000: " + isLeap.test(2024) + " / "
                + isLeap.test(1900) + " / " + isLeap.test(2000));
    }

    // A reusable method that works with ANY condition
    static <T> List<T> filter(List<T> list, Predicate<T> condition) {
        return list.stream().filter(condition).collect(Collectors.toList());
    }
}
