import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * R11 - Real world: Text analyzer (word cloud / SEO / plagiarism tools).
 *
 * From a paragraph: word, sentence and character counts, top keywords
 * (ignoring stop words), word-length histogram, longest words,
 * vowels vs consonants, reading time, and similarity between two texts.
 *
 * @author sandeeprsuthar
 */
public class R11_TextAnalyzer {

    static final Set<String> STOP_WORDS = new HashSet<>(Arrays.asList(
            "a", "an", "the", "is", "are", "and", "or", "of", "to", "in", "it", "for", "on", "with", "as", "that", "by", "be", "can"));

    static List<String> words(String text) {
        return Arrays.stream(text.toLowerCase().split("[^a-z]+")).filter(w -> !w.isEmpty()).collect(Collectors.toList());
    }

    // Jaccard similarity of the keyword sets: |A n B| / |A U B|
    static double similarity(String a, String b) {
        Set<String> sa = words(a).stream().filter(w -> !STOP_WORDS.contains(w)).collect(Collectors.toSet());
        Set<String> sb = words(b).stream().filter(w -> !STOP_WORDS.contains(w)).collect(Collectors.toSet());
        long common = sa.stream().filter(sb::contains).count();
        Set<String> union = new HashSet<>(sa);
        union.addAll(sb);
        return union.isEmpty() ? 0 : common * 100.0 / union.size();
    }

    public static void main(String[] args) {
        String text = "Java streams make data processing simple. A stream is a sequence of elements "
                + "that supports filter, map and reduce operations. Streams are lazy, and lazy streams "
                + "can be processed in parallel. Java developers use streams with collections every day!";

        List<String> words = words(text);
        long sentences = Arrays.stream(text.split("[.!?]")).filter(s -> !s.trim().isEmpty()).count();
        System.out.println("Characters (no spaces) : " + text.chars().filter(c -> !Character.isWhitespace(c)).count());
        System.out.println("Words / sentences      : " + words.size() + " / " + sentences);
        System.out.printf("Average word length    : %.2f%n", words.stream().mapToInt(String::length).average().orElse(0));
        System.out.printf("Reading time           : %.1f seconds at 200 words per minute%n", words.size() * 60.0 / 200);

        // Top keywords, stop words removed
        Map<String, Long> freq = words.stream().filter(w -> !STOP_WORDS.contains(w))
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        Map<String, Long> top = freq.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed().thenComparing(Map.Entry.comparingByKey()))
                .limit(5).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));
        System.out.println("\nTop 5 keywords:");
        top.forEach((w, c) -> {
            StringBuilder bar = new StringBuilder();
            for (int i = 0; i < c; i++) bar.append("##");
            System.out.printf("  %-12s %d %s%n", w, c, bar);
        });

        System.out.println("\nWord length histogram  : " + words.stream()
                .collect(Collectors.groupingBy(String::length, TreeMap::new, Collectors.counting())));
        int maxLen = words.stream().mapToInt(String::length).max().orElse(0);
        System.out.println("Longest word(s)        : " + words.stream().filter(w -> w.length() == maxLen).distinct().collect(Collectors.toList()));
        System.out.println("Words used once        : " + freq.entrySet().stream().filter(e -> e.getValue() == 1)
                .map(Map.Entry::getKey).sorted().limit(6).collect(Collectors.toList()) + " ...");

        Map<Boolean, Long> vowels = text.toLowerCase().chars().filter(Character::isLetter)
                .mapToObj(c -> (char) c).collect(Collectors.partitioningBy(c -> "aeiou".indexOf(c) >= 0, Collectors.counting()));
        System.out.println("Vowels / consonants    : " + vowels.get(true) + " / " + vowels.get(false));

        System.out.println("Title Case             : " + Arrays.stream("java functional programming made easy".split(" "))
                .map(w -> Character.toUpperCase(w.charAt(0)) + w.substring(1)).collect(Collectors.joining(" ")));

        String essay1 = "Streams in Java process collections with filter map and reduce operations.";
        String essay2 = "Java streams process a collection using filter, map and reduce.";
        String essay3 = "Cricket is the most popular sport in India.";
        System.out.printf("%nSimilarity essay1 vs essay2: %.0f%%   essay1 vs essay3: %.0f%%%n",
                similarity(essay1, essay2), similarity(essay1, essay3));
    }
}
