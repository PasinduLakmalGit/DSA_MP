import java.io.IOException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try {
            DataLoader.loadStops("data/stops.csv");
            DataLoader.loadRoads("data/roads.csv");
        } catch (IOException e) {
            System.err.println("Could not load the CSV data: " + e.getMessage());
            return;
        }

        int largestStopId = 0;
        for (String[] row : DataLoader.getStops()) {
            largestStopId = Math.max(largestStopId, Integer.parseInt(row[0].trim()));
        }

        Graph graph = new Graph(largestStopId);
        graph.loadStops();
        graph.loadEdges();
        StopHashTable stopNames = new StopHashTable();
        for (int stopId = 1; stopId <= graph.getStopCapacity(); stopId++) {
            Stop stop = graph.getStop(stopId);
            if (stop != null) stopNames.put(stop);
        }
        Stop home = graph.getStop(graph.getHomeStopId());

        System.out.println("========== NETWORK INFORMATION ==========\n");
        System.out.println("Registration Number: " + Road.REGISTRATION_NUMBER);
        System.out.println("R Value: " + Road.R);
        if (home != null) {
            System.out.println("Home Stop: " + home.getId() + " - " + home.getName());
        } else {
            System.out.println("Home Stop: " + graph.getHomeStopId() + " (not found)");
        }

        System.out.println("\n========== ROAD INFORMATION ==========\n");
        System.out.println("Total Roads: " + graph.getRoadCount());
        System.out.println("Closed Roads: " + graph.getClosedRoadCount());
        System.out.println("Open Roads: " + graph.getOpenRoadCount());
        System.out.println("Congested Roads: " + graph.getCongestedRoadCount());
        System.out.print("Closed Road IDs: ");
        boolean firstClosed = true;
        for (String[] row : DataLoader.getRoads()) {
            int roadId = Integer.parseInt(row[0].trim());
            if (Road.isClosed(roadId)) {
                if (!firstClosed) System.out.print(", ");
                System.out.print(roadId);
                firstClosed = false;
            }
        }
        System.out.println();

        System.out.println("\n========== ADJACENCY LIST ==========\n");
        for (int stopId = 1; stopId <= graph.getStopCapacity(); stopId++) {
            Stop stop = graph.getStop(stopId);
            System.out.println("Stop " + stopId + (stop == null ? ":" : " - " + stop.getName() + ":"));
            ArrayListView.printEdges(graph, stopId);
            System.out.println();
        }

        Scanner input = new Scanner(System.in);
        System.out.print("Look up a stop by name (press Enter to skip): ");
        if (input.hasNextLine()) {
            String query = input.nextLine().trim();
            if (!query.isEmpty()) {
                Stop match = stopNames.findByName(query);
                if (match == null) {
                    System.out.println("No stop found with that name.");
                } else {
                    System.out.println("Found stop: " + match.getId() + " - " + match.getName()
                            + " (" + match.getDistrict() + ")");
                }
            }
        }
        RoutePlanner.run(input, graph, stopNames);
    }

    /** Small printer helper keeps presentation out of the graph implementation. */
    private static class ArrayListView {
        static void printEdges(Graph graph, int stopId) {
            for (Edge edge : graph.getEdgesFrom(stopId)) {
                System.out.println("  -> Stop " + edge.getToStop() + " | Road " + edge.getRoadId()
                        + " | Route " + edge.getRouteNumber());
                System.out.println("     Time: " + edge.getTravelTime()
                        + " minutes | Fare: Rs." + edge.getFare());
                if (edge.isCongested()) System.out.println("     Status: CONGESTED");
                System.out.println();
            }
        }
    }
}
