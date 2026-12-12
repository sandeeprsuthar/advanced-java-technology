import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * R06 - Real world: Cricket tournament statistics.
 *
 * Ball-by-ball data is usually stored as one row per player per match.
 * Streams turn those rows into a points table of stats: runs, average,
 * strike rate, 50s and 100s, top scorer per team, and the player of the
 * tournament.  (All data here is made up for practice.)
 *
 * @author sandeeprsuthar
 */
public class R06_CricketStatistics {

    static class Innings {
        final String player, team; final int match, runs, balls; final boolean out;
        Innings(String player, String team, int match, int runs, int balls, boolean out) {
            this.player = player; this.team = team; this.match = match; this.runs = runs; this.balls = balls; this.out = out;
        }
    }

    static class Stats {
        final String player, team; final int innings, runs, balls, outs, fifties, hundreds, highest;
        Stats(String player, String team, List<Innings> list) {
            this.player = player; this.team = team;
            innings = list.size();
            runs = list.stream().mapToInt(i -> i.runs).sum();
            balls = list.stream().mapToInt(i -> i.balls).sum();
            outs = (int) list.stream().filter(i -> i.out).count();
            fifties = (int) list.stream().filter(i -> i.runs >= 50 && i.runs < 100).count();
            hundreds = (int) list.stream().filter(i -> i.runs >= 100).count();
            highest = list.stream().mapToInt(i -> i.runs).max().orElse(0);
        }
        double average()    { return outs == 0 ? runs : (double) runs / outs; }
        double strikeRate() { return balls == 0 ? 0 : runs * 100.0 / balls; }
    }

    static Innings in(String p, String t, int m, int r, int b, boolean out) { return new Innings(p, t, m, r, b, out); }

    public static void main(String[] args) {
        List<Innings> data = Arrays.asList(
                in("Arjun", "Tigers", 1, 78, 52, true),  in("Arjun", "Tigers", 2, 104, 70, false), in("Arjun", "Tigers", 3, 12, 15, true),
                in("Rohan", "Tigers", 1, 45, 30, true),  in("Rohan", "Tigers", 2, 8, 10, true),    in("Rohan", "Tigers", 3, 61, 38, true),
                in("Dev",   "Lions",  1, 33, 40, true),  in("Dev",   "Lions",  2, 91, 60, true),   in("Dev",   "Lions",  3, 55, 41, false),
                in("Kabir", "Lions",  1, 5, 9, true),    in("Kabir", "Lions",  2, 120, 75, true),  in("Kabir", "Lions",  3, 0, 2, true),
                in("Yash",  "Eagles", 1, 22, 14, true),  in("Yash",  "Eagles", 2, 67, 35, true),   in("Yash",  "Eagles", 3, 49, 25, true));

        Map<String, List<Innings>> byPlayer = data.stream().collect(Collectors.groupingBy(i -> i.player));
        List<Stats> stats = byPlayer.values().stream()
                .map(l -> new Stats(l.get(0).player, l.get(0).team, l))
                .sorted(Comparator.comparingInt((Stats s) -> s.runs).reversed())
                .collect(Collectors.toList());

        System.out.println("BATTING TABLE");
        System.out.printf("%-6s %-7s %4s %5s %4s %6s %6s %3s %3s%n", "Player", "Team", "Inn", "Runs", "HS", "Avg", "SR", "50", "100");
        stats.forEach(s -> System.out.printf("%-6s %-7s %4d %5d %4d %6.2f %6.1f %3d %3d%n",
                s.player, s.team, s.innings, s.runs, s.highest, s.average(), s.strikeRate(), s.fifties, s.hundreds));

        System.out.println("\nOrange cap (most runs)      : " + stats.get(0).player + " - " + stats.get(0).runs);
        System.out.println("Best strike rate (min 60 b) : " + stats.stream().filter(s -> s.balls >= 60)
                .max(Comparator.comparingDouble(Stats::strikeRate)).map(s -> s.player + String.format(" (%.1f)", s.strikeRate())).orElse("-"));
        System.out.println("Highest individual score    : " + data.stream().max(Comparator.comparingInt(i -> i.runs))
                .map(i -> i.player + " " + i.runs + (i.out ? "" : "*") + " in match " + i.match).get());
        System.out.println("Centuries                   : " + data.stream().filter(i -> i.runs >= 100)
                .map(i -> i.player + " " + i.runs).collect(Collectors.toList()));
        System.out.println("Ducks                       : " + data.stream().filter(i -> i.runs == 0 && i.out)
                .map(i -> i.player).collect(Collectors.toList()));

        System.out.println("\nTeam runs    : " + data.stream()
                .collect(Collectors.groupingBy(i -> i.team, TreeMap::new, Collectors.summingInt(i -> i.runs))));
        System.out.println("Top per team : " + stats.stream()
                .collect(Collectors.groupingBy(s -> s.team, TreeMap::new,
                        Collectors.collectingAndThen(Collectors.maxBy(Comparator.comparingInt((Stats s) -> s.runs)), o -> o.get().player))));
        System.out.println("Match totals : " + data.stream()
                .collect(Collectors.groupingBy(i -> "M" + i.match, TreeMap::new, Collectors.summingInt(i -> i.runs))));
    }
}
