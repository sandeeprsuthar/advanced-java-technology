import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * S01 - Basic: Introduction to streams, and the ways to create one.
 *
 * A Stream is a pipeline that processes data:
 *
 *   SOURCE  ->  INTERMEDIATE operations (lazy)  ->  TERMINAL operation (runs it)
 *   list        filter, map, sorted ...              collect, forEach, count ...
 *
 * A stream does NOT store data and does NOT change its source. It can be
 * used only once.
 *
 * @author sandeeprsuthar
 */
public class S01_StreamIntroduction {

    public static void main(String[] args) {
        // 1) From a collection
        List<String> fruits = Arrays.asList("mango", "apple", "banana", "kiwi");
        System.out.println("1) list.stream()          : "
                + fruits.stream().map(String::toUpperCase).collect(Collectors.toList()));

        // 2) From an array
        int[] marks = {72, 85, 64, 90};
        System.out.println("2) Arrays.stream(int[])   : sum = " + Arrays.stream(marks).sum());

        // 3) From values
        System.out.println("3) Stream.of(...)         : " + Stream.of("A", "B", "C").collect(Collectors.joining("-")));

        // 4) Number ranges
        System.out.println("4) IntStream.range(1, 6)  : " + IntStream.range(1, 6).boxed().collect(Collectors.toList()));
        System.out.println("   IntStream.rangeClosed  : sum of 1..100 = " + IntStream.rangeClosed(1, 100).sum());

        // 5) Infinite streams, limited with limit()
        System.out.println("5) Stream.iterate (x2)    : "
                + Stream.iterate(1, n -> n * 2).limit(10).collect(Collectors.toList()));
        Random rnd = new Random(7);
        System.out.println("   Stream.generate (dice) : "
                + Stream.generate(() -> rnd.nextInt(6) + 1).limit(8).collect(Collectors.toList()));

        // 6) From a String's characters
        System.out.println("6) \"banana\".chars()       : count of 'a' = "
                + "banana".chars().filter(c -> c == 'a').count());

        // 7) Empty stream
        System.out.println("7) Stream.empty().count() : " + Stream.empty().count());

        // The source is NOT changed
        List<Integer> nums = Arrays.asList(5, 3, 8, 1);
        List<Integer> sorted = nums.stream().sorted().collect(Collectors.toList());
        System.out.println("\nSource unchanged: original " + nums + ", sorted copy " + sorted);

        // A stream can be used only once
        Stream<String> once = fruits.stream();
        once.forEach(f -> { });
        try {
            once.count();
        } catch (IllegalStateException e) {
            System.out.println("Reusing a stream -> IllegalStateException: " + e.getMessage());
        }
    }
}
