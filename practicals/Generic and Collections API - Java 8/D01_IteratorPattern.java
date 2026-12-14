/**
 * D01 - Intermediate: The Iterator design pattern (GoF behavioural pattern).
 *
 * Intent: give a way to access the elements of a collection one by one
 * WITHOUT exposing how the collection stores them.
 *
 * Participants (written from scratch here, without java.util):
 *   MyIterator<T>        - Iterator interface   (hasNext, next)
 *   Aggregate<T>         - Aggregate interface  (createIterator)
 *   BookShelf            - Concrete aggregate   (stores books in an ARRAY)
 *   BookShelfIterator    - Concrete iterator
 *   Playlist             - Another aggregate    (stores songs in a LINKED LIST)
 *
 * The client code printAll() works with both, even though one uses an
 * array and the other uses linked nodes. That is the whole point.
 *
 * @author sandeeprsuthar
 */
public class D01_IteratorPattern {

    // ---------- 1. Iterator interface ----------
    interface MyIterator<T> {
        boolean hasNext();
        T next();
    }

    // ---------- 2. Aggregate interface ----------
    interface Aggregate<T> {
        MyIterator<T> createIterator();
    }

    // ---------- 3. Concrete aggregate #1: array based ----------
    static class BookShelf implements Aggregate<String> {
        private final String[] books;
        private int count = 0;

        BookShelf(int capacity) { books = new String[capacity]; }

        void addBook(String title) {
            if (count < books.length) books[count++] = title;
        }

        @Override
        public MyIterator<String> createIterator() {
            return new BookShelfIterator();
        }

        // ---------- 4. Concrete iterator (inner class can see 'books') ----------
        private class BookShelfIterator implements MyIterator<String> {
            private int index = 0;

            public boolean hasNext() { return index < count; }

            public String next() {
                if (!hasNext()) throw new IllegalStateException("No more books");
                return books[index++];
            }
        }
    }

    // ---------- Concrete aggregate #2: linked-node based ----------
    static class Playlist implements Aggregate<String> {
        private static class Node {
            final String song; Node next;
            Node(String song) { this.song = song; }
        }
        private Node head, tail;

        void addSong(String song) {
            Node n = new Node(song);
            if (head == null) head = tail = n;
            else { tail.next = n; tail = n; }
        }

        @Override
        public MyIterator<String> createIterator() {
            return new MyIterator<String>() {          // anonymous concrete iterator
                private Node current = head;

                public boolean hasNext() { return current != null; }

                public String next() {
                    String s = current.song;
                    current = current.next;
                    return s;
                }
            };
        }
    }

    // ---------- Client: knows ONLY the interfaces ----------
    static void printAll(String title, Aggregate<String> collection) {
        System.out.println(title);
        MyIterator<String> it = collection.createIterator();
        int i = 1;
        while (it.hasNext()) System.out.println("  " + (i++) + ". " + it.next());
    }

    public static void main(String[] args) {
        BookShelf shelf = new BookShelf(5);
        shelf.addBook("Head First Java");
        shelf.addBook("Effective Java");
        shelf.addBook("Java: The Complete Reference");

        Playlist playlist = new Playlist();
        playlist.addSong("Song A");
        playlist.addSong("Song B");

        printAll("BookShelf (array inside):", shelf);
        printAll("Playlist (linked nodes inside):", playlist);

        // Two independent iterators over the same collection
        MyIterator<String> a = shelf.createIterator();
        MyIterator<String> b = shelf.createIterator();
        a.next(); a.next();
        System.out.println("\nIterator a is at: " + a.next() + ", iterator b is at: " + b.next()
                + "  (each keeps its own position)");
    }
}
