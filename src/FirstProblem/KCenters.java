package FirstProblem;

import java.util.*;

// Everything for the first problem
public class KCenters {

    private final List<Area> areas;
    private final int k;

    public KCenters(List<Area> areas, int k) { this.areas = areas; this.k = k; }

    private List<Area> best;
    private double bestRadius;

    // Bruteforce O(C(N, K)*N*K)
    List<Area> bruteForce() {
        best = null;
        bestRadius = Double.POSITIVE_INFINITY;
        choose(0, new ArrayList<>());
        return best;
    }

    private void choose(int i, List<Area> chosen) {
        if (chosen.size() == k) {
            double r = radius(areas, chosen);
            if (r < bestRadius) { bestRadius = r; best = new ArrayList<>(chosen); }
            return;
        }

        // No way to pick k areas
        if (areas.size() - i < k - chosen.size()) return;

        chosen.add(areas.get(i)); // Take
        choose(i + 1, chosen);
        chosen.remove(chosen.size() - 1);

        choose(i + 1, chosen); // Skip
    }

    private double[] nearest;
    private int far;
    // Decrease and Conquer O(N*K)
    List<Area> decreaseAndConquer() {
        nearest = new double[areas.size()];
        Arrays.fill(nearest, Double.POSITIVE_INFINITY);
        return placeCenters(k);
    }


    private List<Area> placeCenters(int k) {
        List<Area> centers = k == 1 ? new ArrayList<>() : placeCenters(k - 1);

        // Greedily pick the furthest served area and try to serve it
        Area c = areas.get(k == 1 ? 0 : far);
        centers.add(c);

        // Update the distances and find the next furthest area
        far = 0;
        for (int i = 0; i < areas.size(); i++) {
            nearest[i] = Math.min(nearest[i], areas.get(i).distanceTo(c));
            if (nearest[i] > nearest[far]) far = i;
        }
        return centers;
    }

    // Divide and Conquer O(N.logN.logK + (N^2)/K)
    List<Area> divideAndConquer() {
        return divide(areas, k);
    }

    private List<Area> divide(List<Area> part, int k) {
        List<Area> centers = new ArrayList<>();
        if (k == 1) {
            centers.add(bestSingle(part));
            return centers;
        }

        // Check which axis to split on
        // Splitting on X only -> bad when area locations mostly vary by Y and vice versa
        double spreadX = spread(part.stream().map(p -> p.x).toList()),
                spreadY = spread(part.stream().map(p -> p.y).toList());

        List<Area> sorted = new ArrayList<>(part);
        sorted.sort(Comparator.comparingDouble((Area a) -> spreadX >= spreadY ? a.x : a.y)); // cut the longer side

        // Recurse and Merge
        int mid = sorted.size() / 2;
        centers.addAll(divide(sorted.subList(0, mid), k / 2));
        centers.addAll(divide(sorted.subList(mid, sorted.size()), k - k / 2));

        return centers;
    }

    private double spread(List<Double> values) {
        return Collections.max(values) - Collections.min(values);
    }

    // Try every area as the only center of this part
    private Area bestSingle(List<Area> part) {
        Area single = null;
        double singleRadius = Double.POSITIVE_INFINITY;
        for (Area c : part) {
            double r = radius(part, List.of(c));
            if (r < singleRadius) { singleRadius = r; single = c; }
        }
        return single;
    }

    // -> Closest center to a
    static Area closest(Area a, List<Area> centers) {
        Area c0 = centers.get(0);
        for (Area c : centers)
            if (a.distanceTo(c) < a.distanceTo(c0)) c0 = c;
        return c0;
    }

    // -> Worst distance of an area to its closest center
    static double radius(List<Area> part, List<Area> centers) {
        double worst = 0;
        for (Area a : part) worst = Math.max(worst, a.distanceTo(closest(a, centers)));
        return worst;
    }

    // Assign each area to its closest center
    static List<Center> assign(List<Area> part, List<Area> locations) {
        Map<Area, Center> byLocation = new HashMap<>();
        for (Area l : locations) byLocation.put(l, new Center(l));
        for (Area a : part) byLocation.get(closest(a, locations)).served.add(a);
        return new ArrayList<>(byLocation.values());
    }
}