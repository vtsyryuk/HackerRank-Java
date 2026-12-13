package prep;

import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.PriorityQueue;

/** Inputs are sorted by timestamp within each venue. */
public final class MarketDataMerge {
    public record Tick(long nanos, long price, long quantity) {}

    @FunctionalInterface
    public interface TickSink {
        void accept(int venue, Tick tick);
    }

    private static final class Cursor {
        final int venue;
        final Iterator<Tick> remaining;
        Tick head;

        Cursor(int venue, Iterator<Tick> ticks) {
            this.venue = venue;
            remaining = ticks;
            head = ticks.next();
        }

        long timestamp() {
            return head.nanos();
        }
    }

    public void merge(List<? extends Iterable<Tick>> feeds, TickSink output) {
        var heap = new PriorityQueue<>(Math.max(1, feeds.size()),
                Comparator.comparingLong(Cursor::timestamp).thenComparingInt(cursor -> cursor.venue));
        int venue = 0;
        for (var feed : feeds) {
            var ticks = feed.iterator();
            if (ticks.hasNext()) {
                heap.add(new Cursor(venue, ticks));
            }
            venue++;
        }
        while (!heap.isEmpty()) {
            Cursor cursor = heap.remove();
            Tick tick = cursor.head;
            if (cursor.remaining.hasNext()) {
                cursor.head = cursor.remaining.next();
                if (cursor.timestamp() < tick.nanos()) {
                    throw new IllegalArgumentException("Venue timestamps moved backward");
                }
                heap.add(cursor);
            }
            output.accept(cursor.venue, tick);
        }
    }
}
