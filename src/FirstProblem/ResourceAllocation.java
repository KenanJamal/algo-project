package FirstProblem;

import java.util.*;

class ResourceAllocation {
    private final Resources stock;
    private final List<Request> requests;
    private List<Request> best;
    private long bestValue;

    // We solve for each center alone because they dont overlap in served areas
    ResourceAllocation(Center center, List<Request> allRequests) {
        this.stock = center.stock;

        // We only need the requests for our center
        this.requests = allRequests.stream()
                .filter(r -> center.served.contains(r.area))
                .toList();
    }

    static long value(List<Request> plan) {
        long total = 0;
        for (Request r : plan) total += r.value();
        return total;
    }

    // Brute Force O(M.2^M)
    List<Request> bruteForce() {
        best = new ArrayList<>();
        bestValue = 0;
        tryAll(0, new ArrayList<>());
        return best;
    }

    private void tryAll(int i, List<Request> chosen) {
        if (i == requests.size()) {
            if (fits(chosen) && value(chosen) > bestValue) {
                bestValue = value(chosen);
                best = new ArrayList<>(chosen);
            }
            return;
        }
        chosen.add(requests.get(i)); // Take
        tryAll(i + 1, chosen);
        chosen.remove(chosen.size() - 1);

        tryAll(i + 1, chosen); // Skip
    }

    private boolean fits(List<Request> chosen) {
        Resources left = stock.copy();
        for (Request r : chosen) {
            if (!left.covers(r.needed)) return false;
            left.subtract(r.needed);
        }
        return true;
    }

    // Greedy O(M.logM): most beneficiaries first, then priority
    List<Request> greedy() {
        List<Request> sorted = new ArrayList<>(requests);
        sorted.sort(Comparator.comparingInt((Request r) -> r.beneficiaries)
                .thenComparingInt(r -> r.priority)
                .reversed());

        Resources left = stock.copy();
        List<Request> plan = new ArrayList<>();
        for (Request r : sorted) {
            if (left.covers(r.needed)) {
                left.subtract(r.needed);
                plan.add(r);
            }
        }
        return plan;
    }

    // Backtracking O(2^M)
    // Difference between backtracking and bruteforce is that we dont recurse impossible states
    private boolean[] inBest; // inBest[i] used as a bitmask (because we can't use bitmasks)

    List<Request> backtracking() {
        bestValue = 0;
        inBest = new boolean[requests.size()];
        search(0, stock.copy(), 0);

        List<Request> plan = new ArrayList<>();
        for (int i = 0; i < requests.size(); i++)
            if (inBest[i]) plan.add(requests.get(i));
        return plan;
    }

    private void search(int i, Resources left, long total) {
        if (i == requests.size()) {
            bestValue = Math.max(bestValue, total);
            return;
        }

        Request r = requests.get(i);
        if (left.covers(r.needed)) {
            long before = bestValue;
            left.subtract(r.needed);
            search(i + 1, left, total + r.value());
            left.add(r.needed);

            if (bestValue > before) inBest[i] = true; // Taking returned a better result
        }

        long before = bestValue;
        search(i + 1, left, total);
        if (bestValue > before) inBest[i] = false; // Not Taking returned an even better result
    }

    // Dynamic Programming O(M * T * F * D * E)
    // Standard knapsack (In mohadara before the last one)
    List<Request> dynamicProgramming() {
        int m = requests.size();
        int T = stock.teams, F = stock.fuel, D = stock.medicine, E = stock.food;

        // dp[i][t][f][d][e]: best value using the prefix i (1 indexed) and at most t teams, f fuel, etc...
        long[][][][][] dp = new long[m + 1][T + 1][F + 1][D + 1][E + 1];

        for (int i = 1; i <= m; i++) {
            Resources need = requests.get(i - 1).needed;
            long value = requests.get(i - 1).value();

            for (int t = 0; t <= T; t++)
                for (int f = 0; f <= F; f++)
                    for (int d = 0; d <= D; d++)
                        for (int e = 0; e <= E; e++) {
                            dp[i][t][f][d][e] = dp[i - 1][t][f][d][e]; // Skip

                            // Take
                            if (t - need.teams >= 0 && f - need.fuel >= 0 && d - need.medicine >= 0 && e - need.food >= 0)
                                dp[i][t][f][d][e] = Math.max(dp[i][t][f][d][e], dp[i - 1][t - need.teams][f - need.fuel][d - need.medicine][e - need.food] + value);
                        }
        }


        List<Request> plan = new ArrayList<>();
        int t = T, f = F, d = D, e = E;
        for (int i = m; i >= 1; i--) {
            // Dp didnt change -> We didnt take i
            if (dp[i][t][f][d][e] == dp[i - 1][t][f][d][e]) continue;

            Resources need = requests.get(i - 1).needed;
            plan.add(requests.get(i - 1));
            t -= need.teams;
            f -= need.fuel;
            d -= need.medicine;
            e -= need.food;
        }
        return plan;
    }
}
