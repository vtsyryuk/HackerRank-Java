package prep;

public final class Twap implements ExecutionAlgorithm {
    private final long quantity;
    private final long duration;

    public Twap(long quantity, long duration) {
        ExecutionAlgorithm.validate(quantity, duration);
        this.quantity = quantity;
        this.duration = duration;
    }

    @Override
    public long target(long elapsed) {
        return ExecutionAlgorithm.proportional(quantity, elapsed, duration);
    }
}
