import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.TreeMap;

/**
 * R12 - Real world: Web server log analyzer (what DevOps tools do).
 *
 * Each log line:  time level ip method url status responseMs
 *
 *   EnumMap<Level, Integer>          count per log level
 *   TreeMap<Integer, Integer>        hits per hour, in time order
 *   HashMap + PriorityQueue (size k) top-k IP addresses and URLs
 *   LinkedHashSet<String>            unique error URLs, in order first seen
 *   Map<String, List<Integer>>       response times per URL -> average / slowest
 *
 * @author sandeeprsuthar
 */
public class R12_LogAnalyzer {

    enum Level { INFO, WARN, ERROR }

    static final String[] LOGS = {
        "09:01 INFO  10.0.0.5  GET  /home      200 120",
        "09:05 INFO  10.0.0.7  GET  /login     200 95",
        "09:12 WARN  10.0.0.5  POST /login     401 60",
        "09:30 INFO  10.0.0.9  GET  /courses   200 310",
        "10:02 ERROR 10.0.0.5  GET  /payment   500 1450",
        "10:15 INFO  10.0.0.7  GET  /courses   200 280",
        "10:20 INFO  10.0.0.5  GET  /home      200 110",
        "10:41 ERROR 10.0.0.12 POST /payment   503 2100",
        "11:03 WARN  10.0.0.9  GET  /profile   404 40",
        "11:10 INFO  10.0.0.5  GET  /courses   200 300",
        "11:25 INFO  10.0.0.12 GET  /home      200 130",
        "11:47 ERROR 10.0.0.7  GET  /report    500 980",
        "11:58 INFO  10.0.0.5  GET  /login     200 90"
    };

    // Generic helper: top k keys of any Map<K, Integer>, using a min-heap of size k
    static <K extends Comparable<K>> List<K> topK(Map<K, Integer> counts, int k) {
        Comparator<Map.Entry<K, Integer>> cmp = Map.Entry.<K, Integer>comparingByValue()
                .thenComparing(Map.Entry.<K, Integer>comparingByKey().reversed());
        PriorityQueue<Map.Entry<K, Integer>> heap = new PriorityQueue<>(cmp);
        for (Map.Entry<K, Integer> e : counts.entrySet()) {
            heap.offer(e);
            if (heap.size() > k) heap.poll();
        }
        List<K> result = new ArrayList<>();
        while (!heap.isEmpty()) result.add(0, heap.poll().getKey());
        return result;
    }

    public static void main(String[] args) {
        Map<Level, Integer> byLevel = new EnumMap<>(Level.class);
        Map<Integer, Integer> byHour = new TreeMap<>();
        Map<String, Integer> byIp = new HashMap<>();
        Map<String, Integer> byUrl = new HashMap<>();
        Set<String> errorUrls = new LinkedHashSet<>();
        Map<String, List<Integer>> times = new TreeMap<>();

        for (String line : LOGS) {
            String[] f = line.trim().split("\\s+");
            int hour = Integer.parseInt(f[0].substring(0, 2));
            Level level = Level.valueOf(f[1]);
            String ip = f[2], url = f[4];
            int status = Integer.parseInt(f[5]);
            int ms = Integer.parseInt(f[6]);

            byLevel.merge(level, 1, Integer::sum);
            byHour.merge(hour, 1, Integer::sum);
            byIp.merge(ip, 1, Integer::sum);
            byUrl.merge(url, 1, Integer::sum);
            if (status >= 500) errorUrls.add(url + " (" + status + ")");
            times.computeIfAbsent(url, u -> new ArrayList<>()).add(ms);
        }

        System.out.println("Total requests : " + LOGS.length);
        System.out.println("By level       : " + byLevel);
        System.out.println("By hour        : " + byHour);
        System.out.println("Top 2 IPs      : " + topK(byIp, 2) + "  from " + byIp);
        System.out.println("Top 3 URLs     : " + topK(byUrl, 3));
        System.out.println("Server errors  : " + errorUrls);

        System.out.println("\nResponse times per URL:");
        System.out.printf("  %-10s %5s %8s %8s%n", "URL", "Hits", "Avg ms", "Max ms");
        for (Map.Entry<String, List<Integer>> e : times.entrySet()) {
            List<Integer> t = e.getValue();
            double avg = t.stream().mapToInt(Integer::intValue).average().orElse(0);
            int max = t.stream().mapToInt(Integer::intValue).max().orElse(0);
            System.out.printf("  %-10s %5d %8.0f %8d%s%n", e.getKey(), t.size(), avg, max, avg > 1000 ? "  <- SLOW" : "");
        }

        double errorRate = byLevel.getOrDefault(Level.ERROR, 0) * 100.0 / LOGS.length;
        System.out.printf("%nError rate: %.1f%% %s%n", errorRate, errorRate > 10 ? "-> ALERT: send email to on-call team" : "");
    }
}
