import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Queue;

record SuspiciousLink(String accountA, String accountB, String reason) {}

public class BFS {

    public Set<String> findLargestSyndicate(List<SuspiciousLink> links) {
        if (links == null || links.isEmpty()) return Set.of();

        Map<String, Set<String>> graph = new HashMap<>();

        for (SuspiciousLink link : links) {
            graph.computeIfAbsent(link.accountA(), k -> new HashSet<>()).add(link.accountB());
            graph.computeIfAbsent(link.accountB(), k -> new HashSet<>()).add(link.accountA());
        }
        
        Set<String> longest = new HashSet<>();
        Set<String> visited = new HashSet<>();

        for(String start : graph.keySet()) {

            if (visited.contains(start)) continue;

            Queue<String> queue = new LinkedList<>();
            Set<String> currentFamily = new HashSet<>();

            queue.offer(start);

            while (!queue.isEmpty()) {
                var current = queue.poll();
                
                currentFamily.add(current);
                visited.add(current);

                for (String neightbor : graph.get(current)) {
                    if (!visited.contains(neightbor)) {
                        queue.offer(neightbor);
                    }
                }

                if (longest.size() < currentFamily.size()) {
                    longest = currentFamily;
                }
            }
        }

        return longest;
    }
}