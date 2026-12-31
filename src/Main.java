import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Runs the whole assignment on the demo map, step by step.
 *
 *   java Main          -> the demo (Problem 1 parts 1-4, Problem 2)
 *   java Main bench    -> timing of every algorithm on growing inputs (see Benchmark.java)
 */
public class Main {

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("bench")) {
            Benchmark.run();
            return;
        }

        List<Area> areas = SampleData.demoAreas();
        SampleData.addDemoRequests(areas);

        List<Center> centers = part1Placement(areas);
        part2Routes(centers);
        List<Request> unserved = part3Allocation(centers);
        part4CrossHelp(centers, unserved);
        problem2Text();
    }

    // ---------------------------------------------------------------------
    private static List<Center> part1Placement(List<Area> areas) {
        title("PROBLEM 1 - PART 1: Placing " + SampleData.NUMBER_OF_CENTERS + " relief centers");
        System.out.println("Map:");
        for (Area a : areas) {
            System.out.printf("  %-11s (%4.0f, %4.0f)  %s%n", a.name, a.x, a.y,
                    a.isAffected() ? a.requests.size() + " request(s)" : "not affected");
        }
        int k = SampleData.NUMBER_OF_CENTERS;

        long t0 = System.nanoTime();
        List<Integer> bf = CenterPlacement.bruteForce(areas, k);
        long t1 = System.nanoTime();
        List<Integer> dc = CenterPlacement.divideAndConquer(areas, k);
        long t2 = System.nanoTime();

        System.out.println();
        System.out.printf("  %-18s centers at %-35s worst distance %6.2f km   (%s)%n", "Brute Force",
                names(areas, bf), CenterPlacement.cost(areas, bf), ms(t1 - t0));
        System.out.printf("  %-18s centers at %-35s worst distance %6.2f km   (%s)%n", "Divide & Conquer",
                names(areas, dc), CenterPlacement.cost(areas, dc), ms(t2 - t1));
        System.out.println("  -> Brute force is optimal; D&C is much faster but may be a bit worse.");
        System.out.println("  -> We continue with the Brute Force placement.");

        int[][] stocks = SampleData.demoStocks();
        List<Center> centers = new ArrayList<>();
        for (int i = 0; i < bf.size(); i++) centers.add(new Center(areas.get(bf.get(i)), stocks[i]));
        CenterPlacement.assignAreas(areas, centers);

        System.out.println();
        System.out.println("Each area is served by its nearest center:");
        for (Center c : centers) {
            System.out.printf("  %-20s stock %s  serves %s%n", c.name, stockText(c.stock), c.servedAreas);
        }
        return centers;
    }

    // ---------------------------------------------------------------------
    private static void part2Routes(List<Center> centers) {
        title("PROBLEM 1 - PART 2: Shortest drone tour for each center (TSP)");
        for (Center c : centers) {
            // The center's own town is served on the spot - no flight needed.
            List<Area> stops = c.affectedAreas();
            stops.remove(c.location);
            long t0 = System.nanoTime();
            RoutePlanner.Route bf = RoutePlanner.bruteForce(c, stops);
            long t1 = System.nanoTime();
            RoutePlanner.Route dp = RoutePlanner.dynamicProgramming(c, stops);
            long t2 = System.nanoTime();

            System.out.println(c.name + "  (" + stops.size() + " affected areas)");
            System.out.printf("  Brute Force : %s  = %.2f km  (%s)%n", tour(c, bf), bf.length, ms(t1 - t0));
            System.out.printf("  Dynamic Prog: %s  = %.2f km  (%s)%n", tour(c, dp), dp.length, ms(t2 - t1));
        }
        System.out.println("  -> Both are exact, so they always give the same length.");
    }

    // ---------------------------------------------------------------------
    private static List<Request> part3Allocation(List<Center> centers) {
        title("PROBLEM 1 - PART 3: Distributing each center's stock to its own areas");
        System.out.println("value = priority x people. Higher total value = better plan.");

        List<Request> unserved = new ArrayList<>();
        for (Center c : centers) {
            List<Request> reqs = c.requestsOfMyAreas();
            System.out.println();
            System.out.println(c.name + "   stock " + stockText(c.stock));
            for (Request r : reqs) System.out.println("    " + r);

            Plan bf = ResourceAllocator.bruteForce(reqs, c.stock);
            Plan gr = ResourceAllocator.greedy(reqs, c.stock);
            Plan bt = ResourceAllocator.backtracking(reqs, c.stock);
            Plan dp = ResourceAllocator.dynamicProgramming(reqs, c.stock);

            System.out.println("  Algorithm            value  people  requests served");
            printPlan("Brute Force", bf);
            printPlan("Greedy", gr);
            printPlan("Backtracking", bt);
            printPlan("Dynamic Programming", dp);
            System.out.printf("  (backtracking visited %d nodes; the full tree has %d)%n",
                    ResourceAllocator.backtrackingNodes(reqs, c.stock), (1L << (reqs.size() + 1)) - 1);

            // Apply the DP plan (optimal and fastest of the optimal ones).
            int[] used = dp.used();
            for (int t = 0; t < used.length; t++) c.remaining[t] = c.stock[t] - used[t];
            for (Request r : reqs) if (!dp.chosen.contains(r)) unserved.add(r);
            System.out.println("  Left over after the DP plan: " + stockText(c.remaining));
        }

        System.out.println();
        System.out.println("Why greedy is not always optimal (stock = 10 food):");
        Area x = new Area(99, "Example", 0, 0);
        List<Request> trap = Arrays.asList(
                new Request(1, x, Resource.FOOD, 10, 5, 50),
                new Request(2, x, Resource.FOOD, 5, 4, 100),
                new Request(3, x, Resource.FOOD, 5, 4, 100));
        int[] stock = {0, 0, 0, 10};
        for (Request r : trap) System.out.println("    " + r);
        printPlan("Greedy", ResourceAllocator.greedy(trap, stock));
        printPlan("Dynamic Programming", ResourceAllocator.dynamicProgramming(trap, stock));
        return unserved;
    }

    // ---------------------------------------------------------------------
    private static void part4CrossHelp(List<Center> centers, List<Request> unserved) {
        title("PROBLEM 1 - PART 4: Borrowing from other centers");
        System.out.println("Unserved after Part 3:");
        for (Request r : unserved) System.out.println("    " + r);
        System.out.println("Spare stock:");
        for (Center c : centers) System.out.printf("    %-20s %s%n", c.name, stockText(c.remaining));

        CrossCenterHelp.Result res = CrossCenterHelp.help(unserved, centers);

        System.out.println();
        System.out.println("Deliveries (most important request first, nearest center first):");
        for (CrossCenterHelp.Delivery d : res.deliveries) {
            System.out.printf("    R%-2d %-11s <- %2d x %-9s from %-20s (%.1f km)%n",
                    d.request.id, d.request.area.name, d.amount, d.request.type, d.from.name, d.distance);
        }
        if (res.stillUnserved.isEmpty()) {
            System.out.println("All requests are now served.");
        } else {
            System.out.println("Not enough stock anywhere for:");
            for (Request r : res.stillUnserved) System.out.println("    " + r);
        }
    }

    // ---------------------------------------------------------------------
    private static void problem2Text() {
        title("PROBLEM 2: Repairing damaged text (backtracking, longest word first)");
        Trie dict = SampleData.demoDictionary();
        TextCorrector corrector = new TextCorrector(dict);

        String[] texts = {"THE?ESEARCHER", "ALGORITHMSAREFUN", "CATSAN?DOGS", "WEHAVESOMET?ME", "THE?XYZ"};
        for (int i = 0; i < texts.length; i++) {
            boolean showSteps = (i == 0);   // show the full search only for the assignment's example
            TextCorrector.Result r = corrector.correct(texts[i], showSteps);
            System.out.println();
            System.out.println("Input : " + texts[i]);
            if (showSteps) {
                System.out.println("Search steps:");
                for (String s : r.steps) System.out.println("    " + s);
            }
            System.out.println("Output: " + r.sentence() + "    (backtracks: " + r.backtracks + ")");
        }
    }

    // ---------------- printing helpers ----------------

    static void title(String text) {
        System.out.println();
        System.out.println(repeat('=', 78));
        System.out.println(text);
        System.out.println(repeat('=', 78));
    }

    static String repeat(char c, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(c);
        return sb.toString();
    }

    static String ms(long nanos) {
        return String.format("%.3f ms", nanos / 1e6);
    }

    private static String names(List<Area> areas, List<Integer> idx) {
        List<String> list = new ArrayList<>();
        for (int i : idx) list.add(areas.get(i).name);
        return list.toString();
    }

    private static String stockText(int[] s) {
        return String.format("[aid %2d, fuel %2d, med %2d, food %2d]", s[0], s[1], s[2], s[3]);
    }

    private static String tour(Center c, RoutePlanner.Route r) {
        StringBuilder sb = new StringBuilder(c.location.name);
        for (Area a : r.order) sb.append(" -> ").append(a.name);
        sb.append(" -> ").append(c.location.name);
        return sb.toString();
    }

    private static void printPlan(String name, Plan p) {
        List<String> ids = new ArrayList<>();
        for (Request r : p.chosen) ids.add("R" + r.id);
        java.util.Collections.sort(ids, new java.util.Comparator<String>() {
            public int compare(String a, String b) {
                return Integer.parseInt(a.substring(1)) - Integer.parseInt(b.substring(1));
            }
        });
        System.out.printf("  %-20s %5d  %6d  %s%n", name, p.totalValue(), p.people(), ids);
    }
}
