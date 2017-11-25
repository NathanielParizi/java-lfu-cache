import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.OptionalInt;

public final class LfuCache {
    private static final class Entry {
        int value;
        long frequency = 1;

        Entry(int value) {
            this.value = value;
        }
    }

    private final int capacity;
    private final Map<Integer, Entry> entries = new HashMap<>();
    private final Map<Long, LinkedHashSet<Integer>> buckets = new HashMap<>();
    private long minimum;

    public LfuCache(int capacity) {
        if (capacity < 0) throw new IllegalArgumentException("Capacity must be nonnegative");
        this.capacity = capacity;
    }

    public OptionalInt get(int key) {
        Entry entry = entries.get(key);
        if (entry == null) return OptionalInt.empty();
        promote(key, entry);
        return OptionalInt.of(entry.value);
    }

    public void put(int key, int value) {
        if (capacity == 0) return;
        Entry entry = entries.get(key);
        if (entry != null) {
            promote(key, entry);
            entry.value = value;
            return;
        }
        if (entries.size() == capacity) {
            LinkedHashSet<Integer> lowest = buckets.get(minimum);
            int oldest = lowest.iterator().next();
            lowest.remove(oldest);
            if (lowest.isEmpty()) buckets.remove(minimum);
            entries.remove(oldest);
        }
        entries.put(key, new Entry(value));
        buckets.computeIfAbsent(1L, ignored -> new LinkedHashSet<>()).add(key);
        minimum = 1;
    }

    private void promote(int key, Entry entry) {
        long oldFrequency = entry.frequency;
        long newFrequency = Math.incrementExact(oldFrequency);
        LinkedHashSet<Integer> oldBucket = buckets.get(oldFrequency);
        oldBucket.remove(key);
        if (oldBucket.isEmpty()) {
            buckets.remove(oldFrequency);
            if (minimum == oldFrequency) minimum = newFrequency;
        }
        entry.frequency = newFrequency;
        buckets.computeIfAbsent(newFrequency, ignored -> new LinkedHashSet<>()).add(key);
    }

    public static void main(String[] args) {
        LfuCache cache = new LfuCache(2);
        cache.put(1, 10);
        cache.put(2, 20);
        cache.get(1);
        cache.put(3, 30);
        System.out.println(cache.get(2).isPresent());
        cache.get(3);
        cache.put(4, 40);
        System.out.println(cache.get(1).isPresent());
        System.out.println(cache.get(4).getAsInt());
    }
}
