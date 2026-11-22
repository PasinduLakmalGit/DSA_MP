import java.util.ArrayList;

public class Graph {
    public static class Edge {
        public final int to;
        public final int routeNumber;
        public final int travelTime;
        public final int fare;

        public Edge(int to, int routeNumber, int travelTime, int fare) {
            this.to = to;
            this.routeNumber = routeNumber;
            this.travelTime = travelTime;
            this.fare = fare;
        }
    }

    private final ArrayList<Stop> stops = new ArrayList<Stop>();
    private final ArrayList<ArrayList<Edge>> adjacency =
            new ArrayList<ArrayList<Edge>>();
    private final ArrayList<Road> roads = new ArrayList<Road>();
    private final int[] stopIndex = new int[51];

    public void addStop(Stop stop) {
        while (adjacency.size() <= stop.getNumber()) {
            adjacency.add(new ArrayList<Edge>());
        }
        while (stops.size() <= stop.getNumber()) {
            stops.add(null);
        }
        stops.set(stop.getNumber(), stop);
        stopIndex[stop.getNumber()] = stop.getNumber();
    }

    public void addTwoWayRoad(Road road) {
        if (road.isClosed()) {
            roads.add(road);
            return;
        }
        adjacency.get(road.getFromStop()).add(new Edge(
                road.getToStop(), road.getRouteNumber(),
                road.getChangedTravelTime(), road.getFare()));
        adjacency.get(road.getToStop()).add(new Edge(
                road.getFromStop(), road.getRouteNumber(),
                road.getChangedTravelTime(), road.getFare()));
        roads.add(road);
    }

    public ArrayList<Stop> getStops() { return stops; }
    public ArrayList<Road> getRoads() { return roads; }
    public ArrayList<Edge> getAdjacency(int stopNumber) {
        if (stopNumber < 0 || stopNumber >= adjacency.size()) {
            return new ArrayList<Edge>();
        }
        return adjacency.get(stopNumber);
    }
    public Stop getStop(int number) {
        if (number < 0 || number >= stops.size()) return null;
        return stops.get(number);
    }
    public int size() {
        int count = 0;
        for (Stop stop : stops) if (stop != null) count++;
        return count;
    }
}
