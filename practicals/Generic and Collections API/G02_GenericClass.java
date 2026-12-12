/**
 * G02 - Basic: Writing your own generic classes.
 *
 *  Box<T>      - one type parameter
 *  Pair<K, V>  - two type parameters
 *
 * Common type parameter names: T (Type), E (Element), K (Key), V (Value), N (Number).
 *
 * @author sandeeprsuthar
 */
public class G02_GenericClass {

    // A container that can hold ONE value of ANY type
    static class Box<T> {
        private T value;

        public void set(T value) { this.value = value; }
        public T get()           { return value; }

        public String typeName() {
            return value == null ? "null" : value.getClass().getSimpleName();
        }
    }

    // A class with two type parameters
    static class Pair<K, V> {
        private final K key;
        private final V value;

        Pair(K key, V value) { this.key = key; this.value = value; }

        public K getKey()   { return key; }
        public V getValue() { return value; }

        @Override
        public String toString() { return "(" + key + ", " + value + ")"; }
    }

    public static void main(String[] args) {
        Box<Integer> intBox = new Box<>();
        intBox.set(25);
        int n = intBox.get();                 // no cast, auto-unboxing
        System.out.println("Integer box: " + n + "  [type: " + intBox.typeName() + "]");

        Box<String> strBox = new Box<>();
        strBox.set("Generics");
        System.out.println("String box : " + strBox.get() + "  [type: " + strBox.typeName() + "]");

        Box<Double> dblBox = new Box<>();
        dblBox.set(99.5);
        System.out.println("Double box : " + dblBox.get() + "  [type: " + dblBox.typeName() + "]");

        Pair<String, Integer> marks = new Pair<>("Rahul", 85);
        Pair<Integer, String> city  = new Pair<>(380001, "Ahmedabad");
        System.out.println("\nPair<String, Integer>: " + marks + " -> key=" + marks.getKey());
        System.out.println("Pair<Integer, String>: " + city + " -> value=" + city.getValue());
    }
}
