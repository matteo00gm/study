import java.util.ArrayList;
import java.util.List;

record CartItem(String itemId, String name, int priceInCents) {}

public class DFS {

    public List<String> matchRefund(List<CartItem> cart, int refundAmountInCents) {
        List<String> refundedItems = new ArrayList<>();
        dfs(0, refundAmountInCents, cart, 0, refundedItems);
        return refundedItems;
    }

    private boolean dfs(int currentAmount, int goal, List<CartItem> cart, int startIndex, List<String> toRefund) {
        if (currentAmount == goal) {
            return true;
        }
        
        if (currentAmount > goal) {
            return false; 
        }
        
        for(int i = startIndex; i < cart.size(); i++) {
            var item = cart.get(i);
            toRefund.add(item.itemId());
            currentAmount += item.priceInCents();

            if (dfs(currentAmount, goal, cart, i + 1, toRefund)) {
                return true;
            }

            toRefund.remove(toRefund.size() - 1);
            currentAmount -= item.priceInCents();
        }

        return false;
    }

}