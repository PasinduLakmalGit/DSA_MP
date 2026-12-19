import java.io.*;
import java.util.Scanner;

public class read_data {
    public static void main(String[] args) {

        String bus_stops_file = "/home/pasindu/Desktop/DSA_MP/stops.csv";
        String roads_file = "/home/pasindu/Desktop/DSA_MP/roads.csv";

        // Read bus stops
        try (Scanner bus_stops = new Scanner(new File(bus_stops_file))) {

            //System.out.println("========== BUS STOPS ==========");
            while (bus_stops.hasNextLine()) {

                String line = bus_stops.nextLine();
                String[] data = line.split(",");

                for (String value : data) {
                    //System.out.print(value.trim() + " ");
                }
            }

        } catch (IOException e) {
            System.err.println("File error: " + e.getMessage());
        }

        // Read roads
        // finding the close roads my rigisraion number is 622515557, last two digits are 57
        
        try (Scanner bus_routs = new Scanner(new File(roads_file))) {
            System.out.println("\n========== ROAD STATUS ==========");

                // Skip header
            if (bus_routs.hasNextLine()) {
                bus_routs.nextLine();
            }

            while (bus_routs.hasNextLine()) {

                String line = bus_routs.nextLine();
                String[] route_data = line.split(",");
                String road_id = route_data[0].trim();

                for (String value : route_data) {

                    // R is 57
                    int last_digt = 57 % 10;
                    int last_digit_raod_id = Integer.parseInt(road_id) % 10; // Get last digit of road ID

                   if (last_digit_raod_id == last_digt) {
                       System.out.println(road_id + "this road is clodes");
                   }
                }
            }
        } catch (IOException e) {
            System.err.println("File error: " + e.getMessage());
        }
    }
}