import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

public class LRUCache {
    class Node {
        BigDecimal rate;

        Node(BigDecimal rate) {
            this.rate = rate;
        }

        Node prev;
        Node next;
    }

    Map<String, Node> cache;
    int capacity;
    int currentSize = 0;
    Node head;
    Node tail;

    /**
     * @param capacity The maximum number of currency pairs the cache can hold.
     */
    public LRUCache(int capacity) {
        cache = new HashMap<>();
        this.capacity = capacity;
        Node dummyHead = new Node(null);
        Node dummyTail = new Node(null);
        Node head = dummyHead;
        Node tail = dummyTail;
    }

    /**
     * Retrieves the rate for a pair. 
     * Accessing a rate makes it the "most recently used."
     * @return The rate, or null if the pair is not in the cache.
     */
    public BigDecimal getRate(String pair) {
        var node = cache.get(pair);
        if (node == null) return null;

        node.next.prev = node.prev;
        node.prev.next = node.next;

        node.next = head.next;
        head.next.prev = node;

        node.prev = head;
        head.next = node;
        
        return node.rate;
    }

    /**
     * Adds or updates a rate in the cache.
     * If adding a new pair exceeds capacity, evict the least recently used pair.
     */
    public void putRate(String pair, BigDecimal rate) {
        var node = cache.get(pair);
        if (node == null) {
            node = new Node(rate);
            
            node.next = head.next;
            head.next.prev = node;

            head.next = node;
            node.prev = head;

            currentSize++;
            if (currentSize > capacity) {
                
                //evict lru
                tail.prev.prev.next = tail;
                tail.prev = tail.prev.prev;

                currentSize--;
            }
        } else {
            node.next.prev = node.prev;
            node.prev.next = node.next;

            node.next = head.next;
            head.next.prev = node;

            node.prev = head;
            head.next = node;
        }
    }
}