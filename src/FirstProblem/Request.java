package FirstProblem;

public class Request {
    final Area area;
    final Resources needed;
    final int priority, beneficiaries;
    Request(Area area, Resources needed, int priority, int beneficiaries) {
        this.area = area; this.needed = needed;
        this.priority = priority; this.beneficiaries = beneficiaries;
    }

    // used in dp to sort over b then p
    long value() { return beneficiaries * 1_000_000L + priority; }
}