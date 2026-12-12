import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.TreeSet;

/**
 * R08 - Real world: Warehouse / shop inventory.
 *
 *   HashMap<String, Item>            stock lookup by SKU
 *   EnumMap<Category, Double>        stock value per category
 *   PriorityQueue<Item>              reorder list - lowest stock (relative to minimum) first
 *   TreeSet<Item>                    items sorted by expiry date to sell oldest first (FEFO)
 *
 * @author sandeeprsuthar
 */
public class R08_InventoryManagement {

    enum Category { GROCERY, DAIRY, STATIONERY, ELECTRONICS }

    static class Item {
        final String sku, name; final Category category; final double price;
        int qty; final int minLevel; final int expiryDay;   // expiryDay: days from today (999 = no expiry)

        Item(String sku, String name, Category category, double price, int qty, int minLevel, int expiryDay) {
            this.sku = sku; this.name = name; this.category = category; this.price = price;
            this.qty = qty; this.minLevel = minLevel; this.expiryDay = expiryDay;
        }
        double fillRatio() { return qty / (double) minLevel; }
        public String toString() { return name + "[" + qty + "]"; }
    }

    static class Inventory {
        private final Map<String, Item> stock = new HashMap<>();

        void add(Item i) { stock.put(i.sku, i); }

        void sell(String sku, int qty) {
            Item i = stock.get(sku);
            if (i == null)       { System.out.println("  x Unknown SKU " + sku); return; }
            if (i.qty < qty)     { System.out.println("  x Only " + i.qty + " " + i.name + " left, cannot sell " + qty); return; }
            i.qty -= qty;
            System.out.println("  Sold " + qty + " " + i.name + ", left " + i.qty
                    + (i.qty < i.minLevel ? "   <- below minimum " + i.minLevel : ""));
        }

        void restock(String sku, int qty) {
            Item i = stock.get(sku);
            if (i != null) { i.qty += qty; System.out.println("  Restocked " + i.name + " +" + qty + " = " + i.qty); }
        }

        void reorderReport() {
            PriorityQueue<Item> pq = new PriorityQueue<>(Comparator.comparingDouble(Item::fillRatio));
            for (Item i : stock.values()) if (i.qty < i.minLevel) pq.offer(i);
            System.out.println("\nReorder list (most urgent first):");
            if (pq.isEmpty()) System.out.println("  All items are above minimum level");
            while (!pq.isEmpty()) {
                Item i = pq.poll();
                System.out.printf("  %-12s have %3d, minimum %3d -> order %d%n", i.name, i.qty, i.minLevel, i.minLevel * 2 - i.qty);
            }
        }

        void valueByCategory() {
            Map<Category, Double> value = new EnumMap<>(Category.class);
            for (Item i : stock.values()) value.merge(i.category, i.price * i.qty, Double::sum);
            System.out.println("\nStock value by category:");
            double total = 0;
            for (Map.Entry<Category, Double> e : value.entrySet()) {
                System.out.printf("  %-12s Rs. %10.2f%n", e.getKey(), e.getValue());
                total += e.getValue();
            }
            System.out.printf("  %-12s Rs. %10.2f%n", "TOTAL", total);
        }

        void expiryReport(int withinDays) {
            TreeSet<Item> byExpiry = new TreeSet<>(Comparator.comparingInt((Item i) -> i.expiryDay)
                                                            .thenComparing(i -> i.sku));
            byExpiry.addAll(stock.values());
            List<String> soon = new ArrayList<>();
            for (Item i : byExpiry) {
                if (i.expiryDay > withinDays) break;     // sorted, so we can stop early
                soon.add(i.name + " (" + i.expiryDay + " days)");
            }
            System.out.println("\nExpiring within " + withinDays + " days (sell first): " + soon);
        }
    }

    public static void main(String[] args) {
        Inventory inv = new Inventory();
        inv.add(new Item("G01", "Rice 5kg",   Category.GROCERY,     420, 40, 20, 180));
        inv.add(new Item("D01", "Milk 1L",    Category.DAIRY,        66, 30, 25, 2));
        inv.add(new Item("D02", "Paneer",     Category.DAIRY,        90, 12, 10, 4));
        inv.add(new Item("S01", "Notebook",   Category.STATIONERY,   45, 100, 50, 999));
        inv.add(new Item("E01", "USB Cable",  Category.ELECTRONICS, 199, 15, 10, 999));
        inv.add(new Item("G02", "Bread",      Category.GROCERY,      40, 18, 15, 3));

        System.out.println("Day's sales:");
        inv.sell("D01", 22);
        inv.sell("D02", 5);
        inv.sell("E01", 20);
        inv.sell("S01", 60);
        inv.sell("G02", 10);
        inv.sell("X99", 1);
        inv.restock("E01", 5);

        inv.reorderReport();
        inv.valueByCategory();
        inv.expiryReport(5);
    }
}
