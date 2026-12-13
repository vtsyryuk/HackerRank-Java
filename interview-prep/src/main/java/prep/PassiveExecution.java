package prep;

public final class PassiveExecution {
    /** Join the near side if the book is valid and the limit allows it. Zero means abstain. */
    public long price(boolean buy, long bid, long ask, long limit) {
        if (bid <= 0 || ask <= bid || limit <= 0) return 0;
        if (buy) return bid <= limit ? bid : 0;
        return ask >= limit ? ask : 0;
    }
}
