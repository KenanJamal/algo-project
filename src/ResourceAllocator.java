import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * PROBLEM 1 - PART 3: One center, limited stock, many requests. Which requests do we serve?
 *
 * Input : the requests of the center's own areas, and the center's stock[4].
 * Output: a Plan (set of requests) that never uses more than the stock,
 *         and has the biggest total value  (value = priority * beneficiaries).
 *
 * This is the 0/1 KNAPSACK problem:
 *   knapsack capacity = stock,  item weight = amount,  item value = priority * people.
 *
 * Four techniques, as the assignment asks:
 *   1) Brute Force          try every subset                         O(2^m * m)   optimal
 *   2) Greedy               most important first                     O(m log m)   fast, NOT always optimal
 *   3) Backtracking         brute force + cut hopeless branches      O(2^m) worst optimal, usually much faster
 *   4) Dynamic Programming  knapsack table                           O(m * S)     optimal
 *
 * (m = number of requests, S = total stock units)
 */
public class ResourceAllocator {

    private static final int TYPES = Resource.values().length;

    // =====================================================================
    // 1) BRUTE FORCE
    // =====================================================================

    /**
     * Every request is either IN or OUT -> 2^m possible plans.
     * We represent a plan by a number 'mask' from 0 to 2^m - 1:
     * bit i of mask = 1 means "serve request i".
     *
     * T(m) = 2^m plans * m work to check each   =>   O(2^m * m)
     */
    public static Plan bruteForce(List<Request> reqs, int[] stock) {
        int m = reqs.size();
        if (m > 25) throw new IllegalArgumentException("Brute force is too slow for " + m + " requests");

        long bestMask = 0;
        int bestValue = -1;
        for (long mask = 0; mask < (1L << m); mask++) {
            int[] used = new int[TYPES];
            int value = 0;
            for (int i = 0; i < m; i++) {
                if ((mask & (1L << i)) != 0) {
                    Request r = reqs.get(i);
                    used[r.type.ordinal()] += r.amount;
                    value += r.value();
                }
            }
            if (fits(used, stock) && value > bestValue) {
                bestValue = value;
                bestMask = mask;
            }
        }

        List<Request> chosen = new ArrayList<>();
        for (int i = 0; i < m; i++) if ((bestMask & (1L << i)) != 0) chosen.add(reqs.get(i));
        return new Plan(chosen);
    }

    // =====================================================================
    // 2) GREEDY
    // =====================================================================

    /**
     * Sort requests: highest priority first; if equal priority, more people first.
     * Walk down the list and serve each request if the stock still allows it.
     * Never look back.
     *
     * T(m) = m log m (sort) + m (one pass)   =>   O(m log m)
     *
     * Not always optimal! Example: stock 10 food,
     *   A: 10 food, priority 5,  50 people  (value 250)
     *   B:  5 food, priority 4, 100 people  (value 400)
     *   C:  5 food, priority 4, 100 people  (value 400)
     * Greedy takes A (highest priority) and the stock is gone -> 250.
     * Best is B + C -> 800 and twice the people.
     */
    public static Plan greedy(List<Request> reqs, int[] stock) {
        List<Request> sorted = new ArrayList<>(reqs);
        Collections.sort(sorted, new Comparator<Request>() {
            public int compare(Request a, Request b) {
                if (a.priority != b.priority) return b.priority - a.priority;
                return b.beneficiaries - a.beneficiaries;
            }
        });

        int[] left = stock.clone();
        List<Request> chosen = new ArrayList<>();
        for (Request r : sorted) {
            if (left[r.type.ordinal()] >= r.amount) {
                left[r.type.ordinal()] -= r.amount;
                chosen.add(r);
            }
        }
        return new Plan(chosen);
    }

    // =====================================================================
    // 3) BACKTRACKING
    // =====================================================================

    /**
     * Build the plan one request at a time: for request i decide TAKE or SKIP.
     * This makes a binary decision tree with 2^m leaves (like brute force),
     * but we STOP exploring a branch (prune) when:
     *
     *   (a) taking the request would exceed the stock     -> constraint violated, don't go there
     *   (b) value so far + value of ALL remaining requests <= best plan found
     *                                                      -> even in the best case we can't win
     *
     * Requests are sorted by value (largest first) so a good plan is found early,
     * which makes rule (b) cut more branches.
     *
     * Worst case still O(2^m), but in practice it visits far fewer nodes.
     */
    public static Plan backtracking(List<Request> reqs, int[] stock) {
        Search s = new Search(reqs, stock);
        s.explore(0, 0);
        List<Request> chosen = new ArrayList<>();
        for (int i = 0; i < s.items.size(); i++) if (s.bestTake[i]) chosen.add(s.items.get(i));
        return new Plan(chosen);
    }

