import java.util.Arrays;

/**
 * G03 - Basic: Generic methods.
 * A method can declare its own type parameter <T> before the return type,
 * even inside a non-generic class. The compiler infers T from the arguments.
 *
 * @author sandeeprsuthar
 */
public class G03_GenericMethod {

    // Prints any type of array
    public static <T> void printArray(T[] array) {
        for (T item : array) System.out.print(item + " ");
        System.out.println();
    }

    // Swaps two elements of any array
    public static <T> void swap(T[] array, int i, int j) {
        T temp = array[i];
        array[i] = array[j];
        array[j] = temp;
    }

    // Returns the first element of any array (or null if it is empty)
    public static <T> T getFirst(T[] array) {
        return array.length > 0 ? array[0] : null;
    }

    // Counts how many times a value appears
    public static <T> int count(T[] array, T value) {
        int c = 0;
        for (T item : array) if (item.equals(value)) c++;
        return c;
    }

    public static void main(String[] args) {
        Integer[]   numbers = {10, 20, 30, 20, 50};
        String[]    names   = {"Amit", "Neha", "Ravi"};
        Character[] chars   = {'J', 'A', 'V', 'A'};

        System.out.print("Integer array  : "); printArray(numbers);
        System.out.print("String array   : "); printArray(names);
        System.out.print("Character array: "); printArray(chars);

        swap(names, 0, 2);
        System.out.println("\nAfter swap(names, 0, 2): " + Arrays.toString(names));

        System.out.println("First number     : " + getFirst(numbers));
        System.out.println("Count of 20      : " + count(numbers, 20));
        System.out.println("Count of 'A'     : " + count(chars, 'A'));

        // Explicit type argument (rarely needed)
        System.out.println("Explicit <String>: " + G03_GenericMethod.<String>getFirst(names));
    }
}
