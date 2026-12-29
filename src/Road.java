
public class Road {
    public static void main(String[] args) {
        // my registration number is 622515557
        int R = 622515557 % 100;   // R = 57

        // Iterate through the loaded roads and check their status based on the last digit of roadId
        for (String[] road : DataLoader.getRoads()) {
            String roadId = road[0].trim();
            String roadTime = road[4].trim();

            // Convert roadId to integer and get the last digit
            int roadId_int = Integer.parseInt(roadId);
            int roadTime_int = Integer.parseInt(roadTime);
            int roadId_last_digit = roadId_int % 10;

            // find Congested roads
            int divisor = (R % 4) + 3; // divisible
            int Delay = (R % 5 + 1) * 5; // fomular
            int extraDelay = Delay + roadTime_int;

            if (R % 10== roadId_last_digit) {
                System.out.println("Road is Closed: " + roadId);
                System.out.println("-------------------------");
            }

            else if (roadId_int % divisor == 0) {
                System.out.println("Road is Congested: " + roadId);
                System.out.println("Updated Travel Time: " + extraDelay + " minutes");
                System.out.println("-------------------------");
            }
            
            else {
                System.out.println("Road is Open: " + roadId);
                System.out.println("-------------------------");
            } 
        }
        //Home stop
        for (String [] stops : DataLoader.getStops()) {
            String stopId = stops[0].trim();
            String stopName = stops[1].trim();
            String stopType = stops[2].trim();

            int stopId_int = Integer.parseInt(stopId);
            int Home_stop_formular = (R % 50) + 1;

            if (stopId_int == Home_stop_formular){
                System.out.println("/////////////////////////////");
                System.out.println("Home Stop ID: " + stopId);
                System.out.println("Home Stop Name: " + stopName);
                System.out.println("Home Stop Type: " + stopType);
                System.out.println("/////////////////////////////");                
            }
            
        }
    }
}