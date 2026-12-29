import java.util.ArrayList;

/** Merge sort for reachable stops, ordered by minimum cost and then stop ID. */
public final class MergeSort {
    private MergeSort() { }

    public static void sortReachableStops(ArrayList<Dijkstra.ReachableStop> stops) {
        if (stops == null || stops.size() < 2) return;
        Dijkstra.ReachableStop[] values = stops.toArray(new Dijkstra.ReachableStop[0]);
        Dijkstra.ReachableStop[] scratch = new Dijkstra.ReachableStop[values.length];
        mergeSort(values, scratch, 0, values.length - 1);
        stops.clear();
        for (Dijkstra.ReachableStop stop : values) stops.add(stop);
    }

    private static void mergeSort(Dijkstra.ReachableStop[] values,
                                  Dijkstra.ReachableStop[] scratch, int low, int high) {
        if (low >= high) return;
        int middle = low + (high - low) / 2;
        mergeSort(values, scratch, low, middle);
        mergeSort(values, scratch, middle + 1, high);
        int left = low;
        int right = middle + 1;
        int output = low;
        while (left <= middle && right <= high) {
            if (comesBeforeOrTies(values[left], values[right])) scratch[output++] = values[left++];
            else scratch[output++] = values[right++];
        }
        while (left <= middle) scratch[output++] = values[left++];
        while (right <= high) scratch[output++] = values[right++];
        for (int i = low; i <= high; i++) values[i] = scratch[i];
    }

    private static boolean comesBeforeOrTies(Dijkstra.ReachableStop first,
                                             Dijkstra.ReachableStop second) {
        return first.getTotalCost() < second.getTotalCost()
                || (first.getTotalCost() == second.getTotalCost()
                && first.getStopId() <= second.getStopId());
    }
}
