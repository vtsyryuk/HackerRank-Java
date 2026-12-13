package prep;

/** Midpoint cross sizing after upstream eligibility and consent checks. */
public final class Internalization {
    public long midpoint(long bid, long ask) {
        if (bid <= 0 || ask <= bid) throw new IllegalArgumentException("Invalid market");
        return bid + (ask - bid) / 2;
    }

    public long quantity(long buyRemaining, long sellRemaining, boolean eligible) {
        if (buyRemaining < 0 || sellRemaining < 0) throw new IllegalArgumentException("Invalid size");
        return eligible ? Math.min(buyRemaining, sellRemaining) : 0;
    }
}
