package prep;


public final class DependencyGraph {
    /** Node IDs 0..N-1. Each adjacency row lists the nodes it unlocks. */
    public int[] order(int[][] successors) {
        int[] degree = new int[successors.length];
        for (int[] row : successors) {
            for (int target : row) degree[target]++;
        }
        int[] queue = new int[successors.length];
        int tail = 0;
        for (int i = 0; i < degree.length; i++) {
            if (degree[i] == 0) queue[tail++] = i;
        }
        for (int head = 0; head < tail; head++) {
            for (int target : successors[queue[head]]) {
                if (--degree[target] == 0) queue[tail++] = target;
            }
        }
        if (tail != successors.length) throw new IllegalArgumentException("Cycle");
        return queue;
    }
}
