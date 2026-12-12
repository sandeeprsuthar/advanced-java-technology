import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * B02 - Advanced (real world): Iterators that hide hard work.
 *
 * Scenario 1 - Paginated API: a REST API returns 3 records per page.
 *   PagedIterator fetches the next page ONLY when the caller needs it
 *   (lazy loading). The caller just writes a for-each loop. This is how
 *   database cursors, JDBC ResultSet and cloud SDK list() calls work.
 *
 * Scenario 2 - Nested menu (tree): a restaurant menu has categories inside
 *   categories. MenuIterator walks the whole tree depth-first with a stack,
 *   so the caller sees a flat list of dishes.
 *
 * Scenario 3 - Combining iterators: a "merged feed" of two sorted lists
 *   (like merging notifications from two apps by time).
 *
 * @author sandeeprsuthar
 */
public class B02_IteratorRealWorld {

    // ================= Scenario 1: paginated API =================
    static class FakeOrderApi {                                  // pretend remote server
        private final List<String> all = new ArrayList<>();
        int calls = 0;
        FakeOrderApi(int n) { for (int i = 1; i <= n; i++) all.add("ORD-" + (100 + i)); }
        List<String> getPage(int page, int size) {
            calls++;
            System.out.println("      (HTTP GET /orders?page=" + page + "&size=" + size + ")");
            int from = page * size;
            if (from >= all.size()) return Collections.emptyList();
            return all.subList(from, Math.min(all.size(), from + size));
        }
    }

    static class PagedIterable implements Iterable<String> {
        private final FakeOrderApi api; private final int pageSize;
        PagedIterable(FakeOrderApi api, int pageSize) { this.api = api; this.pageSize = pageSize; }

        public Iterator<String> iterator() {
            return new Iterator<String>() {
                private int page = 0;
                private Iterator<String> current = Collections.<String>emptyList().iterator();
                private boolean finished = false;

                public boolean hasNext() {
                    if (current.hasNext()) return true;
                    if (finished) return false;
                    List<String> next = api.getPage(page++, pageSize);   // load lazily
                    if (next.isEmpty()) { finished = true; return false; }
                    current = next.iterator();
                    return true;
                }
                public String next() { if (!hasNext()) throw new NoSuchElementException(); return current.next(); }
            };
        }
    }

    // ================= Scenario 2: tree iterator =================
    static class MenuItem {
        final String name; final double price; final List<MenuItem> children = new ArrayList<>();
        MenuItem(String name, double price) { this.name = name; this.price = price; }
        MenuItem(String category, MenuItem... items) { this(category, -1); children.addAll(Arrays.asList(items)); }
        boolean isDish() { return price >= 0; }
    }

    static class MenuIterator implements Iterator<MenuItem> {      // depth-first, returns dishes only
        private final Deque<MenuItem> stack = new ArrayDeque<>();
        private MenuItem nextDish;
        MenuIterator(MenuItem root) { stack.push(root); advance(); }
        private void advance() {
            nextDish = null;
            while (!stack.isEmpty()) {
                MenuItem m = stack.pop();
                for (int i = m.children.size() - 1; i >= 0; i--) stack.push(m.children.get(i));
                if (m.isDish()) { nextDish = m; return; }
            }
        }
        public boolean hasNext() { return nextDish != null; }
        public MenuItem next() { if (nextDish == null) throw new NoSuchElementException(); MenuItem m = nextDish; advance(); return m; }
    }

    // ================= Scenario 3: merging iterator =================
    static Iterator<Integer> mergeSorted(Iterator<Integer> a, Iterator<Integer> b) {
        return new Iterator<Integer>() {
            Integer x = a.hasNext() ? a.next() : null, y = b.hasNext() ? b.next() : null;
            public boolean hasNext() { return x != null || y != null; }
            public Integer next() {
                if (!hasNext()) throw new NoSuchElementException();
                Integer out;
                if (y == null || (x != null && x <= y)) { out = x; x = a.hasNext() ? a.next() : null; }
                else { out = y; y = b.hasNext() ? b.next() : null; }
                return out;
            }
        };
    }

    public static void main(String[] args) {
        System.out.println("Scenario 1 - lazy paginated API (10 orders, page size 3):");
        FakeOrderApi api = new FakeOrderApi(10);
        int shown = 0;
        for (String order : new PagedIterable(api, 3)) {
            System.out.println("    processing " + order);
            if (++shown == 5) { System.out.println("    stop after 5 - remaining pages are never downloaded"); break; }
        }
        System.out.println("    API calls made: " + api.calls);

        System.out.println("\nScenario 2 - nested menu walked as a flat list:");
        MenuItem menu = new MenuItem("Menu",
                new MenuItem("Starters", new MenuItem("Paneer Tikka", 220), new MenuItem("Veg Soup", 120)),
                new MenuItem("Main Course",
                        new MenuItem("North Indian", new MenuItem("Dal Makhani", 260), new MenuItem("Butter Naan", 60)),
                        new MenuItem("Gujarati", new MenuItem("Gujarati Thali", 350))),
                new MenuItem("Desserts", new MenuItem("Gulab Jamun", 90)));
        Iterator<MenuItem> it = new MenuIterator(menu);
        double total = 0; int count = 0;
        while (it.hasNext()) {
            MenuItem d = it.next();
            System.out.printf("    %-15s Rs.%.0f%n", d.name, d.price);
            total += d.price; count++;
        }
        System.out.printf("    %d dishes, average price Rs.%.2f%n", count, total / count);

        System.out.println("\nScenario 3 - merged feed of two sorted timelines:");
        Iterator<Integer> merged = mergeSorted(Arrays.asList(900, 1015, 1230).iterator(), Arrays.asList(945, 1100, 1300, 1310).iterator());
        StringBuilder sb = new StringBuilder("    ");
        while (merged.hasNext()) sb.append(merged.next()).append(" ");
        System.out.println(sb);
    }
}
