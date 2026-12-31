import java.util.ArrayList;
import java.util.List;

/**
 * A city or village on the map.
 *
 * The map is a flat plane, so each area is just a point (x, y).
 * An area is "affected" when it has sent at least one aid request.
 */
public class Area {
    public final int id;
    public final String name;
    public final double x;
    public final double y;

    /** Aid requests sent by this area. Empty list = the area is not affected. */
    public final List<Request> requests = new ArrayList<>();

    public Area(int id, String name, double x, double y) {
        this.id = id;
        this.name = name;
        this.x = x;
        this.y = y;
    }

    public boolean isAffected() {
        return !requests.isEmpty();
    }

    /** Straight-line (Euclidean) distance: sqrt(dx^2 + dy^2). Drones fly in straight lines. */
    public double distanceTo(Area other) {
        double dx = x - other.x;
        double dy = y - other.y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    @Override
    public String toString() {
        return name;
    }
}
