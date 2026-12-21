// Provides the File class used to open roads.csv.
import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;

// Represents one weighted graph containing all bus stops and roads.
public class Graph {
    // A private inner class represents one road edge in the adjacency list.
    private static class Edge {
        // The stop at the other end of this road.
        int toStop;
        // The bus route number that operates on this road.
        int routeNumber;
        // The travel time for this road in minutes.
        int travelTime;
        // The fare for this road in rupees.
        int fare;

        // Creates an Edge and stores all information from one roads.csv row.
        Edge(int toStop, int routeNumber, int travelTime, int fare) {  
            this.toStop = toStop; // Store the destination stop.
            this.routeNumber = routeNumber; // Store the route number.
            this.travelTime = travelTime; // Store the (possibly adjusted) travel time.       
            this.fare = fare; // Store the fare.
        }
    }

    // Each array position represents a stop ID and contains its outgoing road edges.
    private final ArrayList<Edge>[] adjacencyList;

    // The array uses a generic type, so this annotation suppresses the cast warning.
    @SuppressWarnings("unchecked")
    // Creates a graph that can store stops from 1 through stopCount.
    public Graph(int stopCount) {
        // Allocate stopCount + 1 positions so stop ID 1 does not need index adjustment.
        adjacencyList = new ArrayList[stopCount + 1];
        // Start all stop positions with an empty list of roads.
        for (int i = 1; i <= stopCount; i++) {
            adjacencyList[i] = new ArrayList<>();
        }
    }

    // Adds or resets one stop in the graph.
    public void addVertex(int vertex) {
        // Only accept stop IDs that have a valid array position.
        if (vertex >= 1 && vertex < adjacencyList.length) {
            // Give the selected stop an empty adjacency list.
            adjacencyList[vertex] = new ArrayList<>();
        }
    }

    // Adds a road as two edges because the project specifies a two-way network.
    public void addRoad(int stopA, int stopB, int routeNumber,
                        int travelTime, int fare) {
        // Add an edge from stopA to stopB.
        adjacencyList[stopA].add(new Edge(stopB, routeNumber, travelTime, fare));
        // Add the reverse edge from stopB to stopA.
        adjacencyList[stopB].add(new Edge(stopA, routeNumber, travelTime, fare));
    }

    // Removes a stop and every road connected directly to it.
    public void removeVertex(int vertex) {
        // Do nothing if the stop ID is outside the valid range.
        if (vertex < 1 || vertex >= adjacencyList.length) {
            return;
        }

        // Remove all roads that start from this stop.
        adjacencyList[vertex].clear();
        // Search every remaining stop for roads leading to the removed stop.
        for (int stop = 1; stop < adjacencyList.length; stop++) {
            // Move backwards so removing entries does not skip an edge.
            for (int i = adjacencyList[stop].size() - 1; i >= 0; i--) {
                // If this edge points to the removed stop, delete it.
                if (adjacencyList[stop].get(i).toStop == vertex) {
                    adjacencyList[stop].remove(i);
                }
            }
        }
    }

    // Prints the graph as a readable weighted adjacency list.
    public void printGraph() {
        // Visit every stop ID in numerical order.
        for (int vertex = 1; vertex < adjacencyList.length; vertex++) {
            // Print the current stop and the start of its road list.
            System.out.print(vertex + " ->");
            // Visit every road connected to this stop.
            for (int i = 0; i < adjacencyList[vertex].size(); i++) {
                // Obtain the edge stored at this position.
                Edge edge = adjacencyList[vertex].get(i);
                // Print its destination, route, travel time, and fare.
                System.out.print(" " + edge.toStop
                        + "(route " + edge.routeNumber
                        + ", " + edge.travelTime + " min"
                        + ", Rs " + edge.fare + ")");
                // Add a comma between different edges.
                if (i < adjacencyList[vertex].size() - 1) {
                    System.out.print(", ");
                }
            }
            // Move to the next line after printing this stop.
            System.out.println();
        }
    }

    // Opens roads.csv and applies closed-road and congestion rules for R.
    public void loadRoads(String fileName, int r) throws FileNotFoundException {
        // Closed roads end in the same digit as R.
        int lastDigit = r % 10;
        // Congested roads are divisible by (R mod 4) + 3.
        int congestionDivisor = (r % 4) + 3;
        // Congested roads gain ((R mod 5) + 1) * 5 travel minutes.
        int congestionExtraMinutes = ((r % 5) + 1) * 5;

        // Open the file and automatically close it when reading finishes.
        try (Scanner roads = new Scanner(new File(fileName))) {
            // Check whether a first line exists.
            if (roads.hasNextLine()) {
                // Skip the road CSV header row.
                roads.nextLine();
            }

            // Read every remaining line, which represents one road.
            while (roads.hasNextLine()) {
                // Separate each comma-delimited value into a column array.
                String[] columns = roads.nextLine().split(",");
                // Ignore malformed rows that do not contain all six fields.
                if (columns.length < 6) {
                    continue;
                }

                // Convert and trim road_id.
                int roadId = Integer.parseInt(columns[0].trim());
                // Convert and trim the first stop ID.
                int stopA = Integer.parseInt(columns[1].trim());
                // Convert and trim the second stop ID.
                int stopB = Integer.parseInt(columns[2].trim());
                // Convert and trim the bus route number.
                int routeNumber = Integer.parseInt(columns[3].trim());
                // Convert and trim the original travel time.
                int travelTime = Integer.parseInt(columns[4].trim());
                // Convert and trim the road fare.
                int fare = Integer.parseInt(columns[5].trim());

                // Check whether the road ID ends with R's last digit.
                if (roadId % 10 == lastDigit) {
                    // Report the closed road without adding it to the graph.
                    System.out.println("Road " + roadId + " is CLOSED");
                    continue;
                }

                // Start with the original travel time before congestion changes.
                int adjustedTime = travelTime;
                // A road is congested if its ID is divisible by congestionDivisor.
                if (roadId % congestionDivisor == 0) {
                    // Increase the travel time for the congested road.
                    adjustedTime += congestionExtraMinutes;
                    // Display the original and adjusted travel times.
                    System.out.println("Road " + roadId + " is CONGESTED"
                            + ": " + travelTime + " -> " + adjustedTime + " minutes");
                }

                // Add this available road to both directions of the graph.
                addRoad(stopA, stopB, routeNumber, adjustedTime, fare);
            }
        }
    }

    // Program entry point: loads the network and prints its initial state.
    public static void main(String[] args) {
        // This value is the student's R value, based on the last two registration digits.
        int r = 57;
        // Calculate the required home stop using (R mod 50) + 1.
        int homeStop = (r % 50) + 1;
        // Create a graph containing all 50 possible stops.
        Graph graph = new Graph(50);

        // Attempt to load the road file and produce the output.
        try {
            // Apply closed-road and congestion rules while loading roads.csv.
            graph.loadRoads("roads.csv", r);
            // Print the calculated home stop.
            System.out.println("\nHome stop: " + homeStop);
            // Print every stop and its weighted road connections.
            graph.printGraph();
        } catch (FileNotFoundException error) {
            // Explain which file could not be opened.
            System.out.println("Could not load roads.csv: " + error.getMessage());
        }
    }
}
