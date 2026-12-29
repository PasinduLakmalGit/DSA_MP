/** Road status rules derived from registration number 622515557. */
public class Road {
    public static final int REGISTRATION_NUMBER = 622515557;
    public static final int R = REGISTRATION_NUMBER % 100;

    private Road() { }

    /** A road is closed when its last digit matches the last digit of R. */
    public static boolean isClosed(int roadId) {
        return roadId % 10 == R % 10;
    }

    /** Open roads divisible by (R % 4) + 3 are congested. */
    public static boolean isCongested(int roadId) {
        return !isClosed(roadId) && roadId % ((R % 4) + 3) == 0;
    }

    public static int getCongestionDelay() {
        return (R % 5 + 1) * 5;
    }
}
