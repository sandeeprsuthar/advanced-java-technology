import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableSet;
import java.util.Queue;
import java.util.TreeSet;

/**
 * R09 - Real world: Train / movie seat booking with a waiting list (like IRCTC).
 *
 *   TreeSet<Integer>            available seats, always sorted -> lowest seat given first
 *   Map<String, List<Integer>>  PNR -> seats booked
 *   Queue<Booking>              waiting list, FIFO
 *
 * When a ticket is cancelled, its seats go to the waiting list in order.
 *
 * @author sandeeprsuthar
 */
public class R09_SeatBooking {

    static class Booking {
        final String name; final int seats;
        Booking(String name, int seats) { this.name = name; this.seats = seats; }
        public String toString() { return name + "x" + seats; }
    }

    static class Coach {
        private final NavigableSet<Integer> available = new TreeSet<>();
        private final Map<String, List<Integer>> pnrs = new HashMap<>();
        private final Map<String, String> pnrName = new HashMap<>();
        private final Queue<Booking> waitingList = new ArrayDeque<>();
        private int pnrCounter = 4500;

        Coach(int totalSeats) {
            for (int s = 1; s <= totalSeats; s++) available.add(s);
        }

        String book(String name, int count) {
            if (available.size() < count) {
                waitingList.offer(new Booking(name, count));
                System.out.println("  WL  " + name + " (" + count + " seat(s)) -> waiting list position " + waitingList.size());
                return null;
            }
            List<Integer> seats = new ArrayList<>();
            for (int i = 0; i < count; i++) seats.add(available.pollFirst());   // lowest seats first
            String pnr = "PNR" + (++pnrCounter);
            pnrs.put(pnr, seats);
            pnrName.put(pnr, name);
            System.out.println("  CNF " + name + " -> " + pnr + " seats " + seats);
            return pnr;
        }

        void cancel(String pnr) {
            List<Integer> seats = pnrs.remove(pnr);
            if (seats == null) { System.out.println("  x Invalid PNR " + pnr); return; }
            available.addAll(seats);
            System.out.println("  CAN " + pnrName.remove(pnr) + " cancelled " + pnr + ", freed seats " + seats);

            // Confirm waiting passengers in order, as long as their full group fits
            while (!waitingList.isEmpty() && waitingList.peek().seats <= available.size()) {
                Booking b = waitingList.poll();
                System.out.print("      from waiting list: ");
                book(b.name, b.seats);
            }
        }

        void bookWindow(String name) {
            // Window seats are 1, 6, 11 ... (assumed layout). The TreeSet is sorted, so the first match is the lowest free window seat.
            for (int s : available) {
                if (s % 5 == 1) {
                    available.remove(s);
                    String pnr = "PNR" + (++pnrCounter);
                    pnrs.put(pnr, Collections.singletonList(s));
                    pnrName.put(pnr, name);
                    System.out.println("  CNF " + name + " -> " + pnr + " window seat " + s);
                    return;
                }
            }
            System.out.println("  x No window seat left for " + name);
        }

        void chart() {
            System.out.println("\nAvailable seats: " + available + "  (" + available.size() + ")");
            System.out.println("Waiting list   : " + waitingList);
        }
    }

    public static void main(String[] args) {
        Coach coach = new Coach(10);
        System.out.println("Bookings:");
        String p1 = coach.book("Amit", 3);
        coach.book("Neha", 2);
        coach.bookWindow("Ravi");
        coach.book("Pooja", 3);
        coach.book("Karan", 2);          // only 1 left -> waiting list
        coach.book("Isha", 1);           // gets the last seat
        coach.book("Dev", 1);            // waiting list
        coach.chart();

        System.out.println("\nCancellation:");
        coach.cancel(p1);                // 3 seats free -> Karan (2) and Dev (1) confirmed
        coach.cancel("PNR0000");
        coach.chart();
    }
}
