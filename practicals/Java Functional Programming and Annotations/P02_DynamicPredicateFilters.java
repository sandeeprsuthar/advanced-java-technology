import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * P02 - Advanced: Building filters at run time (like an e-commerce search page).
 *
 * The user ticks filters (brand, price range, rating, in-stock). Each
 * filter is a Predicate; we combine only the selected ones with and().
 * Starting from "always true" (p -> true) and reducing with Predicate::and
 * gives one final Predicate. This is how shopping-site filters work.
 *
 * @author sandeeprsuthar
 */
public class P02_DynamicPredicateFilters {

    static class Phone {
        final String brand, model; final int price; final double rating; final boolean inStock; final int ramGb;
        Phone(String brand, String model, int price, double rating, boolean inStock, int ramGb) {
            this.brand = brand; this.model = model; this.price = price;
            this.rating = rating; this.inStock = inStock; this.ramGb = ramGb;
        }
        public String toString() { return brand + " " + model + " (Rs." + price + ", " + rating + "*, " + ramGb + "GB)"; }
    }

    // Reusable predicate "factories"
    static Predicate<Phone> brandIn(String... brands) { List<String> b = Arrays.asList(brands); return p -> b.contains(p.brand); }
    static Predicate<Phone> priceBetween(int min, int max) { return p -> p.price >= min && p.price <= max; }
    static Predicate<Phone> ratingAtLeast(double r) { return p -> p.rating >= r; }
    static Predicate<Phone> ramAtLeast(int gb) { return p -> p.ramGb >= gb; }
    static final Predicate<Phone> IN_STOCK = p -> p.inStock;

    static Predicate<Phone> combineAll(List<Predicate<Phone>> filters) {
        return filters.stream().reduce(p -> true, Predicate::and);
    }

    static Predicate<Phone> combineAny(List<Predicate<Phone>> filters) {
        return filters.stream().reduce(p -> false, Predicate::or);
    }

    public static void main(String[] args) {
        List<Phone> catalogue = Arrays.asList(
                new Phone("Samsung", "M34",    16999, 4.2, true,  6),
                new Phone("Samsung", "S23",    64999, 4.6, true,  8),
                new Phone("Redmi",   "Note 13", 18999, 4.1, false, 8),
                new Phone("Redmi",   "12C",     8999, 3.9, true,  4),
                new Phone("Apple",   "iPhone 15", 69999, 4.7, true, 6),
                new Phone("OnePlus", "Nord CE",  24999, 4.4, true, 8),
                new Phone("Realme",  "Narzo",    11999, 4.0, true, 6));

        // Each "search" is the set of filters the user ticked
        Map<String, List<Predicate<Phone>>> searches = new LinkedHashMap<>();
        searches.put("No filters", new ArrayList<Predicate<Phone>>());
        searches.put("Under 20000, in stock", Arrays.asList(priceBetween(0, 20000), IN_STOCK));
        searches.put("Samsung or OnePlus, 8GB+ RAM", Arrays.asList(brandIn("Samsung", "OnePlus"), ramAtLeast(8)));
        searches.put("Rating 4.3+, 15000-70000, in stock", Arrays.asList(ratingAtLeast(4.3), priceBetween(15000, 70000), IN_STOCK));

        for (Map.Entry<String, List<Predicate<Phone>>> s : searches.entrySet()) {
            Predicate<Phone> filter = combineAll(s.getValue());
            List<Phone> result = catalogue.stream().filter(filter).collect(Collectors.toList());
            System.out.println("Search: " + s.getKey() + "  -> " + result.size() + " result(s)");
            result.forEach(p -> System.out.println("   " + p));
        }

        // OR across filters: show deals that match ANY promotion rule
        List<Predicate<Phone>> deals = Arrays.asList(priceBetween(0, 10000), ratingAtLeast(4.6));
        System.out.println("\nDeals (budget under 10000 OR top rated 4.6+):");
        catalogue.stream().filter(combineAny(deals)).forEach(p -> System.out.println("   " + p));

        // Count of phones failing a rule using negate()
        long outOfStock = catalogue.stream().filter(IN_STOCK.negate()).count();
        System.out.println("\nOut of stock: " + outOfStock);
    }
}
