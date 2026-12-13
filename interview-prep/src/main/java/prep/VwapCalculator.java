package prep;

public final class VwapCalculator {
    private long quantity;
    private long notional;

    public void trade(long price, long size) {
        if (price <= 0 || size <= 0) throw new IllegalArgumentException("Invalid trade");
        long nextQuantity = Math.addExact(quantity, size);
        long nextNotional = Math.addExact(notional, Math.multiplyExact(price, size));
        quantity = nextQuantity;
        notional = nextNotional;
    }

    public double value() { return quantity == 0 ? Double.NaN : (double) notional / quantity; }
}
