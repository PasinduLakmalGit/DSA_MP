
public class Road {
    public static void main(String[] args) {
        // my registration number is 622515557
        int R = 622515557 % 10;   // R = 7

        // Iterate through the loaded roads and check their status based on the last digit of roadId
        for (String[] road : DataLoader.getRoads()) {
            String roadId = road[0].trim();
            String roadName = road[1].trim();
            String roadType = road[2].trim();

            // Convert roadId to integer and get the last digit
            int roadId_int = Integer.parseInt(roadId);
            int roadId_last_digit = roadId_int % 10;
            if (R == roadId_last_digit) {
                System.out.println("This Road is Closed: " + roadId);
                System.out.println("Road Name: " + roadName);
                System.out.println("Road Type: " + roadType);
                System.out.println("-------------------------");
            } 
            else {
                System.out.println("This Road is Open: " + roadId);
                System.out.println("Road Name: " + roadName);
                System.out.println("Road Type: " + roadType);
                System.out.println("-------------------------");
            }
        }
    }
}