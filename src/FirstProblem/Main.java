import FirstProblem.Area;
import FirstProblem.Center;
import FirstProblem.KCenters;

import java.util.*;

public class Main {
    static void print(String title, List<Area> areas, List<Area> locations) {
        System.out.println(title + ", radius " + KCenters.radius(areas, locations));
        for (Center c : KCenters.assign(areas, locations)) {
            System.out.print("  center " + c.location.name + " serves:");
            for (Area a : c.served) System.out.print(" " + a.name);
            System.out.println();
        }
    }

    public static void main(String[] args) {

        List<Area> areas = List.of(
                new Area("A", 0, 0), new Area("B", 1, 1), new Area("C", 2, 0),
                new Area("D", 10, 10), new Area("E", 11, 11), new Area("F", 12, 10));
        int k = 2; // must be between 1 and the number of areas


        KCenters problem = new KCenters(areas, k);
        print("Brute force", areas, problem.bruteForce());
        print("Decrease and conquer", areas, problem.decreaseAndConquer());
        print("Divide and conquer", areas, problem.divideAndConquer());

    }
}
