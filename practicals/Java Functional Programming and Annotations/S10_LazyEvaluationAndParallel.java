import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

/**
 * S10 - Advanced: Lazy evaluation, order of execution, parallel streams and pitfalls.
 *
 *  1. Nothing runs until a terminal operation is called.
 *  2. Elements go through the WHOLE pipeline one at a time (vertical), not
 *     one operation at a time (horizontal).
 *  3. Short-circuit operations (limit, findFirst, anyMatch) stop early.
 *  4. Parallel streams split the work across CPU cores; use them for large,
 *     CPU-heavy work without shared mutable state.
 *  5. Pitfall: changing a shared list from a parallel stream gives wrong results.
 *
 * @author sandeeprsuthar
 */
public class S10_LazyEvaluationAndParallel {

    static boolean isPrime(long n) {
        return n > 1 && LongStream.rangeClosed(2, (long) Math.sqrt(n)).noneMatch(d -> n % d == 0);
    }

    public static void main(String[] args) {
        List<String> names = Arrays.asList("amit", "neha", "ravi", "pooja", "karan");

        // 1) Lazy: no terminal operation -> nothing printed
        System.out.println("1) Pipeline without a terminal operation:");
        names.stream().filter(n -> { System.out.println("   filter " + n); return true; });
        System.out.println("   (nothing was printed above - streams are lazy)");

        // 2) Vertical processing + 3) short-circuit with findFirst
        System.out.println("\n2) Each element passes the whole pipeline; findFirst stops early:");
        String first = names.stream()
                .filter(n -> { System.out.println("   filter " + n); return n.length() > 4; })
                .map(n -> { System.out.println("   map    " + n); return n.toUpperCase(); })
                .findFirst().orElse("none");
        System.out.println("   result = " + first + "  (karan was never checked)");

        // Order matters: filter before sorted is cheaper
        System.out.println("\n3) Put filter BEFORE sorted/map to do less work:");
        int[] calls = {0};
        names.stream().sorted((a, b) -> { calls[0]++; return a.compareTo(b); }).filter(n -> n.startsWith("p")).count();
        int sortFirst = calls[0];
        calls[0] = 0;
        names.stream().filter(n -> n.startsWith("p")).sorted((a, b) -> { calls[0]++; return a.compareTo(b); }).count();
        System.out.println("   comparisons: sorted then filter = " + sortFirst + ", filter then sorted = " + calls[0]);

        // 4) Parallel stream
        int cores = Runtime.getRuntime().availableProcessors();
        long t = System.currentTimeMillis();
        long seq = LongStream.rangeClosed(1, 300_000).filter(S10_LazyEvaluationAndParallel::isPrime).count();
        long seqMs = System.currentTimeMillis() - t;
        t = System.currentTimeMillis();
        long par = LongStream.rangeClosed(1, 300_000).parallel().filter(S10_LazyEvaluationAndParallel::isPrime).count();
        long parMs = System.currentTimeMillis() - t;
        System.out.println("\n4) Primes up to 300,000 on " + cores + " core(s): sequential " + seq + " in " + seqMs
                + " ms, parallel " + par + " in " + parMs + " ms (timings vary)");

        // forEach on a parallel stream has no fixed order; forEachOrdered keeps it
        System.out.print("   parallel forEach        : ");
        IntStream.rangeClosed(1, 8).parallel().forEach(i -> System.out.print(i + " "));
        System.out.print("\n   parallel forEachOrdered : ");
        IntStream.rangeClosed(1, 8).parallel().forEachOrdered(i -> System.out.print(i + " "));
        System.out.println();

        // 5) Pitfall: shared mutable state with parallel streams
        List<Integer> unsafe = new ArrayList<>();
        try {
            IntStream.range(0, 10_000).parallel().forEach(unsafe::add);   // ArrayList is not thread-safe
        } catch (RuntimeException e) {
            System.out.println("\n5) ArrayList changed from a parallel stream threw " + e.getClass().getSimpleName());
        }
        List<Integer> safe = IntStream.range(0, 10_000).parallel().boxed().collect(Collectors.toList());
        List<Integer> sync = Collections.synchronizedList(new ArrayList<>());
        IntStream.range(0, 10_000).parallel().forEach(sync::add);
        System.out.println("5) Expected 10000 -> unsafe ArrayList: " + unsafe.size()
                + " (may be wrong), collect(): " + safe.size() + ", synchronizedList: " + sync.size());
        System.out.println("   Rule: let collect() build the result instead of adding to a shared list.");
    }
}
