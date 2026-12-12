import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.TreeMap;

/**
 * R01 - Real world: Library management system.
 *
 * Collections used and why:
 *   Map<String, Book>          catalogue   - find a book by ISBN in O(1)
 *   Map<String, List<Book>>    issued      - which books each member holds
 *   Map<String, Queue<String>> waitlist    - members waiting for a book, first come first served
 *   TreeMap<String, Integer>   report      - sorted count of books by author
 *
 * Rules: a member may hold at most 2 books; if a book is out, the member
 * joins its waiting list and gets it automatically when it is returned.
 *
 * @author sandeeprsuthar
 */
public class R01_LibraryManagement {

    static class Book {
        final String isbn, title, author;
        boolean available = true;
        Book(String isbn, String title, String author) { this.isbn = isbn; this.title = title; this.author = author; }
        public String toString() { return title; }
    }

    static class Library {
        static final int MAX_BOOKS = 2;
        private final Map<String, Book> catalogue = new LinkedHashMap<>();
        private final Map<String, List<Book>> issued = new HashMap<>();
        private final Map<String, Queue<String>> waitlist = new HashMap<>();

        void addBook(Book b) { catalogue.put(b.isbn, b); }

        void issue(String member, String isbn) {
            Book b = catalogue.get(isbn);
            if (b == null) { System.out.println("  x No book with ISBN " + isbn); return; }

            List<Book> held = issued.getOrDefault(member, new ArrayList<>());
            if (held.size() >= MAX_BOOKS) {
                System.out.println("  x " + member + " already has " + MAX_BOOKS + " books, cannot take '" + b + "'");
                return;
            }
            if (!b.available) {
                waitlist.computeIfAbsent(isbn, k -> new ArrayDeque<>()).offer(member);
                System.out.println("  ~ '" + b + "' is out. " + member + " added to waiting list "
                        + waitlist.get(isbn));
                return;
            }
            b.available = false;
            issued.computeIfAbsent(member, k -> new ArrayList<>()).add(b);   // create the list only when needed
            System.out.println("  + Issued '" + b + "' to " + member);
        }

        void returnBook(String member, String isbn) {
            Book b = catalogue.get(isbn);
            List<Book> held = issued.getOrDefault(member, new ArrayList<>());
            if (b == null || !held.remove(b)) {
                System.out.println("  x " + member + " does not have that book");
                return;
            }
            if (held.isEmpty()) issued.remove(member);                     // keep the report clean
            b.available = true;
            System.out.println("  - " + member + " returned '" + b + "'");

            Queue<String> q = waitlist.get(isbn);
            if (q != null && !q.isEmpty()) {
                String next = q.poll();
                System.out.println("    -> Notifying " + next + " from the waiting list");
                issue(next, isbn);
            }
        }

        void printStatus() {
            System.out.println("\nCatalogue:");
            catalogue.values().forEach(b ->
                    System.out.printf("  %-28s %-18s %s%n", b.title, b.author, b.available ? "Available" : "Issued"));
            System.out.println("Books with members: " + issued);

            Map<String, Integer> byAuthor = new TreeMap<>();
            for (Book b : catalogue.values()) byAuthor.merge(b.author, 1, Integer::sum);
            System.out.println("Books per author  : " + byAuthor);
        }
    }

    public static void main(String[] args) {
        Library lib = new Library();
        lib.addBook(new Book("111", "Head First Java", "Kathy Sierra"));
        lib.addBook(new Book("222", "Effective Java", "Joshua Bloch"));
        lib.addBook(new Book("333", "Java Puzzlers", "Joshua Bloch"));
        lib.addBook(new Book("444", "Clean Code", "Robert Martin"));

        System.out.println("Transactions:");
        lib.issue("Amit", "111");
        lib.issue("Amit", "222");
        lib.issue("Amit", "333");          // limit reached
        lib.issue("Neha", "111");          // out -> waiting list
        lib.issue("Ravi", "111");          // out -> waiting list
        lib.issue("Neha", "999");          // wrong ISBN
        lib.returnBook("Amit", "111");     // goes to Neha automatically
        lib.returnBook("Ravi", "222");     // Ravi does not have it

        lib.printStatus();
    }
}
