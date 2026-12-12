import java.util.Arrays;
import java.util.List;

/**
 * DP03 - Intermediate: L of SOLID - Liskov Substitution Principle (LSP).
 *
 * "Objects of a subclass must be usable wherever the parent class is
 *  expected, without breaking the program."
 *
 * Classic violation 1: Square extends Rectangle. Setting the width of a
 * Square also changes its height, so code written for Rectangle breaks.
 *
 * Classic violation 2: Penguin extends Bird, but Bird has fly(). Penguin
 * has to throw an exception - callers that expect any Bird to fly crash.
 *
 * Fix: model the real abilities with separate types.
 *
 * @author sandeeprsuthar
 */
public class DP03_LiskovSubstitution {

    // ===================== Violation 1 =====================
    static class Rectangle {
        protected int width, height;
        void setWidth(int w)  { width = w; }
        void setHeight(int h) { height = h; }
        int area() { return width * height; }
    }

    static class Square extends Rectangle {
        @Override void setWidth(int w)  { width = w; height = w; }
        @Override void setHeight(int h) { width = h; height = h; }
    }

    // Written for Rectangle: expects area 5 x 4 = 20
    static void resizeAndCheck(Rectangle r) {
        r.setWidth(5);
        r.setHeight(4);
        System.out.println("  " + r.getClass().getSimpleName() + ": expected area 20, got " + r.area()
                + (r.area() == 20 ? "  OK" : "  <- LSP broken!"));
    }

    // ===================== Violation 2 =====================
    static class Bird {
        void fly() { System.out.println("  flying"); }
    }

    static class Penguin extends Bird {
        @Override void fly() { throw new UnsupportedOperationException("Penguins cannot fly"); }
    }

    // ===================== Fix: abilities as separate types =====================
    interface Shape { int area(); }
    static class Rect implements Shape { final int w, h; Rect(int w, int h) { this.w = w; this.h = h; } public int area() { return w * h; } }
    static class Sq implements Shape { final int s; Sq(int s) { this.s = s; } public int area() { return s * s; } }

    interface Animal   { String name(); }
    interface Flyer    { String fly(); }
    interface Swimmer  { String swim(); }

    static class Sparrow implements Animal, Flyer {
        public String name() { return "Sparrow"; }
        public String fly()  { return "Sparrow flies"; }
    }

    static class GoodPenguin implements Animal, Swimmer {
        public String name() { return "Penguin"; }
        public String swim() { return "Penguin swims"; }
    }

    static class Duck implements Animal, Flyer, Swimmer {
        public String name() { return "Duck"; }
        public String fly()  { return "Duck flies"; }
        public String swim() { return "Duck swims"; }
    }

    public static void main(String[] args) {
        System.out.println("Violation 1 - Square extends Rectangle:");
        resizeAndCheck(new Rectangle());
        resizeAndCheck(new Square());

        System.out.println("\nViolation 2 - Penguin extends Bird:");
        for (Bird b : Arrays.asList(new Bird(), new Penguin())) {
            try { b.fly(); }
            catch (UnsupportedOperationException e) { System.out.println("  CRASH: " + e.getMessage()); }
        }

        System.out.println("\nFixed design:");
        List<Shape> shapes = Arrays.asList(new Rect(5, 4), new Sq(4));
        shapes.forEach(s -> System.out.println("  " + s.getClass().getSimpleName() + " area = " + s.area()));

        List<Flyer> flyers = Arrays.asList(new Sparrow(), new Duck());          // only things that CAN fly
        List<Swimmer> swimmers = Arrays.asList(new GoodPenguin(), new Duck());  // only things that CAN swim
        flyers.forEach(f -> System.out.println("  " + f.fly()));
        swimmers.forEach(s -> System.out.println("  " + s.swim()));
        System.out.println("  No subclass throws, every substitution is safe.");
    }
}
