import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * R02 - Real world: Bank fraud detection with a rule engine of Predicates.
 *
 * Each fraud rule is a named Predicate<Transaction>. New rules are added to
 * the Map without changing the engine. A transaction is flagged when any
 * rule matches, and its risk score is the number of rules it breaks.
 *
 * @author sandeeprsuthar
 */
public class R02_BankFraudDetection {

    static class Txn {
        final String id, account, city, channel; final double amount; final int hour;
        Txn(String id, String account, double amount, String city, String channel, int hour) {
            this.id = id; this.account = account; this.amount = amount; this.city = city; this.channel = channel; this.hour = hour;
        }
        public String toString() { return id + " " + account + " Rs." + (long) amount + " " + city + " " + channel + " " + hour + ":00"; }
    }

    public static void main(String[] args) {
        Map<String, String> homeCity = new TreeMap<>();
        homeCity.put("AC1", "Ahmedabad");
        homeCity.put("AC2", "Surat");
        homeCity.put("AC3", "Pune");
        Set<String> blacklistedCities = new HashSet<>(Arrays.asList("Unknown-VPN"));

        List<Txn> txns = Arrays.asList(
                new Txn("T1", "AC1", 2500, "Ahmedabad", "UPI", 11),
                new Txn("T2", "AC1", 95000, "Ahmedabad", "NETBANKING", 14),
                new Txn("T3", "AC2", 1200, "Surat", "CARD", 2),
                new Txn("T4", "AC2", 48000, "Dubai", "CARD", 3),
                new Txn("T5", "AC3", 700, "Pune", "UPI", 19),
                new Txn("T6", "AC3", 9999, "Unknown-VPN", "CARD", 1),
                new Txn("T7", "AC1", 450, "Ahmedabad", "UPI", 20),
                new Txn("T8", "AC2", 30000, "Surat", "ATM", 23));

        // Rule engine: name -> Predicate
        Map<String, Predicate<Txn>> rules = new LinkedHashMap<>();
        rules.put("High amount (> 50,000)", t -> t.amount > 50000);
        rules.put("Night time (0-4 AM)", t -> t.hour >= 0 && t.hour <= 4);
        rules.put("Outside home city", t -> !t.city.equals(homeCity.get(t.account)));
        rules.put("Blacklisted location", t -> blacklistedCities.contains(t.city));
        rules.put("Large ATM cash (> 25,000)", t -> t.channel.equals("ATM") && t.amount > 25000);

        Predicate<Txn> anyRule = rules.values().stream().reduce(t -> false, Predicate::or);

        System.out.println("Flagged transactions:");
        txns.stream().filter(anyRule).forEach(t -> {
            List<String> broken = rules.entrySet().stream()
                    .filter(r -> r.getValue().test(t)).map(Map.Entry::getKey).collect(Collectors.toList());
            String level = broken.size() >= 3 ? "BLOCK" : broken.size() == 2 ? "HOLD + call customer" : "REVIEW";
            System.out.println("  " + t + "\n      risk " + broken.size() + " -> " + level + " : " + broken);
        });

        System.out.println("\nClean transactions: " + txns.stream().filter(anyRule.negate()).map(t -> t.id).collect(Collectors.toList()));

        System.out.println("\nHow often each rule fired:");
        rules.forEach((name, rule) -> System.out.printf("  %-28s %d%n", name, txns.stream().filter(rule).count()));

        System.out.println("\nAmount at risk per account: " + txns.stream().filter(anyRule)
                .collect(Collectors.groupingBy(t -> t.account, TreeMap::new, Collectors.summingDouble(t -> t.amount))));
    }
}
