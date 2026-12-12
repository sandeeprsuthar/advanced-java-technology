import java.util.Stack;
import java.util.Vector;

/**
 * L03 - Intermediate: Vector and Stack (legacy classes).
 *
 *  Vector - like ArrayList, but every method is synchronized (thread-safe
 *           and slower). Grows by 100% when full; ArrayList grows by 50%.
 *  Stack  - extends Vector; LIFO with push, pop, peek, search.
 *
 * For new code, prefer ArrayList and ArrayDeque.
 *
 * @author sandeeprsuthar
 */
public class L03_VectorAndStack {

    // Classic Stack use: check balanced brackets
    static boolean isBalanced(String expr) {
        Stack<Character> stack = new Stack<>();
        for (char ch : expr.toCharArray()) {
            if (ch == '(' || ch == '[' || ch == '{') {
                stack.push(ch);
            } else if (ch == ')' || ch == ']' || ch == '}') {
                if (stack.isEmpty()) return false;
                char open = stack.pop();
                if ((ch == ')' && open != '(') || (ch == ']' && open != '[') || (ch == '}' && open != '{')) {
                    return false;
                }
            }
        }
        return stack.isEmpty();
    }

    public static void main(String[] args) {
        // ---- Vector ----
        Vector<Integer> v = new Vector<>(3);          // initial capacity 3
        System.out.println("Vector capacity at start: " + v.capacity());
        for (int i = 1; i <= 4; i++) v.add(i * 10);
        System.out.println("Vector " + v + " -> capacity after 4 adds: " + v.capacity() + " (doubled)");
        v.addElement(50);                              // legacy method name
        System.out.println("firstElement=" + v.firstElement() + ", lastElement=" + v.lastElement()
                + ", elementAt(2)=" + v.elementAt(2));

        // ---- Stack ----
        Stack<String> books = new Stack<>();
        books.push("Java");
        books.push("DBMS");
        books.push("OS");
        System.out.println("\nStack        : " + books + "  (top is on the right)");
        System.out.println("peek()       : " + books.peek());
        System.out.println("search(Java) : " + books.search("Java") + "  (1-based position from top)");
        System.out.println("pop()        : " + books.pop());
        System.out.println("After pop    : " + books);

        // Reverse a string with a stack
        Stack<Character> s = new Stack<>();
        for (char c : "GENERICS".toCharArray()) s.push(c);
        StringBuilder rev = new StringBuilder();
        while (!s.isEmpty()) rev.append(s.pop());
        System.out.println("\nReverse of GENERICS: " + rev);

        String[] tests = {"{[()]}", "([)]", "((())", "a*(b+c)"};
        for (String t : tests) {
            System.out.println("Balanced " + t + " ? " + isBalanced(t));
        }
    }
}
