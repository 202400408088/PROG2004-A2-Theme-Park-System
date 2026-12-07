/**
 * A person who has come to the park to enjoy its attractions.
 *
 * <p>Beyond the shared details every person carries, a visitor holds the ticket type
 * that was bought at the gate. A visitor can also be compared with another visitor so
 * that a collection can present them in age order, and so that the park can count the
 * same person only once across the whole day.</p>
 */
public class Visitor extends Person implements Comparable<Visitor> {

    private static final String DEFAULT_TICKET_TYPE = "Standard Day Pass";

    private final String ticketType;

    /**
     * Creates a visitor with an explicit ticket type.
     *
     * @param id         the identifier, digits only
     * @param name       the visitor's name
     * @param age        the visitor's age
     * @param ticketType the ticket bought at the gate
     */
    public Visitor(String id, String name, int age, String ticketType) {
        super(id, name, age);
        if (ticketType == null || ticketType.trim().isEmpty()) {
            throw new IllegalArgumentException("A ticket type is required.");
        }
        this.ticketType = ticketType.trim();
    }

    /**
     * Creates a visitor who bought the standard ticket. This second way of building
     * the object keeps callers from repeating a default that rarely changes.
     *
     * @param id   the identifier, digits only
     * @param name the visitor's name
     * @param age  the visitor's age
     */
    public Visitor(String id, String name, int age) {
        this(id, name, age, DEFAULT_TICKET_TYPE);
    }

    /**
     * Reports the ticket this visitor holds.
     *
     * @return the ticket type
     */
    public String getTicketType() {
        return ticketType;
    }

    /**
     * Orders visitors by age, youngest first. Visitors of the same age are ordered by
     * identifier so the result is always the same.
     *
     * @param other the visitor to compare with
     * @return a negative number, zero or a positive number
     */
    @Override
    public int compareTo(Visitor other) {
        if (other == null) {
            throw new IllegalArgumentException("Cannot compare a visitor with null.");
        }
        if (getAge() < other.getAge()) {
            return -1;
        }
        if (getAge() > other.getAge()) {
            return 1;
        }
        // Same age, so the identifier decides; without this the order would depend on the
        // order the data happened to arrive in, and sorting the same list twice could differ.
        return getId().compareTo(other.getId());
    }

    /**
     * Identifies this object as a visitor.
     *
     * @return the label "Visitor"
     */
    @Override
    public String getPersonType() {
        return "Visitor";
    }

    /**
     * Describes the visitor with the shared details plus the ticket type.
     *
     * @return a readable description
     */
    @Override
    public String toString() {
        return super.toString() + " | Ticket: " + ticketType;
    }
}