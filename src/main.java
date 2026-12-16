import java.io.*;

public class main {

    public static void main(String[] args) {

        String file = "/home/pasindu/Desktop/DSA_MP/stops.csv";

        String line = "";

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {

            while ((line = reader.readLine()) != null) {

                String[] row = line.split(",");

                for (String index : row) {
                    System.out.printf("%-10s", index);
                }

                System.out.println();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}