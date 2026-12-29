import java.util.ArrayList;
import java.util.Collections;

/** Finds a minimum-cost route with the project's indexed MinHeap. */
public class Dijkstra {
    public enum CostMetric { TRAVEL_TIME, FARE }

    /** A stop and its minimum cost from the selected starting stop. */
    public static final class ReachableStop {
        private final int stopId;
        private final int totalCost;

        public ReachableStop(int stopId, int totalCost) {
            this.stopId = stopId;
            this.totalCost = totalCost;
        }

        public int getStopId() { return stopId; }
        public int getTotalCost() { return totalCost; }
    }

    public static final class Result {
        private final int totalCost;
        private final ArrayList<Integer> stopIds;
        private final ArrayList<Edge> edges;

        private Result(int totalCost, ArrayList<Integer> stopIds, ArrayList<Edge> edges) {
            this.totalCost = totalCost;
            this.stopIds = stopIds;
            this.edges = edges;
        }

        public int getTotalCost() { return totalCost; }
        public ArrayList<Integer> getStopIds() { return new ArrayList<>(stopIds); }
        public ArrayList<Edge> getEdges() { return new ArrayList<>(edges); }
    }

    private Dijkstra() { }

    /** Finds every stop reachable from start and its minimum cost. */
    public static ArrayList<ReachableStop> findReachableStops(
            Graph graph, int start, CostMetric metric) {
        if (graph == null || metric == null) throw new IllegalArgumentException("Graph and metric are required");
        if (graph.getStop(start) == null) throw new IllegalArgumentException("Start must be a valid stop");

        int capacity = graph.getStopCapacity();
        int[] distance = new int[capacity + 1];
        boolean[] settled = new boolean[capacity + 1];
        for (int i = 0; i <= capacity; i++) distance[i] = Integer.MAX_VALUE;

        MinHeap heap = new MinHeap();
        distance[start] = 0;
        heap.insert(start, 0);
        while (!heap.isEmpty()) {
            MinHeap.Entry current = heap.extractMin();
            int from = current.getVertex();
            if (settled[from]) continue;
            settled[from] = true;
            for (Edge edge : graph.getEdgesFrom(from)) {
                int to = edge.getToStop();
                if (settled[to]) continue;
                int weight = metric == CostMetric.TRAVEL_TIME ? edge.getTravelTime() : edge.getFare();
                if (weight < 0) throw new IllegalArgumentException("Dijkstra requires non-negative edge costs");
                long candidateLong = (long) distance[from] + weight;
                if (candidateLong < distance[to]) {
                    int candidate = (int) candidateLong;
                    distance[to] = candidate;
                    if (heap.contains(to)) heap.decreaseKey(to, candidate);
                    else heap.insert(to, candidate);
                }
            }
        }

        ArrayList<ReachableStop> reachable = new ArrayList<>();
        for (int stopId = 1; stopId <= capacity; stopId++) {
            if (graph.getStop(stopId) != null && distance[stopId] != Integer.MAX_VALUE) {
                reachable.add(new ReachableStop(stopId, distance[stopId]));
            }
        }
        return reachable;
    }

    /** Returns null when the destination cannot be reached. */
    public static Result findRoute(Graph graph, int start, int destination, CostMetric metric) {
        if (graph == null || metric == null) throw new IllegalArgumentException("Graph and metric are required");
        if (graph.getStop(start) == null || graph.getStop(destination) == null) {
            throw new IllegalArgumentException("Start and destination must be valid stops");
        }

        int capacity = graph.getStopCapacity();
        int[] distance = new int[capacity + 1];
        int[] previousStop = new int[capacity + 1];
        Edge[] previousEdge = new Edge[capacity + 1];
        boolean[] settled = new boolean[capacity + 1];
        for (int i = 0; i <= capacity; i++) distance[i] = Integer.MAX_VALUE;

        MinHeap heap = new MinHeap();
        distance[start] = 0;
        heap.insert(start, 0);
        while (!heap.isEmpty()) {
            MinHeap.Entry current = heap.extractMin();
            int from = current.getVertex();
            if (settled[from]) continue;
            settled[from] = true;
            if (from == destination) break;

            for (Edge edge : graph.getEdgesFrom(from)) {
                int to = edge.getToStop();
                if (settled[to]) continue;
                int weight = metric == CostMetric.TRAVEL_TIME ? edge.getTravelTime() : edge.getFare();
                if (weight < 0) throw new IllegalArgumentException("Dijkstra requires non-negative edge costs");
                long candidateLong = (long) distance[from] + weight;
                if (candidateLong < distance[to]) {
                    int candidate = (int) candidateLong;
                    distance[to] = candidate;
                    previousStop[to] = from;
                    previousEdge[to] = edge;
                    if (heap.contains(to)) heap.decreaseKey(to, candidate);
                    else heap.insert(to, candidate);
                }
            }
        }

        if (distance[destination] == Integer.MAX_VALUE) return null;
        ArrayList<Integer> stops = new ArrayList<>();
        ArrayList<Edge> edges = new ArrayList<>();
        int cursor = destination;
        stops.add(cursor);
        while (cursor != start) {
            Edge edge = previousEdge[cursor];
            if (edge == null) return null;
            edges.add(edge);
            cursor = previousStop[cursor];
            stops.add(cursor);
        }
        Collections.reverse(stops);
        Collections.reverse(edges);
        return new Result(distance[destination], stops, edges);
    }
}
