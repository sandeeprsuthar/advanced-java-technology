import java.util.Arrays;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

/**
 * S08 - Intermediate: Primitive streams - IntStream, LongStream, DoubleStream.
 *
 * They work with int/long/double directly (no boxing to Integer), so they
 * are faster and have number methods: sum(), average(), min(), max(),
 * summaryStatistics(), range(), rangeClosed().
 *
 *  Object stream -> primitive : mapToInt, mapToLong, mapToDouble
 *  Primitive -> object stream : boxed(), mapToObj()
 *
 * @author sandeeprsuthar
 */
public class S08_PrimitiveStreams {

    static boolean isPrime(int n) {
        return n > 1 && IntStream.rangeClosed(2, (int) Math.sqrt(n)).noneMatch(d -> n % d == 0);
    }

    public static void main(String[] args) {
        int[] marks = {67, 82, 45, 91, 38, 74};

        System.out.println("sum      : " + IntStream.of(marks).sum());
        System.out.println("average  : " + IntStream.of(marks).average().getAsDouble());
        System.out.println("min/max  : " + IntStream.of(marks).min().getAsInt() + " / " + IntStream.of(marks).max().getAsInt());

        IntSummaryStatistics stats = IntStream.of(marks).summaryStatistics();
        System.out.println("summary  : " + stats);

        // Classic number problems in one line each
        System.out.println("\nprimes up to 50          : " + IntStream.rangeClosed(1, 50).filter(S08_PrimitiveStreams::isPrime)
                .boxed().collect(Collectors.toList()));
        System.out.println("sum of even 1..100       : " + IntStream.rangeClosed(1, 100).filter(n -> n % 2 == 0).sum());
        System.out.println("factorial 20 (LongStream): " + LongStream.rangeClosed(1, 20).reduce(1, (a, b) -> a * b));
        System.out.println("squares 1..10            : " + IntStream.rangeClosed(1, 10).map(n -> n * n)
                .boxed().collect(Collectors.toList()));
        System.out.println("table of 7               : " + IntStream.rangeClosed(1, 10)
                .mapToObj(i -> "7x" + i + "=" + (7 * i)).collect(Collectors.joining(" ")));
        System.out.println("digit sum of 98765       : " + String.valueOf(98765).chars().map(c -> c - '0').sum());
        System.out.println("is 'madam' a palindrome  : " + IntStream.range(0, "madam".length() / 2)
                .allMatch(i -> "madam".charAt(i) == "madam".charAt("madam".length() - 1 - i)));

        // Fibonacci with Stream.iterate on pairs
        System.out.println("first 12 Fibonacci       : " + java.util.stream.Stream.iterate(new long[]{0, 1}, f -> new long[]{f[1], f[0] + f[1]})
                .limit(12).map(f -> f[0]).collect(Collectors.toList()));

        // Object <-> primitive conversion
        List<String> prices = Arrays.asList("199.50", "45", "1200.75");
        double total = prices.stream().mapToDouble(Double::parseDouble).sum();
        System.out.println("\nmapToDouble total price  : " + total);
        List<Integer> boxed = IntStream.of(marks).boxed().collect(Collectors.toList());
        System.out.println("boxed() to List<Integer> : " + boxed);
        System.out.println("mapToObj grades          : " + IntStream.of(marks)
                .mapToObj(m -> m >= 75 ? "A" : m >= 50 ? "B" : "F").collect(Collectors.toList()));
        System.out.println("asDoubleStream average   : " + IntStream.of(marks).asDoubleStream().map(m -> m * 1.05).average().getAsDouble());

        // Performance: boxed vs primitive sum of 10 million numbers
        long t = System.nanoTime();
        long boxedSum = java.util.stream.Stream.iterate(1L, n -> n + 1).limit(10_000_000).reduce(0L, Long::sum);
        long boxedMs = (System.nanoTime() - t) / 1_000_000;
        t = System.nanoTime();
        long primSum = LongStream.rangeClosed(1, 10_000_000).sum();
        long primMs = (System.nanoTime() - t) / 1_000_000;
        System.out.println("\nsum 1..10,000,000  boxed: " + boxedSum + " in " + boxedMs + " ms, primitive: "
                + primSum + " in " + primMs + " ms (timings vary)");
    }
}
