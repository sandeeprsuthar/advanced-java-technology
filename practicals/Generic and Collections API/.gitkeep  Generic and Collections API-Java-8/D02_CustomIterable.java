import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * D02 - Advanced: The Iterator pattern with java.util.Iterator and Iterable.
 *
 * Any class that implements Iterable<T> (one method: iterator()) can be
 * used in a for-each loop. Here we build:
 *
 *   Range          - numbers from start to end with a step, like Python's range()
 *   MyLinkedList<T> - a generic singly linked list with a proper iterator
 *                     (fail-fast check and remove() support)
 *
 * @author sandeeprsuthar
 */
public class D02_CustomIterable {

    // ---------- Range: values are calculated, never stored ----------
    static class Range implements Iterable<Integer> {
        private final int start, end, step;

        Range(int start, int end, int step) {
            if (step == 0) throw new IllegalArgumentException("step cannot be 0");
            this.start = start; this.end = end; this.step = step;
        }

        @Override
        public Iterator<Integer> iterator() {
            return new Iterator<Integer>() {
                private int current = start;

                public boolean hasNext() { return step > 0 ? current < end : current > end; }

                public Integer next() {
                    if (!hasNext()) throw new NoSuchElementException();
                    int value = current;
                    current += step;
                    return value;
                }
            };
        }
    }

    // ---------- A generic linked list ----------
    static class MyLinkedList<T> implements Iterable<T> {
        private static class Node<T> {
            T data; Node<T> next;
            Node(T data) { this.data = data; }
        }

        private Node<T> head;
        private int size;
        private int modCount;            // changes count, used for fail-fast

        void add(T item) {
            Node<T> n = new Node<>(item);
            if (head == null) head = n;
            else {
                Node<T> cur = head;
                while (cur.next != null) cur = cur.next;
                cur.next = n;
            }
            size++; modCount++;
        }

        int size() { return size; }

        @Override
        public Iterator<T> iterator() {
            return new Iterator<T>() {
                private Node<T> prev = null, current = null, nextNode = head;
                private int expectedModCount = modCount;
                private boolean canRemove = false;

                public boolean hasNext() { return nextNode != null; }

                public T next() {
                    if (modCount != expectedModCount) throw new java.util.ConcurrentModificationException();
                    if (nextNode == null) throw new NoSuchElementException();
                    if (canRemove) prev = current;          // move prev only if current was not removed
                    current = nextNode;
                    nextNode = nextNode.next;
                    canRemove = true;
                    return current.data;
                }

                public void remove() {
                    if (!canRemove) throw new IllegalStateException("call next() first");
                    if (prev == null) head = nextNode;   // removing the first node
                    else prev.next = nextNode;
                    current = prev;
                    size--; modCount++; expectedModCount++;
                    canRemove = false;
                }
            };
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder("[");
            for (T item : this) sb.append(sb.length() > 1 ? ", " : "").append(item);  // uses our iterator
            return sb.append("]").toString();
        }
    }

    public static void main(String[] args) {
        System.out.print("Range(0, 10, 2) : ");
        for (int n : new Range(0, 10, 2)) System.out.print(n + " ");
        System.out.print("\nRange(5, 0, -1) : ");
        for (int n : new Range(5, 0, -1)) System.out.print(n + " ");
        System.out.println();

        MyLinkedList<String> list = new MyLinkedList<>();
        for (String s : new String[]{"Generics", "List", "Set", "Queue", "Map"}) list.add(s);
        System.out.println("\nMyLinkedList    : " + list + "  size=" + list.size());

        System.out.print("for-each        : ");
        for (String s : list) System.out.print(s.toUpperCase() + " ");
        System.out.println();

        // remove() through our own iterator
        Iterator<String> it = list.iterator();
        while (it.hasNext()) {
            String s = it.next();
            if (s.length() <= 3) it.remove();      // removes "Set" and "Map"
        }
        System.out.println("After removing short words: " + list + "  size=" + list.size());

        // Our iterator is fail-fast too
        try {
            for (String s : list) list.add("Oops");
        } catch (java.util.ConcurrentModificationException e) {
            System.out.println("add() during for-each -> ConcurrentModificationException (fail-fast)");
        }
    }
}
