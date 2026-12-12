import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * G06 - Intermediate: Generic interfaces.
 *
 * One generic interface, Repository<T, ID>, is implemented for two
 * different entity types. The same contract works for students, books,
 * or anything else - the idea behind Spring Data repositories.
 *
 * @author sandeeprsuthar
 */
public class G06_GenericInterface {

    // Generic interface with two type parameters
    interface Repository<T, ID> {
        void save(ID id, T item);
        T findById(ID id);
        List<T> findAll();
        boolean delete(ID id);
    }

    // A reusable in-memory implementation that works for ANY type
    static class InMemoryRepository<T, ID> implements Repository<T, ID> {
        private final Map<ID, T> store = new HashMap<>();

        public void save(ID id, T item)  { store.put(id, item); }
        public T findById(ID id)         { return store.get(id); }
        public List<T> findAll()         { return new ArrayList<>(store.values()); }
        public boolean delete(ID id)     { return store.remove(id) != null; }
    }

    // A generic functional-style interface
    interface Converter<F, T> {
        T convert(F from);
    }

    static class Student {
        final String name; final double marks;
        Student(String name, double marks) { this.name = name; this.marks = marks; }
        public String toString() { return name + "(" + marks + ")"; }
    }

    static class Book {
        final String title;
        Book(String title) { this.title = title; }
        public String toString() { return "Book[" + title + "]"; }
    }

    public static void main(String[] args) {
        // Integer id -> Student
        Repository<Student, Integer> students = new InMemoryRepository<>();
        students.save(1, new Student("Rahul", 78));
        students.save(2, new Student("Priya", 91));
        System.out.println("Student 2     : " + students.findById(2));
        System.out.println("All students  : " + students.findAll());

        // String id (ISBN) -> Book: same interface, different types
        Repository<Book, String> books = new InMemoryRepository<>();
        books.save("978-0134685991", new Book("Effective Java"));
        books.save("978-1617294945", new Book("Spring in Action"));
        System.out.println("Book by ISBN  : " + books.findById("978-0134685991"));
        System.out.println("Delete book   : " + books.delete("978-1617294945"));
        System.out.println("Books left    : " + books.findAll());

        // Implementing a generic interface with a lambda
        Converter<String, Integer> length = s -> s.length();
        Converter<Double, String>  grade  = m -> m >= 80 ? "A" : m >= 60 ? "B" : "C";
        System.out.println("\nLength of \"Generics\": " + length.convert("Generics"));
        System.out.println("Grade for 85.0      : " + grade.convert(85.0));
    }
}
