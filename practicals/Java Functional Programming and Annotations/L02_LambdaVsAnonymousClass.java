import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * L02 - Intermediate: Lambda vs anonymous inner class.
 *
 *                       Anonymous class            Lambda
 *  Code size            long                       short
 *  'this' means         the anonymous object       the enclosing object
 *  Works for            any interface/abstract     functional interfaces only
 *                       class, can hold fields
 *  Compiled as          a separate .class file     invokedynamic (no extra class)
 *
 * @author sandeeprsuthar
 */
public class L02_LambdaVsAnonymousClass {

    private final String name = "Outer object";

    void showThis() {
        Runnable anon = new Runnable() {
            private final String name = "Anonymous object";
            @Override
            public void run() {
                System.out.println("  Anonymous class: this.name = " + this.name);
            }
        };
        Runnable lambda = () -> System.out.println("  Lambda         : this.name = " + this.name);
        anon.run();
        lambda.run();
    }

    public static void main(String[] args) {
        List<String> names = new ArrayList<>(Arrays.asList("Rahul", "amit", "Zoya", "neha"));

        // Same comparator three ways
        Collections.sort(names, new Comparator<String>() {
            @Override
            public int compare(String a, String b) {
                return a.compareToIgnoreCase(b);
            }
        });
        System.out.println("Anonymous class  : " + names);

        Collections.sort(names, (a, b) -> b.compareToIgnoreCase(a));
        System.out.println("Lambda (reverse) : " + names);

        names.sort(String::compareToIgnoreCase);
        System.out.println("Method reference : " + names);

        System.out.println("\nWhat does 'this' refer to?");
        new L02_LambdaVsAnonymousClass().showThis();

        // An anonymous class can keep its own state; a lambda cannot have fields
        Runnable counter = new Runnable() {
            private int calls = 0;
            public void run() { System.out.println("  Anonymous class call #" + (++calls)); }
        };
        System.out.println("\nState inside an anonymous class:");
        counter.run(); counter.run();

        System.out.println("\nRule: use a lambda for a functional interface; use an anonymous class when you"
                + "\nneed fields, several methods, or an abstract class.");
    }
}
