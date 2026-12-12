import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * C03 - Advanced: Sorting objects with Comparable and Comparator.
 *
 *  Comparable<T>  - the class defines its ONE natural order (compareTo).
 *  Comparator<T>  - any number of separate orders, defined outside the class
 *                   (anonymous class, lambda, or Comparator.comparing).
 *
 * @author sandeeprsuthar
 */
public class C03_ComparableComparator {

    static class Student implements Comparable<Student> {
        final int roll; final String name; final String branch; final double marks;

        Student(int roll, String name, String branch, double marks) {
            this.roll = roll; this.name = name; this.branch = branch; this.marks = marks;
        }

        // Natural order: by roll number
        @Override
        public int compareTo(Student other) {
            return Integer.compare(this.roll, other.roll);
        }

        public String getName()   { return name; }
        public String getBranch() { return branch; }
        public double getMarks()  { return marks; }

        @Override
        public String toString() { return roll + ":" + name + "(" + branch + "," + marks + ")"; }
    }

    static void show(String title, List<Student> list) {
        System.out.println(title);
        for (Student s : list) System.out.println("   " + s);
    }

    public static void main(String[] args) {
        List<Student> list = new ArrayList<>();
        list.add(new Student(3, "Karan", "CE", 72));
        list.add(new Student(1, "Rahul", "IT", 85));
        list.add(new Student(4, "Ankit", "CE", 85));
        list.add(new Student(2, "Sneha", "IT", 91));

        // 1) Comparable: natural order
        Collections.sort(list);
        show("1) Comparable - by roll (natural order):", list);

        // 2) Comparator as an anonymous class (pre-Java 8 style)
        Collections.sort(list, new Comparator<Student>() {
            @Override
            public int compare(Student a, Student b) {
                return a.name.compareTo(b.name);
            }
        });
        show("2) Comparator (anonymous class) - by name:", list);

        // 3) Comparator as a lambda
        list.sort((a, b) -> Double.compare(b.marks, a.marks));
        show("3) Lambda - by marks, highest first:", list);

        // 4) Chained comparators: branch, then marks descending, then name
        list.sort(Comparator.comparing(Student::getBranch)
                .thenComparing(Student::getMarks, Comparator.reverseOrder())
                .thenComparing(Student::getName));
        show("4) Chained - branch, then marks desc, then name:", list);
    }
}
