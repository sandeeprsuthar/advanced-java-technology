/**
 * ST01 - Intermediate: The Strategy design pattern, classic vs lambda.
 *
 * Strategy: define a family of algorithms, put each one behind the same
 * interface, and let the caller choose one at run time.
 *
 *   Context    - ShippingCalculator (uses a strategy, does not know which)
 *   Strategy   - ShippingStrategy (functional interface)
 *   Concrete   - Standard, Express, Free ...
 *
 * Before Java 8 every strategy needed its own class. With lambdas, a
 * strategy is just a function, so most of those classes disappear.
 *
 * @author sandeeprsuthar
 */
public class ST01_StrategyPattern {

    @FunctionalInterface
    interface ShippingStrategy {
        double cost(double weightKg, double orderValue);
    }

    // ---------- Classic style: one class per strategy ----------
    static class StandardShipping implements ShippingStrategy {
        public double cost(double w, double v) { return 40 + w * 10; }
    }

    static class ExpressShipping implements ShippingStrategy {
        public double cost(double w, double v) { return 100 + w * 25; }
    }

    // ---------- Context ----------
    static class ShippingCalculator {
        private ShippingStrategy strategy;

        ShippingCalculator(ShippingStrategy strategy) { this.strategy = strategy; }

        void setStrategy(ShippingStrategy strategy) { this.strategy = strategy; }   // change at run time

        double calculate(double weight, double value) { return strategy.cost(weight, value); }
    }

    public static void main(String[] args) {
        double weight = 2.5, value = 1200;
        ShippingCalculator calc = new ShippingCalculator(new StandardShipping());

        System.out.println("Order: " + weight + " kg, Rs." + value);
        System.out.println("\nClassic strategy classes:");
        System.out.println("  Standard : Rs." + calc.calculate(weight, value));
        calc.setStrategy(new ExpressShipping());
        System.out.println("  Express  : Rs." + calc.calculate(weight, value));

        System.out.println("\nLambda strategies (no extra classes):");
        ShippingStrategy free = (w, v) -> 0;
        ShippingStrategy freeAbove999 = (w, v) -> v >= 999 ? 0 : 40 + w * 10;
        ShippingStrategy sameDay = (w, v) -> 150 + Math.ceil(w) * 30;

        calc.setStrategy(free);
        System.out.println("  Free (promo)        : Rs." + calc.calculate(weight, value));
        calc.setStrategy(freeAbove999);
        System.out.println("  Free above Rs.999   : Rs." + calc.calculate(weight, value)
                + "   (and for Rs.500: Rs." + calc.calculate(weight, 500) + ")");
        calc.setStrategy(sameDay);
        System.out.println("  Same-day delivery   : Rs." + calc.calculate(weight, value));

        calc.setStrategy(ST01_StrategyPattern::festivalRate);      // a method reference works too
        System.out.println("  Festival (method ref): Rs." + calc.calculate(weight, value));
    }

    static double festivalRate(double w, double v) { return (40 + w * 10) * 0.5; }
}
