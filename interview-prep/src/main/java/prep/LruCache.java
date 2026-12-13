package prep;

import java.util.LinkedHashMap;

public final class LruCache<K, V> {
    private final int capacity;
    private final LinkedHashMap<K, V> entries = new LinkedHashMap<>(16, 0.75f, true);

    public LruCache(int capacity) {
        if (capacity < 1) throw new IllegalArgumentException("Invalid capacity");
        this.capacity = capacity;
    }

    public V get(K key) { return entries.get(key); }

    public void put(K key, V value) {
        entries.put(key, value);
        if (entries.size() > capacity) {
            var oldest = entries.keySet().iterator();
            oldest.next();
            oldest.remove();
        }
    }
}
