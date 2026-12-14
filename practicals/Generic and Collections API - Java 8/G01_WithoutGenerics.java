import java.util.ArrayList;
import java.util.List;

/**
 * G01 - Basic: Why generics? The problem with raw types.
 *
 * Before Java 5, collections stored Object. You had to cast when reading,
 * and a wrong type was only discovered at RUN time (ClassCastException).
 * With generics the compiler checks the type at COMPILE time.
 *
 * @author sandeeprsuthar
 */
public class G01_WithoutGenerics {

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void main(String[] args) {

        // ---- Without generics (raw type) ----
        List rawList = new ArrayList();
        rawList.add("Java");
        rawList.add("Python");
        rawList.add(100);                    // compiler allows it, nothing stops us

        try {
            for (Object o : rawList) {
                String s = (String) o;       // explicit cast needed
                System.out.println("Raw list item: " + s.toUpperCase());
            }
        } catch (ClassCastException e) {
            System.out.println("Runtime error -> " + e.getClass().getSimpleName()
                    + ": an Integer was found in a list of Strings");
        }

        // ---- With generics ----
        List<String> safeList = new ArrayList<>();
        safeList.add("Java");
        safeList.add("Python");
        // safeList.add(100);               // COMPILE error: caught before running

        for (String s : safeList) {          // no cast needed
            System.out.println("Generic list item: " + s.toUpperCase());
        }

        System.out.println("\nBenefits of generics: type safety, no casting, compile-time checking, reusable code.");
    }
}
