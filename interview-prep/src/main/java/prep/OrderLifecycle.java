package prep;

/** Acknowledged fills can arrive during pending cancel. */
public final class OrderLifecycle {
    public enum State { PENDING_NEW, LIVE, PENDING_CANCEL, FILLED, CANCELED, REJECTED }

    private State state = State.PENDING_NEW;
    private boolean awaitingLateCancelResponse;
    private long remaining;
    private long lastExecution = -1;

    public OrderLifecycle(long quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive");
        remaining = quantity;
    }

    public State state() { return state; }
    public long remaining() { return remaining; }
    public void acknowledge() { transition(State.PENDING_NEW, State.LIVE); }
    public void reject() { transition(State.PENDING_NEW, State.REJECTED); }
    public void requestCancel() { transition(State.LIVE, State.PENDING_CANCEL); }
    public void cancelRejected() { completeCancel(State.LIVE); }
    public void canceled() { completeCancel(State.CANCELED); }

    public void fill(long executionSequence, long quantity) {
        if (executionSequence <= lastExecution) return;
        if (state != State.LIVE && state != State.PENDING_CANCEL) {
            throw new IllegalStateException("Order cannot receive fills");
        }
        if (quantity <= 0 || quantity > remaining) throw new IllegalArgumentException("Invalid fill");
        remaining -= quantity;
        lastExecution = executionSequence;
        if (remaining == 0) {
            awaitingLateCancelResponse = state == State.PENDING_CANCEL;
            state = State.FILLED;
        }
    }

    private void completeCancel(State outcome) {
        if (awaitingLateCancelResponse) {
            awaitingLateCancelResponse = false;
            return;
        }
        transition(State.PENDING_CANCEL, outcome);
    }

    private void transition(State expected, State target) {
        if (state != expected) throw new IllegalStateException("Unexpected state " + state);
        state = target;
    }
}
