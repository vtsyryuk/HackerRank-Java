package prep;

/** Deterministic immediate-or-cancel simulation against supplied executable liquidity. */
public final class ExecutionReplay {
    public record Step(long progress, long available, long price) {}
    public record Result(long filled, double vwap, double arrivalCostTicks) {}

    public Result run(ExecutionAlgorithm policy, long quantity, boolean buy,
                      long arrivalPrice, Iterable<Step> steps) {
        if (arrivalPrice <= 0) throw new IllegalArgumentException("Invalid arrival price");
        var parent = new ParentExecution(policy, quantity);
        var vwap = new VwapCalculator();
        long previous = -1;
        for (Step step : steps) {
            if (step.progress() < 0 || step.progress() < previous
                    || step.available() < 0 || step.price() <= 0) {
                throw new IllegalArgumentException("Invalid replay step");
            }
            previous = step.progress();
            long fill = Math.min(parent.nextChild(step.progress()), step.available());
            if (fill > 0) {
                vwap.trade(step.price(), fill);
                parent.fill(fill);
            }
            parent.childClosed();
        }
        double price = vwap.value();
        return new Result(parent.filled(), price, (buy ? 1 : -1) * (price - arrivalPrice));
    }
}
