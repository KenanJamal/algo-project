import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * PROBLEM 1 - PART 4: Asking other centers for help.
 *
 * After every center served its own areas (Part 3), some requests are still
 * unserved because the local center ran out. Other centers may have stock left over
 * (their own areas are already served). We borrow from them.
 *
 * Greedy strategy (two greedy choices):
 *   1) Most important request first   (largest priority * people)
 *   2) For that request, take stock from the NEAREST center first, then the next nearest, ...
 *      -> the drone travels the shortest distance, so help arrives fastest.
 *   A request is only served if the centers together have enough for ALL of it.
 *
 * Time:  sort requests  u log u
 *        for each request, sort k centers by distance  k log k
 *   T(u, k) = u log u + u * k log k   =>   O(u log u + u k log k)
 */
public class CrossCenterHelp {

    /** One drone trip: 'amount' units sent from 'from' to the area of 'request'. */
    public static class Delivery {
        public final Request request;
        public final Center from;
        public final int amount;
        public final double distance;

        Delivery(Request request, Center from, int amount, double distance) {
            this.request = request;
            this.from = from;
            this.amount = amount;
            this.distance = distance;
        }
    }

    public static class Result {
        public final List<Delivery> deliveries = new ArrayList<>();
        public final List<Request> stillUnserved = new ArrayList<>();
    }

    /** Uses and updates center.remaining. */
    public static Result help(List<Request> unserved, List<Center> centers) {
        Result result = new Result();

        List<Request> queue = new ArrayList<>(unserved);
        Collections.sort(queue, new Comparator<Request>() {
            public int compare(Request a, Request b) {
                return b.value() - a.value();               // most important first
            }
        });

        for (final Request r : queue) {
            int t = r.type.ordinal();

            // Is there enough in ALL centers together? If not, we can't fully serve it.
            int available = 0;
            for (Center c : centers) available += c.remaining[t];
            if (available < r.amount) {
                result.stillUnserved.add(r);
                continue;
            }

            // Nearest centers first.
            List<Center> byDistance = new ArrayList<>(centers);
            Collections.sort(byDistance, new Comparator<Center>() {
                public int compare(Center a, Center b) {
                    return Double.compare(a.distanceTo(r.area), b.distanceTo(r.area));
                }
            });

            int need = r.amount;
            for (Center c : byDistance) {
                if (need == 0) break;
                int give = Math.min(need, c.remaining[t]);
                if (give > 0) {
                    c.remaining[t] -= give;
                    need -= give;
                    result.deliveries.add(new Delivery(r, c, give, c.distanceTo(r.area)));
                }
            }
        }
        return result;
    }
}
