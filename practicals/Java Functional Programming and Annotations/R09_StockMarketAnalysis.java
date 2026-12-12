import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * R09 - Real world: Stock price analysis with IntStream and Collectors.
 *
 *  - daily change and % change
 *  - up days / down days, biggest gain and loss
 *  - 3-day moving average
 *  - best day to buy and to sell (maximum profit, one trade)
 *  - portfolio value and sector-wise holdings
 *
 * Prices are made-up sample data, not real market data and not advice.
 *
 * @author sandeeprsuthar
 */
public class R09_StockMarketAnalysis {

    static class Holding {
        final String symbol, sector; final int qty; final double buyPrice, currentPrice;
        Holding(String symbol, String sector, int qty, double buyPrice, double currentPrice) {
            this.symbol = symbol; this.sector = sector; this.qty = qty; this.buyPrice = buyPrice; this.currentPrice = currentPrice;
        }
        double invested() { return qty * buyPrice; }
        double value()    { return qty * currentPrice; }
        double pnl()      { return value() - invested(); }
    }

    public static void main(String[] args) {
        String[] days = {"Mon", "Tue", "Wed", "Thu", "Fri", "Mon", "Tue", "Wed", "Thu", "Fri"};
        double[] close = {1520, 1534, 1498, 1475, 1510, 1552, 1547, 1580, 1569, 1601};

        System.out.println("Day  Close    Change    %");
        IntStream.range(0, close.length).forEach(i -> {
            if (i == 0) System.out.printf("%-4s %7.1f%n", days[i], close[i]);
            else System.out.printf("%-4s %7.1f %+8.1f %+6.2f%%%n", days[i], close[i], close[i] - close[i - 1],
                    (close[i] - close[i - 1]) * 100 / close[i - 1]);
        });

        long up = IntStream.range(1, close.length).filter(i -> close[i] > close[i - 1]).count();
        System.out.println("\nUp days: " + up + ", down days: " + (close.length - 1 - up));

        int bigGain = IntStream.range(1, close.length).boxed().max(Comparator.comparingDouble(i -> close[i] - close[i - 1])).get();
        int bigLoss = IntStream.range(1, close.length).boxed().min(Comparator.comparingDouble(i -> close[i] - close[i - 1])).get();
        System.out.printf("Biggest gain: day %d (%+.1f), biggest loss: day %d (%+.1f)%n",
                bigGain + 1, close[bigGain] - close[bigGain - 1], bigLoss + 1, close[bigLoss] - close[bigLoss - 1]);

        int window = 3;
        List<String> moving = IntStream.rangeClosed(window - 1, close.length - 1)
                .mapToObj(i -> String.format("%.1f", Arrays.stream(close, i - window + 1, i + 1).average().getAsDouble()))
                .collect(Collectors.toList());
        System.out.println("3-day moving average: " + moving);

        // Best single buy-then-sell: for each sell day, compare with the lowest price before it
        int[] best = IntStream.range(1, close.length).boxed()
                .flatMap(sell -> IntStream.range(0, sell).mapToObj(buy -> new int[]{buy, sell}))
                .max(Comparator.comparingDouble(p -> close[p[1]] - close[p[0]])).get();
        System.out.printf("Best trade: buy day %d at %.1f, sell day %d at %.1f, profit %.1f per share%n",
                best[0] + 1, close[best[0]], best[1] + 1, close[best[1]], close[best[1]] - close[best[0]]);

        // Portfolio
        List<Holding> portfolio = Arrays.asList(
                new Holding("INFY", "IT", 20, 1450, 1601),
                new Holding("TCS", "IT", 5, 3900, 3720),
                new Holding("HDFCBANK", "Banking", 15, 1580, 1712),
                new Holding("SBIN", "Banking", 40, 610, 598),
                new Holding("SUNPHARMA", "Pharma", 10, 1120, 1265));

        System.out.println("\nPortfolio:");
        portfolio.stream().sorted(Comparator.comparingDouble(Holding::pnl).reversed())
                .forEach(h -> System.out.printf("  %-10s qty %3d  value %9.0f  P&L %+8.0f (%+.1f%%)%n",
                        h.symbol, h.qty, h.value(), h.pnl(), h.pnl() * 100 / h.invested()));
        double invested = portfolio.stream().mapToDouble(Holding::invested).sum();
        double value = portfolio.stream().mapToDouble(Holding::value).sum();
        System.out.printf("  TOTAL invested %.0f, now %.0f, P&L %+.0f (%+.2f%%)%n", invested, value, value - invested, (value - invested) * 100 / invested);

        Map<String, Double> sectorPct = portfolio.stream().collect(Collectors.groupingBy(h -> h.sector, TreeMap::new,
                Collectors.summingDouble(h -> h.value() * 100 / value)));
        System.out.print("Sector allocation: ");
        sectorPct.forEach((s, p) -> System.out.printf("%s %.1f%%  ", s, p));
        System.out.println("\nLosing positions : " + portfolio.stream().filter(h -> h.pnl() < 0).map(h -> h.symbol).collect(Collectors.toList()));
    }
}
