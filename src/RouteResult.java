import java.util.ArrayList;

public class RouteResult {
    public enum CostType { TIME, FARE }

    private final int totalCost;
    private final ArrayList<Integer> stopNumbers;
    private final ArrayList<Integer> routeNumbers;

    public RouteResult(int totalCost, ArrayList<Integer> stopNumbers,
                       ArrayList<Integer> routeNumbers) {
        this.totalCost = totalCost;
        this.stopNumbers = stopNumbers;
        this.routeNumbers = routeNumbers;
    }

    public int getTotalCost() { return totalCost; }
    public ArrayList<Integer> getStopNumbers() { return stopNumbers; }
    public ArrayList<Integer> getRouteNumbers() { return routeNumbers; }
}
