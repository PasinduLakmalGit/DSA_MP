import java.util.ArrayList;

/**
 * Indexed binary min heap for integer vertex IDs and integer priorities.
 *
 * Each vertex may occur at most once in the heap. The position table makes
 * decreaseKey O(log n) without searching through the heap.
 */
public class MinHeap {
    /** A vertex and its current priority, returned by extractMin(). */
    public static final class Entry {
        private final int vertex;
        private final int key;

        private Entry(int vertex, int key) {
            this.vertex = vertex;
            this.key = key;
        }

        public int getVertex() { return vertex; }
        public int getKey() { return key; }
    }

    private final ArrayList<Entry> heap = new ArrayList<>();
    // position[vertex] is its heap index, or -1 when it is not in the heap.
    private final ArrayList<Integer> position = new ArrayList<>();

    public MinHeap() {
        position.add(-1); // Vertex IDs are positive; index zero is unused.
    }

    public boolean isEmpty() {
        return heap.isEmpty();
    }

    public int size() {
        return heap.size();
    }

    /** Returns whether the vertex currently has an entry in the heap. */
    public boolean contains(int vertex) {
        return vertex > 0 && vertex < position.size() && position.get(vertex) != -1;
    }

    /** Inserts a vertex with its priority. A vertex already present is rejected. */
    public void insert(int vertex, int key) {
        validateVertex(vertex);
        ensurePositionCapacity(vertex);
        if (position.get(vertex) != -1) {
            throw new IllegalArgumentException("Vertex is already in the heap: " + vertex);
        }
        int index = heap.size();
        heap.add(new Entry(vertex, key));
        position.set(vertex, index);
        siftUp(index);
    }

    /** Removes and returns the entry with the smallest key. */
    public Entry extractMin() {
        if (heap.isEmpty()) {
            throw new IllegalStateException("Cannot extract from an empty heap");
        }

        Entry minimum = heap.get(0);
        position.set(minimum.vertex, -1);
        int lastIndex = heap.size() - 1;
        if (lastIndex == 0) {
            heap.remove(lastIndex);
            return minimum;
        }

        Entry last = heap.remove(lastIndex);
        heap.set(0, last);
        position.set(last.vertex, 0);
        siftDown(0);
        return minimum;
    }

    /** Lowers a vertex's key and restores the heap order. */
    public void decreaseKey(int vertex, int newKey) {
        validateVertex(vertex);
        if (vertex >= position.size() || position.get(vertex) == -1) {
            throw new IllegalArgumentException("Vertex is not in the heap: " + vertex);
        }

        int index = position.get(vertex);
        Entry old = heap.get(index);
        if (newKey > old.key) {
            throw new IllegalArgumentException("New key must not be greater than the current key");
        }
        heap.set(index, new Entry(vertex, newKey));
        siftUp(index);
    }

    private void siftUp(int index) {
        while (index > 0) {
            int parent = (index - 1) / 2;
            if (heap.get(parent).key <= heap.get(index).key) return;
            swap(parent, index);
            index = parent;
        }
    }

    private void siftDown(int index) {
        int size = heap.size();
        while (true) {
            int left = 2 * index + 1;
            int right = left + 1;
            int smallest = index;

            if (left < size && heap.get(left).key < heap.get(smallest).key) {
                smallest = left;
            }
            if (right < size && heap.get(right).key < heap.get(smallest).key) {
                smallest = right;
            }
            if (smallest == index) return;
            swap(index, smallest);
            index = smallest;
        }
    }

    private void swap(int first, int second) {
        Entry temp = heap.get(first);
        heap.set(first, heap.get(second));
        heap.set(second, temp);
        position.set(heap.get(first).vertex, first);
        position.set(heap.get(second).vertex, second);
    }

    private void ensurePositionCapacity(int vertex) {
        while (position.size() <= vertex) position.add(-1);
    }

    private void validateVertex(int vertex) {
        if (vertex <= 0) throw new IllegalArgumentException("Vertex ID must be positive");
    }
}
