package prep;

/** Selects the best eligible venue by all-in executable price, then index. */
public final class SmartOrderRouter {
    public record Quote(long price, long feePerShare, long available, boolean eligible) {}

    public int select(boolean buy, Quote[] quotes) {
        int best = -1;
        long bestCost = Long.MAX_VALUE;
        for (int i = 0; i < quotes.length; i++) {
            Quote quote = quotes[i];
            if (quote.eligible() && quote.available() > 0) {
                long cost = Math.addExact(buy ? quote.price() : Math.negateExact(quote.price()),
                        quote.feePerShare());
                if (best < 0 || cost < bestCost) {
                    best = i;
                    bestCost = cost;
                }
            }
        }
        return best;
    }
}
