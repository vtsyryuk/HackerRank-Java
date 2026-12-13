package prep;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class TradingTest {
    @Test void mergesVenueHeadsAndKeepsStableTies() {
        var a = new MarketDataMerge.Tick(1, 100, 1);
        var b = new MarketDataMerge.Tick(2, 101, 1);
        var c = new MarketDataMerge.Tick(2, 102, 1);
        var d = new MarketDataMerge.Tick(2, 103, 1);
        var e = new MarketDataMerge.Tick(3, 104, 1);
        var output = new ArrayList<MarketDataMerge.Tick>();
        var merge = new MarketDataMerge();
        var venues = new ArrayList<Integer>();
        merge.merge(List.of(List.of(a, b, c), List.of(), List.of(d, e)), (venue, tick) -> { venues.add(venue); output.add(tick); });
        assertEquals(List.of(a, b, c, d, e), output);
        assertEquals(List.of(0, 0, 0, 2, 2), venues);
        assertThrows(IllegalArgumentException.class,
                () -> merge.merge(List.of(List.of(e, a)), (venue, tick) -> output.add(tick)));
    }

    @Test void gapsDuplicatesWindowAndDeterministicRestart() {
        assertThrows(IllegalArgumentException.class, () -> new EventSequencer(-1, 2));
        assertThrows(IllegalArgumentException.class, () -> new EventSequencer(Long.MAX_VALUE, 2));
        assertThrows(IllegalArgumentException.class, () -> new EventSequencer(0, 0));
        var applied = new ArrayList<Long>();
        var seq = new EventSequencer(101, 4);
        assertFalse(seq.accept(105, 5, applied::add));
        assertFalse(seq.accept(Long.MAX_VALUE, 5, applied::add));
        assertTrue(seq.accept(101, 1, applied::add));
        assertTrue(seq.accept(103, 3, applied::add));
        assertTrue(seq.accept(103, 999, applied::add));
        assertEquals(102, seq.nextExpected());
        assertTrue(seq.accept(102, 2, applied::add));
        assertTrue(seq.accept(102, 999, applied::add));
        assertEquals(List.of(1L, 2L, 3L), applied);
        var restarted = new EventSequencer(seq.nextExpected(), 4);
        assertTrue(restarted.accept(105, 5, applied::add));
        assertTrue(restarted.accept(104, 4, applied::add));
        assertEquals(List.of(1L, 2L, 3L, 4L, 5L), applied);
    }

    @Test void retryingAppliedInputResumesFailedDrainWithoutReapplyingIt() {
        var seq = new EventSequencer(101, 4);
        var applied = new ArrayList<Long>();
        seq.accept(103, 3, applied::add);
        seq.accept(104, 4, applied::add);
        seq.accept(101, 1, applied::add);
        assertThrows(IllegalStateException.class, () -> seq.accept(102, 2, payload -> {
            if (payload == 3) throw new IllegalStateException("Transient failure");
            applied.add(payload);
        }));
        assertEquals(103, seq.nextExpected());
        assertEquals(List.of(1L, 2L), applied);
        assertTrue(seq.accept(102, 999, applied::add));
        assertEquals(105, seq.nextExpected());
        assertEquals(List.of(1L, 2L, 3L, 4L), applied);
    }

    @Test void matchesPriceTimeAndAmendPriority() {
        List<String> trades = new ArrayList<>();
        var book = new OrderBook((maker, taker, price, size) ->
                trades.add(maker + "/" + taker + "/" + price + "/" + size));
        book.add(1, false, 101, 5);
        book.add(2, false, 101, 5);
        book.add(3, false, 100, 1);
        book.add(4, true, 99, 4);
        assertTrue(book.amend(1, 101, 4));
        assertTrue(book.amend(2, 101, 6));
        book.add(5, true, 101, 7);
        assertEquals(List.of("3/5/100/1", "1/5/101/4", "2/5/101/2"), trades);
        assertTrue(book.amend(2, 99, 5));
        assertEquals("4/2/99/4", trades.get(3));
        assertTrue(book.cancel(2));
        assertFalse(book.cancel(2));
        assertFalse(book.amend(2, 1, 1));
        book.add(6, true, 10, 1);
        book.add(7, false, 11, 1);
        assertThrows(IllegalArgumentException.class, () -> book.add(6, true, 10, 1));
        assertThrows(IllegalArgumentException.class, () -> book.add(8, true, 0, 1));
        assertThrows(IllegalArgumentException.class, () -> book.add(8, true, 10, 0));
    }

    @Test void positionAveragesClosesFlipsAndReplays() {
        Position position = new Position();
        Position replay = new Position();
        long[][] fills = {{1, 10, 100}, {2, 10, 120}, {3, -5, 130},
                {3, -5, 130}, {4, -20, 125}, {5, 2, 120}, {6, 3, 130}};
        for (long[] fill : fills) position.fill(fill[0], fill[1], fill[2]);
        for (long[] fill : fills) replay.fill(fill[0], fill[1], fill[2]);
        assertEquals(0, position.quantity());
        assertEquals(0, position.averagePrice());
        assertEquals(320, position.realizedPnl());
        assertEquals(position.realizedPnl(), replay.realizedPnl());
        position.fill(7, -3, 100);
        assertEquals(30, position.unrealizedPnl(90));
        assertThrows(IllegalArgumentException.class, () -> position.fill(8, 0, 100));
        assertThrows(IllegalArgumentException.class, () -> position.fill(8, Long.MIN_VALUE, 100));
        assertThrows(IllegalArgumentException.class, () -> position.fill(8, 1, 0));
        assertThrows(ArithmeticException.class, () -> position.fill(8, Long.MIN_VALUE + 1, 100));
        assertThrows(ArithmeticException.class, () -> position.fill(8, Long.MIN_VALUE + 3, 100));
        assertEquals(-3, position.quantity());
    }

    @Test void finalFillWinsOverLateCancelAcknowledgment() {
        var order = filledDuringCancel();
        order.canceled();
        assertEquals(OrderLifecycle.State.FILLED, order.state());
        assertEquals(0, order.remaining());
    }

    @Test void finalFillWinsOverLateCancelRejection() {
        var order = filledDuringCancel();
        order.cancelRejected();
        assertEquals(OrderLifecycle.State.FILLED, order.state());
        assertEquals(0, order.remaining());
    }

    private static OrderLifecycle filledDuringCancel() {
        var order = new OrderLifecycle(10);
        order.acknowledge();
        order.requestCancel();
        order.fill(1, 10);
        return order;
    }

    @Test void unsolicitedCancelResponseStillFailsAfterOrdinaryFill() {
        var order = new OrderLifecycle(1);
        order.acknowledge();
        order.fill(1, 1);
        assertThrows(IllegalStateException.class, order::canceled);
        assertThrows(IllegalStateException.class, order::cancelRejected);
    }

    @Test void lifecycleAccountsForFillDuringPendingCancel() {
        assertThrows(IllegalArgumentException.class, () -> new OrderLifecycle(0));
        var order = new OrderLifecycle(10);
        assertThrows(IllegalStateException.class, order::requestCancel);
        assertThrows(IllegalStateException.class, () -> order.fill(0, 1));
        order.acknowledge();
        assertThrows(IllegalArgumentException.class, () -> order.fill(0, 0));
        assertThrows(IllegalArgumentException.class, () -> order.fill(0, 11));
        order.fill(0, 2);
        order.requestCancel();
        order.fill(1, 3);
        order.fill(1, 3);
        assertEquals(5, order.remaining());
        order.cancelRejected();
        order.requestCancel();
        order.fill(2, 5);
        assertEquals(OrderLifecycle.State.FILLED, order.state());
        var canceled = new OrderLifecycle(1);
        canceled.acknowledge();
        canceled.requestCancel();
        canceled.canceled();
        assertEquals(OrderLifecycle.State.CANCELED, canceled.state());
        var rejected = new OrderLifecycle(1);
        rejected.reject();
        assertEquals(OrderLifecycle.State.REJECTED, rejected.state());
    }
}
