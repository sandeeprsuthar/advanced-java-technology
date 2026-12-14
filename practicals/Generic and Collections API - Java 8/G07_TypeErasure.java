import java.util.ArrayList;
import java.util.List;

/**
 * G07 - Advanced: Type erasure and the restrictions of generics.
 *
 * Generics exist only at compile time. The compiler checks the types,
 * then ERASES them: List<String> and List<Integer> both become plain
 * List in the bytecode. This explains the restrictions below.
 *
 * @author sandeeprsuthar
 */
public class G07_TypeErasure {

    static class Holder<T> {
        T value;

        // T t = new T();          // NOT allowed: type unknown at runtime
        // T[] arr = new T[10];    // NOT allowed: cannot create a generic array
        // static T shared;        // NOT allowed: static field cannot use T

        // Workaround: pass the Class object to create instances
        T create(Class<T> type) throws Exception {
            return type.getDeclaredConstructor().newInstance();
        }
    }

    public static void main(String[] args) throws Exception {
        List<String>  strings  = new ArrayList<>();
        List<Integer> integers = new ArrayList<>();

        // 1) Both have the SAME runtime class
        System.out.println("List<String>  class: " + strings.getClass().getName());
        System.out.println("List<Integer> class: " + integers.getClass().getName());
        System.out.println("Same class at runtime? " + (strings.getClass() == integers.getClass()));

        // 2) instanceof works only with the raw type or a wildcard
        System.out.println("strings instanceof List<?> : " + (strings instanceof List<?>));
        // strings instanceof List<String>   // COMPILE error

        // 3) Primitive types are not allowed: use wrapper classes
        // List<int> bad;                   // COMPILE error
        List<Integer> ok = new ArrayList<>();
        ok.add(5);                          // autoboxing int -> Integer
        System.out.println("List<Integer> with autoboxing: " + ok);

        // 4) Overloading on only the generic type is not allowed:
        //    void print(List<String> l) {}  and  void print(List<Integer> l) {}
        //    both erase to print(List) -> COMPILE error: name clash

        // 5) Creating an instance of T through a Class object
        Holder<StringBuilder> h = new Holder<>();
        StringBuilder sb = h.create(StringBuilder.class);
        sb.append("Created via Class<T>");
        System.out.println(sb);

        // 6) Raw types bypass the checks - avoid them
        @SuppressWarnings({"rawtypes", "unchecked"})
        List raw = strings;
        raw.add(42);                        // compiles with only a warning
        try {
            String s = strings.get(0);      // fails here, far from the real bug
            System.out.println(s);
        } catch (ClassCastException e) {
            System.out.println("Heap pollution via raw type -> ClassCastException");
        }
    }
}
