package FirstProblem;

import java.util.*;

// Part 4: each center serves its own requests first using part3's DP, then unmet requests borrow from the closest helpers
class SharedSupport {
    private final List<Center> centers;
    private final List<Request> requests;
    private final List<Resources> left = new ArrayList<>();
    private final List<Delivery> deliveries = new ArrayList<>();

    SharedSupport(List<Center> centers, List<Request> requests) {
        this.centers = centers; this.requests = requests;
    }

    // Greedy, O(C * M * T*F*D*E) for part 3 + O(M log M + M * C log C) for borrowing (not always optimal)
    List<Delivery> solve() {
        left.clear();
        deliveries.clear();
        List<Request> unmet = new ArrayList<>(requests);

        // using our dp solution from part3 so that everyone serves its areas
        for (Center center : centers) {
            Resources stock = center.stock.copy();
            for (Request r : new ResourceAllocation(center, requests).dynamicProgramming()) {
                stock.subtract(r.needed);
                deliveries.add(new Delivery(center, r.area, r.needed.copy()));
                unmet.remove(r);
            }
            left.add(stock);
        }

        // sorting based on higher value requests
        unmet.sort(Comparator.comparingLong((Request r) -> r.value()).reversed());
        for (Request r : unmet) borrow(r);
        return deliveries;
    }

    private void borrow(Request r) {
        // helpers: the request's own center, and centers with no affected areas
        List<Integer> helpers = new ArrayList<>();
        int home = -1;
        for (int c = 0; c < centers.size(); c++) {
            if (centers.get(c).served.contains(r.area)) home = c;
            else if (!isAffected(centers.get(c))) helpers.add(c);
        }

        // own center first, then the closest
        helpers.sort(Comparator.comparingDouble((Integer c) -> centers.get(c).location.distanceTo(r.area)));
        if (home != -1) helpers.add(0, home);

        // only send anything if together they can cover the whole request
        Resources total = new Resources(0, 0, 0, 0);
        for (int c : helpers) total.add(left.get(c));
        if (!total.covers(r.needed)) return;

        Resources need = r.needed.copy();
        for (int c : helpers) {
            Resources has = left.get(c);
            Resources give = new Resources(
                    Math.min(has.teams, need.teams), Math.min(has.fuel, need.fuel),
                    Math.min(has.medicine, need.medicine), Math.min(has.food, need.food));
            if (give.teams + give.fuel + give.medicine + give.food == 0) continue;

            has.subtract(give);
            need.subtract(give);
            deliveries.add(new Delivery(centers.get(c), r.area, give));
        }
    }

    private boolean isAffected(Center center) {
        for (Request r : requests)
            if (center.served.contains(r.area)) return true;
        return false;
    }
}