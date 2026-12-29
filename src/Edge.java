/** One directed entry in the adjacency list (a road creates two Edge objects). */
public class Edge {
    private final int roadId;
    private final int toStop;
    private final int travelTime;
    private final int fare;
    private final int routeNumber;
    private final boolean congested;

    public Edge(int roadId, int toStop, int travelTime, int fare,
                int routeNumber, boolean congested) {
        this.roadId = roadId;
        this.toStop = toStop;
        this.travelTime = travelTime;
        this.fare = fare;
        this.routeNumber = routeNumber;
        this.congested = congested;
    }

    public int getRoadId() { return roadId; }
    public int getToStop() { return toStop; }
    public int getTravelTime() { return travelTime; }
    public int getFare() { return fare; }
    public int getRouteNumber() { return routeNumber; }
    public boolean isCongested() { return congested; }
}
