import java.util.ArrayList;

/** An undirected road graph represented by a weighted adjacency list. */
public class Graph {
    // Registration number ends in 57; the supplied road-status formulas use R = 57.
    private static final int R = Road.R;
    private final ArrayList<ArrayList<Edge>> adjacencyList = new ArrayList<>();
    private final ArrayList<Stop> stops = new ArrayList<>();
    private int totalRoadCount;
    private int closedRoadCount;
    private int congestedRoadCount;

    /** Creates enough adjacency slots for IDs 1 through vertices; slot 0 is unused. */
    public Graph(int vertices) {
        for (int i = 0; i <= vertices; i++) {
            adjacencyList.add(new ArrayList<>());
            stops.add(null); // IDs directly match list indices; index zero is unused.
        }
    }

    /** Loads each stop row into a node at its stop ID. */
    public void loadStops() {
        for (String[] row : DataLoader.getStops()) {
            if (row.length < 3) throw new IllegalArgumentException("Stop row must contain 3 columns");
            int id = Integer.parseInt(row[0].trim());
            ensureStop(id);
            stops.set(id, new Stop(id, row[1].trim(), row[2].trim()));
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
        totalRoadCount++;
        if (Road.isClosed(roadId)) {
            closedRoadCount++;
            return;
        }

        boolean congested = Road.isCongested(roadId);
        int adjustedTime = travelTime;
        if (congested) {
            // Delay = ((R % 5) + 1) * 5 minutes.
            adjustedTime += Road.getCongestionDelay();
            congestedRoadCount++;
        }

        // Adjacency is directed internally, so insert both directions for this road.
        adjacencyList.get(stopA).add(
                new Edge(roadId, stopB, adjustedTime, fare, routeNumber, congested));
        adjacencyList.get(stopB).add(
                new Edge(roadId, stopA, adjustedTime, fare, routeNumber, congested));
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

    public int getRoadCount() { return totalRoadCount; }
    public int getClosedRoadCount() { return closedRoadCount; }
    public int getOpenRoadCount() { return totalRoadCount - closedRoadCount; }
    public int getCongestedRoadCount() { return congestedRoadCount; }
    public int getRValue() { return R; }
    public int getHomeStopId() { return (R % 50) + 1; }
    public Stop getStop(int stopId) {
        return stopId > 0 && stopId < stops.size() ? stops.get(stopId) : null;
    }

    /** Returns an immutable view of the outgoing roads for a stop ID. */
    public ArrayList<Edge> getEdgesFrom(int stopId) {
        if (stopId < 1 || stopId >= adjacencyList.size()) {
            return new ArrayList<>();
        }
        return adjacencyList.get(stopId);
    }

    public int getStopCapacity() {
        return adjacencyList.size() - 1;
    }
}
