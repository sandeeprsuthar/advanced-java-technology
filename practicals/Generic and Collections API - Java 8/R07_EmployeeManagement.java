import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * R07 - Real world: HR / employee management reports.
 *
 * Shows the same reports two ways:
 *   - classic loops with Map.computeIfAbsent / merge
 *   - Java 8 Streams with Collectors.groupingBy
 * plus a GENERIC filter method that works with any Predicate<T>.
 *
 * @author sandeeprsuthar
 */
public class R07_EmployeeManagement {

    static class Employee {
        final int id; final String name, dept, city; final double salary; final int experience;
        Employee(int id, String name, String dept, String city, double salary, int experience) {
            this.id = id; this.name = name; this.dept = dept; this.city = city;
            this.salary = salary; this.experience = experience;
        }
        String getDept()     { return dept; }
        String getCity()     { return city; }
        String getName()     { return name; }
        double getSalary()   { return salary; }
        public String toString() { return name + "(" + dept + ", " + (int) salary + ")"; }
    }

    // Generic utility: filter any list with any condition
    static <T> List<T> filter(List<T> list, Predicate<? super T> condition) {
        List<T> result = new ArrayList<>();
        for (T item : list) if (condition.test(item)) result.add(item);
        return result;
    }

    public static void main(String[] args) {
        List<Employee> emps = Arrays.asList(
                new Employee(1, "Amit",   "IT",      "Ahmedabad", 85000, 6),
                new Employee(2, "Neha",   "HR",      "Surat",     52000, 3),
                new Employee(3, "Ravi",   "IT",      "Pune",      120000, 10),
                new Employee(4, "Pooja",  "Finance", "Ahmedabad", 67000, 4),
                new Employee(5, "Karan",  "IT",      "Surat",     45000, 1),
                new Employee(6, "Sneha",  "Finance", "Pune",      98000, 8),
                new Employee(7, "Vikram", "HR",      "Ahmedabad", 61000, 5));

        // 1) Department-wise employees (classic loop)
        Map<String, List<Employee>> byDept = new TreeMap<>();
        for (Employee e : emps) byDept.computeIfAbsent(e.dept, k -> new ArrayList<>()).add(e);
        System.out.println("1) Employees by department:");
        byDept.forEach((d, list) -> System.out.println("   " + d + " -> " + list));

        // 2) Department-wise salary statistics (streams)
        Map<String, DoubleSummaryStatistics> stats = emps.stream()
                .collect(Collectors.groupingBy(Employee::getDept, TreeMap::new,
                        Collectors.summarizingDouble(Employee::getSalary)));
        System.out.println("\n2) Salary report:");
        System.out.printf("   %-8s %5s %10s %10s %10s%n", "Dept", "Count", "Average", "Max", "Total");
        stats.forEach((d, s) -> System.out.printf("   %-8s %5d %10.0f %10.0f %10.0f%n",
                d, s.getCount(), s.getAverage(), s.getMax(), s.getSum()));

        // 3) Highest paid in each department
        Map<String, Optional<Employee>> topPaid = emps.stream()
                .collect(Collectors.groupingBy(Employee::getDept, TreeMap::new,
                        Collectors.maxBy(Comparator.comparingDouble(Employee::getSalary))));
        System.out.println("\n3) Highest paid per department: ");
        topPaid.forEach((d, e) -> System.out.println("   " + d + " -> " + e.get()));

        // 4) Count by city
        Map<String, Long> byCity = emps.stream()
                .collect(Collectors.groupingBy(Employee::getCity, TreeMap::new, Collectors.counting()));
        System.out.println("\n4) Head count by city: " + byCity);

        // 5) Generic filter with different conditions
        System.out.println("\n5) Generic filter<T>:");
        System.out.println("   Salary > 80,000          : " + filter(emps, e -> e.salary > 80000));
        System.out.println("   IT with 5+ years         : " + filter(emps, e -> e.dept.equals("IT") && e.experience >= 5));
        System.out.println("   Same method on Strings   : " + filter(Arrays.asList("Java", "Go", "Kotlin"), s -> s.length() > 2));

        // 6) Annual increment: 10% for 5+ years, else 5%, sorted by new salary
        System.out.println("\n6) Increment plan (sorted by new salary):");
        emps.stream()
            .sorted(Comparator.comparingDouble((Employee e) -> e.salary * (e.experience >= 5 ? 1.10 : 1.05)).reversed())
            .forEach(e -> System.out.printf("   %-7s %8.0f -> %8.0f%n",
                    e.name, e.salary, e.salary * (e.experience >= 5 ? 1.10 : 1.05)));
    }
}
