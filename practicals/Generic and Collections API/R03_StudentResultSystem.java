import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * R03 - Real world: University result processing.
 *
 *   List<Student>                   all students
 *   Map<String, Integer>            subject -> marks for each student
 *   TreeMap<String, List<Student>>  students grouped by branch (sorted)
 *   TreeMap<String, Integer>        grade distribution
 *   Comparator chain                merit list: SPI desc, then name
 *
 * Calculates percentage, grade, pass/fail (35 in every subject),
 * overall rank, branch toppers and subject averages.
 *
 * @author sandeeprsuthar
 */
public class R03_StudentResultSystem {

    static class Student {
        final int roll; final String name, branch;
        final Map<String, Integer> marks = new LinkedHashMap<>();

        Student(int roll, String name, String branch, int ajt, int dbms, int os, int cn) {
            this.roll = roll; this.name = name; this.branch = branch;
            marks.put("AJT", ajt); marks.put("DBMS", dbms); marks.put("OS", os); marks.put("CN", cn);
        }

        double percentage() {
            int total = 0;
            for (int m : marks.values()) total += m;
            return total / (double) marks.size();
        }

        boolean passed() {
            for (int m : marks.values()) if (m < 35) return false;
            return true;
        }

        String grade() {
            if (!passed()) return "FF";
            double p = percentage();
            return p >= 85 ? "AA" : p >= 75 ? "AB" : p >= 65 ? "BB" : p >= 55 ? "BC" : p >= 45 ? "CC" : "CD";
        }

        String getName() { return name; }
    }

    public static void main(String[] args) {
        List<Student> students = new ArrayList<>();
        students.add(new Student(1, "Rahul",  "CE", 78, 82, 69, 74));
        students.add(new Student(2, "Priya",  "IT", 91, 88, 94, 86));
        students.add(new Student(3, "Karan",  "CE", 45, 30, 52, 48));
        students.add(new Student(4, "Sneha",  "IT", 85, 79, 88, 90));
        students.add(new Student(5, "Vikram", "CE", 92, 87, 85, 89));
        students.add(new Student(6, "Isha",   "EC", 66, 71, 58, 63));
        students.add(new Student(7, "Arjun",  "EC", 55, 49, 61, 38));

        // Merit list
        List<Student> merit = new ArrayList<>(students);
        merit.sort(Comparator.comparingDouble(Student::percentage).reversed().thenComparing(Student::getName));

        System.out.println("=============== MERIT LIST ===============");
        System.out.printf("%-4s %-5s %-8s %-6s %6s  %-5s %s%n", "Rank", "Roll", "Name", "Branch", "%", "Grade", "Result");
        int rank = 1;
        for (Student s : merit) {
            System.out.printf("%-4s %-5d %-8s %-6s %6.2f  %-5s %s%n",
                    s.passed() ? String.valueOf(rank++) : "-", s.roll, s.name, s.branch,
                    s.percentage(), s.grade(), s.passed() ? "PASS" : "FAIL");
        }

        // Group by branch and find each branch topper
        Map<String, List<Student>> byBranch = new TreeMap<>();
        for (Student s : students) byBranch.computeIfAbsent(s.branch, k -> new ArrayList<>()).add(s);

        System.out.println("\nBranch-wise toppers:");
        for (Map.Entry<String, List<Student>> e : byBranch.entrySet()) {
            Student top = e.getValue().stream().max(Comparator.comparingDouble(Student::percentage)).get();
            System.out.printf("  %-3s %d students, topper %s (%.2f%%)%n",
                    e.getKey(), e.getValue().size(), top.name, top.percentage());
        }

        // Grade distribution
        Map<String, Integer> gradeCount = new TreeMap<>();
        for (Student s : students) gradeCount.merge(s.grade(), 1, Integer::sum);
        System.out.println("\nGrade distribution: " + gradeCount);

        // Subject-wise average and pass percentage
        System.out.println("\nSubject analysis:");
        for (String subject : students.get(0).marks.keySet()) {
            int sum = 0, pass = 0;
            for (Student s : students) {
                int m = s.marks.get(subject);
                sum += m;
                if (m >= 35) pass++;
            }
            System.out.printf("  %-5s average %.1f, pass %d/%d%n", subject, sum / (double) students.size(), pass, students.size());
        }
    }
}
