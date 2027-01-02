package FirstProblem;

import java.util.*;
import java.util.function.Supplier;

public class Main {
    // runs an algorithm, prints how long it took, and returns its result
    static <T> T time(String title, Supplier<T> algorithm) {
        long start = System.nanoTime();
        T result = algorithm.get();
        long end = System.nanoTime();
        System.out.print(title + " time: " + (end - start) / 1_000_000.0 + " ms -> ");
        return result;
    }

    static void print(String title, List<Area> areas, List<Area> locations) {
        System.out.println(title + ", radius " + KCenters.radius(areas, locations));
        for (Center c : KCenters.assign(areas, locations)) {
            System.out.print("  center " + c.location.name + " serves:");
            for (Area a : c.served) System.out.print(" " + a.name);
            System.out.println();
        }
    }

    static void printPlan(String title, List<Request> plan) {
        System.out.print(title + ", value " + ResourceAllocation.value(plan) + ", serves:");
        for (Request r : plan) System.out.print(" " + r.area.name);
        System.out.println();
    }

    static void printSeperator(String title) {
        System.out.println("\n" + "-------------- " + title + " --------------" + "\n");
    }

    public static void main(String[] args) {


        printSeperator("Part 1 (K Centers)");
        List<Area> areas = List.of(
                new Area("A", 0, 0), new Area("B", 1, 1), new Area("C", 2, 0),
                new Area("D", 10, 10), new Area("E", 11, 11), new Area("F", 12, 10));


        int k = 3;
        KCenters problem = new KCenters(areas, k);
        print("Brute force", areas, time("Brute force", problem::bruteForce));
        print("Decrease and conquer", areas, time("Decrease and conquer", problem::decreaseAndConquer));
        print("Divide and conquer", areas, time("Divide and conquer", problem::divideAndConquer));


        printSeperator("Part 2 (Shortest Path)");

        // Part 2, Go from B to A, C and D
        List<Area> affected = List.of(areas.get(0), areas.get(2), areas.get(3));
        List<Area> tour = time("Tour", () -> new ShortestTour(areas.get(1), affected).solve());
        System.out.print("Tour:");
        for (Area a : tour) System.out.print(" " + a.name);
        System.out.println(", length " + ShortestTour.length(tour));



        printSeperator("Part 3 (Resource Allocation)");

        // Part 3:  E serves D, E, F
        Center center = new Center(areas.get(4));
        center.served.addAll(areas.subList(3, 6));
        center.stock = new Resources(3, 10, 6, 6); // teams, fuel, medicine, food

        List<Request> requests = List.of(
                new Request(areas.get(3), new Resources(2, 10, 3, 3), 5, 30),
                new Request(areas.get(4), new Resources(1, 5, 3, 2), 3, 25),
                new Request(areas.get(5), new Resources(1, 5, 2, 3), 2, 25),
                new Request(areas.get(0), new Resources(1, 2, 1, 1), 5, 90));

        ResourceAllocation allocation = new ResourceAllocation(center, requests);
        printPlan("Brute force", time("Brute force", allocation::bruteForce));
        printPlan("Greedy", time("Greedy", allocation::greedy));
        printPlan("Backtracking", time("Backtracking", allocation::backtracking));
        printPlan("Dynamic programming", time("Dynamic programming", allocation::dynamicProgramming));



        printSeperator("Part 4 (Shared Support)");

        // Part 4: B runs short, E has no affected areas so it can help
        Center atB = new Center(areas.get(1)), atE = new Center(areas.get(4));
        atB.served.addAll(areas.subList(0, 3));
        atE.served.addAll(areas.subList(3, 6));
        atB.stock = new Resources(2, 8, 3, 3);
        atE.stock = new Resources(3, 10, 5, 5);

        List<Request> urgent = List.of(
                new Request(areas.get(0), new Resources(2, 8, 3, 3), 4, 40),
                new Request(areas.get(2), new Resources(1, 5, 2, 2), 3, 30));

        SharedSupport support = new SharedSupport(List.of(atB, atE), urgent);
        List<Delivery> deliveries = time("Shared support", support::solve);
        System.out.println();
        for (Delivery d : deliveries)
            System.out.println("  center " + d.from.location.name + " -> " + d.to.name
                    + ": teams " + d.amount.teams + ", fuel " + d.amount.fuel
                    + ", medicine " + d.amount.medicine + ", food " + d.amount.food);

    }
}