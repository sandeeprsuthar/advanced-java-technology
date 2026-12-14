import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.PriorityQueue;

/**
 * Q02 - Intermediate: PriorityQueue.
 *
 * Elements come out in PRIORITY order, not insertion order. By default
 * the smallest comes first (min-heap). Pass a Comparator for any other
 * order. offer/poll are O(log n); peek is O(1).
 *
 * Note: printing the queue shows the internal heap layout, which is not
 * fully sorted. Only poll() returns elements in order.
 *
 * @author sandeeprsuthar
 */
public class Q02_PriorityQueueDemo {

    static class Patient {
        final String name; final int severity;      // 1 = most critical
        Patient(String name, int severity) { this.name = name; this.severity = severity; }
        public String toString() { return name + "(severity " + severity + ")"; }
    }

    public static void main(String[] args) {
        // Min-heap (natural order)
        PriorityQueue<Integer> minHeap = new PriorityQueue<>(Arrays.asList(40, 10, 50, 20, 30));
        System.out.println("Internal heap : " + minHeap + "  <- not sorted!");
        System.out.print("poll() order  : ");
        while (!minHeap.isEmpty()) System.out.print(minHeap.poll() + " ");

        // Max-heap
        PriorityQueue<Integer> maxHeap = new PriorityQueue<>(Collections.reverseOrder());
        maxHeap.addAll(Arrays.asList(40, 10, 50, 20, 30));
        System.out.print("\nMax-heap order: ");
        while (!maxHeap.isEmpty()) System.out.print(maxHeap.poll() + " ");
        System.out.println();

        // Custom objects: hospital emergency room
        PriorityQueue<Patient> er = new PriorityQueue<>(Comparator.comparingInt(p -> p.severity));
        er.offer(new Patient("Amit", 3));
        er.offer(new Patient("Neha", 1));
        er.offer(new Patient("Ravi", 2));
        er.offer(new Patient("Pooja", 1));
        System.out.println("\nEmergency room - treated in order of severity:");
        while (!er.isEmpty()) System.out.println("  Treating " + er.poll());

        // Classic problem: k largest elements using a min-heap of size k
        int[] scores = {67, 92, 45, 88, 73, 99, 51, 84};
        int k = 3;
        PriorityQueue<Integer> topK = new PriorityQueue<>();
        for (int s : scores) {
            topK.offer(s);
            if (topK.size() > k) topK.poll();       // drop the smallest
        }
        System.out.println("\nTop " + k + " scores from " + Arrays.toString(scores) + ": " + topK);
    }
}
