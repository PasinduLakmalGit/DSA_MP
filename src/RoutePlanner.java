import java.util.Scanner;

/** Console interface for asking the network for a minimum-time or minimum-fare route. */
public class RoutePlanner {
    private RoutePlanner() { }

    public static void run(Scanner input, Graph graph, StopHashTable stopNames) {
        System.out.println("\n========== ROUTE PLANNER ==========");
        System.out.print("Start stop (ID or name, Enter to skip): ");
        if (!input.hasNextLine()) return;
        String startText = input.nextLine().trim();
        if (startText.isEmpty()) return;
        Stop start = resolveStop(startText, graph, stopNames);
        if (start == null) {
            System.out.println("Start stop not found.");
            return;
        }

        System.out.print("Destination stop (ID or name): ");
        if (!input.hasNextLine()) return;
        Stop destination = resolveStop(input.nextLine().trim(), graph, stopNames);
        if (destination == null) {
            System.out.println("Destination stop not found.");
            return;
        }

        System.out.print("Optimize for travel time or fare? (time/fare): ");
        if (!input.hasNextLine()) return;
        String choice = input.nextLine().trim().toLowerCase();
        Dijkstra.CostMetric metric;
        if (choice.equals("time") || choice.equals("travel time")) {
            metric = Dijkstra.CostMetric.TRAVEL_TIME;
        } else if (choice.equals("fare")) {
            metric = Dijkstra.CostMetric.FARE;
        } else {
            System.out.println("Choose 'time' or 'fare'.");
            return;
        }

        Dijkstra.Result result = Dijkstra.findRoute(graph, start.getId(), destination.getId(), metric);
        if (result == null) {
            System.out.println("No open route connects those stops.");
            return;
        }

        System.out.println("\nBest route from " + start.getName() + " to " + destination.getName() + ":");
        System.out.print("Stops: ");
        for (int i = 0; i < result.getStopIds().size(); i++) {
            if (i > 0) System.out.print(" -> ");
            Stop stop = graph.getStop(result.getStopIds().get(i));
            System.out.print(stop.getName() + " (" + stop.getId() + ")");
        }
        System.out.println("\nBuses / legs:");
        for (int i = 0; i < result.getEdges().size(); i++) {
            Edge edge = result.getEdges().get(i);
            Stop from = graph.getStop(result.getStopIds().get(i));
            Stop to = graph.getStop(result.getStopIds().get(i + 1));
            System.out.println("  Bus route " + edge.getRouteNumber() + ": " + from.getName()
                    + " -> " + to.getName() + " (Road " + edge.getRoadId() + ")");
        }
        if (metric == Dijkstra.CostMetric.TRAVEL_TIME) {
            System.out.println("Total travel time: " + result.getTotalCost() + " minutes");
        } else {
            System.out.println("Total fare: Rs." + result.getTotalCost());
        }
    }

    private static Stop resolveStop(String text, Graph graph, StopHashTable stopNames) {
        try {
            Stop byId = graph.getStop(Integer.parseInt(text));
            if (byId != null) return byId;
        } catch (NumberFormatException ignored) {
            // The user entered a name; try the name index below.
        }
        return stopNames.findByName(text);
    }
}
