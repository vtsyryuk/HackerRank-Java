package prep;

/** Calculates cumulative target quantity. The caller owns child order state. */
@FunctionalInterface
public interface ExecutionAlgorithm {
    long target(long elapsedOrVolume);

    static long proportional(long quantity, long progress, long horizon) {
        if (progress < 0) throw new IllegalArgumentException("Negative progress");
        return quantity * Math.min(progress, horizon) / horizon;
    }

    static void validate(long quantity, long horizon) {
        if (quantity <= 0 || horizon <= 0) throw new IllegalArgumentException("Invalid schedule");
        Math.multiplyExact(quantity, horizon);
    }
}
