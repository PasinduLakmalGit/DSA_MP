import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class DataLoader {

    public void loadFile(String filePath) {
        try {
            File file = new File(filePath);
            try (Scanner scanner = new Scanner(file)) {
                while (scanner.hasNextLine()) {
                    String line = scanner.nextLine();
                    // Process the line as needed
                    System.out.println(line);
                }
            }
        } catch (FileNotFoundException e) {
            System.err.println("File not found: " + filePath);
        }
    }
}
