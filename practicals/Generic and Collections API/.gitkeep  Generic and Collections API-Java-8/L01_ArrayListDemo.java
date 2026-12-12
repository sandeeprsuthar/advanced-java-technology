import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * L01 - Basic: ArrayList.
 *
 * A resizable array: keeps insertion order, allows duplicates and null,
 * and gives fast access by index - get(i) is O(1).
 * Inserting or removing in the middle is slower, because the elements
 * after that position have to shift.
 *
 * @author sandeeprsuthar
 */
public class L01_ArrayListDemo {

    public static void main(String[] args) {
        List<String> fruits = new ArrayList<>();

        // Add
        fruits.add("Apple");
        fruits.add("Banana");
        fruits.add("Mango");
        fruits.add(1, "Orange");              // insert at index 1
        fruits.add("Apple");                  // duplicate allowed
        System.out.println("List            : " + fruits);

        // Access by index
        System.out.println("get(2)          : " + fruits.get(2));
        System.out.println("indexOf(Apple)  : " + fruits.indexOf("Apple"));
        System.out.println("lastIndexOf     : " + fruits.lastIndexOf("Apple"));

        // Update
        fruits.set(0, "Grapes");
        System.out.println("set(0, Grapes)  : " + fruits);

        // Remove by index vs by object
        fruits.remove(1);                     // removes "Orange" (index)
        fruits.remove("Apple");               // removes first "Apple" (object)
        System.out.println("After removes   : " + fruits);

        // Four ways to loop
        System.out.print("for loop        : ");
        for (int i = 0; i < fruits.size(); i++) System.out.print(fruits.get(i) + " ");
        System.out.print("\nfor-each        : ");
        for (String f : fruits) System.out.print(f + " ");
        System.out.print("\nforEach lambda  : ");
        fruits.forEach(f -> System.out.print(f + " "));
        System.out.print("\nmethod reference: ");
        fruits.stream().map(f -> f + " ").forEach(System.out::print);
        System.out.println();

        // subList, sort, contains
        List<Integer> nums = new ArrayList<>(Arrays.asList(50, 10, 40, 20, 30));
        System.out.println("\nsubList(1, 4)   : " + nums.subList(1, 4));
        nums.sort(null);                      // null = natural order
        System.out.println("sorted          : " + nums);
        System.out.println("contains(40)    : " + nums.contains(40));

        // Careful: remove(int) vs remove(Object) with Integer lists
        nums.remove(Integer.valueOf(10));     // removes the VALUE 10
        nums.remove(0);                       // removes the element at INDEX 0
        System.out.println("After remove(Integer 10) and remove(0): " + nums);

        // Convert to array and back
        Integer[] arr = nums.toArray(new Integer[0]);
        System.out.println("toArray         : " + Arrays.toString(arr));
    }
}
