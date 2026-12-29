import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DataLoader {
    private static final List<String[]> roads = new ArrayList<>();
    private static final List<String[]> stops = new ArrayList<>();

    public static void loadRoads(String filePath) throws IOException {
        roads.clear(); // Avoid duplicating rows if the loader is called again.
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            reader.readLine(); // skip header

            String line;
            while ((line = reader.readLine()) != null) {
                roads.add(line.split(",", -1));
            }
        }
    }

    public static void loadStops(String filePath) throws IOException {
        stops.clear(); // Avoid duplicating rows if the loader is called again.
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            reader.readLine(); // skip header

            String line;
            while ((line = reader.readLine()) != null) {
                stops.add(line.split(",", -1));
            }
        }
    }

    public static List<String[]> getRoads() {
        return Collections.unmodifiableList(roads);
    }

    public static List<String[]> getStops() {
        return Collections.unmodifiableList(stops);
    }
}
