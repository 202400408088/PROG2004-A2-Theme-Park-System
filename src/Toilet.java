/**
 * A park facility that has to be inspected but is not an attraction.
 *
 * <p>The toilet shares no ancestor with a ride and has no waiting line, no history and no
 * cycle. It exists here to prove that the inspection contract really is reusable: a member
 * of staff inspects it through exactly the same method that inspects a ride.</p>
 */
public class Toilet implements Inspectable {

    private final String toiletName;
    private final String location;

    private boolean underInspection;
    private boolean open;
    private String lastInspectionResult;

    /**
     * Creates a toilet that is open and has never been inspected.
     *
     * @param toiletName the name shown on the park map
     * @param location   where in the park it is
     */
    public Toilet(String toiletName, String location) {
        if (toiletName == null || toiletName.trim().isEmpty()) {
            throw new IllegalArgumentException("A facility name is required.");
        }
        if (location == null || location.trim().isEmpty()) {
            throw new IllegalArgumentException("A facility location is required.");
        }
        this.toiletName = toiletName.trim();
        this.location = location.trim();
        this.underInspection = false;
        this.open = true;
        this.lastInspectionResult = "No inspection recorded";
    }

    /**
     * Reports the name used on an inspection record.
     *
     * @return the facility name
     */
    @Override
    public String getInspectableName() {
        return toiletName;
    }

    /**
     * Closes the toilet so that it cannot be used while it is being inspected.
     *
     * @param inspector the member of staff carrying out the inspection
     */
    @Override
    public void beginInspection(Staff inspector) {
        underInspection = true;
        // A facility is unusable while it is being inspected, so closing it is part of the
        // inspection rather than something the caller has to remember to do.
        open = false;
        String name = (inspector == null) ? "a member of staff" : inspector.getName();
        System.out.println("   [SAFETY] " + toiletName + " (" + location + ") is now CLOSED for inspection by "
                + name + ".");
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
        System.out.println("   [SAFETY] " + toiletName + " inspection result recorded: " + lastInspectionResult + ".");
    }

    /**
     * Reopens the toilet once the inspection is complete.
     */
    @Override
    public void endInspection() {
        underInspection = false;
        open = true;
        System.out.println("   [SAFETY] " + toiletName + " is REOPENED after inspection.");
    }

    /**
     * Reports whether an inspection is currently under way.
     *
     * @return true while the toilet is closed for inspection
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
     * Reports where the facility is.
     *
     * @return the location
     */
    public String getLocation() {
        return location;
    }

    /**
     * Reports whether the facility may currently be used.
     *
     * @return true when it is open
     */
    public boolean isOpen() {
        return open;
    }

    /**
     * Describes the facility and its current state.
     *
     * @return a readable description
     */
    @Override
    public String toString() {
        return "Facility | " + toiletName + " | Location: " + location + " | open: " + open
                + " | last inspection: " + lastInspectionResult;
    }
}