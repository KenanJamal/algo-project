/**
 * One aid request sent by an area to the operations center.
 *
 * Example: "Douma needs 6 units of MEDICINE, priority 5, for 300 people".
 *
 * Simplification (stated in the report): a request is either served
 * completely or not at all. Half a request does not help anyone.
 */
public class Request {
    public final int id;
    public final Area area;
    public final Resource type;
    public final int amount;         // units needed
    public final int priority;       // 1 (low) .. 5 (critical)
    public final int beneficiaries;  // number of people helped

    public Request(int id, Area area, Resource type, int amount, int priority, int beneficiaries) {
        this.id = id;
        this.area = area;
        this.type = type;
        this.amount = amount;
        this.priority = priority;
        this.beneficiaries = beneficiaries;
    }

    /**
     * How valuable it is to serve this request.
     * Combines both things the assignment cares about: importance AND number of people.
     */
    public int value() {
        return priority * beneficiaries;
    }

    @Override
    public String toString() {
        return String.format("R%-2d %-11s %2d x %-9s prio %d, %3d people (value %4d)",
                id, area.name, amount, type, priority, beneficiaries, value());
    }
}
