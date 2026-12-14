import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * D03 - Advanced: One collection, several iterators (Iterator pattern + Generics).
 *
 * A generic Binary Search Tree offers different ways to walk through it.
 * Each traversal is a separate Iterator class; the client chooses one
 * without knowing anything about nodes or recursion.
 *
 *   inOrder()    - sorted order (left, root, right), uses a Stack
 *   levelOrder() - level by level (breadth first), uses a Queue
 *
 * This is how TreeSet/TreeMap iterate in sorted order.
 *
 * @author sandeeprsuthar
 */
public class D03_TreeIterator {

    static class BST<T extends Comparable<T>> implements Iterable<T> {

        private static class Node<T> {
            T value; Node<T> left, right;
            Node(T value) { this.value = value; }
        }

        private Node<T> root;

        void insert(T value) { root = insert(root, value); }

        private Node<T> insert(Node<T> node, T value) {
            if (node == null) return new Node<>(value);
            int cmp = value.compareTo(node.value);
            if (cmp < 0) node.left = insert(node.left, value);
            else if (cmp > 0) node.right = insert(node.right, value);
            return node;                                   // duplicates ignored
        }

        // Default iterator for for-each: in-order (sorted)
        @Override
        public Iterator<T> iterator() { return new InOrderIterator(); }

        Iterable<T> inOrder()    { return InOrderIterator::new; }
        Iterable<T> levelOrder() { return LevelOrderIterator::new; }

        // In-order without recursion: push the left spine onto a stack
        private class InOrderIterator implements Iterator<T> {
            private final Deque<Node<T>> stack = new ArrayDeque<>();

            InOrderIterator() { pushLeft(root); }

            private void pushLeft(Node<T> n) {
                while (n != null) { stack.push(n); n = n.left; }
            }

            public boolean hasNext() { return !stack.isEmpty(); }

            public T next() {
                if (!hasNext()) throw new NoSuchElementException();
                Node<T> n = stack.pop();
                pushLeft(n.right);
                return n.value;
            }
        }

        // Level order: visit a node, queue its children
        private class LevelOrderIterator implements Iterator<T> {
            private final Deque<Node<T>> queue = new ArrayDeque<>();

            LevelOrderIterator() { if (root != null) queue.offer(root); }

            public boolean hasNext() { return !queue.isEmpty(); }

            public T next() {
                if (!hasNext()) throw new NoSuchElementException();
                Node<T> n = queue.poll();
                if (n.left != null) queue.offer(n.left);
                if (n.right != null) queue.offer(n.right);
                return n.value;
            }
        }
    }

    public static void main(String[] args) {
        BST<Integer> tree = new BST<>();
        for (int v : new int[]{50, 30, 70, 20, 40, 60, 80, 30}) tree.insert(v);
        //            50
        //          /    \
        //        30      70
        //       /  \    /  \
        //      20  40  60  80

        System.out.print("for-each (default) : ");
        for (int v : tree) System.out.print(v + " ");

        System.out.print("\nIn-order (sorted)  : ");
        for (int v : tree.inOrder()) System.out.print(v + " ");

        System.out.print("\nLevel-order        : ");
        for (int v : tree.levelOrder()) System.out.print(v + " ");
        System.out.println();

        // Generic: works with Strings too
        BST<String> words = new BST<>();
        for (String w : "map set list queue deque iterator".split(" ")) words.insert(w);
        System.out.print("\nBST<String> sorted : ");
        for (String w : words) System.out.print(w + " ");
        System.out.println();
    }
}
