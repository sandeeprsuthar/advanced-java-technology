import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

/**
 * R08 - Real world: CSV data-cleaning pipeline (an ETL job).
 *
 * Raw rows from a Google Form export are messy: extra spaces, mixed case,
 * missing values, bad emails, duplicates. A pipeline of small functions
 * cleans them:
 *
 *   raw line -> trim/normalise (UnaryOperator) -> parse (Function -> Optional)
 *            -> validate (Predicate) -> de-duplicate -> report
 *
 * @author sandeeprsuthar
 */
public class R08_DataCleaningPipeline {

    static class Student {
        final String name, email, city; final int age;
        Student(String name, String email, String city, int age) { this.name = name; this.email = email; this.city = city; this.age = age; }
        public String toString() { return String.format("%-14s %-22s %-10s %d", name, email, city, age); }
    }

    static final List<String> RAW = Arrays.asList(
            "name,email,city,age",
            "  rahul   SHAH , Rahul@Mail.com ,surat, 21",
            "Priya Mehta,priya@mail.com,AHMEDABAD,22",
            "karan patel,karan_at_mail.com,Rajkot,20",
            "Sneha Joshi,sneha@mail.com,,23",
            "Priya Mehta,PRIYA@mail.com,Ahmedabad,22",
            "Vikram Rao,vikram@mail.com,Pune,abc",
            "",
            "Isha Desai,isha@mail.com,vadodara,19",
            "Old Record,old@mail.com,Surat,67");

    // Step 1: normalisation helpers
    static final UnaryOperator<String> collapseSpaces = s -> s.trim().replaceAll("\\s+", " ");
    static final UnaryOperator<String> titleCase = s -> Arrays.stream(s.toLowerCase().split(" "))
            .filter(w -> !w.isEmpty())
            .map(w -> Character.toUpperCase(w.charAt(0)) + w.substring(1))
            .collect(Collectors.joining(" "));

    // Step 2: parse a line into an Optional<Student> (empty when it cannot be parsed)
    static Optional<Student> parse(String line) {
        String[] f = line.split(",", -1);
        if (f.length != 4) return Optional.empty();
        try {
            return Optional.of(new Student(
                    collapseSpaces.andThen(titleCase).apply(f[0]),
                    f[1].trim().toLowerCase(),
                    titleCase.apply(collapseSpaces.apply(f[2])),
                    Integer.parseInt(f[3].trim())));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    public static void main(String[] args) {
        // Step 3: validation rules
        Map<String, Predicate<Student>> rules = new TreeMap<>();
        rules.put("valid email", s -> s.email.matches("^[\\w.]+@[\\w]+\\.[a-z]{2,}$"));
        rules.put("city present", s -> !s.city.isEmpty());
        rules.put("age 17-35", s -> s.age >= 17 && s.age <= 35);
        Predicate<Student> allRules = rules.values().stream().reduce(s -> true, Predicate::and);

        List<String> dataLines = RAW.stream().skip(1)                     // skip header
                .filter(l -> !l.trim().isEmpty())                        // skip blank lines
                .collect(Collectors.toList());

        Map<Boolean, List<String>> parsedOrNot = dataLines.stream()
                .collect(Collectors.partitioningBy(l -> parse(l).isPresent()));
        List<Student> parsed = dataLines.stream().map(R08_DataCleaningPipeline::parse)
                .filter(Optional::isPresent).map(Optional::get).collect(Collectors.toList());

        Map<Boolean, List<Student>> validOrNot = parsed.stream().collect(Collectors.partitioningBy(allRules));

        // Step 4: remove duplicates by email, keep the first
        List<Student> clean = validOrNot.get(true).stream()
                .collect(Collectors.toMap(s -> s.email, Function.identity(), (first, dup) -> first, java.util.LinkedHashMap::new))
                .values().stream().collect(Collectors.toList());

        System.out.println("CLEAN DATA:");
        clean.forEach(s -> System.out.println("  " + s));

        System.out.println("\nREJECTED - could not parse:");
        parsedOrNot.get(false).forEach(l -> System.out.println("  \"" + l + "\""));

        System.out.println("\nREJECTED - failed validation:");
        validOrNot.get(false).forEach(s -> System.out.println("  " + s.name + " -> fails " + rules.entrySet().stream()
                .filter(r -> !r.getValue().test(s)).map(Map.Entry::getKey).collect(Collectors.toList())));

        System.out.println("\nSUMMARY: " + (RAW.size() - 1) + " lines read, " + dataLines.size() + " non-blank, "
                + parsed.size() + " parsed, " + validOrNot.get(true).size() + " valid, "
                + (validOrNot.get(true).size() - clean.size()) + " duplicate(s) removed, " + clean.size() + " saved");
        System.out.println("Students per city: " + clean.stream()
                .collect(Collectors.groupingBy(s -> s.city, TreeMap::new, Collectors.counting())));
    }
}
