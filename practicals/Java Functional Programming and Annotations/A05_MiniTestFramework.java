import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * A05 - Advanced (real world): A mini JUnit built with annotations.
 *
 *  @Test(expected = X.class)  marks a test; optionally expects an exception
 *  @BeforeEach                runs before every test
 *  @Disabled("reason")        skips a test
 *  @DisplayName("...")        a readable name in the report
 *
 * The runner finds annotated methods with reflection, creates a fresh
 * object for each test, runs it, and prints a report - which is exactly
 * how JUnit works inside.
 *
 * @author sandeeprsuthar
 */
public class A05_MiniTestFramework {

    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.METHOD)
    @interface Test { Class<? extends Throwable> expected() default None.class; }
    static class None extends Throwable { private static final long serialVersionUID = 1L; }

    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.METHOD) @interface BeforeEach { }
    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.METHOD) @interface Disabled { String value(); }
    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.METHOD) @interface DisplayName { String value(); }

    static void assertEquals(Object expected, Object actual) {
        if (!expected.equals(actual)) throw new AssertionError("expected <" + expected + "> but was <" + actual + ">");
    }

    // ---------- Code under test ----------
    static class Calculator {
        int add(int a, int b)    { return a + b; }
        int divide(int a, int b) { return a / b; }
        int percent(int part, int total) { return part * 100 / total; }
    }

    // ---------- Test class written by the user ----------
    public static class CalculatorTest {
        Calculator calc;

        @BeforeEach public void setUp() { calc = new Calculator(); }

        @Test @DisplayName("2 + 3 = 5")
        public void addition() { assertEquals(5, calc.add(2, 3)); }

        @Test @DisplayName("negative numbers")
        public void negativeAdd() { assertEquals(-7, calc.add(-3, -4)); }

        @Test(expected = ArithmeticException.class) @DisplayName("divide by zero throws")
        public void divideByZero() { calc.divide(5, 0); }

        @Test @DisplayName("percentage rounding (has a bug)")
        public void percentage() { assertEquals(33, calc.percent(1, 3)); assertEquals(67, calc.percent(2, 3)); }

        @Test @Disabled("feature not ready") @DisplayName("square root")
        public void squareRoot() { throw new UnsupportedOperationException(); }
    }

    // ---------- The runner ----------
    static void run(Class<?> testClass) throws Exception {
        List<Method> methods = Arrays.stream(testClass.getDeclaredMethods())
                .sorted(Comparator.comparing(Method::getName)).collect(Collectors.toList());
        List<Method> before = methods.stream().filter(m -> m.isAnnotationPresent(BeforeEach.class)).collect(Collectors.toList());
        int passed = 0, failed = 0, skipped = 0;

        System.out.println("Running " + testClass.getSimpleName());
        for (Method m : methods) {
            Test test = m.getAnnotation(Test.class);
            if (test == null) continue;
            String name = m.isAnnotationPresent(DisplayName.class) ? m.getAnnotation(DisplayName.class).value() : m.getName();

            if (m.isAnnotationPresent(Disabled.class)) {
                skipped++;
                System.out.println("  SKIP  " + name + "  (" + m.getAnnotation(Disabled.class).value() + ")");
                continue;
            }
            Object instance = testClass.getDeclaredConstructor().newInstance();   // fresh object per test
            for (Method b : before) b.invoke(instance);
            try {
                m.invoke(instance);
                if (test.expected() != None.class) {
                    failed++;
                    System.out.println("  FAIL  " + name + "  (expected " + test.expected().getSimpleName() + ")");
                } else {
                    passed++;
                    System.out.println("  PASS  " + name);
                }
            } catch (InvocationTargetException e) {
                Throwable cause = e.getCause();
                if (test.expected().isInstance(cause)) {
                    passed++;
                    System.out.println("  PASS  " + name);
                } else {
                    failed++;
                    System.out.println("  FAIL  " + name + "  -> " + cause.getMessage());
                }
            }
        }
        System.out.println("Result: " + passed + " passed, " + failed + " failed, " + skipped + " skipped");
    }

    public static void main(String[] args) throws Exception {
        run(CalculatorTest.class);
    }
}
