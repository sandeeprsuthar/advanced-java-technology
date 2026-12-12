import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * S03 - Basic: Terminal operations. They START the pipeline and produce a
 * result (or a side effect). After a terminal operation the stream is used up.
 *
 *  forEach / forEachOrdered     action for each element
 *  collect(Collector)           into a List, Set, Map, String ...
 *  toArray()                    into an array
 *  reduce(...)                  combine all into one value
 *  count(), min(), max()
 *  anyMatch / allMatch / noneMatch    boolean checks (short-circuit)
 *  findFirst / findAny          Optional of an element (short-circuit)
 *
 * @author sandeeprsuthar
 */
public class S03_TerminalOperations {

    public static void main(String[] args) {
        List<Integer> marks = Arrays.asList(67, 82, 45, 91, 38, 74, 82);
        System.out.println("marks: " + marks);

        System.out.print("forEach                : ");
        marks.stream().forEach(m -> System.out.print(m + " "));
        System.out.println();

        System.out.println("collect(toList)        : " + marks.stream().filter(m -> m >= 70).collect(Collectors.toList()));
        System.out.println("collect(toSet)         : " + marks.stream().collect(Collectors.toSet()));
        System.out.println("collect(joining)       : " + marks.stream().map(String::valueOf).collect(Collectors.joining(", ", "[", "]")));
        System.out.println("toArray                : " + Arrays.toString(marks.stream().toArray(Integer[]::new)));

        // reduce in its three forms
        int sum = marks.stream().reduce(0, Integer::sum);                         // identity + accumulator
        Optional<Integer> product = Arrays.asList(1, 2, 3, 4, 5).stream().reduce((a, b) -> a * b);  // no identity -> Optional
        int totalLength = Arrays.asList("ab", "cde", "f").stream()
                .reduce(0, (acc, s) -> acc + s.length(), Integer::sum);           // identity + accumulator + combiner
        System.out.println("reduce(0, sum)         : " + sum);
        System.out.println("reduce(product 1..5)   : " + product.get());
        System.out.println("reduce(total length)   : " + totalLength);

        System.out.println("count(>= 40)           : " + marks.stream().filter(m -> m >= 40).count());
        System.out.println("min / max              : " + marks.stream().min(Integer::compare).get()
                + " / " + marks.stream().max(Comparator.naturalOrder()).get());

        System.out.println("anyMatch(< 40)         : " + marks.stream().anyMatch(m -> m < 40) + "   (someone failed?)");
        System.out.println("allMatch(>= 35)        : " + marks.stream().allMatch(m -> m >= 35) + "   (everyone above 35?)");
        System.out.println("noneMatch(> 100)       : " + marks.stream().noneMatch(m -> m > 100) + "   (no invalid marks?)");

        System.out.println("findFirst(> 80)        : " + marks.stream().filter(m -> m > 80).findFirst().orElse(-1));
        System.out.println("findAny(> 95)          : " + marks.stream().filter(m -> m > 95).findAny().map(String::valueOf).orElse("none"));

        // Short-circuiting: anyMatch stops as soon as it finds a match
        System.out.println("\nShort-circuit demo (stops at the first mark below 40):");
        boolean failed = marks.stream()
                .peek(m -> System.out.println("   checking " + m))
                .anyMatch(m -> m < 40);
        System.out.println("   someone failed = " + failed);
    }
}
