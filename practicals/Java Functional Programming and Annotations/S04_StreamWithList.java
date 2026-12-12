import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * S04 - Intermediate: Streams with List, using a list of objects.
 *
 * Common tasks on a List<Student>: filter, sort by fields, map to another
 * type, search, top-N, second highest, indexes with IntStream, and
 * splitting one list into parts.
 *
 * @author sandeeprsuthar
 */
public class S04_StreamWithList {

    static class Student {
        final int roll; final String name; final String city; final double cgpa;
        Student(int roll, String name, String city, double cgpa) {
            this.roll = roll; this.name = name; this.city = city; this.cgpa = cgpa;
        }
        String getName() { return name; }
        String getCity() { return city; }
        double getCgpa() { return cgpa; }
        public String toString() { return name + "(" + cgpa + ")"; }
    }

    public static void main(String[] args) {
        List<Student> list = Arrays.asList(
                new Student(1, "Rahul", "Surat", 7.8),
                new Student(2, "Priya", "Ahmedabad", 9.1),
                new Student(3, "Karan", "Rajkot", 6.4),
                new Student(4, "Sneha", "Surat", 8.7),
                new Student(5, "Vikram", "Ahmedabad", 9.1),
                new Student(6, "Isha", "Vadodara", 5.9));

        System.out.println("CGPA >= 8              : " + list.stream().filter(s -> s.cgpa >= 8).collect(Collectors.toList()));
        System.out.println("Names only             : " + list.stream().map(Student::getName).collect(Collectors.toList()));
        System.out.println("Sorted by CGPA desc    : " + list.stream()
                .sorted(Comparator.comparingDouble(Student::getCgpa).reversed().thenComparing(Student::getName))
                .collect(Collectors.toList()));
        System.out.println("Top 3                  : " + list.stream()
                .sorted(Comparator.comparingDouble(Student::getCgpa).reversed()).limit(3)
                .map(Student::getName).collect(Collectors.toList()));

        double secondHighest = list.stream().map(Student::getCgpa).distinct()
                .sorted(Comparator.reverseOrder()).skip(1).findFirst().orElse(0.0);
        System.out.println("Second highest CGPA    : " + secondHighest);

        System.out.println("Find by name \"Sneha\"   : " + list.stream()
                .filter(s -> s.name.equalsIgnoreCase("sneha")).findFirst().map(Student::toString).orElse("not found"));
        System.out.println("Average CGPA           : " + String.format("%.2f",
                list.stream().mapToDouble(Student::getCgpa).average().orElse(0)));
        System.out.println("Unique cities (sorted) : " + list.stream().map(Student::getCity).distinct().sorted().collect(Collectors.toList()));
        System.out.println("Names as CSV           : " + list.stream().map(Student::getName).collect(Collectors.joining(",")));

        // Index-based work with IntStream
        System.out.println("\nNumbered list with IntStream:");
        IntStream.range(0, list.size())
                 .forEach(i -> System.out.println("   " + (i + 1) + ". " + list.get(i).name));

        System.out.println("Students at even positions: " + IntStream.range(0, list.size())
                .filter(i -> i % 2 == 0).mapToObj(list::get).collect(Collectors.toList()));

        // Split a list into batches of 4 (e.g. sending emails in batches)
        int batch = 4;
        List<List<Student>> batches = IntStream.range(0, (list.size() + batch - 1) / batch)
                .mapToObj(i -> list.subList(i * batch, Math.min(list.size(), (i + 1) * batch)))
                .collect(Collectors.toList());
        System.out.println("Batches of 4              : " + batches);

        // Convert List<String> -> List<Integer> and back
        List<String> raw = Arrays.asList("10", "20", "x", "30");
        List<Integer> parsed = raw.stream().filter(s -> s.matches("\\d+")).map(Integer::parseInt).collect(Collectors.toList());
        System.out.println("Parse numeric strings     : " + raw + " -> " + parsed);
    }
}
