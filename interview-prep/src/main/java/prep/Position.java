package prep;

/** Average-cost position. Execution prices are integer ticks. */
public final class Position {
    private long lastSequence = -1;
    private long quantity;
    private double average;
    private double realized;

    /** Sequences must arrive in order after upstream gap recovery. */
    public void fill(long sequence, long signedQuantity, long price) {
        if (sequence <= lastSequence) {
            return;
        }
        if (signedQuantity == 0 || signedQuantity == Long.MIN_VALUE || price <= 0) {
            throw new IllegalArgumentException("Invalid fill");
        }
        long updated = Math.addExact(quantity, signedQuantity);
        if (updated == Long.MIN_VALUE) {
            throw new ArithmeticException("Position magnitude cannot be represented");
        }
        if (quantity == 0 || Long.signum(quantity) == Long.signum(signedQuantity)) {
            average += (price - average) * Math.abs(signedQuantity) / Math.abs(updated);
        } else {
            long closed = Math.min(Math.abs(quantity), Math.abs(signedQuantity));
            realized += closed * (price - average) * Long.signum(quantity);
            if (updated == 0) {
                average = 0;
            } else if (Long.signum(updated) != Long.signum(quantity)) {
                average = price;
            }
        }
        quantity = updated;
        lastSequence = sequence;
    }

    public long quantity() { return quantity; }
    public double averagePrice() { return average; }
    public double realizedPnl() { return realized; }
    public double unrealizedPnl(long mark) { return quantity * (mark - average); }
}
