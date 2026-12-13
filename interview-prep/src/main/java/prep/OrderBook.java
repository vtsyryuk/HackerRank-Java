package prep;

import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.NavigableMap;
import java.util.TreeMap;

/** One instrument, one owner. Prices and quantities are positive integers. */
public final class OrderBook {
    @FunctionalInterface
    public interface Trades {
        void accept(long maker, long taker, long price, long quantity);
    }

    private static final class Order {
        final boolean buy;
        final long price;
        long quantity;

        Order(boolean buy, long price, long quantity) {
            this.buy = buy;
            this.price = price;
            this.quantity = quantity;
        }
    }

    private final NavigableMap<Long, LinkedHashMap<Long, Order>> bids =
            new TreeMap<>(Comparator.reverseOrder());
    private final NavigableMap<Long, LinkedHashMap<Long, Order>> asks = new TreeMap<>();
    private final HashMap<Long, Order> orders = new HashMap<>();
    private final Trades trades;

    public OrderBook(Trades trades) {
        this.trades = java.util.Objects.requireNonNull(trades);
    }

    public void add(long id, boolean buy, long price, long quantity) {
        validate(price, quantity);
        if (orders.containsKey(id)) {
            throw new IllegalArgumentException("Duplicate resting ID");
        }
        var opposite = side(!buy);
        while (quantity > 0 && !opposite.isEmpty()) {
            long best = opposite.firstKey();
            if (buy ? best > price : best < price) {
                break;
            }
            long makerId = opposite.get(best).keySet().iterator().next();
            Order maker = orders.get(makerId);
            long matched = Math.min(maker.quantity, quantity);
            maker.quantity -= matched;
            quantity -= matched;
            if (maker.quantity == 0) {
                cancel(makerId);
            }
            trades.accept(makerId, id, best, matched);
        }
        if (quantity > 0) {
            Order order = new Order(buy, price, quantity);
            side(buy).computeIfAbsent(price, ignored -> new LinkedHashMap<>()).put(id, order);
            orders.put(id, order);
        }
    }

    public boolean cancel(long id) {
        Order order = orders.remove(id);
        if (order == null) {
            return false;
        }
        var levels = side(order.buy);
        var level = levels.get(order.price);
        level.remove(id);
        if (level.isEmpty()) {
            levels.remove(order.price);
        }
        return true;
    }

    public boolean amend(long id, long price, long quantity) {
        validate(price, quantity);
        Order existing = orders.get(id);
        if (existing == null) {
            return false;
        }
        if (price == existing.price && quantity <= existing.quantity) {
            existing.quantity = quantity;
        } else {
            cancel(id);
            add(id, existing.buy, price, quantity);
        }
        return true;
    }

    private NavigableMap<Long, LinkedHashMap<Long, Order>> side(boolean buy) {
        return buy ? bids : asks;
    }

    private static void validate(long price, long quantity) {
        if (price <= 0 || quantity <= 0) {
            throw new IllegalArgumentException("Invalid order price or quantity");
        }
    }
}
