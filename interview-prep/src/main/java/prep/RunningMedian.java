package prep;

import java.util.Comparator;
import java.util.PriorityQueue;

public final class RunningMedian {
    private final PriorityQueue<Long> lower = new PriorityQueue<>(Comparator.reverseOrder());
    private final PriorityQueue<Long> upper = new PriorityQueue<>();

    public void add(long value) {
        if (lower.isEmpty() || value <= lower.element()) lower.add(value);
        else upper.add(value);
        if (lower.size() - upper.size() > 1) upper.add(lower.remove());
        else if (upper.size() > lower.size()) lower.add(upper.remove());
    }

    public double median() {
        if (lower.isEmpty()) return Double.NaN;
        if (lower.size() != upper.size()) return lower.element();
        long a = lower.element();
        long b = upper.element();
        return (double) (a / 2 + b / 2) + (a % 2 + b % 2) * 0.5;
    }
}
