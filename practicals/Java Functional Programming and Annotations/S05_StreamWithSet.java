import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * S05 - Intermediate: Streams with Set.
 *
 *  - Collect into HashSet, LinkedHashSet (keeps order) or TreeSet (sorted)
 *  - Find duplicates
 *  - Union, intersection and difference written with streams
 *  - Remove duplicate objects by a field
 *
 * @author sandeeprsuthar
 */
public class S05_StreamWithSet {

    public static void main(String[] args) {
        List<String> tags = Arrays.asList("java", "spring", "java", "sql", "docker", "sql", "aws", "java");
        System.out.println("tags                   : " + tags);

        Set<String> hash = tags.stream().collect(Collectors.toSet());
        Set<String> ordered = tags.stream().collect(Collectors.toCollection(LinkedHashSet::new));
        Set<String> sorted = tags.stream().collect(Collectors.toCollection(TreeSet::new));
        System.out.println("toSet (no order)       : " + hash);
        System.out.println("LinkedHashSet (order)  : " + ordered);
        System.out.println("TreeSet (sorted)       : " + sorted);

        // Duplicates: elements that fail to be added a second time
        Set<String> seen = new HashSet<>();
        Set<String> duplicates = tags.stream().filter(t -> !seen.add(t)).collect(Collectors.toCollection(TreeSet::new));
        System.out.println("duplicate tags         : " + duplicates);

        // Set operations on skills of two candidates
        Set<String> candidateA = new TreeSet<>(Arrays.asList("Java", "SQL", "Spring", "Git"));
        Set<String> candidateB = new TreeSet<>(Arrays.asList("Python", "SQL", "Git", "Docker"));
        Set<String> required   = new TreeSet<>(Arrays.asList("Java", "SQL", "Docker"));

        Set<String> union = Stream.concat(candidateA.stream(), candidateB.stream()).collect(Collectors.toCollection(TreeSet::new));
        Set<String> common = candidateA.stream().filter(candidateB::contains).collect(Collectors.toCollection(TreeSet::new));
        Set<String> onlyA = candidateA.stream().filter(s -> !candidateB.contains(s)).collect(Collectors.toCollection(TreeSet::new));
        System.out.println("\nA = " + candidateA + ", B = " + candidateB);
        System.out.println("union                  : " + union);
        System.out.println("intersection           : " + common);
        System.out.println("A minus B              : " + onlyA);

        // Which required skills is each candidate missing?
        System.out.println("A is missing           : " + required.stream().filter(s -> !candidateA.contains(s)).collect(Collectors.toList()));
        System.out.println("B is missing           : " + required.stream().filter(s -> !candidateB.contains(s)).collect(Collectors.toList()));
        System.out.println("A has all required?    : " + required.stream().allMatch(candidateA::contains));

        // Unique characters of a word, in order of first appearance
        Set<Character> letters = "programming".chars().mapToObj(c -> (char) c)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        System.out.println("\nunique letters of 'programming': " + letters);

        // Remove duplicate users by email (keep the first one)
        List<String[]> users = Arrays.asList(
                new String[]{"Amit", "amit@mail.com"}, new String[]{"Amit K", "AMIT@mail.com"},
                new String[]{"Neha", "neha@mail.com"});
        Set<String> emails = new HashSet<>();
        List<String> uniqueUsers = users.stream()
                .filter(u -> emails.add(u[1].toLowerCase()))
                .map(u -> u[0] + " <" + u[1] + ">")
                .collect(Collectors.toList());
        System.out.println("unique users by email  : " + uniqueUsers);

        // Set of lengths
        Set<Integer> lengths = tags.stream().map(String::length).collect(Collectors.toCollection(TreeSet::new));
        System.out.println("distinct tag lengths   : " + lengths);
        System.out.println("identity function      : " + Stream.of("x", "y").map(Function.identity()).collect(Collectors.toSet()));
    }
}
