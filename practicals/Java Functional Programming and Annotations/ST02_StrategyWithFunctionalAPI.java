import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * ST02 - Advanced: Strategy pattern using the java.util.function API.
 *
 * Strategies are stored in a Map and picked by a key at run time, with
 * no if/else or switch:
 *
 *   Map<String, BinaryOperator<Double>>   calculator operations
 *   EnumMap<Plan, Function<..>>           tax rules per plan
 *   Map<String, Comparator<T>>            sort options on a website
 *   Predicate-based validation strategies
 *
 * @author sandeeprsuthar
 */
public class ST02_StrategyWithFunctionalAPI {

    enum Regime { OLD, NEW }

    static class Product {
        final String name; final double price; final double rating; final int sold;
        Product(String name, double price, double rating, int sold) {
            this.name = name; this.price = price; this.rating = rating; this.sold = sold;
        }
        double getPrice() { return price; }
        double getRating() { return rating; }
        int getSold() { return sold; }
        public String toString() { return name; }
    }

    public static void main(String[] args) {
        // 1) Calculator: operation strategies looked up by symbol
        Map<String, BinaryOperator<Double>> ops = new LinkedHashMap<>();
        ops.put("+", (a, b) -> a + b);
        ops.put("-", (a, b) -> a - b);
        ops.put("*", (a, b) -> a * b);
        ops.put("/", (a, b) -> b == 0 ? Double.NaN : a / b);
        ops.put("^", Math::pow);
        System.out.println("1) Calculator strategies:");
        for (String sym : ops.keySet()) {
            System.out.println("   12 " + sym + " 4 = " + ops.get(sym).apply(12.0, 4.0));
        }

        // 2) Income tax strategies (simplified slabs for illustration only)
        Map<Regime, Function<Double, Double>> tax = new EnumMap<>(Regime.class);
        tax.put(Regime.OLD, income -> income <= 500000 ? 0 : (income - 500000) * 0.20);
        tax.put(Regime.NEW, income -> income <= 700000 ? 0 : (income - 700000) * 0.15);
        double income = 1200000;
        System.out.println("\n2) Tax on Rs." + (long) income + " (simplified, illustrative slabs):");
        tax.forEach((regime, rule) -> System.out.printf("   %s regime: Rs.%.0f%n", regime, rule.apply(income)));
        Regime better = tax.get(Regime.OLD).apply(income) <= tax.get(Regime.NEW).apply(income) ? Regime.OLD : Regime.NEW;
        System.out.println("   Lower tax under: " + better);

        // 3) Sort strategies like "Sort by" on a shopping site
        List<Product> products = Arrays.asList(
                new Product("Headphones", 1999, 4.3, 1200),
                new Product("Keyboard", 1299, 4.5, 800),
                new Product("Mouse", 599, 4.1, 3000),
                new Product("Webcam", 2499, 3.9, 400));
        Map<String, Comparator<Product>> sortBy = new LinkedHashMap<>();
        sortBy.put("Price: Low to High", Comparator.comparingDouble(Product::getPrice));
        sortBy.put("Price: High to Low", Comparator.comparingDouble(Product::getPrice).reversed());
        sortBy.put("Customer Rating",    Comparator.comparingDouble(Product::getRating).reversed());
        sortBy.put("Popularity",         Comparator.comparingInt(Product::getSold).reversed());
        System.out.println("\n3) Sort strategies:");
        sortBy.forEach((label, cmp) -> {
            Product[] copy = products.toArray(new Product[0]);
            Arrays.sort(copy, cmp);
            System.out.println("   " + label + " -> " + Arrays.toString(copy));
        });

        // 4) Password validation strategies: different rules per user type
        Map<String, Predicate<String>> rules = new LinkedHashMap<>();
        rules.put("Basic (8+ chars)", p -> p.length() >= 8);
        rules.put("Strong (8+, digit, upper, symbol)", p -> p.length() >= 8 && p.matches(".*\\d.*")
                && p.matches(".*[A-Z].*") && p.matches(".*[^A-Za-z0-9].*"));
        String[] passwords = {"java1234", "Java@2026", "abc"};
        System.out.println("\n4) Password validation strategies:");
        for (Map.Entry<String, Predicate<String>> r : rules.entrySet()) {
            StringBuilder line = new StringBuilder("   " + r.getKey() + ": ");
            for (String p : passwords) line.append(p).append("=").append(r.getValue().test(p) ? "OK" : "X").append("  ");
            System.out.println(line);
        }
    }
}
