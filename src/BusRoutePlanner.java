import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

public class BusRoutePlanner {
    public static void main(String[] args) {
        int r = args.length > 0 ? parseR(args[0]) : 47;
        String stopsFile = args.length > 1 ? args[1] : "data/stops.csv";
        String roadsFile = args.length > 2 ? args[2] : "data/roads.csv";
        NetworkLoader loader = new NetworkLoader(r);
        try {
            Graph graph = loader.load(stopsFile, roadsFile);
            printNetworkChanges(loader);
            Scanner scanner = new Scanner(System.in);
            int home = loader.getHomeStop();
            System.out.println("Home stop: " + graph.getStop(home));
            System.out.println("Choose cost: 1 = travel time, 2 = fare");
            RouteResult.CostType costType = RouteResult.CostType.TIME;
            if (scanner.hasNextLine()) {
                String choice = scanner.nextLine().trim();
                if (choice.equals("2")) costType = RouteResult.CostType.FARE;
            }
            System.out.println("Enter destination stop number:");
            if (scanner.hasNextLine()) {
                try {
                    int destination = Integer.parseInt(scanner.nextLine().trim());
                    printRoute(graph, home, destination, costType);
                } catch (NumberFormatException exception) {
                    System.out.println("Invalid stop number.");
                }
            }
            scanner.close();
        } catch (IOException exception) {
            System.err.println("Could not load network: " + exception.getMessage());
        }
    }

    private static int parseR(String value) {
        try {
            int r = Integer.parseInt(value);
            if (r >= 0 && r <= 99) return r;
        } catch (NumberFormatException ignored) {
        }
        return 47;
    }

    private static void printNetworkChanges(NetworkLoader loader) {
        System.out.println("R = " + loader.getR());
        System.out.println("Closed roads:");
        ArrayList<Road> closed = loader.getClosedRoads();
        for (int i = 0; i < closed.size(); i++) {
            System.out.println("  Road " + closed.get(i).getId());
        }
        System.out.println("Congested roads:");
        ArrayList<Road> congested = loader.getCongestedRoads();
        for (int i = 0; i < congested.size(); i++) {
            Road road = congested.get(i);
            System.out.println("  Road " + road.getId() + ": "
                    + road.getTravelTime() + " -> "
                    + road.getChangedTravelTime() + " minutes");
        }
    }

    public static void printRoute(Graph graph, int home, int destination,
                                  RouteResult.CostType costType) {
        RouteResult result = new Dijkstra().run(graph, home, destination, costType);
        if (result.getTotalCost() < 0) {
            System.out.println("No route found.");
            return;
        }
        System.out.print("Route: ");
        ArrayList<Integer> stops = result.getStopNumbers();
        for (int i = 0; i < stops.size(); i++) {
            if (i > 0) System.out.print(" -> ");
            Stop stop = graph.getStop(stops.get(i));
            System.out.print(stop == null ? stops.get(i) : stop.getName());
        }
        System.out.println();
        System.out.println("Buses: " + formatRoutes(result.getRouteNumbers()));
        System.out.println("Total " +
                (costType == RouteResult.CostType.TIME ? "time: " : "fare: ") +
                result.getTotalCost() +
                (costType == RouteResult.CostType.TIME ? " minutes" : " rupees"));
    }

    private static String formatRoutes(ArrayList<Integer> routes) {
        if (routes.isEmpty()) return "No buses";
        String result = "";
        for (int i = 0; i < routes.size(); i++) {
            if (i > 0) result += ", ";
            result += routes.get(i);
        }
        return result;
    }
}
