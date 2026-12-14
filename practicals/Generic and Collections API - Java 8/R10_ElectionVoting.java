import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * R10 - Real world: College election vote counting.
 *
 *   Set<String>                          voters who already voted (stops double voting)
 *   Map<String, Integer>                 candidate -> votes
 *   Map<String, Map<String, Integer>>    booth -> (candidate -> votes), a nested map
 *   List<Map.Entry<...>> + sort          final ranking
 *
 * @author sandeeprsuthar
 */
public class R10_ElectionVoting {

    static class Election {
        private final Set<String> candidates;
        private final Set<String> registered;
        private final Set<String> voted = new HashSet<>();
        private final Map<String, Integer> tally = new LinkedHashMap<>();
        private final Map<String, Map<String, Integer>> boothWise = new TreeMap<>();
        private int rejected = 0;

        Election(Set<String> candidates, Set<String> registered) {
            this.candidates = candidates;
            this.registered = registered;
            for (String c : candidates) tally.put(c, 0);
        }

        void vote(String voterId, String candidate, String booth) {
            if (!registered.contains(voterId)) {
                rejected++; System.out.println("  x " + voterId + " is not a registered voter"); return;
            }
            if (!voted.add(voterId)) {                    // add() is false if already present
                rejected++; System.out.println("  x " + voterId + " tried to vote twice"); return;
            }
            if (!candidates.contains(candidate)) {
                rejected++; System.out.println("  x Invalid vote by " + voterId + " for '" + candidate + "'"); return;
            }
            tally.merge(candidate, 1, Integer::sum);
            boothWise.computeIfAbsent(booth, b -> new TreeMap<>()).merge(candidate, 1, Integer::sum);
        }

        void results() {
            List<Map.Entry<String, Integer>> ranking = new ArrayList<>(tally.entrySet());
            ranking.sort(Map.Entry.<String, Integer>comparingByValue().reversed()
                         .thenComparing(Map.Entry.comparingByKey()));

            int turnout = voted.size();          // everyone who cast a vote, valid or not
            int counted = 0;
            for (int v : tally.values()) counted += v;

            System.out.println("\n========== RESULTS ==========");
            for (int i = 0; i < ranking.size(); i++) {
                Map.Entry<String, Integer> e = ranking.get(i);
                int pct = counted == 0 ? 0 : e.getValue() * 100 / counted;
                System.out.printf("%d. %-8s %3d votes %-20s %d%%%n", i + 1, e.getKey(), e.getValue(), String.join("", Collections.nCopies(e.getValue(), "#")), pct);
            }
            int margin = ranking.get(0).getValue() - ranking.get(1).getValue();
            System.out.println(margin == 0 ? "Result: TIE between the top two"
                    : "Winner: " + ranking.get(0).getKey() + " by " + margin + " vote(s)");

            System.out.println("\nTurnout : " + turnout + " of " + registered.size() + " registered ("
                    + turnout * 100 / registered.size() + "%)");
            System.out.println("Rejected attempts: " + rejected);
            System.out.println("\nBooth-wise: " + boothWise);
        }
    }

    public static void main(String[] args) {
        Set<String> registered = new HashSet<>();
        for (int i = 1; i <= 15; i++) registered.add("V" + i);

        Election e = new Election(new HashSet<>(Arrays.asList("Aarav", "Diya", "Kabir")), registered);

        String[][] votes = {
            {"V1", "Diya", "Booth-A"},  {"V2", "Aarav", "Booth-A"}, {"V3", "Diya", "Booth-B"},
            {"V4", "Kabir", "Booth-B"}, {"V5", "Diya", "Booth-A"},  {"V1", "Aarav", "Booth-A"},
            {"V6", "Aarav", "Booth-B"}, {"V7", "Diya", "Booth-B"},  {"V8", "Nota", "Booth-A"},
            {"V9", "Kabir", "Booth-A"}, {"X50", "Diya", "Booth-B"}, {"V10", "Aarav", "Booth-B"},
            {"V11", "Diya", "Booth-A"}
        };

        System.out.println("Polling:");
        for (String[] v : votes) e.vote(v[0], v[1], v[2]);
        e.results();
    }
}
