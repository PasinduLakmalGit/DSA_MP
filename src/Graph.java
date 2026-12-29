import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** An undirected road graph represented by a weighted adjacency list. */
public class Graph {
    // Registration number ends in 57; the supplied road-status formulas use R = 57.
    private static final int R = 57;
    private final List<List<Edge>> adjacencyList = new ArrayList<>();
    private int roadCount; // Counts physical roads, not the two directed entries.

    /** Creates enough adjacency slots for IDs 1 through vertices; slot 0 is unused. */
    public Graph(int vertices) {
        for (int i = 0; i <= vertices; i++) {
            adjacencyList.add(new ArrayList<>());
        }
    }

    private void ensureStop(int stopId) {
        if (stopId < 1) {
            throw new IllegalArgumentException("Stop IDs must be positive: " + stopId);
        }
        while (adjacencyList.size() <= stopId) {
            adjacencyList.add(new ArrayList<>());
        }
    }

    /** Adds a physical, two-way road unless its road ID marks it closed. */
    public void addRoad(int roadId, int stopA, int stopB, int travelTime,
                        int fare, int routeNumber) {
        ensureStop(stopA);
        ensureStop(stopB);

        // Closed roads have a final digit equal to R's final digit.
        if (roadId % 10 == R % 10) {
            return;
        }

        boolean congested = roadId % ((R % 4) + 3) == 0;
        int adjustedTime = travelTime;
        if (congested) {
            // Delay = ((R % 5) + 1) * 5 minutes.
            adjustedTime += (R % 5 + 1) * 5;
        }

        // Adjacency is directed internally, so insert both directions for this road.
        adjacencyList.get(stopA).add(
                new Edge(roadId, stopB, adjustedTime, fare, routeNumber, congested));
        adjacencyList.get(stopB).add(
                new Edge(roadId, stopA, adjustedTime, fare, routeNumber, congested));
        roadCount++;
    }

    /** Loads the CSV rows already read by DataLoader using the actual file column order. */
    public void loadEdges() {
        for (String[] road : DataLoader.getRoads()) {
            if (road.length < 6) {
                throw new IllegalArgumentException("Road row must contain 6 columns");
            }
            int roadId = Integer.parseInt(road[0].trim());
            int stopA = Integer.parseInt(road[1].trim());
            int stopB = Integer.parseInt(road[2].trim());
            int routeNumber = Integer.parseInt(road[3].trim());
            int travelTime = Integer.parseInt(road[4].trim());
            int fare = Integer.parseInt(road[5].trim());
            addRoad(roadId, stopA, stopB, travelTime, fare, routeNumber);
        }
    }

    public int getRoadCount() {
        return roadCount;
    }

    /** Returns an immutable view of the outgoing roads for a stop ID. */
    public List<Edge> getEdgesFrom(int stopId) {
        if (stopId < 1 || stopId >= adjacencyList.size()) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(adjacencyList.get(stopId));
    }

    public int getStopCapacity() {
        return adjacencyList.size() - 1;
    }
}
