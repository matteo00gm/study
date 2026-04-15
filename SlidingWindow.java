import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

record Transaction(String txId, String userId, LocalDateTime timestamp, BigDecimal amount) {}

// A custom state object so we don't need multiple Maps!
class UserFraudState {
    Queue<Transaction> window24h = new LinkedList<>();
    Queue<Transaction> window1h = new LinkedList<>();
    BigDecimal totalSpent24h = BigDecimal.ZERO;
}

public class SlidingWindow {

    final Map<String, UserFraudState> userStates = new HashMap<>();

    public List<String> detectFraud(List<Transaction> transactions) {
        
        var usersTx = transactions.stream()
            .collect(Collectors.groupingBy(Transaction::userId));

        List<String> rejected = new ArrayList<>();
        
        for (Map.Entry<String, List<Transaction>> entry : usersTx.entrySet()) {
            UserFraudState state = userStates.computeIfAbsent(entry.getKey(), k -> new UserFraudState());

            for (Transaction t : entry.getValue()) {
                
                // 1. EVICTION PHASE (Garbage Collect BOTH windows)
                
                // Evict > 24h
                while (!state.window24h.isEmpty() && state.window24h.peek().timestamp().isBefore(t.timestamp().minusHours(24))) {
                    Transaction evicted = state.window24h.poll();
                    state.totalSpent24h = state.totalSpent24h.subtract(evicted.amount());
                }
                
                // Evict > 1h
                while (!state.window1h.isEmpty() && state.window1h.peek().timestamp().isBefore(t.timestamp().minusHours(1))) {
                    state.window1h.poll();
                }

                // 2. EVALUATION PHASE
                
                boolean rejectVolume = state.totalSpent24h.add(t.amount()).compareTo(BigDecimal.valueOf(1000)) > 0;
                boolean rejectFrequency = state.window1h.size() >= 3;

                if (rejectVolume || rejectFrequency) {
                    rejected.add(t.txId());
                    continue; // GOLDEN RULE: It's dead. Don't add to state.
                }

                // 3. UPDATE PHASE (It survived! Add it to the state)
                state.window24h.offer(t);
                state.window1h.offer(t);
                state.totalSpent24h = state.totalSpent24h.add(t.amount());
            }
        }

        return rejected;
    }
}