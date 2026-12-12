/**
 * D01 - Basic: Default and static methods in interfaces (Java 8).
 *
 *  default method - has a body inside the interface. Implementing classes
 *                   get it for free and MAY override it.
 *  static method  - belongs to the interface itself, called as
 *                   InterfaceName.method(), not inherited by classes.
 *
 * Why? Java 8 needed to add methods like forEach() and stream() to the
 * existing Collection interfaces without breaking every class that
 * already implemented them.
 *
 * @author sandeeprsuthar
 */
public class D01_DefaultMethods {

    interface Vehicle {
        String name();                                     // abstract: must implement
        int wheels();

        default void start() {                             // default: optional to override
            System.out.println("  " + name() + " starts with a key");
        }

        default String describe() {
            return name() + " has " + wheels() + " wheels";
        }

        static boolean isValidRegistration(String reg) {    // static helper
            return reg != null && reg.matches("[A-Z]{2}\\d{2}[A-Z]{1,2}\\d{4}");
        }
    }

    static class Car implements Vehicle {
        public String name()  { return "Car"; }
        public int wheels()   { return 4; }
        // uses the default start()
    }

    static class ElectricScooter implements Vehicle {
        public String name()  { return "E-Scooter"; }
        public int wheels()   { return 2; }

        @Override
        public void start() {                               // overrides the default
            System.out.println("  " + name() + " starts with a button, silently");
        }
    }

    public static void main(String[] args) {
        Vehicle[] vehicles = {new Car(), new ElectricScooter()};
        for (Vehicle v : vehicles) {
            System.out.println(v.describe());
            v.start();
        }

        System.out.println("\nStatic interface method Vehicle.isValidRegistration():");
        for (String reg : new String[]{"GJ01AB1234", "GJ5X1234", "MH12C4567"}) {
            System.out.println("  " + reg + " -> " + Vehicle.isValidRegistration(reg));
        }
        // new Car().isValidRegistration("..")   // COMPILE error: static methods are not inherited

        System.out.println("\nDefault methods you already use from Java 8:");
        System.out.println("  Iterable.forEach, Collection.removeIf, Collection.stream, List.sort,");
        System.out.println("  Map.getOrDefault, Map.merge, Comparator.reversed, Comparator.thenComparing");
    }
}
