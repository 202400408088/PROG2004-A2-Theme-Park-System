/**
 * A ride, such as a roller coaster or a merry-go-round.
 *
 * <p>A ride only runs when there is somebody to serve: it does nothing while its line is
 * empty. It also has to be safe, so it can be inspected, and while an inspection is under
 * way it is closed and cannot run.</p>
 */
public class Ride extends Attraction implements Inspectable {

    private boolean underInspection;
    private boolean open;
    private String lastInspectionResult;

    /**
     * Creates a ride that is open and has never been inspected.
     *
     * @param attractionId     the unique identifier of the ride
     * @param attractionName   the public name of the ride
     * @param visitorsPerCycle how many visitors one dispatch can take
     */
    public Ride(String attractionId, String attractionName, int visitorsPerCycle) {
        super(attractionId, attractionName, visitorsPerCycle);
        this.underInspection = false;
        this.open = true;
        this.lastInspectionResult = "No inspection recorded";
    }

    /**
     * A ride runs only when it has an operator, is open, and somebody is waiting.
     *
     * @return true when a dispatch may go ahead
     */
    @Override
    public boolean canRunCycle() {
        // All three must hold at once: a ride with nobody to drive it, a closed ride, and an empty
        // line are three different reasons to do nothing.
        return hasOperator() && open && hasWaitingVisitors();
    }

    /**
     * Explains which of the ride's conditions is not met.
     *
     * @return the reason a cycle was refused
     */
    @Override
    public String refusalReason() {
        // The order matters: an unstaffed ride is reported first, and a ride closed for inspection
        // says so even when its line is empty, because that is the reason a visitor would be given.
        if (!hasOperator()) {
            return "there is no operator assigned";
        }
        if (!open) {
            return "it is closed for inspection";
        }
        return "no visitors are waiting";
    }

    /**
     * Identifies this attraction as a ride.
     *
     * @return the label "Ride"
     */
    @Override
    public String getAttractionType() {
        return "Ride";
    }

    /**
     * Reports whether the ride may currently be used.
     *
     * @return true when the ride is open
     */
    public boolean isOpen() {
        return open;
    }

    /**
     * Closes the ride so that it cannot be used while it is being inspected.
     *
     * @param inspector the member of staff carrying out the inspection
     */
    @Override
    public void beginInspection(Staff inspector) {
        underInspection = true;
        open = false;
        String name = (inspector == null) ? "a member of staff" : inspector.getName();
        System.out.println("   [SAFETY] " + getAttractionName() + " is now CLOSED for inspection by " + name + ".");
    }

    /**
     * Stores the outcome of the inspection.
     *
     * @param result a short description of the outcome
     */
    @Override
    public void recordInspection(String result) {
        if (result == null || result.trim().isEmpty()) {
            lastInspectionResult = "Inspection finished without a recorded result";
        } else {
            lastInspectionResult = result.trim();
        }
        System.out.println("   [SAFETY] " + getAttractionName() + " inspection result recorded: " + lastInspectionResult + ".");
    }

    /**
     * Reopens the ride once the inspection is complete.
     */
    @Override
    public void endInspection() {
        underInspection = false;
        open = true;
        System.out.println("   [SAFETY] " + getAttractionName() + " is REOPENED after inspection.");
    }

    /**
     * Reports whether an inspection is currently under way.
     *
     * @return true while the ride is closed for inspection
     */
    @Override
    public boolean isUnderInspection() {
        return underInspection;
    }

    /**
     * Reports the outcome of the most recent inspection.
     *
     * @return the recorded result
     */
    @Override
    public String getLastInspectionResult() {
        return lastInspectionResult;
    }

    /**
     * Reports the name used on an inspection record.
     *
     * @return the public name of the ride
     */
    @Override
    public String getInspectableName() {
        return getAttractionName();
    }

    /**
     * Prints the current state of the ride.
     */
    public void displayStatus() {
        System.out.println("   [STATUS] " + getAttractionName() + " | open: " + open
                + " | under inspection: " + underInspection
                + " | operator: " + (hasOperator() ? getOperator().getName() : "none")
                + " | last inspection: " + lastInspectionResult);
    }

    /**
     * Restores the last inspection result when the park is read back from storage.
     *
     * @param result the saved result, which may be empty
     */
    public void restoreInspectionResult(String result) {
        if (result != null && !result.trim().isEmpty()) {
            this.lastInspectionResult = result.trim();
        }
    }
}