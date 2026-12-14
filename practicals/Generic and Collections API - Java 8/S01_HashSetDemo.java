import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * S01 - Basic: HashSet, and why equals() and hashCode() matter.
 *
 * A Set stores UNIQUE elements. HashSet uses hashing: no order is kept,
 * add/contains/remove are O(1) on average, and one null is allowed.
 *
 * To decide whether two objects are duplicates, HashSet calls hashCode()
 * first, then equals(). A custom class MUST override both.
 *
 * @author sandeeprsuthar
 */
public class S01_HashSetDemo {

    // Without equals/hashCode: two "same" students are treated as different
    static class StudentNoEquals {
        final int roll; final String name;
        StudentNoEquals(int roll, String name) { this.roll = roll; this.name = name; }
        public String toString() { return roll + ":" + name; }
    }

    // With equals/hashCode based on roll number
    static class Student {
        final int roll; final String name;
        Student(int roll, String name) { this.roll = roll; this.name = name; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Student)) return false;
            return roll == ((Student) o).roll;
        }

        @Override
        public int hashCode() { return Objects.hash(roll); }

        public String toString() { return roll + ":" + name; }
    }

    public static void main(String[] args) {
        Set<String> langs = new HashSet<>();
        System.out.println("add Java   -> " + langs.add("Java"));
        System.out.println("add Python -> " + langs.add("Python"));
        System.out.println("add Java   -> " + langs.add("Java") + "  (duplicate rejected)");
        langs.add(null);
        langs.add("C");
        System.out.println("Set        : " + langs + "  (order not guaranteed)");
        System.out.println("contains C : " + langs.contains("C"));
        langs.remove(null);
        System.out.println("size       : " + langs.size());

        // Remove duplicates from an array
        int[] marks = {70, 85, 70, 90, 85, 60};
        Set<Integer> unique = new HashSet<>();
        for (int m : marks) unique.add(m);
        System.out.println("\nUnique marks from [70,85,70,90,85,60]: " + unique);

        // Find the first repeated word
        String sentence = "java is fun and java is powerful";
        Set<String> seen = new HashSet<>();
        for (String w : sentence.split(" ")) {
            if (!seen.add(w)) {                   // add() returns false if already present
                System.out.println("First repeated word: " + w);
                break;
            }
        }

        // The equals/hashCode lesson
        Set<StudentNoEquals> bad = new HashSet<>();
        bad.add(new StudentNoEquals(1, "Rahul"));
        bad.add(new StudentNoEquals(1, "Rahul"));
        System.out.println("\nWithout equals/hashCode: " + bad + " size=" + bad.size() + "  <- duplicate kept!");

        Set<Student> good = new HashSet<>();
        good.add(new Student(1, "Rahul"));
        good.add(new Student(1, "Rahul"));
        System.out.println("With equals/hashCode   : " + good + " size=" + good.size() + "  <- duplicate rejected");
    }
}
