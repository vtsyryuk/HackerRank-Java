package prep;

/** Participation against eligible market volume supplied by the caller. */
public final class Pov implements ExecutionAlgorithm {
    private static final long BASIS_POINTS = 10_000;
    private final long quantity;
    private final int basisPoints;

    public Pov(long quantity, int basisPoints) {
        if (quantity <= 0 || basisPoints <= 0 || basisPoints > BASIS_POINTS) {
            throw new IllegalArgumentException("Invalid participation");
        }
        this.quantity = quantity;
        this.basisPoints = basisPoints;
    }

    @Override
    public long target(long volume) {
        if (volume < 0) throw new IllegalArgumentException("Negative volume");
        long participation = volume / BASIS_POINTS * basisPoints
                + volume % BASIS_POINTS * basisPoints / BASIS_POINTS;
        return Math.min(quantity, participation);
    }
}
