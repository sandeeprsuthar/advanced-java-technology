import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * S02 - Basic: Intermediate operations. Each returns a NEW stream and is lazy.
 *
 *  filter(Predicate)    keep matching elements
 *  map(Function)        transform each element
 *  flatMap(Function)    turn each element into a stream and join them
 *  distinct()           remove duplicates (uses equals)
 *  sorted() / sorted(Comparator)
 *  peek(Consumer)       look at elements as they pass (debugging)
 *  limit(n) / skip(n)   take the first n / drop the first n
 *  mapToInt / mapToDouble / boxed   switch between object and primitive streams
 *
 * @author sandeeprsuthar
 */
public class S02_IntermediateOperations {

    public static void main(String[] args) {
        List<String> words = Arrays.asList("java", "stream", "lambda", "java", "api", "filter", "map", "stream");
        System.out.println("words              : " + words);

        System.out.println("filter(len > 4)    : " + words.stream().filter(w -> w.length() > 4).collect(Collectors.toList()));
        System.out.println("map(toUpperCase)   : " + words.stream().map(String::toUpperCase).collect(Collectors.toList()));
        System.out.println("map(length)        : " + words.stream().map(String::length).collect(Collectors.toList()));
        System.out.println("distinct()         : " + words.stream().distinct().collect(Collectors.toList()));
        System.out.println("sorted()           : " + words.stream().distinct().sorted().collect(Collectors.toList()));
        System.out.println("sorted(by length)  : " + words.stream().distinct()
                .sorted(Comparator.comparing(String::length).thenComparing(Comparator.reverseOrder()))
                .collect(Collectors.toList()));
        System.out.println("limit(3)           : " + words.stream().limit(3).collect(Collectors.toList()));
        System.out.println("skip(5)            : " + words.stream().skip(5).collect(Collectors.toList()));

        // Pagination: page 2 with 3 items per page
        int page = 2, size = 3;
        System.out.println("page 2 (skip+limit): " + words.stream().skip((page - 1) * size).limit(size).collect(Collectors.toList()));

        // flatMap: list of lists -> one flat list
        List<List<String>> subjectsPerStudent = Arrays.asList(
                Arrays.asList("AJT", "DBMS"), Arrays.asList("OS", "AJT"), Arrays.asList("CN"));
        System.out.println("\nflatMap (all subjects)  : " + subjectsPerStudent.stream()
                .flatMap(List::stream).distinct().sorted().collect(Collectors.toList()));

        // flatMap: sentences -> words
        List<String> sentences = Arrays.asList("Java is fun", "Streams are lazy", "Java is everywhere");
        System.out.println("flatMap (unique words)  : " + sentences.stream()
                .flatMap(s -> Arrays.stream(s.toLowerCase().split(" "))).distinct().collect(Collectors.toList()));

        // mapToInt + boxed
        System.out.println("mapToInt(len).sum()     : " + words.stream().mapToInt(String::length).sum());

        // peek shows the order elements flow through the pipeline
        System.out.println("\npeek shows each element passing through:");
        List<Integer> result = Arrays.asList(5, 12, 8, 20, 3).stream()
                .peek(n -> System.out.println("   got      " + n))
                .filter(n -> n > 6)
                .peek(n -> System.out.println("   kept     " + n))
                .map(n -> n * 10)
                .collect(Collectors.toList());
        System.out.println("result: " + result);

        // Chaining many operations
        System.out.println("\nChained: distinct -> filter -> map -> sorted -> limit = "
                + words.stream().distinct().filter(w -> w.contains("a")).map(w -> w + "(" + w.length() + ")")
                       .sorted().limit(4).collect(Collectors.toList()));
    }
}
