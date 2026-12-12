import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * L03 - Intermediate: Method references (::), a shorter form of some lambdas.
 *
 *  Type                                 Syntax                Lambda equivalent
 *  1. Static method                     Math::abs             x -> Math.abs(x)
 *  2. Instance method of an object      printer::print        x -> printer.print(x)
 *  3. Instance method of any object     String::toUpperCase   s -> s.toUpperCase()
 *     of a type (first arg is the object)
 *  4. Constructor                       ArrayList::new        () -> new ArrayList<>()
 *
 * @author sandeeprsuthar
 */
public class L03_MethodReferences {

    static class Student {
        final String name; final int marks;
        Student(String name)            { this(name, 0); }
        Student(String name, int marks) { this.name = name; this.marks = marks; }
        int getMarks()                  { return marks; }
        public String toString()        { return name + "(" + marks + ")"; }
    }

    static class Printer {
        private final String prefix;
        Printer(String prefix) { this.prefix = prefix; }
        void print(Object o) { System.out.println(prefix + o); }
    }

    static boolean isPrime(int n) {
        if (n < 2) return false;
        for (int i = 2; i * i <= n; i++) if (n % i == 0) return false;
        return true;
    }

    public static void main(String[] args) {
        List<Integer> nums = Arrays.asList(-7, 4, 11, -2, 13, 9);

        // 1) Static method reference
        Function<Integer, Integer> abs = Math::abs;
        System.out.println("1) Static      Math::abs on -7       : " + abs.apply(-7));
        System.out.print("   Static      primes using ::isPrime: ");
        nums.stream().filter(L03_MethodReferences::isPrime).forEach(n -> System.out.print(n + " "));
        System.out.println();

        // 2) Instance method of a particular object
        Printer arrow = new Printer("   -> ");
        System.out.println("2) Bound       printer::print:");
        nums.stream().filter(n -> n > 10).forEach(arrow::print);

        // 3) Instance method of an arbitrary object of a type
        Function<String, String> upper = String::toUpperCase;
        BiFunction<String, String, Boolean> startsWith = String::startsWith;
        System.out.println("3) Unbound     String::toUpperCase  : " + upper.apply("lambda"));
        System.out.println("   Unbound     String::startsWith   : " + startsWith.apply("Generics", "Gen"));

        // 4) Constructor references
        Supplier<List<String>> listMaker = ArrayList::new;
        Function<String, Student> oneArg = Student::new;
        BiFunction<String, Integer, Student> twoArgs = Student::new;
        Function<Integer, int[]> arrayMaker = int[]::new;

        List<String> list = listMaker.get();
        list.add("created by ArrayList::new");
        System.out.println("4) Constructor ArrayList::new       : " + list);
        System.out.println("   Constructor Student::new (1 arg) : " + oneArg.apply("Amit"));
        System.out.println("   Constructor Student::new (2 args): " + twoArgs.apply("Neha", 88));
        System.out.println("   Array       int[]::new           : length " + arrayMaker.apply(5).length);

        // Common real use: map names to objects, then sort by a getter
        List<Student> students = new ArrayList<>();
        for (String n : Arrays.asList("Ravi", "Pooja", "Karan")) students.add(twoArgs.apply(n, n.length() * 17));
        students.sort(java.util.Comparator.comparing(Student::getMarks));
        System.out.println("\nSorted with Comparator.comparing(Student::getMarks): " + students);
    }
}
