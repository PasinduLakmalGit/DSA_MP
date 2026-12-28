public class Main {
    public static void main(String[] args) {
        DataLoader dataLoader = new DataLoader();
        dataLoader.loadFile("data/roads.csv");
        dataLoader.loadFile("data/stops.csv");
        
        System.out.println("Data loading completed.");
    }
}