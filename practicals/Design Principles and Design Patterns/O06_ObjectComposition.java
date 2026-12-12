import java.util.ArrayList;
import java.util.List;

/**
 * O06 - Advanced: Object composition (HAS-A) and "favour composition over inheritance".
 *
 *  Composition : the part cannot live without the whole (House HAS Rooms;
 *                delete the house and the rooms go too).
 *  Aggregation : a weaker HAS-A; the part can exist alone (Department HAS
 *                Teachers; teachers remain if the department closes).
 *
 * Why prefer composition?
 *  - Inheritance is fixed at compile time; composed parts can be swapped at run time.
 *  - Inheritance exposes ALL parent methods (see the BadStack problem below).
 *  - Combining behaviours with inheritance causes a class explosion
 *    (PetrolManualCar, PetrolAutoCar, ElectricManualCar ...).
 *
 * @author sandeeprsuthar
 */
public class O06_ObjectComposition {

    // ===== Problem with inheritance: BadStack inherits methods it should not have =====
    static class BadStack extends ArrayList<String> {
        private static final long serialVersionUID = 1L;
        void push(String s) { add(s); }
        String pop() { return remove(size() - 1); }
    }

    // ===== Composition: Stack HAS-A list and exposes only stack operations =====
    static class GoodStack {
        private final List<String> items = new ArrayList<>();
        void push(String s) { items.add(s); }
        String pop() { return items.remove(items.size() - 1); }
        boolean isEmpty() { return items.isEmpty(); }
    }

    // ===== Car built from swappable parts =====
    interface Engine       { String start(); int rangeKm(); }
    interface Transmission { String shift(); }

    static class PetrolEngine implements Engine   { public String start() { return "Vroom (petrol)"; } public int rangeKm() { return 600; } }
    static class ElectricMotor implements Engine  { public String start() { return "Silent hum (electric)"; } public int rangeKm() { return 420; } }
    static class CngEngine implements Engine      { public String start() { return "Putt-putt (CNG)"; } public int rangeKm() { return 300; } }
    static class Manual implements Transmission   { public String shift() { return "manual gears"; } }
    static class Automatic implements Transmission { public String shift() { return "automatic gears"; } }

    static class Car {
        private final String model;
        private Engine engine;                                  // HAS-A
        private final Transmission transmission;                // HAS-A
        private final List<String> wheels = new ArrayList<>();  // composition: created and owned by Car

        Car(String model, Engine engine, Transmission transmission) {
            this.model = model; this.engine = engine; this.transmission = transmission;
            for (int i = 1; i <= 4; i++) wheels.add("wheel-" + i);
        }

        void drive() {
            System.out.printf("  %-8s %-24s %-16s range %d km, %d wheels%n", model, engine.start(),
                    transmission.shift(), engine.rangeKm(), wheels.size());
        }

        void replaceEngine(Engine newEngine) { this.engine = newEngine; }   // change behaviour at run time
    }

    // ===== Aggregation: teachers exist independently of the department =====
    static class Teacher { final String name; Teacher(String n) { name = n; } }
    static class Department {
        final String name; final List<Teacher> teachers = new ArrayList<>();
        Department(String name) { this.name = name; }
        void add(Teacher t) { teachers.add(t); }
    }

    public static void main(String[] args) {
        System.out.println("Inheritance problem:");
        BadStack bad = new BadStack();
        bad.push("A"); bad.push("B"); bad.push("C");
        bad.add(0, "HACK");                                     // inherited from ArrayList - breaks stack rules
        System.out.println("  BadStack allowed add(0, ...) -> " + bad);

        GoodStack good = new GoodStack();
        good.push("A"); good.push("B"); good.push("C");
        System.out.println("  GoodStack exposes only push/pop -> pop() = " + good.pop());

        System.out.println("\nCars from swappable parts (any engine + any gearbox, no subclasses needed):");
        Car a = new Car("Nexon", new PetrolEngine(), new Manual());
        Car b = new Car("Nexon", new ElectricMotor(), new Automatic());
        Car c = new Car("WagonR", new CngEngine(), new Manual());
        a.drive(); b.drive(); c.drive();
        System.out.println("  Converting the WagonR to electric at run time:");
        c.replaceEngine(new ElectricMotor());
        c.drive();

        System.out.println("\nAggregation:");
        Teacher t1 = new Teacher("Prof. Shah"), t2 = new Teacher("Prof. Mehta");
        Department cse = new Department("CSE");
        cse.add(t1); cse.add(t2);
        System.out.println("  " + cse.name + " has " + cse.teachers.size() + " teachers");
        cse = null;                                             // department closed
        System.out.println("  Department removed, but " + t1.name + " and " + t2.name + " still exist");
    }
}
