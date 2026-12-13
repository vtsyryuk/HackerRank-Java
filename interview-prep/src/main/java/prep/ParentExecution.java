package prep;

import java.util.Objects;

/** A single working child. The caller routes, deduplicates and sequences venue events. */
public final class ParentExecution {
    private final ExecutionAlgorithm algorithm;
    private final long quantity;
    private long filled;
    private long working;
    private boolean stopped;

    public ParentExecution(ExecutionAlgorithm algorithm, long quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Invalid parent");
        this.algorithm = Objects.requireNonNull(algorithm);
        this.quantity = quantity;
    }

    public long nextChild(long progress) {
        if (stopped || working != 0) return 0;
        long target = Math.min(quantity, algorithm.target(progress));
        working = Math.max(0, target - filled);
        return working;
    }

    public void fill(long quantity) {
        if (quantity <= 0 || quantity > working) throw new IllegalArgumentException("Invalid fill");
        working -= quantity;
        filled += quantity;
    }

    public void childClosed() { working = 0; }
    public void stop() { stopped = true; }
    public long filled() { return filled; }
}
