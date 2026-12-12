import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * C02 - Intermediate: The Collections utility class.
 *
 * Collection  (interface) = the root type of List, Set, Queue.
 * Collections (class)     = static helper methods that work on collections:
 *                           sort, search, shuffle, min/max, read-only and
 *                           thread-safe wrappers, and more.
 *
 * @author sandeeprsuthar
 */
public class C02_CollectionsUtility {

    public static void main(String[] args) {
        List<Integer> nums = new ArrayList<>(Arrays.asList(42, 7, 19, 88, 7, 3, 56));
        System.out.println("Original        : " + nums);

        Collections.sort(nums);
        System.out.println("sort            : " + nums);

        System.out.println("binarySearch(19): index " + Collections.binarySearch(nums, 19)
                + "  (list must be sorted first)");

        Collections.sort(nums, Collections.reverseOrder());
        System.out.println("reverseOrder    : " + nums);

        Collections.reverse(nums);
        System.out.println("reverse         : " + nums);

        Collections.shuffle(nums, new Random(1));      // fixed seed -> same output each run
        System.out.println("shuffle         : " + nums);

        Collections.swap(nums, 0, nums.size() - 1);
        System.out.println("swap(first,last): " + nums);

        System.out.println("max / min       : " + Collections.max(nums) + " / " + Collections.min(nums));
        System.out.println("frequency(7)    : " + Collections.frequency(nums, 7));

        Collections.rotate(nums, 2);
        System.out.println("rotate(2)       : " + nums);

        List<String> filled = new ArrayList<>(Collections.nCopies(3, "-"));
        Collections.fill(filled, "*");
        System.out.println("nCopies + fill  : " + filled);

        List<String> names = new ArrayList<>();
        Collections.addAll(names, "Zoya", "amit", "Bhavin");
        Collections.sort(names, String.CASE_INSENSITIVE_ORDER);
        System.out.println("addAll + sort ignoring case: " + names);

        // Read-only wrapper
        List<String> readOnly = Collections.unmodifiableList(names);
        try {
            readOnly.add("New");
        } catch (UnsupportedOperationException e) {
            System.out.println("unmodifiableList: add() -> UnsupportedOperationException");
        }

        // Thread-safe wrapper
        List<Integer> safe = Collections.synchronizedList(new ArrayList<>());
        safe.add(1);
        System.out.println("synchronizedList: " + safe + " (safe to use from many threads)");

        System.out.println("emptyList       : " + Collections.emptyList()
                + ", singletonList: " + Collections.singletonList("only"));
        System.out.println("disjoint([1,2],[3,4]): " + Collections.disjoint(
                Arrays.asList(1, 2), Arrays.asList(3, 4)));
    }
}
