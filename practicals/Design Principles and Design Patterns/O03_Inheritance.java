/**
 * O03 - Basic: Inheritance (IS-A relationship).
 *
 *  Single        : Car extends Vehicle
 *  Multilevel    : ElectricCar extends Car extends Vehicle
 *  Hierarchical  : Car, Bike, Truck all extend Vehicle
 *  Multiple      : NOT allowed with classes (diamond problem);
 *                  achieved with interfaces instead.
 *
 * Also shows: super(...) constructor chaining, super.method(),
 * method overriding, protected access, and final classes/methods.
 *
 * @author sandeeprsuthar
 */
public class O03_Inheritance {

    static class Vehicle {
        protected final String regNo;
        protected final int wheels;

        Vehicle(String regNo, int wheels) {
            this.regNo = regNo;
            this.wheels = wheels;
            System.out.println("    Vehicle constructor (" + regNo + ")");
        }

        String describe() { return regNo + " with " + wheels + " wheels"; }
        double toll()     { return 50; }
        final String rto() { return "Registered at RTO " + regNo.substring(0, 4); }   // final: cannot override
    }

    static class Car extends Vehicle {                         // single
        protected final int seats;
        Car(String regNo, int seats) {
            super(regNo, 4);                                   // must be the first statement
            this.seats = seats;
            System.out.println("    Car constructor");
        }
        @Override String describe() { return "Car " + super.describe() + ", " + seats + " seats"; }
        @Override double toll() { return 100; }
    }

    static final class ElectricCar extends Car {               // multilevel; final: no more subclasses
        private final int batteryKwh;
        ElectricCar(String regNo, int seats, int batteryKwh) {
            super(regNo, seats);
            this.batteryKwh = batteryKwh;
            System.out.println("    ElectricCar constructor");
        }
        @Override String describe() { return "Electric " + super.describe() + ", " + batteryKwh + " kWh"; }
        @Override double toll() { return super.toll() * 0.5; }  // 50% EV discount
        int rangeKm() { return batteryKwh * 7; }
    }

    static class Bike extends Vehicle {                        // hierarchical
        Bike(String regNo) { super(regNo, 2); }
        @Override String describe() { return "Bike " + super.describe(); }
        @Override double toll() { return 0; }
    }

    static class Truck extends Vehicle {                       // hierarchical
        private final double loadTons;
        Truck(String regNo, double loadTons) { super(regNo, 6); this.loadTons = loadTons; }
        @Override String describe() { return "Truck " + super.describe() + ", " + loadTons + " t"; }
        @Override double toll() { return 250 + loadTons * 20; }
    }

    public static void main(String[] args) {
        System.out.println("Constructor chaining (parent runs first):");
        ElectricCar ev = new ElectricCar("GJ01EV1234", 5, 40);

        Vehicle[] lane = {
                new Car("GJ05AB4321", 7),
                ev,
                new Bike("GJ01XY9999"),
                new Truck("MH12TR5555", 12)};

        System.out.println("\nToll plaza (each vehicle uses its own toll()):");
        double total = 0;
        for (Vehicle v : lane) {
            System.out.printf("  %-58s toll Rs.%6.1f%n", v.describe(), v.toll());
            total += v.toll();
        }
        System.out.println("  Total collected: Rs." + total);

        System.out.println("\nInherited final method: " + ev.rto());
        System.out.println("Subclass-only method  : EV range = " + ev.rangeKm() + " km");
        System.out.println("IS-A checks           : ev instanceof Car? " + (ev instanceof Car)
                + ", ev instanceof Vehicle? " + (ev instanceof Vehicle));
    }
}
