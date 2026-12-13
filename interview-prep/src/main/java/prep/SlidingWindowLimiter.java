package prep;

/** Single owner. Calls use monotonic nonnegative timestamps. */
public final class SlidingWindowLimiter {
    private final long[] accepted;
    private final long window;
    private int head;
    private int size;
    private long previous = -1;

    public SlidingWindowLimiter(int limit, long window) {
        if (limit <= 0 || window <= 0) throw new IllegalArgumentException("Invalid limit");
        accepted = new long[limit];
        this.window = window;
    }

    public boolean allow(long now) {
        if (now < 0 || now < previous) throw new IllegalArgumentException("Clock moved backward");
        previous = now;
        while (size > 0 && now - accepted[head] >= window) {
            head = (head + 1) % accepted.length;
            size--;
        }
        if (size == accepted.length) return false;
        accepted[(int) (((long) head + size) % accepted.length)] = now;
        size++;
        return true;
    }
}
