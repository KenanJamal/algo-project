import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Test data: a fixed demo map (used by Main) and random maps (used by Benchmark).
 * Coordinates are invented, in km, on a flat plane.
 */
public class SampleData {

    public static final int NUMBER_OF_CENTERS = 3;

    public static List<Area> demoAreas() {
        List<Area> areas = new ArrayList<>();
        String[] names = {"Douma", "Harasta", "Jobar", "Jaramana", "Babbila", "Kisweh",
                          "Sahnaya", "Qudsaya", "Dummar", "Mezzeh", "Daraya", "Muadamiyah"};
        double[][] xy = {{12, 40}, {10, 34}, {6, 30}, {14, 22}, {8, 18}, {6, 4},
                         {2, 12}, {-14, 30}, {-10, 26}, {-6, 20}, {-8, 10}, {-14, 12}};
        for (int i = 0; i < names.length; i++) areas.add(new Area(i, names[i], xy[i][0], xy[i][1]));
        return areas;
    }

    /** The aid requests that arrive after the disaster. */
    public static void addDemoRequests(List<Area> areas) {
        int id = 1;
        //         area                 type               amount prio people
        add(areas, id++, "Douma",      Resource.MEDICINE,   6, 5, 300);
        add(areas, id++, "Douma",      Resource.FOOD,      10, 3, 500);
        add(areas, id++, "Harasta",    Resource.FIRST_AID,  4, 4, 120);
        add(areas, id++, "Jobar",      Resource.FUEL,       5, 2,  80);
        add(areas, id++, "Jobar",      Resource.FOOD,       8, 4, 260);
        add(areas, id++, "Jaramana",   Resource.MEDICINE,   7, 4, 200);
        add(areas, id++, "Babbila",    Resource.FIRST_AID,  6, 5, 150);
        add(areas, id++, "Babbila",    Resource.FUEL,       4, 3,  90);
        add(areas, id++, "Kisweh",     Resource.FOOD,      12, 5, 400);
        add(areas, id++, "Sahnaya",    Resource.MEDICINE,   5, 3, 100);
        add(areas, id++, "Qudsaya",    Resource.FIRST_AID,  3, 2,  60);
        add(areas, id++, "Qudsaya",    Resource.FOOD,       6, 3, 150);
        add(areas, id++, "Dummar",     Resource.MEDICINE,   8, 5, 250);
        add(areas, id++, "Daraya",     Resource.FUEL,       6, 4, 140);
        add(areas, id++, "Daraya",     Resource.FIRST_AID,  5, 5, 180);
        add(areas, id++, "Muadamiyah", Resource.FOOD,       9, 4, 300);
        // Mezzeh sent no request: it is not affected.
    }

    /** Stock of the 1st, 2nd, 3rd center: {FIRST_AID, FUEL, MEDICINE, FOOD} */
    public static int[][] demoStocks() {
        return new int[][]{
                {10,  8, 10, 15},
                { 8,  6, 10, 12},
                {10, 10,  8, 20},
        };
    }

    private static void add(List<Area> areas, int id, String areaName, Resource type,
                            int amount, int priority, int people) {
        for (Area a : areas) {
            if (a.name.equals(areaName)) {
                a.requests.add(new Request(id, a, type, amount, priority, people));
                return;
            }
        }
        throw new IllegalArgumentException("Unknown area " + areaName);
    }

    // ---------------- Random data for timing ----------------

    public static List<Area> randomAreas(int n, Random rnd) {
        List<Area> areas = new ArrayList<>();
        for (int i = 0; i < n; i++) areas.add(new Area(i, "A" + i, rnd.nextInt(1000), rnd.nextInt(1000)));
        return areas;
    }

    public static List<Request> randomRequests(int m, Random rnd) {
        Area dummy = new Area(0, "X", 0, 0);
        List<Request> list = new ArrayList<>();
        Resource[] types = Resource.values();
        for (int i = 0; i < m; i++) {
            list.add(new Request(i + 1, dummy, types[rnd.nextInt(types.length)],
                    1 + rnd.nextInt(10), 1 + rnd.nextInt(5), 10 + rnd.nextInt(300)));
        }
        return list;
    }

    /** A dictionary for Problem 2. */
    public static Trie demoDictionary() {
        Trie t = new Trie();
        String[] words = {"THE", "THERE", "HE", "HER", "HERE", "SEARCH", "RESEARCH", "RESEARCHER",
                          "A", "I", "IS", "IT", "AT", "AN", "AND", "CAT", "CATS", "DOG", "DOGS",
                          "ALGORITHM", "ALGORITHMS", "ARE", "FUN", "FUNNY", "WE", "WERE", "HAVE",
                          "TEXT", "TEST", "BEST", "WORD", "WORDS", "SO", "SOME", "ME", "TIME"};
        for (String w : words) t.insert(w);
        return t;
    }
}