    /** Holds the state of the backtracking search so we don't pass 8 parameters around. */
    private static class Search {
        final List<Request> items;
        final int[] left;          // stock still available on the current path
        final boolean[] take;      // decisions on the current path
        final boolean[] bestTake;  // decisions of the best plan found so far
        final int[] valueFromHere; // valueFromHere[i] = total value of requests i..m-1 (for pruning)
        int bestValue = -1;
        long nodesVisited = 0;

        Search(List<Request> reqs, int[] stock) {
            items = new ArrayList<>(reqs);
            Collections.sort(items, new Comparator<Request>() {
                public int compare(Request a, Request b) {
                    return b.value() - a.value();
                }
            });
            int m = items.size();
            left = stock.clone();
            take = new boolean[m];
            bestTake = new boolean[m];
            valueFromHere = new int[m + 1];
            for (int i = m - 1; i >= 0; i--) valueFromHere[i] = valueFromHere[i + 1] + items.get(i).value();
        }

        void explore(int i, int valueSoFar) {
            nodesVisited++;

            // Every node is a valid plan (we never exceed the stock), so check if it's the best.
            if (valueSoFar > bestValue) {
                bestValue = valueSoFar;
                System.arraycopy(take, 0, bestTake, 0, take.length);
            }
            if (i == items.size()) return;

            // Prune (b): even taking everything that is left can't beat the best.
            if (valueSoFar + valueFromHere[i] <= bestValue) return;

            Request r = items.get(i);
            int t = r.type.ordinal();

            // Choice 1: TAKE request i  (only if it fits -> prune (a))
            if (left[t] >= r.amount) {
                left[t] -= r.amount;
                take[i] = true;
                explore(i + 1, valueSoFar + r.value());
                take[i] = false;          // undo = "backtrack"
                left[t] += r.amount;
            }

            // Choice 2: SKIP request i
            explore(i + 1, valueSoFar);
        }
    }

    // =====================================================================
    // 4) DYNAMIC PROGRAMMING
    // =====================================================================

    /**
     * Important observation: each request needs ONE type of resource.
     * Food requests only compete with other food requests for food, and so on.
     * So the big problem splits into 4 independent 0/1 knapsacks (one per resource type),
     * and the best total = sum of the best of each type.
     *
     * T = sum over types of (requests of that type) * (stock of that type)  <=  m * S
     *   =>  O(m * S)    (S = largest stock value)  -- "pseudo-polynomial"
     */
    public static Plan dynamicProgramming(List<Request> reqs, int[] stock) {
        List<Request> chosen = new ArrayList<>();
        for (Resource type : Resource.values()) {
            List<Request> sameType = new ArrayList<>();
            for (Request r : reqs) if (r.type == type) sameType.add(r);
            chosen.addAll(knapsack(sameType, stock[type.ordinal()]));
        }
        return new Plan(chosen);
    }

    /**
     * Classic 0/1 knapsack.
     *
     *   best[i][c] = biggest value we can get using only the first i requests
     *                with c units of stock.
     *
     *   best[0][c] = 0                                    (no requests -> nothing)
     *   best[i][c] = max( best[i-1][c],                   (skip request i)
     *                     best[i-1][c - amount_i] + value_i )  (take it, if amount_i <= c)
     *
     * Then walk back from best[n][capacity] to see which requests were taken:
     * if best[i][c] != best[i-1][c], request i was taken.
     */
    static List<Request> knapsack(List<Request> items, int capacity) {
        int n = items.size();
        int[][] best = new int[n + 1][capacity + 1];

        for (int i = 1; i <= n; i++) {
            Request r = items.get(i - 1);
            for (int c = 0; c <= capacity; c++) {
                best[i][c] = best[i - 1][c];
                if (r.amount <= c) {
                    best[i][c] = Math.max(best[i][c], best[i - 1][c - r.amount] + r.value());
                }
            }
        }

        List<Request> taken = new ArrayList<>();
        int c = capacity;
        for (int i = n; i >= 1; i--) {
            if (best[i][c] != best[i - 1][c]) {
                Request r = items.get(i - 1);
                taken.add(r);
                c -= r.amount;
            }
        }
        return taken;
    }

    // =====================================================================

    private static boolean fits(int[] used, int[] stock) {
        for (int t = 0; t < used.length; t++) if (used[t] > stock[t]) return false;
        return true;
    }

    /** For the report: how many nodes did backtracking visit? (vs 2^(m+1)-1 for the full tree) */
    public static long backtrackingNodes(List<Request> reqs, int[] stock) {
        Search s = new Search(reqs, stock);
        s.explore(0, 0);
        return s.nodesVisited;
    }
}
