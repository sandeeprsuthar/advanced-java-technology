import java.time.LocalDate;
import java.time.Month;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * R01 - Real world: E-commerce order analytics dashboard.
 *
 * Questions a business asks every day, each answered with one stream:
 * revenue per month, orders by status, cancellation rate, best-selling
 * products, top cities, repeat customers and average order value.
 *
 * @author sandeeprsuthar
 */
public class R01_ECommerceOrderAnalytics {

    enum Status { DELIVERED, SHIPPED, CANCELLED, RETURNED }

    static class Order {
        final int id; final String customer, city, product; final double amount; final LocalDate date; final Status status;
        Order(int id, String customer, String city, String product, double amount, LocalDate date, Status status) {
            this.id = id; this.customer = customer; this.city = city; this.product = product;
            this.amount = amount; this.date = date; this.status = status;
        }
    }

    static Order o(int id, String cust, String city, String product, double amt, int month, int day, Status st) {
        return new Order(id, cust, city, product, amt, LocalDate.of(2026, month, day), st);
    }

    public static void main(String[] args) {
        List<Order> orders = Arrays.asList(
                o(1, "Amit", "Ahmedabad", "Laptop", 55000, 9, 3, Status.DELIVERED),
                o(2, "Neha", "Surat", "Headphones", 1999, 9, 7, Status.DELIVERED),
                o(3, "Ravi", "Pune", "Mobile", 18999, 9, 15, Status.CANCELLED),
                o(4, "Amit", "Ahmedabad", "Mouse", 499, 10, 2, Status.DELIVERED),
                o(5, "Pooja", "Ahmedabad", "Mobile", 18999, 10, 9, Status.RETURNED),
                o(6, "Neha", "Surat", "Laptop", 62000, 10, 21, Status.DELIVERED),
                o(7, "Karan", "Pune", "Headphones", 1999, 11, 4, Status.SHIPPED),
                o(8, "Amit", "Ahmedabad", "Headphones", 1999, 11, 11, Status.DELIVERED),
                o(9, "Isha", "Rajkot", "Mobile", 18999, 11, 18, Status.DELIVERED),
                o(10, "Ravi", "Pune", "Mouse", 499, 11, 25, Status.CANCELLED));

        Predicate<Order> earned = o -> o.status == Status.DELIVERED || o.status == Status.SHIPPED;

        double revenue = orders.stream().filter(earned).mapToDouble(o -> o.amount).sum();
        System.out.printf("Total revenue (delivered + shipped): Rs.%,.0f%n", revenue);
        System.out.printf("Average order value                : Rs.%,.0f%n",
                orders.stream().filter(earned).mapToDouble(o -> o.amount).average().orElse(0));

        Map<Month, Double> perMonth = orders.stream().filter(earned)
                .collect(Collectors.groupingBy(o -> o.date.getMonth(), TreeMap::new, Collectors.summingDouble(o -> o.amount)));
        System.out.println("\nRevenue per month:");
        perMonth.forEach((m, v) -> System.out.printf("  %-9s Rs.%,9.0f %s%n", m, v, bar(v / 5000)));

        Map<Status, Long> byStatus = orders.stream()
                .collect(Collectors.groupingBy(o -> o.status, () -> new java.util.EnumMap<>(Status.class), Collectors.counting()));
        System.out.println("\nOrders by status   : " + byStatus);
        long lost = orders.stream().filter(o -> o.status == Status.CANCELLED || o.status == Status.RETURNED).count();
        System.out.printf("Cancel/return rate : %.0f%%%n", lost * 100.0 / orders.size());

        System.out.println("\nBest-selling products (number of orders):");
        orders.stream().filter(earned)
                .collect(Collectors.groupingBy(o -> o.product, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed().thenComparing(Map.Entry.comparingByKey()))
                .forEach(e -> System.out.println("  " + e.getKey() + " x" + e.getValue()));

        System.out.println("\nRevenue by city    : " + orders.stream().filter(earned)
                .collect(Collectors.groupingBy(o -> o.city, TreeMap::new, Collectors.summingDouble(o -> o.amount))));

        System.out.println("Repeat customers   : " + orders.stream()
                .collect(Collectors.groupingBy(o -> o.customer, TreeMap::new, Collectors.counting()))
                .entrySet().stream().filter(e -> e.getValue() > 1).map(Map.Entry::getKey).collect(Collectors.toList()));

        Order biggest = orders.stream().filter(earned).max(Comparator.comparingDouble(o -> o.amount)).get();
        System.out.println("Biggest order      : #" + biggest.id + " " + biggest.customer + " - " + biggest.product);

        System.out.println("Orders in Nov 2026 : " + orders.stream()
                .filter(o -> o.date.getMonth() == Month.NOVEMBER).map(o -> "#" + o.id).collect(Collectors.joining(", ")));
    }

    static String bar(double n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < (int) n; i++) sb.append('#');
        return sb.toString();
    }
}
