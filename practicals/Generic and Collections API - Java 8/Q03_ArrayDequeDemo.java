import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Q03 - Intermediate: Deque and ArrayDeque (double-ended queue).
 *
 * A Deque can add and remove at BOTH ends, so it works as a queue (FIFO)
 * and as a stack (LIFO). ArrayDeque is faster than Stack and LinkedList
 * for both jobs and is the recommended choice. It does not allow null.
 *
 * @author sandeeprsuthar
 */
public class Q03_ArrayDequeDemo {

    static boolean isPalindrome(String text) {
        Deque<Character> dq = new ArrayDeque<>();
        for (char c : text.toLowerCase().toCharArray()) {
            if (Character.isLetterOrDigit(c)) dq.addLast(c);
        }
        while (dq.size() > 1) {
            if (!dq.pollFirst().equals(dq.pollLast())) return false;   // compare both ends
        }
        return true;
    }

    public static void main(String[] args) {
        Deque<String> dq = new ArrayDeque<>();
        dq.offerFirst("B");
        dq.offerFirst("A");          // front
        dq.offerLast("C");
        dq.offerLast("D");           // back
        System.out.println("Deque          : " + dq);
        System.out.println("peekFirst/Last : " + dq.peekFirst() + " / " + dq.peekLast());
        System.out.println("pollFirst()    : " + dq.pollFirst() + " -> " + dq);
        System.out.println("pollLast()     : " + dq.pollLast() + " -> " + dq);

        // As a STACK
        Deque<Integer> stack = new ArrayDeque<>();
        stack.push(1); stack.push(2); stack.push(3);
        System.out.println("\nAs stack push 1,2,3 : " + stack + "  pop() = " + stack.pop());

        // As a QUEUE
        Deque<Integer> queue = new ArrayDeque<>();
        queue.offer(1); queue.offer(2); queue.offer(3);
        System.out.println("As queue offer 1,2,3: " + queue + "  poll() = " + queue.poll());

        // Browser history: back and forward with two stacks
        Deque<String> back = new ArrayDeque<>();
        Deque<String> forward = new ArrayDeque<>();
        String current = "home.html";
        for (String page : new String[]{"courses.html", "java.html", "collections.html"}) {
            back.push(current);
            current = page;
            forward.clear();
        }
        System.out.println("\nBrowser at  : " + current);
        forward.push(current); current = back.pop();
        System.out.println("Back        : " + current);
        forward.push(current); current = back.pop();
        System.out.println("Back        : " + current);
        back.push(current); current = forward.pop();
        System.out.println("Forward     : " + current);

        // Palindrome check
        String[] words = {"madam", "Java", "A man, a plan, a canal: Panama"};
        System.out.println();
        for (String w : words) System.out.println("Palindrome \"" + w + "\" ? " + isPalindrome(w));
    }
}
