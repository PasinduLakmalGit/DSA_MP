import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

public class NetworkLoader {
    private final int r;
    private final ArrayList<Road> closedRoads = new ArrayList<Road>();
    private final ArrayList<Road> congestedRoads = new ArrayList<Road>();

    public NetworkLoader(int r) { this.r = r; }

    public Graph load(String stopsFile, String roadsFile) throws IOException {
        Graph graph = new Graph();
        StopHashTable hashTable = new StopHashTable(64);
        BufferedReader stopsReader = new BufferedReader(new FileReader(stopsFile));
        String line;
        boolean first = true;
        while ((line = stopsReader.readLine()) != null) {
            line = line.trim();
            if (line.length() == 0) continue;
            String[] values = splitCsv(line);
            if (first && !isInteger(values[0])) {
                first = false;
                continue;
            }
            first = false;
            if (values.length < 3) continue;
            Stop stop = new Stop(Integer.parseInt(values[0].trim()),
                    values[1].trim(), values[2].trim());
            graph.addStop(stop);
            hashTable.put(stop);
        }
        stopsReader.close();

        BufferedReader roadsReader = new BufferedReader(new FileReader(roadsFile));
        first = true;
        while ((line = roadsReader.readLine()) != null) {
            line = line.trim();
            if (line.length() == 0) continue;
            String[] values = splitCsv(line);
            if (first && values.length > 0 && !isInteger(values[0])) {
                first = false;
                continue;
            }
            first = false;
            if (values.length < 6) continue;
            Road road = new Road(
                    Integer.parseInt(values[0].trim()),
                    Integer.parseInt(values[1].trim()),
                    Integer.parseInt(values[2].trim()),
                    Integer.parseInt(values[3].trim()),
                    Integer.parseInt(values[4].trim()),
                    Integer.parseInt(values[5].trim()));
            if (road.getId() % 10 == r % 10) {
                road.setClosed(true);
                closedRoads.add(road);
            } else {
                int divisor = (r % 4) + 3;
                if (road.getId() % divisor == 0) {
                    int extra = (r % 5 + 1) * 5;
                    road.setChangedTravelTime(road.getTravelTime() + extra);
                    congestedRoads.add(road);
                }
            }
            graph.addTwoWayRoad(road);
        }
        roadsReader.close();
        return graph;
    }

    public int getHomeStop() { return (r % 50) + 1; }
    public ArrayList<Road> getClosedRoads() { return closedRoads; }
    public ArrayList<Road> getCongestedRoads() { return congestedRoads; }
    public int getR() { return r; }

    private boolean isInteger(String text) {
        try {
            Integer.parseInt(text.trim());
            return true;
        } catch (NumberFormatException exception) {
            return false;
        }
    }

    private String[] splitCsv(String line) {
        return line.split(",", -1);
    }
}
