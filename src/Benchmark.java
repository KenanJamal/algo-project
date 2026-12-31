import java.util.List;
import java.util.Random;

/**
 * Measures the real running time of every algorithm on growing inputs,
 * so we can compare the measured growth with the theoretical complexity.
 *
 * Random data uses a fixed seed (42) so the results are repeatable.
 * Each measurement is the average of several runs (after a warm-up),
 * because the very first runs of Java code are slower (JIT compilation).
 */
public class Benchmark {

    interface Task {
        void run();
    }

    /** Average time in milliseconds of 'repeat' runs. */
    static double time(Task task, int repeat) {
        task.run();   // warm-up
        long start = System.nanoTime();
        for (int i = 0; i < repeat; i++) task.run();
        return (System.nanoTime() - start) / 1e6 / repeat;
    }

    public static void run() {
        placement();
        routes();
        allocation();
        text();
    }

    // ---------------------------------------------------------------------
    static void placement() {
        Main.title("BENCHMARK - Part 1: center placement (k = 3)");
        System.out.println("     n   BruteForce(ms)   D&C(ms)   BF worst km   D&C worst km");
        final int k = 3;
        int[] sizes = {10, 20, 40, 60, 80};
        for (int n : sizes) {
            final List<Area> areas = SampleData.randomAreas(n, new Random(42));
            double tb = time(new Task() { public void run() { CenterPlacement.bruteForce(areas, k); } }, 3);
            double td = time(new Task() { public void run() { CenterPlacement.divideAndConquer(areas, k); } }, 20);
            System.out.printf("%6d   %14.3f  %8.3f   %11.1f   %12.1f%n", n, tb, td,
                    CenterPlacement.cost(areas, CenterPlacement.bruteForce(areas, k)),
                    CenterPlacement.cost(areas, CenterPlacement.divideAndConquer(areas, k)));
        }
        System.out.println("  D&C only (brute force would take far too long):");
        for (int n : new int[]{1000, 2000, 4000}) {
            final List<Area> areas = SampleData.randomAreas(n, new Random(42));
            double td = time(new Task() { public void run() { CenterPlacement.divideAndConquer(areas, k); } }, 3);
            System.out.printf("%6d   %14s  %8.3f%n", n, "-", td);
        }
    }

    // ---------------------------------------------------------------------
    static void routes() {
        Main.title("BENCHMARK - Part 2: shortest tour (TSP)");
        System.out.println("     m   BruteForce(ms)   DynamicProg(ms)");
        for (int m = 4; m <= 15; m++) {
            List<Area> pts = SampleData.randomAreas(m + 1, new Random(42));
            final Center c = new Center(pts.get(0), new int[4]);
            final List<Area> stops = pts.subList(1, pts.size());
            String tb = "-";
            if (m <= 10) {
                tb = String.format("%.3f", time(new Task() { public void run() { RoutePlanner.bruteForce(c, stops); } }, m <= 8 ? 5 : 1));
            }
            double td = time(new Task() { public void run() { RoutePlanner.dynamicProgramming(c, stops); } }, 3);
            System.out.printf("%6d   %14s   %15.3f%n", m, tb, td);
        }
    }

    // ---------------------------------------------------------------------
    static void allocation() {
        Main.title("BENCHMARK - Part 3: resource distribution");
        System.out.println("     m  BruteForce(ms)  Greedy(ms)  Backtrack(ms)    DP(ms)   greedy value / best value");
        final int[] stock = {25, 25, 25, 25};
        for (int m : new int[]{8, 12, 16, 20, 22}) {
            final List<Request> reqs = SampleData.randomRequests(m, new Random(42));
            double tb = time(new Task() { public void run() { ResourceAllocator.bruteForce(reqs, stock); } }, m <= 16 ? 5 : 1);
            double tg = time(new Task() { public void run() { ResourceAllocator.greedy(reqs, stock); } }, 50);
            double tk = time(new Task() { public void run() { ResourceAllocator.backtracking(reqs, stock); } }, 5);
            double td = time(new Task() { public void run() { ResourceAllocator.dynamicProgramming(reqs, stock); } }, 50);
            int best = ResourceAllocator.dynamicProgramming(reqs, stock).totalValue();
            int g = ResourceAllocator.greedy(reqs, stock).totalValue();
            System.out.printf("%6d  %14.3f  %10.3f  %13.3f  %8.3f   %d / %d%n", m, tb, tg, tk, td, g, best);
        }
        System.out.println("  Without brute force (too slow):");
        final int[] bigStock = {500, 500, 500, 500};
        for (int m : new int[]{100, 1000, 5000}) {
            final List<Request> reqs = SampleData.randomRequests(m, new Random(42));
            double tg = time(new Task() { public void run() { ResourceAllocator.greedy(reqs, bigStock); } }, 5);
            double td = time(new Task() { public void run() { ResourceAllocator.dynamicProgramming(reqs, bigStock); } }, 3);
            int best = ResourceAllocator.dynamicProgramming(reqs, bigStock).totalValue();
            int g = ResourceAllocator.greedy(reqs, bigStock).totalValue();
            System.out.printf("%6d  %14s  %10.3f  %13s  %8.3f   %d / %d%n", m, "-", tg, "-", td, g, best);
        }
    }

    // ---------------------------------------------------------------------
    static void text() {
        Main.title("BENCHMARK - Problem 2: text repair");
        final TextCorrector tc = new TextCorrector(SampleData.demoDictionary());
        System.out.println("  length   time(ms)   result");
        String base = "THE?ESEARCHERANDDOGSARE?ESTWEHAVESOMETIME";
        for (int reps : new int[]{1, 4, 16, 64}) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < reps; i++) sb.append(base);
            final String s = sb.toString();
            double t = time(new Task() { public void run() { tc.correct(s, false); } }, 5);
            boolean ok = tc.correct(s, false).words != null;
            System.out.printf("  %6d   %8.3f   %s%n", s.length(), t, ok ? "repaired" : "no solution");
        }
        // A bad case: lots of short words to try, and the text fails only at the very end.
        System.out.println("  Worst case (\"AAAA...AB\", dictionary {A, AA, AAA}, no solution):");
        Trie t = new Trie();
        t.insert("A"); t.insert("AA"); t.insert("AAA");
        final TextCorrector bad = new TextCorrector(t);
        for (int n : new int[]{20, 200, 2000}) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < n; i++) sb.append('A');
            sb.append('B');
            final String s = sb.toString();
            double ms = time(new Task() { public void run() { bad.correct(s, false); } }, 5);
            System.out.printf("  %6d   %8.3f   (with memoisation it stays linear)%n", s.length(), ms);
        }
    }
}
