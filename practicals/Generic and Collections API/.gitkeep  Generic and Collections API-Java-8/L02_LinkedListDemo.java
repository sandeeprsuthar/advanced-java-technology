import java.util.LinkedList;

/**
 * L02 - Basic: LinkedList.
 *
 * A doubly linked list. It implements BOTH List and Deque, so it has
 * index methods (get, set) as well as first/last methods. Adding or
 * removing at either end is O(1); get(i) is O(n) because it has to walk
 * the nodes.
 *
 * @author sandeeprsuthar
 */
public class L02_LinkedListDemo {

    public static void main(String[] args) {
        LinkedList<String> cities = new LinkedList<>();

        cities.add("Surat");
        cities.add("Rajkot");
        cities.addFirst("Ahmedabad");         // at the start
        cities.addLast("Vadodara");           // at the end
        cities.add(2, "Gandhinagar");         // at an index
        System.out.println("List         : " + cities);

        System.out.println("getFirst()   : " + cities.getFirst());
        System.out.println("getLast()    : " + cities.getLast());
        System.out.println("get(2)       : " + cities.get(2));

        cities.removeFirst();
        cities.removeLast();
        System.out.println("After removeFirst/removeLast: " + cities);

        // Used as a STACK (LIFO)
        LinkedList<Integer> stack = new LinkedList<>();
        stack.push(1); stack.push(2); stack.push(3);
        System.out.println("\nStack push 1,2,3 -> " + stack + "  pop() = " + stack.pop());

        // Used as a QUEUE (FIFO)
        LinkedList<Integer> queue = new LinkedList<>();
        queue.offer(1); queue.offer(2); queue.offer(3);
        System.out.println("Queue offer 1,2,3 -> " + queue + "  poll() = " + queue.poll());

        // Iterate backwards
        System.out.print("\nReverse order: ");
        cities.descendingIterator().forEachRemaining(c -> System.out.print(c + " "));
        System.out.println();
    }
}
