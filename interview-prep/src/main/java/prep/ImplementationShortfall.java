package prep;

/** Two-segment front-loaded schedule for arrival-price execution. */
public final class ImplementationShortfall implements ExecutionAlgorithm {
    private final long duration;
    private final long quantity;
    private final long earlyQuantity;

    public ImplementationShortfall(long quantity, long duration, long earlyQuantity) {
        ExecutionAlgorithm.validate(quantity, duration);
        if (duration < 2 || earlyQuantity <= quantity / 2 || earlyQuantity > quantity) {
            throw new IllegalArgumentException("Invalid front-loaded schedule");
        }
        this.quantity = quantity;
        this.duration = duration;
        this.earlyQuantity = earlyQuantity;
    }

    @Override
    public long target(long elapsed) {
        long midpoint = duration / 2;
        if (elapsed <= midpoint) {
            return ExecutionAlgorithm.proportional(earlyQuantity, elapsed, midpoint);
        }
        return earlyQuantity + ExecutionAlgorithm.proportional(
                quantity - earlyQuantity, elapsed - midpoint, duration - midpoint);
    }
}
