import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * PROBLEM 1 - PART 2: Shortest delivery tour.
 *
 * A drone leaves the center, visits EVERY affected area of that center exactly once,
 * and comes back to the center. Find the shortest such tour.
 *
 * This is the famous Travelling Salesman Problem (TSP). It is NP-hard:
 * no one knows a polynomial algorithm for it. We give two exact solutions:
 *
 *   1) Brute Force           - try every order of the areas.            O(m! * m)
 *   2) Dynamic Programming   - remember the best path for every subset. O(2^m * m^2)
 *
 * (m = number of areas to visit). Both always give the SAME, optimal length.
 */
public class RoutePlanner {

    /** Result: the order of visiting and the total length (center -> ... -> center). */
    public static class Route {
        public final List<Area> order;
        public final double length;

        Route(List<Area> order, double length) {
            this.order = order;
            this.length = length;
        }
    }

    /**
     * Distance table. Point 0 is the center, points 1..m are the stops.
     * Computed once so the algorithms just look values up: O(m^2).
     */
    private static double[][] distanceTable(Center center, List<Area> stops) {
        List<Area> points = new ArrayList<>();
        points.add(center.location);
        points.addAll(stops);
        int size = points.size();
        double[][] d = new double[size][size];
        for (int i = 0; i < size; i++)
            for (int j = 0; j < size; j++)
                d[i][j] = points.get(i).distanceTo(points.get(j));
        return d;
    }

    // =====================================================================
    // 1) BRUTE FORCE: try all m! orders
    // =====================================================================

    /**
     * T(m) = m! orders * m additions each   =>   O(m! * m)
     * Feasible only for small m (m = 10 is already 3.6 million orders).
     */
    public static Route bruteForce(Center center, List<Area> stops) {
        int m = stops.size();
        double[][] d = distanceTable(center, stops);

        int[] order = new int[m];                 // current order of stops (values 1..m)
        for (int i = 0; i < m; i++) order[i] = i + 1;

        int[] bestOrder = order.clone();
        double[] bestLength = {Double.MAX_VALUE};
        permute(order, 0, d, bestOrder, bestLength);

        return buildRoute(stops, bestOrder, m == 0 ? 0 : bestLength[0]);
    }

    /**
     * Classic permutation generator by swapping:
     * put every remaining stop in position 'pos', then permute the rest.
     */
    private static void permute(int[] order, int pos, double[][] d, int[] bestOrder, double[] bestLength) {
        if (pos == order.length) {                       // a complete order: measure it
            double len = tourLength(order, d);
            if (len < bestLength[0]) {
                bestLength[0] = len;
                System.arraycopy(order, 0, bestOrder, 0, order.length);
            }
            return;
        }
        for (int i = pos; i < order.length; i++) {
            swap(order, pos, i);
            permute(order, pos + 1, d, bestOrder, bestLength);
            swap(order, pos, i);                         // undo
        }
    }

    /** center -> order[0] -> order[1] -> ... -> order[m-1] -> center */
    private static double tourLength(int[] order, double[][] d) {
        if (order.length == 0) return 0;
        double len = d[0][order[0]];
        for (int i = 0; i + 1 < order.length; i++) len += d[order[i]][order[i + 1]];
        len += d[order[order.length - 1]][0];
        return len;
    }

    private static void swap(int[] a, int i, int j) {
        int t = a[i]; a[i] = a[j]; a[j] = t;
    }

    // =====================================================================
    // 2) DYNAMIC PROGRAMMING (Held-Karp)
    // =====================================================================

    /**
     * Key observation: the best way to finish the tour depends only on
     *   (a) WHICH stops we already visited (not the order), and
     *   (b) WHERE we are standing now.
     * So we store, for every pair (visited set, current stop), the shortest path length.
     *
     * The visited set is stored as a bitmask: bit j = 1 means "stop j is visited".
     *   e.g. m = 4, mask = 0101 (binary) = stops 0 and 2 are visited.
     *
     *   best[mask][j] = shortest path that starts at the center, visits exactly the
     *                   stops in 'mask', and ends at stop j.
     *
     *   Start : best[{j}][j] = dist(center, j)
     *   Step  : best[mask + {next}][next] = min over j in mask of  best[mask][j] + dist(j, next)
     *   Answer: min over j of  best[all][j] + dist(j, center)
     *
     * Table size 2^m * m, each cell tries m moves  =>  T(m) = 2^m * m^2  =>  O(2^m * m^2)
     * Still exponential, but much smaller than m!  (m = 15: 7 million vs 1.3 trillion)
     */
    public static Route dynamicProgramming(Center center, List<Area> stops) {
        int m = stops.size();
        if (m == 0) return new Route(new ArrayList<Area>(), 0);

        double[][] d = distanceTable(center, stops);   // stop j is point j+1 in this table
        int all = (1 << m) - 1;                         // mask with all m bits set
        double[][] best = new double[1 << m][m];
        int[][] cameFrom = new int[1 << m][m];          // to rebuild the route at the end
        for (double[] row : best) Arrays.fill(row, Double.MAX_VALUE);

        for (int j = 0; j < m; j++) {
            best[1 << j][j] = d[0][j + 1];
            cameFrom[1 << j][j] = -1;                   // came straight from the center
        }

        for (int mask = 1; mask <= all; mask++) {
            for (int j = 0; j < m; j++) {
                if ((mask & (1 << j)) == 0) continue;           // j is not in this set
                if (best[mask][j] == Double.MAX_VALUE) continue;
                for (int next = 0; next < m; next++) {
                    if ((mask & (1 << next)) != 0) continue;    // already visited
                    int newMask = mask | (1 << next);
                    double candidate = best[mask][j] + d[j + 1][next + 1];
                    if (candidate < best[newMask][next]) {
                        best[newMask][next] = candidate;
                        cameFrom[newMask][next] = j;
                    }
                }
            }
        }

        // Close the tour: come back to the center from the best last stop.
        int last = 0;
        double bestLength = Double.MAX_VALUE;
        for (int j = 0; j < m; j++) {
            double len = best[all][j] + d[j + 1][0];
            if (len < bestLength) {
                bestLength = len;
                last = j;
            }
        }

        // Walk backwards through cameFrom to recover the order.
        int[] order = new int[m];
        int mask = all, cur = last;
        for (int pos = m - 1; pos >= 0; pos--) {
            order[pos] = cur + 1;
            int prev = cameFrom[mask][cur];
            mask &= ~(1 << cur);                        // remove cur from the set
            cur = prev;
        }
        return buildRoute(stops, order, bestLength);
    }

    private static Route buildRoute(List<Area> stops, int[] order, double length) {
        List<Area> list = new ArrayList<>();
        for (int idx : order) list.add(stops.get(idx - 1));
        return new Route(list, length);
    }
}
