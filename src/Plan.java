import java.util.ArrayList;
import java.util.List;

/**
 * The answer of a resource-distribution algorithm: which requests we decided to serve.
 */
public class Plan {
    public final List<Request> chosen;

    public Plan(List<Request> chosen) {
        this.chosen = new ArrayList<>(chosen);
    }

    public int totalValue() {
        int sum = 0;
        for (Request r : chosen) sum += r.value();
        return sum;
    }

    public int people() {
        int sum = 0;
        for (Request r : chosen) sum += r.beneficiaries;
        return sum;
    }

    /** Units of each resource this plan uses. */
    public int[] used() {
        int[] used = new int[Resource.values().length];
        for (Request r : chosen) used[r.type.ordinal()] += r.amount;
        return used;
    }

    /** A plan is valid only if it never uses more than the stock. */
    public boolean fits(int[] stock) {
        int[] used = used();
        for (int t = 0; t < used.length; t++) {
            if (used[t] > stock[t]) return false;
        }
        return true;
    }
}
