import java.util.LinkedList;
import java.util.NoSuchElementException;
import java.util.Queue;

/**
 * Q01 - Basic: The Queue interface (FIFO - First In, First Out).
 *
 * Each operation comes in two forms:
 *
 *   Operation   Throws exception   Returns special value
 *   insert      add(e)             offer(e)   -> false
 *   remove      remove()           poll()     -> null
 *   examine     element()          peek()     -> null
 *
 * @author sandeeprsuthar
 */
public class Q01_QueueDemo {

    public static void main(String[] args) {
        Queue<String> ticketLine = new LinkedList<>();

        ticketLine.offer("Amit");
        ticketLine.offer("Neha");
        ticketLine.offer("Ravi");
        ticketLine.add("Pooja");
        System.out.println("Queue       : " + ticketLine + "  (front is on the left)");
        System.out.println("peek()      : " + ticketLine.peek() + "  (looks, does not remove)");

        // Serve everyone in FIFO order
        while (!ticketLine.isEmpty()) {
            System.out.println("Serving " + ticketLine.poll() + " -> remaining " + ticketLine);
        }

        // Empty queue: the two forms behave differently
        System.out.println("\npoll() on empty queue : " + ticketLine.poll());
        System.out.println("peek() on empty queue : " + ticketLine.peek());
        try {
            ticketLine.remove();
        } catch (NoSuchElementException e) {
            System.out.println("remove() on empty     : NoSuchElementException");
        }
        try {
            ticketLine.element();
        } catch (NoSuchElementException e) {
            System.out.println("element() on empty    : NoSuchElementException");
        }

        // Simulation: round-robin CPU scheduling with a time slice of 3
        Queue<int[]> jobs = new LinkedList<>();          // {jobId, timeLeft}
        jobs.offer(new int[]{1, 5});
        jobs.offer(new int[]{2, 3});
        jobs.offer(new int[]{3, 7});
        int clock = 0, slice = 3;
        System.out.println("\nRound-robin scheduling (time slice " + slice + "):");
        while (!jobs.isEmpty()) {
            int[] job = jobs.poll();
            int run = Math.min(slice, job[1]);
            clock += run;
            job[1] -= run;
            if (job[1] > 0) {
                jobs.offer(job);                             // back of the line
                System.out.println("  t=" + clock + " Job " + job[0] + " ran " + run + ", " + job[1] + " left");
            } else {
                System.out.println("  t=" + clock + " Job " + job[0] + " FINISHED");
            }
        }
    }
}
