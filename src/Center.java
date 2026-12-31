import java.util.ArrayList;
import java.util.List;

/**
 * A relief (aid) center. It is built inside one of the areas (its "location"),
 * owns a limited stock of each resource, and serves a fixed group of nearby areas.
 */
public class Center {
    public final String name;
    public final Area location;

    /** Starting stock, indexed by Resource.ordinal(). Never changes. */
    public final int[] stock;

    /** What is left after giving out resources. Starts as a copy of stock. */
    public final int[] remaining;

    /** The areas this center is responsible for (filled by CenterPlacement.assignAreas). */
    public final List<Area> servedAreas = new ArrayList<>();

    public Center(Area location, int[] stock) {
        this.name = "Center@" + location.name;
        this.location = location;
        this.stock = stock.clone();
        this.remaining = stock.clone();
    }

    public double distanceTo(Area a) {
        return location.distanceTo(a);
    }

    /** All requests coming from the areas this center serves. */
    public List<Request> requestsOfMyAreas() {
        List<Request> list = new ArrayList<>();
        for (Area a : servedAreas) list.addAll(a.requests);
        return list;
    }

    /** Only the areas that actually asked for help. */
    public List<Area> affectedAreas() {
        List<Area> list = new ArrayList<>();
        for (Area a : servedAreas) if (a.isAffected()) list.add(a);
        return list;
    }

    @Override
    public String toString() {
        return name;
    }
}
