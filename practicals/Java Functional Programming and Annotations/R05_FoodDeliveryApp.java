import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * R05 - Real world: Food delivery app (like Swiggy / Zomato).
 *
 *  - Filters (veg only, rating 4+, fast delivery, cuisine) as Predicates
 *  - "Sort by" options as Comparators chosen from a Map (Strategy)
 *  - Delivery fee rules as a BiFunction strategy
 *  - Building a cart and bill with streams
 *
 * @author sandeeprsuthar
 */
public class R05_FoodDeliveryApp {

    static class Restaurant {
        final String name, cuisine; final double rating; final int minutes; final double distanceKm; final boolean pureVeg; final int costForTwo;
        Restaurant(String name, String cuisine, double rating, int minutes, double distanceKm, boolean pureVeg, int costForTwo) {
            this.name = name; this.cuisine = cuisine; this.rating = rating; this.minutes = minutes;
            this.distanceKm = distanceKm; this.pureVeg = pureVeg; this.costForTwo = costForTwo;
        }
        public String toString() {
            return String.format("%-16s %-12s %.1f*  %2d min  %.1f km  Rs.%d for two%s", name, cuisine, rating, minutes, distanceKm, costForTwo, pureVeg ? "  [VEG]" : "");
        }
    }

    public static void main(String[] args) {
        List<Restaurant> list = Arrays.asList(
                new Restaurant("Gujarati Thali", "Gujarati", 4.5, 30, 2.1, true, 500),
                new Restaurant("Biryani House", "Mughlai", 4.2, 40, 4.5, false, 700),
                new Restaurant("Pizza Point", "Italian", 3.9, 25, 1.2, false, 600),
                new Restaurant("Dosa Corner", "South Indian", 4.6, 20, 0.8, true, 300),
                new Restaurant("Chinese Wok", "Chinese", 4.0, 35, 3.0, false, 450),
                new Restaurant("Punjabi Dhaba", "North Indian", 4.3, 45, 6.2, false, 650));

        // Filters
        Map<String, Predicate<Restaurant>> filters = new LinkedHashMap<>();
        filters.put("Pure veg", r -> r.pureVeg);
        filters.put("Rating 4.0+", r -> r.rating >= 4.0);
        filters.put("Fast (<= 30 min)", r -> r.minutes <= 30);
        filters.put("Budget (<= 500 for two)", r -> r.costForTwo <= 500);

        List<String> chosen = Arrays.asList("Rating 4.0+", "Fast (<= 30 min)");
        Predicate<Restaurant> active = chosen.stream().map(filters::get).reduce(r -> true, Predicate::and);
        System.out.println("Filters " + chosen + ":");
        list.stream().filter(active).forEach(r -> System.out.println("  " + r));

        // Sort strategies
        Map<String, Comparator<Restaurant>> sortBy = new LinkedHashMap<>();
        sortBy.put("Relevance", Comparator.comparingDouble((Restaurant r) -> r.rating * 10 - r.minutes).reversed());
        sortBy.put("Delivery time", Comparator.comparingInt(r -> r.minutes));
        sortBy.put("Rating", Comparator.comparingDouble((Restaurant r) -> r.rating).reversed());
        sortBy.put("Cost: low to high", Comparator.comparingInt(r -> r.costForTwo));
        System.out.println("\nSort options:");
        sortBy.forEach((label, cmp) -> System.out.println("  " + label + " -> " +
                list.stream().sorted(cmp).limit(3).map(r -> r.name).collect(Collectors.toList())));

        // Delivery fee strategy: (distance, order value) -> fee
        BiFunction<Double, Double, Double> normalFee = (km, value) -> value >= 499 ? 0 : 20 + km * 8;
        BiFunction<Double, Double, Double> rainSurge = normalFee.andThen(fee -> fee + 30);

        // Cart
        Map<String, Integer> cartQty = new LinkedHashMap<>();
        cartQty.put("Masala Dosa", 2);
        cartQty.put("Filter Coffee", 2);
        cartQty.put("Idli Sambar", 1);
        Map<String, Integer> menu = new LinkedHashMap<>();
        menu.put("Masala Dosa", 120);
        menu.put("Filter Coffee", 40);
        menu.put("Idli Sambar", 80);

        Restaurant dosa = list.stream().filter(r -> r.name.equals("Dosa Corner")).findFirst().get();
        double itemTotal = cartQty.entrySet().stream().mapToDouble(e -> menu.get(e.getKey()) * e.getValue()).sum();
        System.out.println("\nBill from " + dosa.name + ":");
        cartQty.forEach((item, q) -> System.out.printf("  %-14s x%d  Rs.%5d%n", item, q, menu.get(item) * q));
        double gst = itemTotal * 0.05;
        double fee = normalFee.apply(dosa.distanceKm, itemTotal);
        double feeRain = rainSurge.apply(dosa.distanceKm, itemTotal);
        System.out.printf("  Item total            Rs.%7.2f%n  GST 5%%                Rs.%7.2f%n", itemTotal, gst);
        System.out.printf("  Delivery fee          Rs.%7.2f  (raining: Rs.%.2f)%n", fee, feeRain);
        System.out.printf("  TO PAY                Rs.%7.2f%n", itemTotal + gst + fee);

        System.out.println("\nCuisines available: " + list.stream().map(r -> r.cuisine).sorted().collect(Collectors.joining(", ")));
        System.out.println("Nearest pure veg  : " + list.stream().filter(r -> r.pureVeg)
                .min(Comparator.comparingDouble(r -> r.distanceKm)).map(r -> r.name).orElse("none"));
    }
}
