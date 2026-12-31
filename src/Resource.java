/**
 * The four kinds of resources a relief center can send.
 *
 * Every center keeps a stock of each type in an int[4] array,
 * and we use ordinal() as the index:  stock[Resource.FOOD.ordinal()]
 */
public enum Resource {
    FIRST_AID,
    FUEL,
    MEDICINE,
    FOOD
}
