package FirstProblem;

// one shipment: which center sends how much to which area
public class Delivery {
    final Center from;
    final Area to;
    final Resources amount;
    Delivery(Center from, Area to, Resources amount) { this.from = from; this.to = to; this.amount = amount; }
}
