import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * PROBLEM 1 - PART 1: Where should we build the k relief centers?
 *
 * Goal ("fast service"): every area should be close to some center.
 * We measure a placement by its WORST area:
 *
 *     cost = the largest distance from any area to its nearest center
 *
 * Smaller cost = even the unluckiest village gets help quickly.
 * Centers are built inside existing areas (cities/villages).
 *
 * Two design techniques are used (the assignment asks for two):
 *   1) Brute Force       - try every possible group of k areas. Always optimal, but slow.
 *   2) Divide & Conquer  - cut the map in halves until each piece needs one center. Fast, not always optimal.
 */
public class CenterPlacement {

    /**
     * The quality of a placement: distance from the worst-served area to its nearest center.
     * Time: O(n * k)  (every area checks every center)
     */
    public static double cost(List<Area> areas, List<Integer> centers) {
        double worst = 0;
        for (Area a : areas) {
            double nearest = Double.MAX_VALUE;
            for (int c : centers) {
                nearest = Math.min(nearest, a.distanceTo(areas.get(c)));
            }
            worst = Math.max(worst, nearest);
        }
        return worst;
    }

    // =====================================================================
    // 1) BRUTE FORCE
    // =====================================================================

    /**
     * Try ALL ways to choose k areas out of n, and keep the one with the lowest cost.
     *
     * Number of groups = C(n, k) = n! / (k! (n-k)!)
     * Each group is scored with cost() = O(n * k)
     *
     *   T(n, k) = C(n, k) * n * k          -> exponential (worst at k = n/2, about 2^n)
     */
    public static List<Integer> bruteForce(List<Area> areas, int k) {
        List<Integer> best = new ArrayList<>();
        double[] bestCost = {Double.MAX_VALUE};   // array of size 1 so the recursion can update it
        tryAllGroups(areas, k, 0, new ArrayList<Integer>(), best, bestCost);
        return best;
    }

    /**
     * Builds the groups one area at a time.
     *   chosen = areas picked so far
     *   next   = the first area we are still allowed to pick (avoids counting {A,B} and {B,A} twice)
     */
    private static void tryAllGroups(List<Area> areas, int k, int next, List<Integer> chosen,
                                     List<Integer> best, double[] bestCost) {
        if (chosen.size() == k) {                       // a full group: score it
            double c = cost(areas, chosen);
            if (c < bestCost[0]) {
                bestCost[0] = c;
                best.clear();
                best.addAll(chosen);
            }
            return;
        }
        for (int i = next; i < areas.size(); i++) {
            chosen.add(i);                               // pick area i
            tryAllGroups(areas, k, i + 1, chosen, best, bestCost);
            chosen.remove(chosen.size() - 1);            // un-pick it and try the next one
        }
    }

    // =====================================================================
    // 2) DIVIDE & CONQUER
    // =====================================================================

    /**
     * Idea:
     *   DIVIDE : cut the map into two halves along its longer side (sort by x or by y, cut in the middle).
     *            Half of the centers go to each half.
     *   CONQUER: keep cutting until a piece needs only ONE center.
     *            For one center, choose the area in that piece that is closest to all the others.
     *   COMBINE: the answer is simply all the centers from all the pieces.
     *
     * Time function (n areas, k centers):
     *   T(n, k) = 2 T(n/2, k/2) + n log n        (sorting the piece before cutting it)
     *   T(m, 1) = m^2                            (try each area of the piece as the single center)
     *
     *   There are log2(k) levels of cuts, each costs O(n log n) in total,
     *   and at the bottom there are k pieces of about n/k areas: k * (n/k)^2 = n^2 / k
     *
     *   => O(n log n log k + n^2 / k)            -> polynomial, MUCH faster than brute force
     */
    public static List<Integer> divideAndConquer(List<Area> areas, int k) {
        List<Integer> all = new ArrayList<>();
        for (int i = 0; i < areas.size(); i++) all.add(i);

        List<Integer> result = new ArrayList<>();
        divide(areas, all, k, result);
        return result;
    }

    private static void divide(final List<Area> areas, List<Integer> piece, int k, List<Integer> result) {
        // CONQUER: small enough - one center for this whole piece
        if (k == 1) {
            result.add(bestSingleCenter(areas, piece));
            return;
        }

        // DIVIDE: is this piece wider (x) or taller (y)?  Cut across the longer side.
        double minX = Double.MAX_VALUE, maxX = -Double.MAX_VALUE;
        double minY = Double.MAX_VALUE, maxY = -Double.MAX_VALUE;
        for (int i : piece) {
            Area a = areas.get(i);
            minX = Math.min(minX, a.x); maxX = Math.max(maxX, a.x);
            minY = Math.min(minY, a.y); maxY = Math.max(maxY, a.y);
        }
        final boolean cutByX = (maxX - minX) >= (maxY - minY);

        Collections.sort(piece, new Comparator<Integer>() {
            public int compare(Integer p, Integer q) {
                Area a = areas.get(p), b = areas.get(q);
                return cutByX ? Double.compare(a.x, b.x) : Double.compare(a.y, b.y);
            }
        });

        // Split the centers: k = kLeft + kRight. Split the areas in the same proportion,
        // so a half that gets more centers also gets more areas.
        int kLeft = k / 2;
        int kRight = k - kLeft;
        int cut = piece.size() * kLeft / k;

        divide(areas, new ArrayList<>(piece.subList(0, cut)), kLeft, result);
        divide(areas, new ArrayList<>(piece.subList(cut, piece.size())), kRight, result);
    }

    /**
     * Best place for ONE center inside a piece:
     * the area whose farthest neighbour (in the piece) is as close as possible.
     * Time: O(m^2) for a piece of m areas.
     */
    private static int bestSingleCenter(List<Area> areas, List<Integer> piece) {
        int best = piece.get(0);
        double bestWorst = Double.MAX_VALUE;
        for (int candidate : piece) {
            double worst = 0;
            for (int other : piece) {
                worst = Math.max(worst, areas.get(candidate).distanceTo(areas.get(other)));
            }
            if (worst < bestWorst) {
                bestWorst = worst;
                best = candidate;
            }
        }
        return best;
    }

    // =====================================================================
    // After placing: who serves whom?
    // =====================================================================

    /** Every area is served by its NEAREST center. Time: O(n * k) */
    public static void assignAreas(List<Area> areas, List<Center> centers) {
        for (Center c : centers) c.servedAreas.clear();
        for (Area a : areas) {
            Center nearest = centers.get(0);
            for (Center c : centers) {
                if (c.distanceTo(a) < nearest.distanceTo(a)) nearest = c;
            }
            nearest.servedAreas.add(a);
        }
    }
}
