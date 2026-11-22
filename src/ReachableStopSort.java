import java.util.ArrayList;

public class ReachableStopSort {
    public static class Item {
        public final int stopNumber;
        public final int cost;

        public Item(int stopNumber, int cost) {
            this.stopNumber = stopNumber;
            this.cost = cost;
        }
    }

    public Item[] mergeSort(Item[] items) {
        if (items == null || items.length < 2) return items;
        Item[] copy = new Item[items.length];
        mergeSort(items, copy, 0, items.length);
        return items;
    }

    private void mergeSort(Item[] items, Item[] copy, int from, int to) {
        if (to - from < 2) return;
        int middle = from + (to - from) / 2;
        mergeSort(items, copy, from, middle);
        mergeSort(items, copy, middle, to);
        merge(items, copy, from, middle, to);
    }

    private void merge(Item[] items, Item[] copy, int from, int middle, int to) {
        for (int i = from; i < to; i++) copy[i] = items[i];
        int left = from;
        int right = middle;
        for (int i = from; i < to; i++) {
            if (left >= middle) items[i] = copy[right++];
            else if (right >= to) items[i] = copy[left++];
            else if (copy[left].cost <= copy[right].cost) items[i] = copy[left++];
            else items[i] = copy[right++];
        }
    }

    public Item[] reachable(Graph graph, int source,
                            RouteResult.CostType costType) {
        int[] distances = new Dijkstra().distances(graph, source, costType);
        ArrayList<Item> items = new ArrayList<Item>();
        for (int i = 0; i < distances.length; i++) {
            if (i != source && distances[i] < Dijkstra.INFINITY) {
                items.add(new Item(i, distances[i]));
            }
        }
        Item[] array = new Item[items.size()];
        for (int i = 0; i < items.size(); i++) array[i] = items.get(i);
        return mergeSort(array);
    }
}
