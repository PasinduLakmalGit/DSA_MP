public class Stop {
    private final int number;
    private final String name;
    private final String district;

    public Stop(int number, String name, String district) {
        this.number = number;
        this.name = name;
        this.district = district;
    }

    public int getNumber() { return number; }
    public String getName() { return name; }
    public String getDistrict() { return district; }

    public String toString() {
        return number + " - " + name + " (" + district + ")";
    }
}
