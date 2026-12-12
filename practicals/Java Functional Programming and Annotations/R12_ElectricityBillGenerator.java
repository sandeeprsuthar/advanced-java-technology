import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * R12 - Real world: Electricity bill generator with slab tariffs.
 *
 *  - Each connection type has its own tariff STRATEGY: Function<units, energy charge>
 *  - Fixed charges and duty are composed with andThen
 *  - Subsidy rules are Predicates
 *  - Streams produce the area-wise report and highest consumers
 *
 * Tariff numbers are simplified sample values for practice, not real rates.
 *
 * @author sandeeprsuthar
 */
public class R12_ElectricityBillGenerator {

    enum Type { RESIDENTIAL, COMMERCIAL, AGRICULTURE }

    static class Consumer {
        final String id, name, area; final Type type; final int prevReading, currReading; final boolean bpl;
        Consumer(String id, String name, String area, Type type, int prev, int curr, boolean bpl) {
            this.id = id; this.name = name; this.area = area; this.type = type; this.prevReading = prev; this.currReading = curr; this.bpl = bpl;
        }
        int units() { return currReading - prevReading; }
    }

    // Slab calculator: each slab is {upTo units, rate}
    static Function<Integer, Double> slabs(double[][] table) {
        return units -> {
            double charge = 0; int prevLimit = 0;
            for (double[] slab : table) {
                int limit = (int) slab[0];
                if (units <= prevLimit) break;
                int inSlab = Math.min(units, limit) - prevLimit;
                charge += inSlab * slab[1];
                prevLimit = limit;
            }
            return charge;
        };
    }

    public static void main(String[] args) {
        Map<Type, Function<Integer, Double>> tariff = new EnumMap<>(Type.class);
        tariff.put(Type.RESIDENTIAL, slabs(new double[][]{{50, 3.0}, {200, 4.5}, {Integer.MAX_VALUE, 6.5}}));
        tariff.put(Type.COMMERCIAL, slabs(new double[][]{{100, 6.0}, {Integer.MAX_VALUE, 8.0}}));
        tariff.put(Type.AGRICULTURE, units -> units * 1.5);

        Map<Type, Double> fixedCharge = new EnumMap<>(Type.class);
        fixedCharge.put(Type.RESIDENTIAL, 50.0);
        fixedCharge.put(Type.COMMERCIAL, 200.0);
        fixedCharge.put(Type.AGRICULTURE, 0.0);

        Function<Double, Double> addDuty = amount -> amount * 1.15;            // 15% electricity duty
        Predicate<Consumer> subsidyEligible = c -> c.bpl && c.type == Type.RESIDENTIAL && c.units() <= 100;
        BiFunction<Consumer, Double, Double> applySubsidy = (c, amt) -> subsidyEligible.test(c) ? amt * 0.5 : amt;
        Supplier<String> billMonth = () -> "NOV-2026";

        List<Consumer> consumers = Arrays.asList(
                new Consumer("C101", "Amit Shah", "Navrangpura", Type.RESIDENTIAL, 4520, 4705, false),
                new Consumer("C102", "Neha Patel", "Maninagar", Type.RESIDENTIAL, 1200, 1280, true),
                new Consumer("C103", "Ravi Stores", "Navrangpura", Type.COMMERCIAL, 9000, 9640, false),
                new Consumer("C104", "Kishan Farm", "Sanand", Type.AGRICULTURE, 300, 1150, false),
                new Consumer("C105", "Pooja Desai", "Maninagar", Type.RESIDENTIAL, 7000, 7420, false));

        Function<Consumer, Double> billAmount = c -> {
            double energy = tariff.get(c.type).apply(c.units());
            double withDuty = addDuty.apply(energy + fixedCharge.get(c.type));
            return applySubsidy.apply(c, withDuty);
        };

        System.out.println("ELECTRICITY BILLS - " + billMonth.get());
        System.out.printf("%-5s %-12s %-12s %5s %10s %s%n", "ID", "Name", "Type", "Units", "Amount", "");
        consumers.forEach(c -> System.out.printf("%-5s %-12s %-12s %5d %10.2f %s%n", c.id, c.name, c.type, c.units(),
                billAmount.apply(c), subsidyEligible.test(c) ? "(50% subsidy)" : ""));

        System.out.printf("%nTotal billed: Rs.%,.2f%n", consumers.stream().mapToDouble(billAmount::apply).sum());
        System.out.println("Area-wise units  : " + consumers.stream()
                .collect(Collectors.groupingBy(c -> c.area, TreeMap::new, Collectors.summingInt(Consumer::units))));
        System.out.println("Type-wise revenue: " + consumers.stream()
                .collect(Collectors.groupingBy(c -> c.type, () -> new EnumMap<>(Type.class),
                        Collectors.collectingAndThen(Collectors.summingDouble(billAmount::apply), d -> Math.round(d)))));
        System.out.println("Top 2 consumers  : " + consumers.stream()
                .sorted(Comparator.comparingInt(Consumer::units).reversed()).limit(2)
                .map(c -> c.name + " (" + c.units() + " units)").collect(Collectors.toList()));
        System.out.println("Energy-saving tip sent to: " + consumers.stream()
                .filter(c -> c.type == Type.RESIDENTIAL && c.units() > 300).map(c -> c.name).collect(Collectors.toList()));
    }
}
