import java.io.*;
import java.util.Scanner;

public class read_data {
    public static void main(String[] args) {

        String bus_stops_file = "/home/pasindu/Desktop/DSA_MP/stops.csv";
        String roads_file = "/home/pasindu/Desktop/DSA_MP/roads.csv";
        int R = 57; // my rigisraion number is 622515557, last two digits are 57

        // Read bus stops
        try (Scanner bus_stops = new Scanner(new File(bus_stops_file))) {

            System.out.println("========== BUS STOPS ==========");

            // Skip CSV header
            if (bus_stops.hasNextLine()) {
                bus_stops.nextLine();
            }

            // Home stop logic
            int home_stop = (R % 50) + 1;

            boolean home_found = false;

            while (bus_stops.hasNextLine()) {

                String line = bus_stops.nextLine();
                String[] data = line.split(",");

                // Read only stop_id
                int stop_id = Integer.parseInt(data[0].trim());

                System.out.println(line);

                // Check home stop
                if (stop_id == home_stop) {
                    System.out.println("\nYour home stop is: " + stop_id
                            + " - " + data[1].trim());

                    home_found = true;
                }
            }

            if (!home_found) {
                System.out.println("Home stop not found!");
            }

        } catch (IOException e) {
            System.err.println("File error: " + e.getMessage());
        }

        // Read roads
        // finding the close roads 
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

                    int last_digt = R % 10;
                    int last_digit_raod_id = Integer.parseInt(road_id) % 10; // Get last digit of road ID

                   if (last_digit_raod_id == last_digt) {
                       System.out.println(road_id + " this road is Closed");
                   }
                }

                ///////////// Congested roads///////////////
                ///////////////////////////////////////////

                // Calculate congestion rules
                int divisor = (R % 4) + 3;
                int extraMinutes = ((R % 5) + 1) * 5;
                int int_road_id = Integer.parseInt(road_id);

                if (int_road_id % divisor == 0) {
                    System.out.println("Road " + road_id + " - CONGESTED (+" + extraMinutes + " minutes)");                  
                }

                else{
                    System.out.println("Road " + int_road_id + " - NORMAL");
                }

            }
        } catch (IOException e) {
            System.err.println("File error: " + e.getMessage());
        }
    }
}