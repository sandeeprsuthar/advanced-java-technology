import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * S09 - Advanced: flatMap and reduce on nested data.
 *
 * Real data is nested: customers have orders, orders have items. flatMap
 * flattens these levels so one pipeline can answer questions about all
 * items. reduce combines many values into one.
 *
 * @author sandeeprsuthar
 */
public class S09_FlatMapAndReduce {

    static class Item {
        final String name, category; final double price; final int qty;
        Item(String name, String category, double price, int qty) { this.name = name; this.category = category; this.price = price; this.qty = qty; }
        double total() { return price * qty; }
    }

    static class Order {
        final String id; final List<Item> items;
        Order(String id, Item... items) { this.id = id; this.items = Arrays.asList(items); }
        double total() { return items.stream().mapToDouble(Item::total).sum(); }
    }

    static class Customer {
        final String name; final List<Order> orders;
        Customer(String name, Order... orders) { this.name = name; this.orders = Arrays.asList(orders); }
    }

    public static void main(String[] args) {
        List<Customer> customers = Arrays.asList(
                new Customer("Amit",
                        new Order("O1", new Item("Pen", "Stationery", 10, 5), new Item("Notebook", "Stationery", 45, 3)),
                        new Order("O2", new Item("Mouse", "Electronics", 499, 1))),
                new Customer("Neha",
                        new Order("O3", new Item("Headphones", "Electronics", 1999, 1), new Item("Pen", "Stationery", 10, 10))),
                new Customer("Ravi",
                        new Order("O4", new Item("Novel", "Books", 350, 2)),
                        new Order("O5", new Item("Mouse", "Electronics", 499, 2), new Item("Novel", "Books", 350, 1))));

        // One level: customers -> orders
        long totalOrders = customers.stream().flatMap(c -> c.orders.stream()).count();
        System.out.println("Total orders                 : " + totalOrders);

        // Two levels: customers -> orders -> items
        List<String> allProducts = customers.stream()
                .flatMap(c -> c.orders.stream())
                .flatMap(o -> o.items.stream())
                .map(i -> i.name).distinct().sorted().collect(Collectors.toList());
        System.out.println("All products sold            : " + allProducts);

        // Units sold per product
        Map<String, Integer> units = customers.stream()
                .flatMap(c -> c.orders.stream()).flatMap(o -> o.items.stream())
                .collect(Collectors.groupingBy(i -> i.name, TreeMap::new, Collectors.summingInt(i -> i.qty)));
        System.out.println("Units sold per product       : " + units);

        // Revenue per category
        Map<String, Double> revenue = customers.stream()
                .flatMap(c -> c.orders.stream()).flatMap(o -> o.items.stream())
                .collect(Collectors.groupingBy(i -> i.category, TreeMap::new, Collectors.summingDouble(Item::total)));
        System.out.println("Revenue per category         : " + revenue);

        // reduce: grand total, two ways
        double grandTotal = customers.stream().flatMap(c -> c.orders.stream())
                .map(Order::total).reduce(0.0, Double::sum);
        System.out.println("Grand total (reduce)         : " + grandTotal);

        // Spend per customer and the top customer
        Map<String, Double> spend = customers.stream().collect(Collectors.toMap(
                c -> c.name, c -> c.orders.stream().mapToDouble(Order::total).sum(), (a, b) -> a, TreeMap::new));
        System.out.println("Spend per customer           : " + spend);
        Optional<Map.Entry<String, Double>> top = spend.entrySet().stream().max(Map.Entry.comparingByValue());
        System.out.println("Top customer                 : " + top.map(Map.Entry::getKey).orElse("none"));

        // Most expensive single order
        Order biggest = customers.stream().flatMap(c -> c.orders.stream())
                .max(Comparator.comparingDouble(Order::total)).get();
        System.out.println("Largest order                : " + biggest.id + " (Rs." + biggest.total() + ")");

        // Which customers bought a Mouse?
        System.out.println("Customers who bought Mouse   : " + customers.stream()
                .filter(c -> c.orders.stream().flatMap(o -> o.items.stream()).anyMatch(i -> i.name.equals("Mouse")))
                .map(c -> c.name).collect(Collectors.toList()));

        // reduce to build a String and to find the longest word
        String longest = Arrays.asList("stream", "flatMap", "reduce", "collectors").stream()
                .reduce((a, b) -> a.length() >= b.length() ? a : b).orElse("");
        System.out.println("Longest word (reduce)        : " + longest);

        // flatMap with Optional values: skip missing ones
        List<Optional<String>> maybeEmails = Arrays.asList(Optional.of("a@x.com"), Optional.<String>empty(), Optional.of("b@x.com"));
        System.out.println("Present emails (flatMap Opt) : " + maybeEmails.stream()
                .flatMap(o -> o.map(java.util.stream.Stream::of).orElseGet(java.util.stream.Stream::empty))
                .collect(Collectors.toList()));

        Function<Double, String> rupees = d -> String.format("Rs.%,.2f", d);
        System.out.println("Formatted grand total        : " + rupees.apply(grandTotal));
    }
}
