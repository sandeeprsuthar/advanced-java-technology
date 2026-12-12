import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * R03 - Real world: College placement portal.
 *
 * Each company sets eligibility rules (CGPA, backlogs, branches, skills).
 * The rules are turned into Predicates and combined, then every student
 * is checked against every company. Streams build the shortlists and the
 * placement report.
 *
 * @author sandeeprsuthar
 */
public class R03_PlacementPortal {

    static class Student {
        final String name, branch; final double cgpa; final int backlogs; final List<String> skills;
        Student(String name, String branch, double cgpa, int backlogs, String... skills) {
            this.name = name; this.branch = branch; this.cgpa = cgpa; this.backlogs = backlogs; this.skills = Arrays.asList(skills);
        }
        public String toString() { return name; }
    }

    static class Company {
        final String name; final double minCgpa; final int maxBacklogs; final List<String> branches; final String requiredSkill; final double packageLpa;
        Company(String name, double minCgpa, int maxBacklogs, List<String> branches, String requiredSkill, double packageLpa) {
            this.name = name; this.minCgpa = minCgpa; this.maxBacklogs = maxBacklogs; this.branches = branches;
            this.requiredSkill = requiredSkill; this.packageLpa = packageLpa;
        }

        // Build this company's eligibility rule from small predicates
        Predicate<Student> eligibility() {
            Predicate<Student> cgpa = s -> s.cgpa >= minCgpa;
            Predicate<Student> backlogs = s -> s.backlogs <= maxBacklogs;
            Predicate<Student> branch = s -> branches.contains(s.branch);
            Predicate<Student> skill = s -> requiredSkill == null || s.skills.contains(requiredSkill);
            return cgpa.and(backlogs).and(branch).and(skill);
        }
    }

    public static void main(String[] args) {
        List<Student> students = Arrays.asList(
                new Student("Rahul", "CE", 8.6, 0, "Java", "SQL", "Spring"),
                new Student("Priya", "IT", 9.2, 0, "Python", "ML", "SQL"),
                new Student("Karan", "CE", 6.8, 1, "Java", "HTML"),
                new Student("Sneha", "EC", 7.9, 0, "C", "Embedded"),
                new Student("Vikram", "IT", 7.4, 0, "Java", "React"),
                new Student("Isha", "ME", 8.1, 0, "AutoCAD"),
                new Student("Arjun", "CE", 5.9, 3, "Java"));

        List<Company> companies = Arrays.asList(
                new Company("TCS", 6.0, 1, Arrays.asList("CE", "IT", "EC", "ME"), null, 3.6),
                new Company("Infosys", 7.0, 0, Arrays.asList("CE", "IT"), "Java", 4.5),
                new Company("Google", 8.5, 0, Arrays.asList("CE", "IT"), null, 32.0),
                new Company("Bosch", 7.5, 0, Arrays.asList("EC", "ME"), null, 6.5));

        System.out.println("Shortlists:");
        for (Company c : companies) {
            List<Student> list = students.stream().filter(c.eligibility())
                    .sorted(Comparator.comparingDouble((Student s) -> s.cgpa).reversed()).collect(Collectors.toList());
            System.out.printf("  %-8s (Rs.%.1f LPA) -> %s%n", c.name, c.packageLpa, list);
        }

        // Each student: which companies can they apply to? Best offer they are eligible for
        System.out.println("\nEligibility per student:");
        for (Student s : students) {
            List<Company> eligible = companies.stream().filter(c -> c.eligibility().test(s)).collect(Collectors.toList());
            String best = eligible.stream().max(Comparator.comparingDouble(c -> c.packageLpa))
                    .map(c -> c.name + " Rs." + c.packageLpa + " LPA").orElse("not eligible anywhere");
            System.out.printf("  %-7s %d compan%s, best: %s%n", s.name, eligible.size(), eligible.size() == 1 ? "y" : "ies", best);
        }

        // Students not eligible anywhere -> training list
        System.out.println("\nNeeds training (no eligibility): " + students.stream()
                .filter(s -> companies.stream().noneMatch(c -> c.eligibility().test(s))).collect(Collectors.toList()));

        // Branch-wise eligible percentage
        Map<String, Double> branchPct = students.stream().collect(Collectors.groupingBy(s -> s.branch, TreeMap::new,
                Collectors.averagingInt(s -> companies.stream().anyMatch(c -> c.eligibility().test(s)) ? 100 : 0)));
        System.out.println("Branch-wise eligible %           : " + branchPct);

        System.out.println("Most common skill                : " + students.stream()
                .flatMap(s -> s.skills.stream())
                .collect(Collectors.groupingBy(sk -> sk, Collectors.counting()))
                .entrySet().stream().max(Map.Entry.<String, Long>comparingByValue().thenComparing(Map.Entry.comparingByKey()))
                .map(Map.Entry::getKey).orElse("-"));
    }
}
