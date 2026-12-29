import java.util.Scanner;

/** Console interface for route planning and reachable-stop listings. */
public class RoutePlanner {
    private RoutePlanner() { }

    public static void run(Scanner input, Graph graph, StopHashTable stopNames) {
        System.out.println("\n========== ROUTE PLANNER ==========");
        System.out.println("1. Find the best route");
        System.out.println("2. List reachable stops by minimum cost");
        System.out.print("Choose an option (Enter to skip): ");
        if (!input.hasNextLine()) return;
        String option = input.nextLine().trim();
        if (option.isEmpty()) return;
        if (!option.equals("1") && !option.equals("2")) {
            System.out.println("Choose 1 or 2.");
            return;
        }

        System.out.print("Start stop (ID or name): ");
        if (!input.hasNextLine()) return;
        String startText = input.nextLine().trim();
        Stop start = resolveStop(startText, graph, stopNames);
        if (start == null) {
            System.out.println("Start stop not found.");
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

        if (option.equals("2")) {
            java.util.ArrayList<Dijkstra.ReachableStop> reachable =
                    Dijkstra.findReachableStops(graph, start.getId(), metric);
            MergeSort.sortReachableStops(reachable);
            System.out.println("\nStops reachable from " + start.getName() + " by minimum "
                    + (metric == Dijkstra.CostMetric.TRAVEL_TIME ? "travel time:" : "fare:"));
            for (Dijkstra.ReachableStop item : reachable) {
                Stop stop = graph.getStop(item.getStopId());
                System.out.println("  " + stop.getName() + " (" + stop.getId() + ") — "
                        + (metric == Dijkstra.CostMetric.TRAVEL_TIME
                        ? item.getTotalCost() + " minutes" : "Rs." + item.getTotalCost()));
            }
            return;
        }

        System.out.print("Destination stop (ID or name): ");
        if (!input.hasNextLine()) return;
        Stop destination = resolveStop(input.nextLine().trim(), graph, stopNames);
        if (destination == null) {
            System.out.println("Destination stop not found.");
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
