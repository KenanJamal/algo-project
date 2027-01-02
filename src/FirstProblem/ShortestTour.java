package FirstProblem;

import java.util.*;

class ShortestTour {
    private final Area start;
    private final List<Area> affected;

    ShortestTour(Area start, List<Area> affected) { this.start = start; this.affected = affected; }

    // Greedy Nearest Neighbor O(M^2), M = number of affected areas (not always optimal)
    // We can also use dp bitmask for an accurate answer but its not clear whether we can use bitmasks or not
    List<Area> solve() {
        boolean[] visited = new boolean[affected.size()];
        List<Area> tour = new ArrayList<>();
        tour.add(start);
        Area current = start;

        for (int count = 0; count < affected.size(); count++) {
            // find the closest area we haven't visited
            int nearest = -1;
            for (int j = 0; j < affected.size(); j++) {
                if (visited[j]) continue;
                if (nearest == -1 || current.distanceTo(affected.get(j)) < current.distanceTo(affected.get(nearest)))
                    nearest = j;
            }

            // fly there
            visited[nearest] = true;
            current = affected.get(nearest);
            tour.add(current);
        }
        return tour;
    }

    static double length(List<Area> tour) {
        double total = 0;
        for (int i = 1; i < tour.size(); i++) total += tour.get(i - 1).distanceTo(tour.get(i));
        return total;
    }
}