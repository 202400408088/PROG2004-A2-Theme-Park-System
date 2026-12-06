/**
 * Something a member of staff can inspect, whether or not it is an attraction.
 *
 * <p>The contract holds only what any inspection needs: the name of the thing being
 * inspected, a way of closing it while the inspection is under way, a way of recording
 * the outcome, and a way of reporting the current state. Anything about running an
 * attraction stays out of this contract, because a toilet has to honour it as well.</p>
 */
public interface Inspectable {

    /**
     * Reports the name shown to the inspector.
     *
     * @return the name of the inspectable item
     */
    String getInspectableName();

    /**
     * Closes the item for the duration of an inspection.
     *
     * @param inspector the member of staff carrying out the inspection
     */
    void beginInspection(Staff inspector);

    /**
     * Stores the outcome of the inspection that just finished.
     *
     * @param result a short description of the outcome
     */
    void recordInspection(String result);

    /**
     * Reopens the item once the inspection is complete.
     */
    void endInspection();

    /**
     * Reports whether an inspection is currently under way.
     *
     * @return true while the item is closed for inspection
     */
    boolean isUnderInspection();

    /**
     * Reports the outcome of the most recent inspection.
     *
     * @return the recorded result, or a message saying none was recorded
     */
    String getLastInspectionResult();
}