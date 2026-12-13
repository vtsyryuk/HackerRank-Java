package prep;

import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

class AlgorithmsTest {
    @Test void queueHandlesWrapBackpressureAndCrossThreadPublication() throws Exception {
        assertThrows(IllegalArgumentException.class, () -> new SpscRing<>(0));
        assertThrows(IllegalArgumentException.class, () -> new SpscRing<>(3));
        var ring = new SpscRing<Integer>(2);
        assertThrows(NullPointerException.class, () -> ring.offer(null));
        assertNull(ring.poll());
        assertTrue(ring.offer(1));
        assertTrue(ring.offer(2));
        assertFalse(ring.offer(3));
        assertEquals(1, ring.poll());
        assertTrue(ring.offer(3));
        assertEquals(2, ring.poll());
        assertEquals(3, ring.poll());
        assertNull(ring.poll());

        var pool = Executors.newFixedThreadPool(2);
        try {
            var producer = pool.submit(() -> {
                for (int i = 0; i < 20_000; i++) {
                    while (!ring.offer(i)) {
                        if (Thread.currentThread().isInterrupted()) return;
                        Thread.onSpinWait();
                    }
                }
            });
            var consumer = pool.submit(() -> {
                for (int i = 0; i < 20_000; i++) {
                    Integer item;
                    while ((item = ring.poll()) == null) {
                        if (Thread.currentThread().isInterrupted()) return;
                        Thread.onSpinWait();
                    }
                    assertEquals(i, item);
                }
            });
            consumer.get(5, TimeUnit.SECONDS);
            producer.get(5, TimeUnit.SECONDS);
        } finally {
            pool.shutdownNow();
        }
    }

    @Test void limiterExpiresAtBoundary() {
        assertThrows(IllegalArgumentException.class, () -> new SlidingWindowLimiter(0, 1));
        assertThrows(IllegalArgumentException.class, () -> new SlidingWindowLimiter(1, 0));
        var limiter = new SlidingWindowLimiter(2, 10);
        assertThrows(IllegalArgumentException.class, () -> limiter.allow(-1));
        assertTrue(limiter.allow(0));
        assertTrue(limiter.allow(1));
        assertFalse(limiter.allow(9));
        assertThrows(IllegalArgumentException.class, () -> limiter.allow(8));
        assertTrue(limiter.allow(10));
        assertTrue(limiter.allow(11));
        assertTrue(limiter.allow(30));
    }

    @Test void cacheEvictsByAccessRatherThanInsertion() {
        assertThrows(IllegalArgumentException.class, () -> new LruCache<>(0));
        var cache = new LruCache<Integer, String>(2);
        cache.put(1, "a");
        cache.put(2, "b");
        assertEquals("a", cache.get(1));
        cache.put(3, "c");
        assertNull(cache.get(2));
        cache.put(1, "A");
        assertEquals("A", cache.get(1));
    }

    @Test void volumeWeightedAverageAndOverflowKeepsPriorState() {
        var calculator = new VwapCalculator();
        assertTrue(Double.isNaN(calculator.value()));
        assertThrows(IllegalArgumentException.class, () -> calculator.trade(0, 1));
        assertThrows(IllegalArgumentException.class, () -> calculator.trade(1, 0));
        calculator.trade(100, 1);
        calculator.trade(120, 3);
        assertEquals(115, calculator.value());
        assertThrows(ArithmeticException.class, () -> calculator.trade(Long.MAX_VALUE, 2));
        assertEquals(115, calculator.value());
    }

    @Test void medianBalancesBothWaysAndAvoidsOverflow() {
        var median = new RunningMedian();
        assertTrue(Double.isNaN(median.median()));
        median.add(5);
        assertEquals(5, median.median());
        median.add(3);
        assertEquals(4, median.median());
        median.add(8);
        median.add(10);
        median.add(12);
        assertEquals(8, median.median());
        var extremes = new RunningMedian();
        extremes.add(Long.MIN_VALUE);
        extremes.add(Long.MAX_VALUE);
        assertEquals(-0.5, extremes.median());
    }

    @Test void arrayAlgorithmsHandleTiesAndBounds() {
        var arrays = new ArrayExercises();
        assertEquals(1, arrays.lowerBound(new int[]{1, 2, 2, 3}, 2));
        assertEquals(4, arrays.lowerBound(new int[]{1, 2, 2, 3}, 4));
        assertArrayEquals(new int[]{3, 3, 4, 4}, arrays.rollingMax(new int[]{3, 1, 2, 3, 4, 0}, 3));
        assertArrayEquals(new int[]{5, 4, 3}, arrays.rollingMax(new int[]{5, 4, 3}, 1));
        assertThrows(IllegalArgumentException.class, () -> arrays.rollingMax(new int[]{1}, 0));
        assertThrows(IllegalArgumentException.class, () -> arrays.rollingMax(new int[]{1}, 2));
        assertArrayEquals(new int[]{7, 1, 2}, arrays.topKFrequent(new int[]{2, 7, 1, 7}, 3));
        assertThrows(IllegalArgumentException.class, () -> arrays.topKFrequent(new int[0], -1));
        assertEquals(2, arrays.peakConcurrent(new long[]{0, 1, 2}, new long[]{2, 3, 4}));
        assertThrows(IllegalArgumentException.class, () -> arrays.peakConcurrent(new long[]{1}, new long[]{}));
        assertThrows(IllegalArgumentException.class, () -> arrays.peakConcurrent(new long[]{1}, new long[]{1}));
    }

    @Test void dependencyOrderWaitsForBothParentsAndRejectsCycle() {
        var graph = new DependencyGraph();
        assertArrayEquals(new int[]{0, 1, 2, 3}, graph.order(new int[][]{{2}, {2}, {3}, {}}));
        assertThrows(IllegalArgumentException.class, () -> graph.order(new int[][]{{1}, {0}}));
    }
}
