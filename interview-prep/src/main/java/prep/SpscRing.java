package prep;

/** One producer and one consumer. Null is reserved for an empty poll. */
public final class SpscRing<E> {
    private final Object[] entries;
    private final int mask;
    private volatile long write;
    private volatile long read;

    public SpscRing(int capacity) {
        if (capacity <= 0 || Integer.bitCount(capacity) != 1) {
            throw new IllegalArgumentException("Capacity must be a positive power of two");
        }
        entries = new Object[capacity];
        mask = capacity - 1;
    }

    public boolean offer(E value) {
        java.util.Objects.requireNonNull(value);
        long index = write;
        if (index - read == entries.length) {
            return false;
        }
        entries[(int) index & mask] = value;
        write = index + 1;
        return true;
    }

    @SuppressWarnings("unchecked")
    public E poll() {
        long index = read;
        if (index == write) {
            return null;
        }
        int slot = (int) index & mask;
        E value = (E) entries[slot];
        entries[slot] = null;
        read = index + 1;
        return value;
    }
}
