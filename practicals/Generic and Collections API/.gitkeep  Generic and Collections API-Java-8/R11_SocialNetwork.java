import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * R11 - Real world: Social network friends (like Facebook / LinkedIn).
 *
 * The network is a graph stored as  Map<String, Set<String>>  (adjacency list).
 *
 *   Mutual friends          - set intersection (retainAll)
 *   Friend suggestions      - friends of friends, ranked by mutual count
 *   Degrees of connection   - Breadth-First Search with a Queue ("2nd", "3rd" on LinkedIn)
 *
 * @author sandeeprsuthar
 */
public class R11_SocialNetwork {

    static class Network {
        private final Map<String, Set<String>> graph = new TreeMap<>();

        void connect(String a, String b) {
            graph.computeIfAbsent(a, k -> new TreeSet<>()).add(b);
            graph.computeIfAbsent(b, k -> new TreeSet<>()).add(a);
        }

        Set<String> friends(String p) { return graph.getOrDefault(p, Collections.emptySet()); }

        Set<String> mutual(String a, String b) {
            Set<String> common = new TreeSet<>(friends(a));
            common.retainAll(friends(b));
            return common;
        }

        List<Map.Entry<String, Integer>> suggestions(String person) {
            Map<String, Integer> score = new HashMap<>();
            for (String friend : friends(person)) {
                for (String fof : friends(friend)) {
                    if (!fof.equals(person) && !friends(person).contains(fof)) {
                        score.merge(fof, 1, Integer::sum);     // one more mutual friend
                    }
                }
            }
            List<Map.Entry<String, Integer>> list = new ArrayList<>(score.entrySet());
            list.sort(Map.Entry.<String, Integer>comparingByValue().reversed()
                      .thenComparing(Map.Entry.comparingByKey()));
            return list;
        }

        // BFS: shortest number of hops between two people, with the path
        List<String> path(String from, String to) {
            Map<String, String> parent = new HashMap<>();
            Queue<String> queue = new ArrayDeque<>();
            queue.offer(from);
            parent.put(from, null);
            while (!queue.isEmpty()) {
                String cur = queue.poll();
                if (cur.equals(to)) break;
                for (String next : friends(cur)) {
                    if (!parent.containsKey(next)) {
                        parent.put(next, cur);
                        queue.offer(next);
                    }
                }
            }
            if (!parent.containsKey(to)) return Collections.emptyList();
            List<String> path = new ArrayList<>();
            for (String p = to; p != null; p = parent.get(p)) path.add(p);
            Collections.reverse(path);
            return path;
        }

        String mostPopular() {
            String best = null;
            for (Map.Entry<String, Set<String>> e : graph.entrySet()) {
                if (best == null || e.getValue().size() > friends(best).size()) best = e.getKey();
            }
            return best;
        }
    }

    static String degree(int hops) {
        return hops == 1 ? "1st" : hops == 2 ? "2nd" : hops == 3 ? "3rd" : hops + "th";
    }

    public static void main(String[] args) {
        Network net = new Network();
        String[][] links = {
            {"Amit", "Neha"}, {"Amit", "Ravi"}, {"Amit", "Pooja"}, {"Neha", "Ravi"},
            {"Neha", "Karan"}, {"Ravi", "Karan"}, {"Ravi", "Isha"}, {"Pooja", "Isha"},
            {"Karan", "Dev"}, {"Isha", "Dev"}, {"Dev", "Meera"}, {"Zoya", "Tara"}
        };
        for (String[] l : links) net.connect(l[0], l[1]);

        System.out.println("Amit's friends            : " + net.friends("Amit"));
        System.out.println("Mutual (Amit, Karan)      : " + net.mutual("Amit", "Karan"));
        System.out.println("Mutual (Neha, Isha)       : " + net.mutual("Neha", "Isha"));

        System.out.println("\nPeople you may know (Amit):");
        for (Map.Entry<String, Integer> s : net.suggestions("Amit")) {
            System.out.println("  " + s.getKey() + " - " + s.getValue() + " mutual friend(s)");
        }

        System.out.println();
        for (String target : new String[]{"Ravi", "Karan", "Meera", "Zoya"}) {
            List<String> p = net.path("Amit", target);
            if (p.isEmpty()) System.out.println("Amit -> " + target + " : not connected");
            else System.out.println("Amit -> " + target + " : " + degree(p.size() - 1) + " connection via " + p);
        }
        System.out.println("\nMost connected person: " + net.mostPopular()
                + " (" + net.friends(net.mostPopular()).size() + " friends)");
    }
}
