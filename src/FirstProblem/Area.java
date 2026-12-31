package FirstProblem;

public class Area {
    final String name;
    final double x, y;
    Area(String name, double x, double y) { this.name = name; this.x = x; this.y = y; }
    double distanceTo(Area o) { return Math.hypot(x - o.x, y - o.y); }
}
