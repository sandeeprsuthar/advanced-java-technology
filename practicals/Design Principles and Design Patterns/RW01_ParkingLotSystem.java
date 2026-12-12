import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * RW01 - Real world: Parking lot system (a classic design interview problem).
 *
 * Concepts and patterns used:
 *   Abstract class + inheritance  Vehicle -> Bike, Car, Truck
 *   Polymorphism                  each vehicle knows the spot size it needs
 *   Singleton                     one ParkingLot for the building
 *   Factory                       VehicleFactory creates vehicles from gate input
 *   Strategy                      fee rules (weekday / weekend / EV) are swappable
 *   Composition                   ParkingLot HAS Floors, Floor HAS Spots
 *   SRP                           Ticket, FeeStrategy and ParkingLot each do one job
 *
 * @author sandeeprsuthar
 */
public class RW01_ParkingLotSystem {

    enum SpotSize { SMALL, MEDIUM, LARGE }

    // ---------- Vehicles ----------
    static abstract class Vehicle {
        final String number;
        Vehicle(String number) { this.number = number; }
        abstract SpotSize needs();
        boolean isElectric() { return false; }
        public String toString() { return getClass().getSimpleName() + "(" + number + ")"; }
    }
    static class Bike extends Vehicle  { Bike(String n) { super(n); }  SpotSize needs() { return SpotSize.SMALL; } }
    static class Car extends Vehicle   { Car(String n) { super(n); }   SpotSize needs() { return SpotSize.MEDIUM; } }
    static class ElectricCar extends Car { ElectricCar(String n) { super(n); } @Override boolean isElectric() { return true; } }
    static class Truck extends Vehicle { Truck(String n) { super(n); } SpotSize needs() { return SpotSize.LARGE; } }

    static class VehicleFactory {
        static Vehicle create(String type, String number) {
            switch (type) {
                case "BIKE": return new Bike(number);
                case "CAR": return new Car(number);
                case "EV": return new ElectricCar(number);
                case "TRUCK": return new Truck(number);
                default: throw new IllegalArgumentException("Unknown vehicle type " + type);
            }
        }
    }

    // ---------- Spots and floors (composition) ----------
    static class Spot {
        final String id; final SpotSize size; Vehicle parked;
        Spot(String id, SpotSize size) { this.id = id; this.size = size; }
        boolean free() { return parked == null; }
    }

    static class Floor {
        final int level; final List<Spot> spots = new ArrayList<>();
        Floor(int level, int small, int medium, int large) {
            this.level = level;
            int n = 1;
            for (int i = 0; i < small; i++)  spots.add(new Spot("F" + level + "-S" + n++, SpotSize.SMALL));
            for (int i = 0; i < medium; i++) spots.add(new Spot("F" + level + "-M" + n++, SpotSize.MEDIUM));
            for (int i = 0; i < large; i++)  spots.add(new Spot("F" + level + "-L" + n++, SpotSize.LARGE));
        }
        Spot findFree(SpotSize size) {
            for (Spot s : spots) if (s.free() && s.size == size) return s;
            return null;
        }
    }

    // ---------- Fee strategies ----------
    interface FeeStrategy { double fee(Vehicle v, int hours); }
    static final Map<SpotSize, Double> HOURLY = new EnumMap<>(SpotSize.class);
    static { HOURLY.put(SpotSize.SMALL, 10.0); HOURLY.put(SpotSize.MEDIUM, 30.0); HOURLY.put(SpotSize.LARGE, 80.0); }
    static final FeeStrategy WEEKDAY = (v, h) -> HOURLY.get(v.needs()) * Math.max(1, h);
    static final FeeStrategy WEEKEND = (v, h) -> WEEKDAY.fee(v, h) * 1.5;
    static final FeeStrategy EV_FRIENDLY = (v, h) -> v.isElectric() ? WEEKDAY.fee(v, h) * 0.5 : WEEKDAY.fee(v, h);

    static class Ticket {
        private static int next = 1;
        final int id; final Vehicle vehicle; final Spot spot;
        Ticket(Vehicle v, Spot s) { id = next++; vehicle = v; spot = s; }
    }

    // ---------- Singleton parking lot ----------
    static final class ParkingLot {
        private static final ParkingLot INSTANCE = new ParkingLot();
        private final List<Floor> floors = new ArrayList<>();
        private final Map<Integer, Ticket> active = new HashMap<>();
        private FeeStrategy feeStrategy = WEEKDAY;
        private double collected = 0;

        private ParkingLot() {
            floors.add(new Floor(0, 2, 2, 1));
            floors.add(new Floor(1, 1, 2, 0));
        }
        static ParkingLot get() { return INSTANCE; }
        void setFeeStrategy(FeeStrategy s) { feeStrategy = s; }

        Ticket park(Vehicle v) {
            for (Floor f : floors) {
                Spot s = f.findFree(v.needs());
                if (s != null) {
                    s.parked = v;
                    Ticket t = new Ticket(v, s);
                    active.put(t.id, t);
                    System.out.println("  IN   " + v + " -> spot " + s.id + ", ticket #" + t.id);
                    return t;
                }
            }
            System.out.println("  FULL no " + v.needs() + " spot for " + v);
            return null;
        }

        void leave(int ticketId, int hours) {
            Ticket t = active.remove(ticketId);
            if (t == null) { System.out.println("  OUT  invalid ticket #" + ticketId); return; }
            t.spot.parked = null;
            double fee = feeStrategy.fee(t.vehicle, hours);
            collected += fee;
            System.out.printf("  OUT  %s from %s after %d h, fee Rs.%.2f%n", t.vehicle, t.spot.id, hours, fee);
        }

        void status() {
            for (Floor f : floors) {
                StringBuilder sb = new StringBuilder("  Floor " + f.level + ": ");
                for (Spot s : f.spots) sb.append(s.id).append(s.free() ? "[ ] " : "[X] ");
                System.out.println(sb);
            }
            System.out.printf("  Collected today: Rs.%.2f%n", collected);
        }
    }

    public static void main(String[] args) {
        ParkingLot lot = ParkingLot.get();
        String[][] arrivals = {{"CAR", "GJ01AB1111"}, {"BIKE", "GJ01XY2222"}, {"TRUCK", "MH12TR3333"},
                {"EV", "GJ01EV4444"}, {"CAR", "GJ05CD5555"}, {"TRUCK", "RJ14TR6666"}, {"CAR", "GJ18EF7777"}};

        System.out.println("Morning arrivals:");
        List<Ticket> tickets = new ArrayList<>();
        for (String[] a : arrivals) {
            Ticket t = lot.park(VehicleFactory.create(a[0], a[1]));
            if (t != null) tickets.add(t);
        }
        lot.status();

        System.out.println("\nDepartures (EV-friendly pricing today):");
        lot.setFeeStrategy(EV_FRIENDLY);
        lot.leave(tickets.get(0).id, 3);
        lot.leave(tickets.get(3).id, 3);       // the EV pays half
        lot.setFeeStrategy(WEEKEND);
        System.out.println("  (switched to weekend pricing)");
        lot.leave(tickets.get(2).id, 5);
        lot.leave(999, 1);
        lot.status();
        System.out.println("Same parking lot instance everywhere? " + (lot == ParkingLot.get()));
    }
}
