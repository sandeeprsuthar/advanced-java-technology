import java.util.Arrays;
import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * S07 - Advanced: The Collectors class.
 *
 *  toList, toSet, toCollection, toMap, joining
 *  counting, summingInt, averagingDouble, summarizingDouble
 *  minBy, maxBy
 *  groupingBy(classifier [, mapFactory] [, downstream])
 *  partitioningBy(predicate [, downstream])   -> Map<Boolean, ...>
 *  mapping(fn, downstream), reducing, collectingAndThen
 *
 * @author sandeeprsuthar
 */
public class S07_Collectors {

    static class Emp {
        final String name, dept, gender; final double salary; final int age;
        Emp(String name, String dept, String gender, double salary, int age) {
            this.name = name; this.dept = dept; this.gender = gender; this.salary = salary; this.age = age;
        }
        String getName() { return name; }
        String getDept() { return dept; }
        String getGender() { return gender; }
        double getSalary() { return salary; }
        int getAge() { return age; }
        public String toString() { return name; }
    }

    public static void main(String[] args) {
        List<Emp> emps = Arrays.asList(
                new Emp("Amit", "IT", "M", 85000, 29),
                new Emp("Neha", "HR", "F", 52000, 34),
                new Emp("Ravi", "IT", "M", 120000, 41),
                new Emp("Pooja", "Finance", "F", 67000, 26),
                new Emp("Karan", "IT", "M", 45000, 23),
                new Emp("Sneha", "Finance", "F", 98000, 38),
                new Emp("Isha", "HR", "F", 61000, 31));

        // Simple collectors
        System.out.println("joining                 : " + emps.stream().map(Emp::getName).collect(Collectors.joining(", ", "{", "}")));
        System.out.println("counting                : " + emps.stream().collect(Collectors.counting()));
        System.out.println("summingDouble (payroll) : " + emps.stream().collect(Collectors.summingDouble(Emp::getSalary)));
        System.out.println("averagingInt (age)      : " + emps.stream().collect(Collectors.averagingInt(Emp::getAge)));
        DoubleSummaryStatistics st = emps.stream().collect(Collectors.summarizingDouble(Emp::getSalary));
        System.out.printf("summarizing salary      : min=%.0f max=%.0f avg=%.0f count=%d%n", st.getMin(), st.getMax(), st.getAverage(), st.getCount());
        Optional<Emp> oldest = emps.stream().collect(Collectors.maxBy(Comparator.comparingInt(Emp::getAge)));
        System.out.println("maxBy (oldest)          : " + oldest.get());

        // groupingBy variations
        System.out.println("\ngroupingBy dept                    : " + emps.stream()
                .collect(Collectors.groupingBy(Emp::getDept, TreeMap::new, Collectors.toList())));
        System.out.println("groupingBy dept, counting          : " + emps.stream()
                .collect(Collectors.groupingBy(Emp::getDept, TreeMap::new, Collectors.counting())));
        System.out.println("groupingBy dept, average salary    : " + emps.stream()
                .collect(Collectors.groupingBy(Emp::getDept, TreeMap::new, Collectors.averagingDouble(Emp::getSalary))));
        System.out.println("groupingBy dept, mapping names     : " + emps.stream()
                .collect(Collectors.groupingBy(Emp::getDept, TreeMap::new,
                        Collectors.mapping(Emp::getName, Collectors.joining("/")))));
        System.out.println("groupingBy dept, top earner        : " + emps.stream()
                .collect(Collectors.groupingBy(Emp::getDept, TreeMap::new,
                        Collectors.collectingAndThen(Collectors.maxBy(Comparator.comparingDouble(Emp::getSalary)),
                                o -> o.get().name))));

        // Multi-level grouping: dept -> gender -> count
        Map<String, Map<String, Long>> multi = emps.stream()
                .collect(Collectors.groupingBy(Emp::getDept, TreeMap::new,
                        Collectors.groupingBy(Emp::getGender, TreeMap::new, Collectors.counting())));
        System.out.println("multi-level dept -> gender -> count: " + multi);

        // Group by a calculated value: age band
        System.out.println("groupingBy age band                : " + emps.stream()
                .collect(Collectors.groupingBy(e -> (e.age / 10 * 10) + "s", TreeMap::new,
                        Collectors.mapping(Emp::getName, Collectors.toList()))));

        // partitioningBy: always two groups, true and false
        Map<Boolean, List<Emp>> highPaid = emps.stream()
                .collect(Collectors.partitioningBy(e -> e.salary >= 80000));
        System.out.println("\npartitioningBy salary >= 80000     : " + highPaid);
        System.out.println("partitioningBy age < 30, counting  : " + emps.stream()
                .collect(Collectors.partitioningBy(e -> e.age < 30, Collectors.counting())));

        // collectingAndThen: make the result read-only
        List<String> readOnly = emps.stream().map(Emp::getName)
                .collect(Collectors.collectingAndThen(Collectors.toList(), java.util.Collections::unmodifiableList));
        try { readOnly.add("X"); }
        catch (UnsupportedOperationException e) { System.out.println("\ncollectingAndThen(unmodifiable)    : add() blocked"); }

        // reducing: total salary per dept without summingDouble
        System.out.println("groupingBy dept, reducing salaries : " + emps.stream()
                .collect(Collectors.groupingBy(Emp::getDept, TreeMap::new,
                        Collectors.reducing(0.0, Emp::getSalary, Double::sum))));

        Set<String> depts = emps.stream().map(Emp::getDept).collect(Collectors.toCollection(java.util.TreeSet::new));
        System.out.println("toCollection(TreeSet) depts        : " + depts);
    }
}
