package FirstProblem;

import java.util.*;

class ShortestTour {
    private final Area start;
    private final List<Area> affected;

    ShortestTour(Area start, List<Area> affected) { this.start = start; this.affected = affected; }

    // Dynamic Programming O(M^2 * 2^M), M = number of affected areas
    List<Area> solve() {
        int m = affected.size();
        if (m == 0) return List.of(start, start);

        // dp[mask][j]: shortest path from start, visiting the areas in mask, ending at j
        double[][] dp = new double[1 << m][m];
        int[][] parent = new int[1 << m][m]; // the area visited before j
        for (double[] row : dp) Arrays.fill(row, Double.POSITIVE_INFINITY);

        for (int j = 0; j < m; j++) dp[1 << j][j] = start.distanceTo(affected.get(j));

        for (int mask = 1; mask < (1 << m); mask++) {
            for (int j = 0; j < m; j++) {
                if ((mask & (1 << j)) == 0) continue; // j must be in mask
                for (int next = 0; next < m; next++) {
                    if ((mask & (1 << next)) != 0) continue; // already visited

                    int bigger = mask | (1 << next);

                    double d = dp[mask][j] + affected.get(j).distanceTo(affected.get(next));
                    if (d < dp[bigger][next]) {
                        dp[bigger][next] = d;
                        parent[bigger][next] = j;
                    }
                }
            }
        }

        // pick the last area, counting the way back
        int full = (1 << m) - 1, last = 0;
        for (int j = 1; j < m; j++)
            if (dp[full][j] < dp[full][last]) last = j;

        // walk the parents backwards to rebuild the tour
        List<Area> tour = new ArrayList<>();
        for (int mask = full; mask != 0; ) {
            tour.add(affected.get(last));
            int previous = parent[mask][last];
            mask ^= 1 << last;
            last = previous;
        }
        tour.add(start);

        Collections.reverse(tour);
        return tour;
    }

    static double length(List<Area> tour) {
        double total = 0;
        for (int i = 1; i < tour.size(); i++) total += tour.get(i - 1).distanceTo(tour.get(i));
        return total;
    }
}