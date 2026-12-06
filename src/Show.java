/**
 * A show, such as a live performance on a stage.
 *
 * <p>A show shares the waiting line and the visit history with every other attraction,
 * but it disagrees with a ride about when it may run: a performance goes ahead whether or
 * not anybody is waiting, so an empty house still counts as a cycle. A show does not need
 * a technical inspection, so it does not implement the inspection contract.</p>
 */
public class Show extends Attraction {

    /**
     * Creates a show.
     *
     * @param attractionId     the unique identifier of the show
     * @param attractionName   the public name of the show
     * @param visitorsPerCycle how many visitors one performance can seat
     */
    public Show(String attractionId, String attractionName, int visitorsPerCycle) {
        super(attractionId, attractionName, visitorsPerCycle);
    }

    /**
     * A show runs whenever it has an operator, even with an empty queue.
     *
     * @return true when an operator is assigned
     */
    @Override
    public boolean canRunCycle() {
        return hasOperator();
    }

    /**
     * Explains why a performance was refused.
     *
     * @return the reason a cycle was refused
     */
    @Override
    public String refusalReason() {
        return "there is no operator assigned";
    }

    /**
     * Identifies this attraction as a show.
     *
     * @return the label "Show"
     */
    @Override
    public String getAttractionType() {
        return "Show";
    }
}