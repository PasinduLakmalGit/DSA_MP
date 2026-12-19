import java.io.*;
import java.util.Scanner;

public class read_data {
    public static void main(String[] args) {

        String bus_stops_file = "/home/pasindu/Desktop/DSA_MP/stops.csv";
        String roads_file = "/home/pasindu/Desktop/DSA_MP/roads.csv";

        // Read bus stops
        try (Scanner bus_stops = new Scanner(new File(bus_stops_file))) {

            while (bus_stops.hasNextLine()) {

                String line = bus_stops.nextLine();
                String[] data = line.split(" ");

                for (String value : data) {
                    System.out.println(value);
                }
            }

        } catch (IOException e) {
            System.err.println("File error: " + e.getMessage());
        }

        // Read roads
        try (Scanner bus_routs = new Scanner(new File(roads_file))) {

            while (bus_routs.hasNextLine()) {

                String line = bus_routs.nextLine();
                String[] route_data = line.split(" ");

                for (String value : route_data) {
                    System.out.println(value);
                }
            }
        } catch (IOException e) {
            System.err.println("File error: " + e.getMessage());
        }
    }
}