import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        try {
            // Read both source files before constructing the graph.
            DataLoader.loadStops("data/stops.csv");
            DataLoader.loadRoads("data/roads.csv");
        } catch (IOException e) {
            System.err.println("Could not load the CSV data: " + e.getMessage());
            return;
        }

        // Stop IDs in the supplied file are 1..50, so use the greatest ID as capacity.
        int largestStopId = 0;
        for (String[] stop : DataLoader.getStops()) {
            largestStopId = Math.max(largestStopId, Integer.parseInt(stop[0].trim()));
        }

        Graph graph = new Graph(largestStopId);
        graph.loadEdges();

        System.out.println("Open roads: " + graph.getRoadCount());
        for (int stopId = 1; stopId <= graph.getStopCapacity(); stopId++) {
            for (Edge edge : graph.getEdgesFrom(stopId)) {
                System.out.printf("From %d to %d | road %d | route %d | time %d min | fare Rs.%d%s%n",
                        stopId, edge.getToStop(), edge.getRoadId(), edge.getRouteNumber(),
                        edge.getTravelTime(), edge.getFare(),
                        edge.isCongested() ? " | congested" : "");
            }
        }
    }
}