import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * A01 - Basic: Built-in Java annotations.
 *
 * An annotation is metadata (extra information) attached to code with @.
 * It does not change what the code does by itself; the compiler, tools or
 * frameworks read it and act on it.
 *
 *  @Override            compiler checks that the method really overrides one
 *  @Deprecated          marks old API; the compiler warns anyone who uses it
 *  @SuppressWarnings    tells the compiler to hide specific warnings
 *  @FunctionalInterface compiler checks there is exactly one abstract method
 *  @SafeVarargs         promises a generic varargs method is type-safe
 *
 * @author sandeeprsuthar
 */
public class A01_BuiltInAnnotations {

    static class Shape {
        double area() { return 0; }

        /** @deprecated use {@link #area()} instead. Kept so old code still compiles. */
        @Deprecated
        double getArea() { return area(); }
    }

    static class Circle extends Shape {
        final double r;
        Circle(double r) { this.r = r; }

        @Override                     // if we misspell it as "aera()", compilation fails
        double area() { return Math.PI * r * r; }

        // @Override
        // double aera() { ... }      // COMPILE error: method does not override anything
    }

    @FunctionalInterface
    interface Converter {
        double convert(double value);
        // double other(double v);    // COMPILE error: not a functional interface any more
    }

    @SafeVarargs
    static <T> List<T> listOf(T... items) {     // without @SafeVarargs: "possible heap pollution" warning
        return new ArrayList<>(Arrays.asList(items));
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    static List legacyList() {                  // warnings for raw types are hidden here
        List list = new ArrayList();
        list.add("old style");
        return list;
    }

    @SuppressWarnings("deprecation")
    public static void main(String[] args) {
        Shape c = new Circle(2);
        System.out.printf("@Override          : circle area = %.2f%n", c.area());
        System.out.printf("@Deprecated        : getArea() still works = %.2f (but the compiler warns)%n", c.getArea());

        Converter cToF = celsius -> celsius * 9 / 5 + 32;
        System.out.println("@FunctionalInterface: 37C = " + cToF.convert(37) + "F");

        System.out.println("@SafeVarargs       : " + listOf("AJT", "DBMS", "OS"));
        System.out.println("@SuppressWarnings  : " + legacyList());

        // Annotations are visible at run time only if their retention is RUNTIME
        try {
            boolean deprecated = Shape.class.getDeclaredMethod("getArea").isAnnotationPresent(Deprecated.class);
            boolean override = Circle.class.getDeclaredMethod("area").isAnnotationPresent(Override.class);
            System.out.println("\nRead with reflection:");
            System.out.println("  getArea() has @Deprecated? " + deprecated + "  (RUNTIME retention)");
            System.out.println("  area() has @Override?      " + override + " (SOURCE retention, gone after compiling)");
        } catch (NoSuchMethodException e) {
            e.printStackTrace();
        }
    }
}
