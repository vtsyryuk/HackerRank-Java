package prep;

import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;

public final class ArrayExercises {
    /** First index with value >= key, or length. */
    public int lowerBound(int[] values, int key) {
        int low = 0;
        int high = values.length;
        while (low < high) {
            int mid = low + (high - low) / 2;
            if (values[mid] < key) low = mid + 1;
            else high = mid;
        }
        return low;
    }

    public int[] rollingMax(int[] values, int window) {
        if (window <= 0 || window > values.length) throw new IllegalArgumentException("Invalid window");
        int[] deque = new int[values.length];
        int[] result = new int[values.length - window + 1];
        int head = 0;
        int tail = 0;
        for (int i = 0; i < values.length; i++) {
            if (head < tail && deque[head] <= i - window) head++;
            while (head < tail && values[deque[tail - 1]] <= values[i]) tail--;
            deque[tail++] = i;
            if (i >= window - 1) result[i - window + 1] = values[deque[head]];
        }
        return result;
    }

    public int[] topKFrequent(int[] values, int k) {
        if (k < 0) throw new IllegalArgumentException("Invalid k");
        var counts = new HashMap<Integer, Integer>();
        for (int value : values) counts.merge(value, 1, Integer::sum);
        return counts.entrySet().stream()
                .sorted(Map.Entry.<Integer, Integer>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(k).mapToInt(Map.Entry::getKey).toArray();
    }

    /** Half-open nonempty intervals [start, end). */
    public int peakConcurrent(long[] starts, long[] ends) {
        if (starts.length != ends.length) throw new IllegalArgumentException("Unpaired endpoints");
        long[] sortedStarts = starts.clone();
        long[] sortedEnds = ends.clone();
        for (int i = 0; i < starts.length; i++) {
            if (starts[i] >= ends[i]) throw new IllegalArgumentException("Empty or reversed interval");
        }
        Arrays.sort(sortedStarts);
        Arrays.sort(sortedEnds);
        int peak = 0;
        int expired = 0;
        for (int i = 0; i < sortedStarts.length; i++) {
            while (sortedEnds[expired] <= sortedStarts[i]) expired++;
            peak = Math.max(peak, i + 1 - expired);
        }
        return peak;
    }
}
