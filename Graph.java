import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

record BankRoute(String fromBank, String toBank, int feeInCents) {}

public class Graph {

    // This tracks where we are, and the TOTAL cost it took to get here from the start.
    record PathNode(String bankName, int totalFeeSoFar) {}

    public int findCheapestRoute(List<BankRoute> network, String sourceBank, String targetBank) {
        
        //build monodirectional graph
        Map<String, List<BankRoute>> graph = new HashMap<>();
        for (BankRoute route : network) {
            graph.computeIfAbsent(route.fromBank(), k -> new ArrayList<>()).add(route);
        }

        // minheap based on cost to get there
        PriorityQueue<PathNode> heap = new PriorityQueue<>(
            Comparator.comparingInt(PathNode::totalFeeSoFar)
        );

        // visited tracker (always checks if we find a shortest route)
        Map<String, Integer> minCostToReach = new HashMap<>();

        // starting point
        heap.offer(new PathNode(sourceBank, 0));
        minCostToReach.put(sourceBank, 0);

        while (!heap.isEmpty()) {
            PathNode curr = heap.poll();

            if (curr.bankName().equals(targetBank)) {
                return curr.totalFeeSoFar();
            }

            // Integer.MAX_VALUE -> if we don't have a value in the map, we need to proceed
            if (curr.totalFeeSoFar() > minCostToReach.getOrDefault(curr.bankName(), Integer.MAX_VALUE)) {
                continue;
            }

            // explore neighbors
            for (BankRoute edge : graph.getOrDefault(curr.bankName(), List.of())) {
                
                int newTotalCost = curr.totalFeeSoFar() + edge.feeInCents();

                // if this is the cheapest way to reach this neighbor
                if (newTotalCost < minCostToReach.getOrDefault(edge.toBank(), Integer.MAX_VALUE)) {

                    minCostToReach.put(edge.toBank(), newTotalCost);
                    heap.offer(new PathNode(edge.toBank(), newTotalCost));
                }
            }
        }

        // no path found
        return -1; 
    }
}