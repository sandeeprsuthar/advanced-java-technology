import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * R07 - Real world: Coupon and discount engine (Strategy + Predicate).
 *
 * Each offer = a condition (Predicate<Cart>) + a discount (Function<Cart, Double>).
 * The engine finds every offer the cart qualifies for and applies the BEST
 * one automatically, the way shopping apps do at checkout.
 *
 * @author sandeeprsuthar
 */
public class R07_DiscountEngine {

    static class Cart {
        final String user; final boolean firstOrder; final boolean premium; final String payment;
        final List<double[]> lines;           // {price, qty}
        final List<String> categories;
        Cart(String user, boolean firstOrder, boolean premium, String payment, List<String> categories, double[]... lines) {
            this.user = user; this.firstOrder = firstOrder; this.premium = premium; this.payment = payment;
            this.categories = categories; this.lines = Arrays.asList(lines);
        }
        double total() { return lines.stream().mapToDouble(l -> l[0] * l[1]).sum(); }
        int items()    { return lines.stream().mapToInt(l -> (int) l[1]).sum(); }
    }

    static class Offer {
        final String code; final Predicate<Cart> condition; final Function<Cart, Double> discount;
        Offer(String code, Predicate<Cart> condition, Function<Cart, Double> discount) {
            this.code = code; this.condition = condition; this.discount = discount;
        }
    }

    // Reusable discount strategies
    static Function<Cart, Double> percentOff(double pct, double cap) { return c -> Math.min(c.total() * pct / 100, cap); }
    static Function<Cart, Double> flatOff(double amount) { return c -> amount; }

    static final List<Offer> OFFERS = Arrays.asList(
            new Offer("WELCOME50", c -> c.firstOrder, percentOff(50, 150)),
            new Offer("FLAT200", c -> c.total() >= 1500, flatOff(200)),
            new Offer("HDFC10", c -> c.payment.equals("HDFC_CARD") && c.total() >= 1000, percentOff(10, 500)),
            new Offer("PREMIUM15", c -> c.premium, percentOff(15, 400)),
            new Offer("BULK5", c -> c.items() >= 10, percentOff(5, 1000)),
            new Offer("BOOKS20", c -> c.categories.contains("Books"), percentOff(20, 250)));

    static String checkout(Cart cart) {
        System.out.printf("%n%s  (total Rs.%.0f, %d items, %s)%n", cart.user, cart.total(), cart.items(), cart.payment);
        List<Offer> eligible = OFFERS.stream().filter(o -> o.condition.test(cart)).collect(Collectors.toList());

        if (eligible.isEmpty()) {
            System.out.println("  No offers apply. Pay Rs." + cart.total());
            return null;
        }
        eligible.forEach(o -> System.out.printf("  eligible %-10s saves Rs.%.0f%n", o.code, o.discount.apply(cart)));

        Optional<Offer> best = eligible.stream().max(Comparator.comparing(o -> o.discount.apply(cart)));
        double save = best.get().discount.apply(cart);
        System.out.printf("  BEST -> %s applied, you save Rs.%.0f, pay Rs.%.0f%n", best.get().code, save, cart.total() - save);
        return best.get().code;
    }

    public static void main(String[] args) {
        List<Cart> carts = Arrays.asList(
                new Cart("Amit (new user)", true, false, "UPI", Arrays.asList("Electronics"),
                        new double[]{499, 1}),
                new Cart("Neha", false, true, "HDFC_CARD", Arrays.asList("Fashion"),
                        new double[]{1299, 2}, new double[]{799, 1}),
                new Cart("Ravi", false, false, "UPI", Arrays.asList("Books", "Stationery"),
                        new double[]{350, 3}, new double[]{20, 10}),
                new Cart("Pooja", false, false, "CASH", Arrays.asList("Grocery"),
                        new double[]{90, 2}));

        List<String> applied = carts.stream().map(R07_DiscountEngine::checkout)
                .filter(java.util.Objects::nonNull).collect(Collectors.toList());

        System.out.println("\nOffers applied today : " + applied);
        System.out.println("Offers never applied : " + OFFERS.stream().map(o -> o.code)
                .filter(code -> !applied.contains(code)).collect(Collectors.toList()));
    }
}
