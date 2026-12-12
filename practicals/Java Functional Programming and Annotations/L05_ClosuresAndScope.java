import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

/**
 * L05 - Advanced: Variable capture (closures) and scope rules in lambdas.
 *
 *  - A lambda can READ local variables of the method it is written in,
 *    but they must be "effectively final" (never changed after assignment).
 *  - A lambda CAN change fields of the object or class.
 *  - To keep changing state from a lambda, wrap it: AtomicInteger, an array
 *    of size 1, or an object.
 *  - A lambda cannot declare a variable with the same name as a local
 *    variable in the enclosing method.
 *
 * @author sandeeprsuthar
 */
public class L05_ClosuresAndScope {

    static int staticCounter = 0;
    int instanceCounter = 0;

    // Returns a function that remembers 'start' and its own count (a closure)
    static Supplier<Integer> makeCounter(int start) {
        AtomicInteger value = new AtomicInteger(start);
        return () -> value.getAndIncrement();
    }

    void instanceDemo() {
        Runnable r = () -> instanceCounter++;    // fields can be changed
        r.run(); r.run();
        System.out.println("Instance field changed by lambda: " + instanceCounter);
    }

    public static void main(String[] args) {
        // 1) Reading an effectively final local variable
        String greeting = "Hello";                // never changed -> effectively final
        Runnable r = () -> System.out.println("1) Captured local variable: " + greeting);
        r.run();
        // greeting = "Hi";                       // would make the lambda above a COMPILE error

        // 2) Local variables cannot be changed inside a lambda
        int total = 0;
        // Runnable bad = () -> total++;          // COMPILE error: must be effectively final
        System.out.println("2) total stays " + total + " (cannot be modified inside a lambda)");

        // 3) Workarounds for changing state
        AtomicInteger atomic = new AtomicInteger();
        int[] box = {0};
        for (int i = 1; i <= 5; i++) {
            final int n = i;                      // copy loop variable into a final local
            Runnable add = () -> { atomic.addAndGet(n); box[0] += n; };
            add.run();
        }
        System.out.println("3) Sum 1..5 with AtomicInteger = " + atomic.get() + ", with int[] box = " + box[0]);

        // 4) Static and instance fields can be changed
        Runnable incStatic = () -> staticCounter++;
        incStatic.run(); incStatic.run(); incStatic.run();
        System.out.println("4) Static field changed by lambda: " + staticCounter);
        new L05_ClosuresAndScope().instanceDemo();

        // 5) Closures: each counter keeps its own captured state
        Supplier<Integer> tokenA = makeCounter(100);
        Supplier<Integer> tokenB = makeCounter(500);
        System.out.println("5) Counter A: " + tokenA.get() + ", " + tokenA.get() + ", " + tokenA.get()
                + " | Counter B: " + tokenB.get() + ", " + tokenB.get());

        // 6) Capture happens per lambda: each one remembers its own value
        List<Supplier<String>> tasks = new ArrayList<>();
        for (String s : new String[]{"A", "B", "C"}) tasks.add(() -> "task-" + s);
        System.out.print("6) Each lambda remembers its own value: ");
        tasks.forEach(t -> System.out.print(t.get() + " "));
        System.out.println();
    }
}
