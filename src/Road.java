public class Road {
    private final int id;
    private final int fromStop;
    private final int toStop;
    private final int routeNumber;
    private final int travelTime;
    private final int fare;
    private boolean closed;
    private int changedTravelTime;

    public Road(int id, int fromStop, int toStop, int routeNumber,
                int travelTime, int fare) {
        this.id = id;
        this.fromStop = fromStop;
        this.toStop = toStop;
        this.routeNumber = routeNumber;
        this.travelTime = travelTime;
        this.fare = fare;
        this.changedTravelTime = travelTime;
    }

    public int getId() { return id; }
    public int getFromStop() { return fromStop; }
    public int getToStop() { return toStop; }
    public int getRouteNumber() { return routeNumber; }
    public int getTravelTime() { return travelTime; }
    public int getChangedTravelTime() { return changedTravelTime; }
    public int getFare() { return fare; }
    public boolean isClosed() { return closed; }
    public void setClosed(boolean closed) { this.closed = closed; }
    public void setChangedTravelTime(int changedTravelTime) {
        this.changedTravelTime = changedTravelTime;
    }
}
