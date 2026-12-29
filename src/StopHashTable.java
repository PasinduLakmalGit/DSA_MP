import java.util.Locale;

/** Hash table for finding a stop by name, using separate chaining for collisions. */
public class StopHashTable {
    private static final int DEFAULT_CAPACITY = 101;

    private static class Entry {
        private final String key;
        private Stop stop;
        private Entry next;

        private Entry(String key, Stop stop, Entry next) {
            this.key = key;
            this.stop = stop;
            this.next = next;
        }
    }

    private Entry[] buckets;
    private int size;

    public StopHashTable() {
        this(DEFAULT_CAPACITY);
    }

    public StopHashTable(int capacity) {
        if (capacity < 1) throw new IllegalArgumentException("Capacity must be positive");
        buckets = new Entry[capacity];
    }

    /** Adds a stop, replacing the value when its name is already present. */
    public void put(Stop stop) {
        if (stop == null || stop.getName() == null) {
            throw new IllegalArgumentException("Stop and stop name must not be null");
        }
        String key = normalize(stop.getName());
        int index = hash(key, buckets.length);
        for (Entry entry = buckets[index]; entry != null; entry = entry.next) {
            if (entry.key.equals(key)) {
                entry.stop = stop;
                return;
            }
        }
        buckets[index] = new Entry(key, stop, buckets[index]);
        size++;
        if (size * 4 > buckets.length * 3) resize();
    }

    /** Returns the matching stop, or null if no stop has that name. */
    public Stop findByName(String name) {
        if (name == null) return null;
        String key = normalize(name);
        if (key.isEmpty()) return null;
        for (Entry entry = buckets[hash(key, buckets.length)]; entry != null; entry = entry.next) {
            if (entry.key.equals(key)) return entry.stop;
        }
        return null;
    }

    public int size() {
        return size;
    }

    private static String normalize(String name) {
        return name.trim().toLowerCase(Locale.ROOT);
    }

    /** Polynomial rolling hash; this deliberately does not use String.hashCode(). */
    private static int hash(String key, int capacity) {
        long value = 0;
        for (int i = 0; i < key.length(); i++) {
            value = (value * 31 + key.charAt(i)) % capacity;
        }
        return (int) value;
    }

    private void resize() {
        Entry[] oldBuckets = buckets;
        buckets = new Entry[oldBuckets.length * 2 + 1];
        for (Entry head : oldBuckets) {
            for (Entry entry = head; entry != null; ) {
                Entry next = entry.next;
                int index = hash(entry.key, buckets.length);
                entry.next = buckets[index];
                buckets[index] = entry;
                entry = next;
            }
        }
    }
}
