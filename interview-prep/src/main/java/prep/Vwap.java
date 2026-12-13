package prep;

/** Cumulative forecast volume in integer units per bucket. */
public final class Vwap implements ExecutionAlgorithm {
    private final long[] targets;

    public Vwap(long quantity, long[] weights) {
        long total = 0;
        for (long weight : weights) {
            if (weight < 0) throw new IllegalArgumentException("Invalid weight");
            total = Math.addExact(total, weight);
        }
        ExecutionAlgorithm.validate(quantity, total);
        targets = new long[weights.length + 1];
        long cumulative = 0;
        for (int i = 0; i < weights.length; i++) {
            cumulative += weights[i];
            targets[i + 1] = ExecutionAlgorithm.proportional(quantity, cumulative, total);
        }
    }

    @Override
    public long target(long completedBuckets) {
        if (completedBuckets < 0) throw new IllegalArgumentException("Invalid bucket");
        return targets[(int) Math.min(completedBuckets, targets.length - 1L)];
    }
}
