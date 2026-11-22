public class StopHashTable {
    private static class Entry {
        Stop stop;
        Entry next;

        Entry(Stop stop) { this.stop = stop; }
    }

    private final Entry[] buckets;
    private int size;

    public StopHashTable(int expectedStops) {
        int capacity = 16;
        while (capacity < expectedStops * 2) capacity *= 2;
        buckets = new Entry[capacity];
    }

    private int hash(String name) {
        int hash = 0;
        String text = name.toLowerCase();
        for (int i = 0; i < text.length(); i++) {
            hash = (31 * hash + text.charAt(i));
        }
        hash ^= (hash >>> 16);
        return (hash & 0x7fffffff) % buckets.length;
    }

    public void put(Stop stop) {
        int index = hash(stop.getName());
        Entry current = buckets[index];
        while (current != null) {
            if (current.stop.getName().equalsIgnoreCase(stop.getName())) {
                current.stop = stop;
                return;
            }
            current = current.next;
        }
        Entry entry = new Entry(stop);
        entry.next = buckets[index];
        buckets[index] = entry;
        size++;
    }

    public Stop get(String name) {
        int index = hash(name);
        Entry current = buckets[index];
        while (current != null) {
            if (current.stop.getName().equalsIgnoreCase(name)) return current.stop;
            current = current.next;
        }
        return null;
    }

    public int size() { return size; }
}
