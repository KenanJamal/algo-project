package FirstProblem;

import java.util.*;

public class Center {
    final Area location;
    final List<Area> served = new ArrayList<>();
    Resources stock = new Resources(0, 0, 0, 0);
    Center(Area location) { this.location = location; }
}