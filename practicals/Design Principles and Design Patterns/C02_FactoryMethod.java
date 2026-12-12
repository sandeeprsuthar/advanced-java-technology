/**
 * C02 - Intermediate: Factory Method pattern (GoF creational).
 *
 * Intent: define an interface for creating an object, but let SUBCLASSES
 * decide which class to instantiate.
 *
 *   Creator (abstract)    Logistics        - planDelivery() uses createTransport()
 *   Concrete creators     RoadLogistics, SeaLogistics, AirLogistics, DroneLogistics
 *   Product (interface)   Transport
 *   Concrete products     Truck, Ship, Plane, Drone
 *
 * The delivery steps are written ONCE in Logistics; each subclass only
 * says which vehicle to use. A new delivery mode = one new creator + one
 * new product, nothing else changes.
 *
 * @author sandeeprsuthar
 */
public class C02_FactoryMethod {

    // ---------- Product ----------
    interface Transport {
        String deliver(String parcel, String to);
        double costPerKm();
        int speedKmph();
    }

    static class Truck implements Transport {
        public String deliver(String p, String to) { return "Truck drives " + p + " by road to " + to; }
        public double costPerKm() { return 12; }
        public int speedKmph() { return 50; }
    }
    static class Ship implements Transport {
        public String deliver(String p, String to) { return "Ship carries container " + p + " by sea to " + to; }
        public double costPerKm() { return 4; }
        public int speedKmph() { return 30; }
    }
    static class Plane implements Transport {
        public String deliver(String p, String to) { return "Plane flies " + p + " to " + to; }
        public double costPerKm() { return 45; }
        public int speedKmph() { return 750; }
    }
    static class Drone implements Transport {
        public String deliver(String p, String to) { return "Drone drops " + p + " at " + to; }
        public double costPerKm() { return 20; }
        public int speedKmph() { return 60; }
    }

    // ---------- Creator ----------
    static abstract class Logistics {
        protected abstract Transport createTransport();          // THE factory method

        // Business logic written once, works with any Transport
        final void planDelivery(String parcel, String to, int km) {
            Transport t = createTransport();
            double hours = (double) km / t.speedKmph();
            System.out.printf("  %-15s | %-50s | %5d km | Rs.%8.0f | %5.1f h%n",
                    getClass().getSimpleName(), t.deliver(parcel, to), km, km * t.costPerKm(), hours);
        }
    }

    static class RoadLogistics extends Logistics  { protected Transport createTransport() { return new Truck(); } }
    static class SeaLogistics extends Logistics   { protected Transport createTransport() { return new Ship(); } }
    static class AirLogistics extends Logistics   { protected Transport createTransport() { return new Plane(); } }
    static class DroneLogistics extends Logistics { protected Transport createTransport() { return new Drone(); } }   // added later

    // Choose the creator from business rules
    static Logistics chooseFor(int km, boolean overseas, boolean urgent) {
        if (km <= 10) return new DroneLogistics();
        if (overseas) return urgent ? new AirLogistics() : new SeaLogistics();
        return urgent && km > 800 ? new AirLogistics() : new RoadLogistics();
    }

    public static void main(String[] args) {
        System.out.println("Courier company - Factory Method chooses the transport:");
        chooseFor(1450, false, false).planDelivery("TV", "Delhi", 1450);
        chooseFor(1450, false, true).planDelivery("Medicines", "Delhi", 1450);
        chooseFor(2600, true, false).planDelivery("Cotton bales", "Dubai", 2600);
        chooseFor(2600, true, true).planDelivery("Passport", "Dubai", 2600);
        chooseFor(6, false, true).planDelivery("Pizza", "Satellite, Ahmedabad", 6);

        System.out.println("\nJava examples: Collection.iterator() (each collection creates its own Iterator),"
                + "\nURLStreamHandlerFactory, javax.xml.parsers.DocumentBuilderFactory.newDocumentBuilder()");
    }
}
