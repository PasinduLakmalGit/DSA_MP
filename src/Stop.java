/** A stop node in the network. Its ID is also its adjacency-list index. */
public class Stop {
    private final int id;
    private final String name;
    private final String district;

    public Stop(int id, String name, String district) {
        this.id = id;
        this.name = name;
        this.district = district;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getDistrict() { return district; }
}
