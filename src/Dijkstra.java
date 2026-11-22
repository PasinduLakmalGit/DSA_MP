import java.util.ArrayList;

public class Dijkstra {
    public static final int INFINITY = Integer.MAX_VALUE / 4;

    public RouteResult run(Graph graph, int source, int destination,
                           RouteResult.CostType costType) {
        int size = graph.size();
        int maximumNumber = graphStopsLimit(graph);
        int[] distance = new int[maximumNumber];
        int[] previous = new int[maximumNumber];
        for (int i = 0; i < maximumNumber; i++) {
            distance[i] = INFINITY;
            previous[i] = -1;
        }
        distance[source] = 0;
        BinaryMinHeap heap = new BinaryMinHeap(graph.size());
        heap.insert(new BinaryMinHeap.Node(source, 0));

        while (!heap.isEmpty()) {
            BinaryMinHeap.Node current = heap.extractMin();
            if (current.stopNumber == destination) break;
            if (current.cost != distance[current.stopNumber]) continue;

            ArrayList<Graph.Edge> edges = graph.getAdjacency(current.stopNumber);
            for (int i = 0; i < edges.size(); i++) {
                Graph.Edge edge = edges.get(i);
                int edgeCost = costType == RouteResult.CostType.TIME
                        ? edge.travelTime : edge.fare;
                int candidate = distance[current.stopNumber] + edgeCost;
                if (candidate < distance[edge.to]) {
                    distance[edge.to] = candidate;
                    previous[edge.to] = current.stopNumber;
                    int position = heap.findPosition(edge.to);
                    if (position >= 0) {
                        heap.decreaseKey(position, candidate);
                    } else {
                        heap.insert(new BinaryMinHeap.Node(edge.to, candidate));
                    }
                }
            }
        }

        if (distance[destination] == INFINITY) {
            return new RouteResult(-1, new ArrayList<Integer>(),
                    new ArrayList<Integer>());
        }
        ArrayList<Integer> reversedStops = new ArrayList<Integer>();
        int current = destination;
        while (current != -1) {
            reversedStops.add(current);
            if (current == source) break;
            current = previous[current];
        }
        if (reversedStops.get(reversedStops.size() - 1) != source) {
            return new RouteResult(-1, new ArrayList<Integer>(),
                    new ArrayList<Integer>());
        }
        ArrayList<Integer> stops = new ArrayList<Integer>();
        for (int i = reversedStops.size() - 1; i >= 0; i--) {
            stops.add(reversedStops.get(i));
        }
        ArrayList<Integer> buses = new ArrayList<Integer>();
        for (int i = 0; i < stops.size() - 1; i++) {
            int from = stops.get(i);
            int to = stops.get(i + 1);
            ArrayList<Graph.Edge> edges = graph.getAdjacency(from);
            int route = -1;
            int bestCost = INFINITY;
            for (int j = 0; j < edges.size(); j++) {
                Graph.Edge edge = edges.get(j);
                if (edge.to == to) {
                    int cost = costType == RouteResult.CostType.TIME
                            ? edge.travelTime : edge.fare;
                    if (cost < bestCost) {
                        route = edge.routeNumber;
                        bestCost = cost;
                    }
                }
            }
            buses.add(route);
        }
        return new RouteResult(distance[destination], stops, buses);
    }

    public int[] distances(Graph graph, int source,
                           RouteResult.CostType costType) {
        int maximum = graphStopsLimit(graph);
        int[] distance = new int[maximum];
        int[] previous = new int[maximum];
        for (int i = 0; i < maximum; i++) {
            distance[i] = INFINITY;
            previous[i] = -1;
        }
        distance[source] = 0;
        BinaryMinHeap heap = new BinaryMinHeap(graph.size());
        heap.insert(new BinaryMinHeap.Node(source, 0));
        while (!heap.isEmpty()) {
            BinaryMinHeap.Node current = heap.extractMin();
            if (current.cost != distance[current.stopNumber]) continue;
            ArrayList<Graph.Edge> edges = graph.getAdjacency(current.stopNumber);
            for (int i = 0; i < edges.size(); i++) {
                Graph.Edge edge = edges.get(i);
                int cost = costType == RouteResult.CostType.TIME
                        ? edge.travelTime : edge.fare;
                int candidate = distance[current.stopNumber] + cost;
                if (candidate < distance[edge.to]) {
                    distance[edge.to] = candidate;
                    previous[edge.to] = current.stopNumber;
                    int position = heap.findPosition(edge.to);
                    if (position >= 0) heap.decreaseKey(position, candidate);
                    else heap.insert(new BinaryMinHeap.Node(edge.to, candidate));
                }
            }
        }
        return distance;
    }

    private int graphStopsLimit(Graph graph) {
        int limit = 0;
        ArrayList<Stop> stops = graph.getStops();
        for (int i = 0; i < stops.size(); i++) {
            if (stops.get(i) != null) limit = i + 1;
        }
        return Math.max(limit, 1);
    }
}
