import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;
import java.util.TreeSet;

/**
 * S03 - Advanced: Mathematical set operations, and EnumSet.
 *
 *  Union         A U B   addAll()
 *  Intersection  A n B   retainAll()
 *  Difference    A - B   removeAll()
 *  Subset        A c B   containsAll()
 *
 * Always work on a COPY, because these methods change the set they are called on.
 *
 * @author sandeeprsuthar
 */
public class S03_SetOperations {

    enum Day { MON, TUE, WED, THU, FRI, SAT, SUN }

    public static void main(String[] args) {
        Set<String> javaStudents   = new TreeSet<>(Arrays.asList("Amit", "Neha", "Ravi", "Pooja"));
        Set<String> pythonStudents = new TreeSet<>(Arrays.asList("Neha", "Karan", "Pooja", "Isha"));
        System.out.println("Java   (A): " + javaStudents);
        System.out.println("Python (B): " + pythonStudents);

        Set<String> union = new TreeSet<>(javaStudents);
        union.addAll(pythonStudents);
        System.out.println("\nUnion A U B        : " + union + "  (in any course)");

        Set<String> both = new TreeSet<>(javaStudents);
        both.retainAll(pythonStudents);
        System.out.println("Intersection A n B : " + both + "  (in both courses)");

        Set<String> onlyJava = new TreeSet<>(javaStudents);
        onlyJava.removeAll(pythonStudents);
        System.out.println("Difference A - B   : " + onlyJava + "  (only Java)");

        Set<String> symmetric = new TreeSet<>(union);
        symmetric.removeAll(both);
        System.out.println("Symmetric diff     : " + symmetric + "  (exactly one course)");

        Set<String> small = new TreeSet<>(Arrays.asList("Neha", "Pooja"));
        System.out.println("Is " + small + " a subset of A? " + javaStudents.containsAll(small));

        // EnumSet: a very fast Set for enum values (stored as bits)
        Set<Day> weekend = EnumSet.of(Day.SAT, Day.SUN);
        Set<Day> weekdays = EnumSet.complementOf(EnumSet.copyOf(weekend));
        Set<Day> midWeek = EnumSet.range(Day.TUE, Day.THU);
        System.out.println("\nEnumSet weekend  : " + weekend);
        System.out.println("EnumSet weekdays : " + weekdays + "  (complementOf weekend)");
        System.out.println("EnumSet range    : " + midWeek);
        System.out.println("All days         : " + EnumSet.allOf(Day.class));
    }
}
