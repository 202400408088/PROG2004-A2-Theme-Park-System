/**
 * A person employed by the park.
 *
 * <p>A member of staff has a job title on top of the shared details. Staff are the only
 * people who can operate an attraction or carry out a safety inspection, and they do
 * both by working with objects rather than by knowing exactly what those objects are.</p>
 */
public class Staff extends Person {

    private static final String DEFAULT_ROLE = "Park Attendant";

    private final String role;

    /**
     * Creates a member of staff with an explicit job title.
     *
     * @param id   the identifier, digits only
     * @param name the employee's name
     * @param age  the employee's age
     * @param role the job title
     */
    public Staff(String id, String name, int age, String role) {
        super(id, name, age);
        if (role == null || role.trim().isEmpty()) {
            throw new IllegalArgumentException("A staff role is required.");
        }
        this.role = role.trim();
    }

    /**
     * Creates a member of staff with the general attendant title.
     *
     * @param id   the identifier, digits only
     * @param name the employee's name
     * @param age  the employee's age
     */
    public Staff(String id, String name, int age) {
        this(id, name, age, DEFAULT_ROLE);
    }

    /**
     * Reports the job title of this employee.
     *
     * @return the role
     */
    public String getRole() {
        return role;
    }

    /**
     * Starts an inspection and closes the item for its duration. The staff member asks
     * for the closing through the contract, so this works for a ride and for a toilet
     * without either of them being a special case here.
     *
     * @param target the item to be inspected
     */
    public void beginInspection(Inspectable target) {
        if (target == null) {
            System.out.println("   [INSPECTION] " + getName() + " has nothing to inspect.");
            return;
        }
        System.out.println("   [INSPECTION] " + getName() + " (" + role + ") starts inspecting "
                + target.getInspectableName() + ".");
        target.beginInspection(this);
    }

    /**
     * Records the outcome and reopens the item.
     *
     * @param target the item that was inspected
     * @param result a short description of the outcome
     */
    public void finishInspection(Inspectable target, String result) {
        if (target == null) {
            System.out.println("   [INSPECTION] " + getName() + " has nothing to finish.");
            return;
        }
        target.recordInspection(result);
        // The item is reopened only after the result has been recorded, so nothing can run
        // in the moment between the verdict and the reopening.
        target.endInspection();
        System.out.println("   [INSPECTION] " + getName() + " finished inspecting "
                + target.getInspectableName() + " with result: " + result + ".");
    }

    /**
     * Carries out a complete inspection in one call, which is the form the brief asks a
     * staff member to offer.
     *
     * @param target the item to be inspected
     * @param result a short description of the outcome
     */
    public void performInspection(Inspectable target, String result) {
        beginInspection(target);
        finishInspection(target, result);
    }

    /**
     * Identifies this object as a member of staff.
     *
     * @return the label "Staff"
     */
    @Override
    public String getPersonType() {
        return "Staff";
    }

    /**
     * Describes the employee with the shared details plus the job title.
     *
     * @return a readable description
     */
    @Override
    public String toString() {
        return super.toString() + " | Role: " + role;
    }
}