import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;

record Merchant(String name, int popularity) {}

public class Trie {

    TrieNode root;

    class TrieNode {
        TrieNode[] children;
        PriorityQueue<Merchant> merchants;
        Set<String> merchantSet;
        
        boolean isEndOfWord;

        public TrieNode() {
            isEndOfWord = false;
            children = new TrieNode[26];
            merchants = new PriorityQueue<>(
                Comparator.comparingInt(Merchant::popularity).reversed()
            );
            merchantSet = new HashSet<>();
        }
    }
    
    public Trie(List<Merchant> merchants) {
        
        root = new TrieNode();
        
        for (Merchant m : merchants) {
            TrieNode curr = root;

            for(char c : m.name().toCharArray()) {

                if (curr.children[c - 'a'] == null) {
                    TrieNode child = new TrieNode();
                    curr.children[c - 'a'] = child;
                }

                if (!curr.merchantSet.contains(m.name())) {
                    curr.merchantSet.add(m.name());
                    curr.merchants.offer(m);
                }

                curr = curr.children[c - 'a'];
                
            }
            curr.isEndOfWord = true;
        }
    }

    /**
     * Called every time the user types a keystroke.
     * @param prefix The exact characters the user has typed so far (e.g., "star")
     * @return A list of up to 3 merchant names that start with the prefix, 
     * ordered from highest popularity to lowest.
     */

    public List<String> search(String prefix) {
        TrieNode curr = root;
        List<String> top3 = new ArrayList<>();

        for (char c : prefix.toCharArray()) {

            if (curr.children[c - 'a'] == null) return List.of();

            curr = curr.children[c - 'a'];
        }

        Queue<Merchant> polledQueue = new LinkedList<>();

        while (!curr.merchants.isEmpty() && top3.size() < 3) {
            var m = curr.merchants.poll();
            polledQueue.offer(m);
            top3.add(m.name());
        }

        while (!polledQueue.isEmpty()) {
            curr.merchants.offer(polledQueue.poll());
        }

        return top3;
    }
}