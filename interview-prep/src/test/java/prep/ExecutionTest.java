package prep;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class ExecutionTest {
    @Test void replayTracksLiquidityAndSideAdjustedArrivalCost() {
        var replay = new ExecutionReplay();
        var twap = new Twap(100, 10);
        var steps = java.util.List.of(new ExecutionReplay.Step(0, 0, 100),
                new ExecutionReplay.Step(5, 30, 100), new ExecutionReplay.Step(10, 30, 110));
        assertEquals(new ExecutionReplay.Result(60, 105, 5), replay.run(twap, 100, true, 100, steps));
        assertEquals(new ExecutionReplay.Result(60, 105, -5), replay.run(twap, 100, false, 100, steps));
        assertTrue(Double.isNaN(replay.run(twap, 100, true, 100, java.util.List.of()).vwap()));
        assertThrows(IllegalArgumentException.class, () -> replay.run(twap, 100, true, 0, steps));
        assertThrows(IllegalArgumentException.class, () -> replay.run(twap, 100, true, 100,
                java.util.List.of(steps.get(2), steps.get(1))));
        for (var invalid : java.util.List.of(new ExecutionReplay.Step(-1, 0, 100),
                new ExecutionReplay.Step(0, -1, 100), new ExecutionReplay.Step(0, 0, 0))) {
            assertThrows(IllegalArgumentException.class, () -> replay.run(twap, 100, true, 100,
                    java.util.List.of(invalid)));
        }
    }

    @Test void twapAndParentTrackPartialFillsAndCancellation() {
        assertThrows(IllegalArgumentException.class, () -> new Twap(0, 1));
        assertThrows(IllegalArgumentException.class, () -> new Twap(1, 0));
        assertThrows(ArithmeticException.class, () -> new Twap(Long.MAX_VALUE, 2));
        var twap = new Twap(101, 10);
        assertEquals(50, twap.target(5));
        assertEquals(101, twap.target(11));
        assertThrows(IllegalArgumentException.class, () -> twap.target(-1));
        assertThrows(IllegalArgumentException.class, () -> new ParentExecution(twap, 0));
        var parent = new ParentExecution(twap, 100);
        assertEquals(0, parent.nextChild(0));
        assertEquals(50, parent.nextChild(5));
        assertEquals(0, parent.nextChild(6));
        assertThrows(IllegalArgumentException.class, () -> parent.fill(0));
        assertThrows(IllegalArgumentException.class, () -> parent.fill(51));
        parent.fill(15);
        parent.childClosed();
        assertEquals(85, parent.nextChild(10));
        parent.stop();
        parent.fill(85);
        assertEquals(100, parent.filled());
        assertEquals(0, parent.nextChild(10));
    }

    @Test void volumeSchedulesRespectShapeAndParentCap() {
        var vwap = new Vwap(100, new long[]{2, 0, 3});
        assertEquals(0, vwap.target(0));
        assertEquals(40, vwap.target(1));
        assertEquals(40, vwap.target(2));
        assertEquals(100, vwap.target(Long.MAX_VALUE));
        assertThrows(IllegalArgumentException.class, () -> vwap.target(-1));
        assertThrows(IllegalArgumentException.class, () -> new Vwap(100, new long[]{-1}));
        assertThrows(IllegalArgumentException.class, () -> new Vwap(100, new long[]{0}));
        assertThrows(IllegalArgumentException.class, () -> new Pov(0, 1000));
        assertThrows(IllegalArgumentException.class, () -> new Pov(100, 0));
        assertThrows(IllegalArgumentException.class, () -> new Pov(100, 10001));
        var pov = new Pov(100, 2500);
        assertEquals(25, pov.target(103));
        assertEquals(100, pov.target(Long.MAX_VALUE));
        assertThrows(IllegalArgumentException.class, () -> pov.target(-1));
    }

    @Test void frontLoadedScheduleMeetsMidpointAndEnd() {
        assertThrows(IllegalArgumentException.class, () -> new ImplementationShortfall(100, 1, 75));
        assertThrows(IllegalArgumentException.class, () -> new ImplementationShortfall(100, 10, 50));
        assertThrows(IllegalArgumentException.class, () -> new ImplementationShortfall(100, 10, 101));
        var algo = new ImplementationShortfall(100, 10, 75);
        assertEquals(0, algo.target(0));
        assertEquals(75, algo.target(5));
        assertEquals(85, algo.target(7));
        assertEquals(100, algo.target(100));
    }

    @Test void routesUsingNetPriceAndStableTies() {
        var quotes = new SmartOrderRouter.Quote[] {
                new SmartOrderRouter.Quote(1, 0, 10, false),
                new SmartOrderRouter.Quote(1, 0, 0, true),
                new SmartOrderRouter.Quote(105, 2, 10, true),
                new SmartOrderRouter.Quote(104, 1, 10, true),
                new SmartOrderRouter.Quote(106, 0, 10, true),
                new SmartOrderRouter.Quote(104, 1, 1, true)};
        var router = new SmartOrderRouter();
        assertEquals(3, router.select(true, quotes));
        assertEquals(4, router.select(false, quotes));
        assertEquals(-1, router.select(true, new SmartOrderRouter.Quote[0]));
    }

    @Test void passiveAndInternalCrossUseExplicitEligibilityAndLimits() {
        var passive = new PassiveExecution();
        assertEquals(100, passive.price(true, 100, 102, 100));
        assertEquals(0, passive.price(true, 100, 102, 99));
        assertEquals(102, passive.price(false, 100, 102, 102));
        assertEquals(0, passive.price(false, 100, 102, 103));
        assertEquals(0, passive.price(true, 0, 102, 100));
        assertEquals(0, passive.price(true, 102, 102, 100));
        assertEquals(0, passive.price(true, 100, 102, 0));
        var cross = new Internalization();
        assertEquals(101, cross.midpoint(100, 103));
        assertEquals(0, cross.quantity(10, 3, false));
        assertEquals(3, cross.quantity(10, 3, true));
        assertThrows(IllegalArgumentException.class, () -> cross.midpoint(0, 1));
        assertThrows(IllegalArgumentException.class, () -> cross.midpoint(1, 1));
        assertThrows(IllegalArgumentException.class, () -> cross.quantity(-1, 0, true));
        assertThrows(IllegalArgumentException.class, () -> cross.quantity(0, -1, true));
    }
}
