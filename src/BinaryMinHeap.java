public class BinaryMinHeap {
    public static class Node {
        public final int stopNumber;
        public int cost;

        public Node(int stopNumber, int cost) {
            this.stopNumber = stopNumber;
            this.cost = cost;
        }
    }

    private Node[] heap;
    private int size;

    public BinaryMinHeap(int capacity) {
        heap = new Node[Math.max(16, capacity + 1)];
    }

    public int size() { return size; }
    public boolean isEmpty() { return size == 0; }

    public void insert(Node node) {
        ensureCapacity();
        heap[size] = node;
        siftUp(size++);
    }

    public Node extractMin() {
        if (size == 0) return null;
        Node result = heap[0];
        heap[0] = heap[--size];
        heap[size] = null;
        if (size > 0) siftDown(0);
        return result;
    }

    public boolean decreaseKey(int position, int newCost) {
        if (position < 0 || position >= size) return false;
        if (newCost >= heap[position].cost) return false;
        heap[position].cost = newCost;
        siftUp(position);
        return true;
    }

    public boolean decreaseKey(Node node, int newCost) {
        return decreaseKey(findPosition(node.stopNumber), newCost);
    }

    public int findPosition(int stopNumber) {
        for (int i = 0; i < size; i++) {
            if (heap[i].stopNumber == stopNumber) return i;
        }
        return -1;
    }

    public Node peek() { return size == 0 ? null : heap[0]; }

    private void ensureCapacity() {
        if (size < heap.length) return;
        Node[] expanded = new Node[heap.length * 2];
        for (int i = 0; i < size; i++) expanded[i] = heap[i];
        heap = expanded;
    }

    private void siftUp(int index) {
        while (index > 0) {
            int parent = (index - 1) / 2;
            if (heap[parent].cost <= heap[index].cost) break;
            swap(parent, index);
            index = parent;
        }
    }

    private void siftDown(int index) {
        while (true) {
            int left = 2 * index + 1;
            if (left >= size) break;
            int right = left + 1;
            int smallest = right < size &&
                    heap[right].cost < heap[left].cost ? right : left;
            if (heap[index].cost <= heap[smallest].cost) break;
            swap(index, smallest);
            index = smallest;
        }
    }

    private void swap(int first, int second) {
        Node temporary = heap[first];
        heap[first] = heap[second];
        heap[second] = temporary;
    }
}
