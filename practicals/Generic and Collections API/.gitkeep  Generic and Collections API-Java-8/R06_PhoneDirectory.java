import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * R06 - Real world: Phone contacts with search-as-you-type.
 *
 *   TreeMap<String, Contact>  contacts sorted by name (case-insensitive)
 *   subMap(prefix, prefix+'￿')   all names starting with a prefix,
 *                                      the trick behind autocomplete
 *   Map<Character, List<...>>         A-Z index like a phone's contact list
 *   LinkedHashSet<String>             recent calls, no duplicates, newest last
 *
 * @author sandeeprsuthar
 */
public class R06_PhoneDirectory {

    static class Contact {
        final String name; final Set<String> numbers = new LinkedHashSet<>();
        Contact(String name) { this.name = name; }
        public String toString() { return name + " " + numbers; }
    }

    static class Directory {
        private final TreeMap<String, Contact> contacts = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        private final Map<String, String> reverseLookup = new TreeMap<>();     // number -> name
        private final LinkedHashSet<String> recent = new LinkedHashSet<>();

        void add(String name, String number) {
            contacts.computeIfAbsent(name, Contact::new).numbers.add(number);
            reverseLookup.put(number, name);
        }

        SortedMap<String, Contact> searchPrefix(String prefix) {
            return contacts.subMap(prefix, prefix + Character.MAX_VALUE);
        }

        void call(String name) {
            Contact c = contacts.get(name);
            if (c == null) { System.out.println("  x No contact " + name); return; }
            recent.remove(c.name);           // move to the end if already there
            recent.add(c.name);
            System.out.println("  Calling " + c.name + " on " + c.numbers.iterator().next());
        }

        String whoIs(String number) { return reverseLookup.getOrDefault(number, "Unknown caller"); }

        void printIndex() {
            Map<Character, List<String>> index = new TreeMap<>();
            for (String name : contacts.keySet()) {
                index.computeIfAbsent(Character.toUpperCase(name.charAt(0)), k -> new ArrayList<>()).add(name);
            }
            index.forEach((letter, names) -> System.out.println("  " + letter + " : " + names));
        }

        List<String> recentCalls() {
            List<String> list = new ArrayList<>(recent);
            java.util.Collections.reverse(list);   // newest first
            return list;
        }
    }

    public static void main(String[] args) {
        Directory d = new Directory();
        d.add("Rahul Shah", "98250 11111");
        d.add("rajesh Patel", "98980 22222");
        d.add("Ramesh Joshi", "97230 33333");
        d.add("Priya Mehta", "99090 44444");
        d.add("Rahul Shah", "79000 55555");      // second number, same contact
        d.add("Amit Desai", "90990 66666");
        d.add("Pooja Rana", "93270 77777");

        System.out.println("A-Z index:");
        d.printIndex();

        for (String prefix : new String[]{"ra", "Rah", "P", "Z"}) {
            System.out.println("\nTyped \"" + prefix + "\" -> " + d.searchPrefix(prefix).values());
        }

        System.out.println("\nCaller ID for 79000 55555: " + d.whoIs("79000 55555"));
        System.out.println("Caller ID for 11111 00000: " + d.whoIs("11111 00000"));

        System.out.println("\nCalls:");
        d.call("priya mehta");
        d.call("Amit Desai");
        d.call("Rahul Shah");
        d.call("Priya Mehta");                    // called again, moves to the top
        d.call("Unknown");
        System.out.println("Recent calls (newest first): " + d.recentCalls());
    }
}
