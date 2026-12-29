import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        try {
            DataLoader.loadRoads("data/roads.csv");
            DataLoader.loadStops("data/stops.csv");
            System.out.println("Data loaded successfully.");
        } catch (IOException e) {
            System.err.println("Error loading data: " + e.getMessage());
        }
    }
}