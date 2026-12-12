/**
 * L01 - Basic: Lambda expression syntax.
 *
 *   (parameters) -> expression
 *   (parameters) -> { statements; return value; }
 *
 * A lambda is a short way to write an object of a functional interface
 * (an interface with one abstract method). The compiler works out the
 * parameter types from the interface, so they are usually left out.
 *
 * @author sandeeprsuthar
 */
public class L01_LambdaSyntax {

    @FunctionalInterface interface Greeter       { void greet(); }
    @FunctionalInterface interface Square        { int of(int n); }
    @FunctionalInterface interface Adder         { int add(int a, int b); }
    @FunctionalInterface interface Grader        { String grade(double marks); }
    @FunctionalInterface interface StringJoiner3 { String join(String a, String b, String c); }

    public static void main(String[] args) {
        // 1) No parameters
        Greeter hello = () -> System.out.println("1) Hello from a lambda with no parameters");
        hello.greet();

        // 2) One parameter: brackets are optional
        Square sq1 = (int n) -> n * n;        // with type
        Square sq2 = (n) -> n * n;            // type inferred
        Square sq3 = n -> n * n;              // no brackets
        System.out.println("2) Square of 7: " + sq1.of(7) + ", " + sq2.of(7) + ", " + sq3.of(7));

        // 3) Two parameters
        Adder add = (a, b) -> a + b;
        System.out.println("3) 15 + 27 = " + add.add(15, 27));

        // 4) Block body with several statements and return
        Grader grader = marks -> {
            if (marks >= 85) return "AA";
            if (marks >= 70) return "BB";
            if (marks >= 50) return "CC";
            return "FF";
        };
        System.out.println("4) Grades: 91 -> " + grader.grade(91) + ", 74 -> " + grader.grade(74)
                + ", 38 -> " + grader.grade(38));

        // 5) Three parameters
        StringJoiner3 j = (a, b, c) -> a + "-" + b + "-" + c;
        System.out.println("5) " + j.join("2026", "12", "12"));

        // 6) A lambda stored in a variable can be passed to a method
        System.out.println("6) calculate(10, 4, (a, b) -> a * b) = " + calculate(10, 4, (a, b) -> a * b));
        System.out.println("   calculate(10, 4, (a, b) -> a - b) = " + calculate(10, 4, (a, b) -> a - b));

        // 7) Runnable is also a functional interface: lambdas make threads short
        Thread t = new Thread(() -> System.out.println("7) Running in thread: " + Thread.currentThread().getName()), "worker-1");
        t.start();
        try { t.join(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    static int calculate(int a, int b, Adder operation) {
        return operation.add(a, b);
    }
}
