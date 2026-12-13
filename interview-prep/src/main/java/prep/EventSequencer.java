package prep;

import java.util.function.LongConsumer;

/** Single writer. Sequences are nonnegative and below Long.MAX_VALUE. */
public final class EventSequencer {
    private final long[] sequences;
    private final long[] payloads;
    private long next;

    public EventSequencer(long next, int capacity) {
        if (next < 0 || next == Long.MAX_VALUE || capacity <= 0) {
            throw new IllegalArgumentException("Invalid sequence window");
        }
        this.next = next;
        sequences = new long[capacity];
        java.util.Arrays.fill(sequences, -1);
        payloads = new long[capacity];
    }

    public long nextExpected() {
        return next;
    }

    /** False signals that upstream must recover or retry outside the window. */
    public boolean accept(long sequence, long payload, LongConsumer apply) {
        if (sequence >= next) {
            if (sequence == Long.MAX_VALUE || sequence - next >= sequences.length) {
                return false;
            }
            int slot = (int) (sequence % sequences.length);
            if (sequences[slot] != sequence) {
                sequences[slot] = sequence;
                payloads[slot] = payload;
            }
        }
        // Even an already-applied input may be retrying a failed drain.
        int index = (int) (next % sequences.length);
        while (sequences[index] == next) {
            apply.accept(payloads[index]);
            sequences[index] = -1;
            index = (int) (++next % sequences.length);
        }
        return true;
    }
}
