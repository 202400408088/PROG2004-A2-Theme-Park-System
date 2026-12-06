/**
 * Shared state and behaviour for every person the park knows about.
 *
 * <p>Every person has a numeric identifier, a name and an age. The constructor is the
 * only place those values are written, and it refuses anything that would leave the
 * object in an invalid state. Subclasses extend this class to add the information
 * that belongs to their own role in the park.</p>
 *
 * <p>Two person objects are treated as the same individual when their identifiers
 * match, which is what lets the park count a visitor only once no matter how many
 * times that visitor is represented in the system.</p>
 */
public abstract class Person {

    private static final int MIN_AGE = 0;
    private static final int MAX_AGE = 120;

    private final String id;
    private final String name;
    private final int age;

    /**
     * Creates a valid person.
     *
     * @param id   the identifier, digits only
     * @param name the person's name, not blank
     * @param age  the person's age, between 0 and 120
     */
    public Person(String id, String name, int age) {
        this.id = validateId(id);
        this.name = validateName(name);
        this.age = validateAge(age);
    }

    /**
     * Checks that an identifier contains digits only.
     *
     * @param id the identifier supplied by the caller
     * @return the identifier without surrounding spaces
     */
    private static String validateId(String id) {
        // Nothing is stored until every check has passed, so a half-valid person cannot exist.
        if (id == null) {
            throw new IllegalArgumentException("A person identifier is required.");
        }
        String trimmed = id.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("A person identifier cannot be blank.");
        }
        // Digits are checked one character at a time rather than with Integer.parseInt, because
        // that method would also accept a leading sign and would fail on a very long identifier.
        for (int index = 0; index < trimmed.length(); index++) {
            if (!Character.isDigit(trimmed.charAt(index))) {
                throw new IllegalArgumentException("A person identifier must contain digits only: " + id);
            }
        }
        return trimmed;
    }

    /**
     * Checks that a name holds at least one visible character.
     *
     * @param name the name supplied by the caller
     * @return the name without surrounding spaces
     */
    private static String validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("A person name is required.");
        }
        return name.trim();
    }

    /**
     * Checks that an age is realistic for a park visitor or employee.
     *
     * @param age the age supplied by the caller
     * @return the accepted age
     */
    private static int validateAge(int age) {
        if (age < MIN_AGE || age > MAX_AGE) {
            throw new IllegalArgumentException("An age must be between " + MIN_AGE + " and " + MAX_AGE + ": " + age);
        }
        return age;
    }

    /**
     * Reports the identifier of this person.
     *
     * @return the identifier, digits only
     */
    public String getId() {
        return id;
    }

    /**
     * Reports the name of this person.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Reports the age of this person.
     *
     * @return the age in years
     */
    public int getAge() {
        return age;
    }

    /**
     * Reports which kind of person this is, for display purposes.
     *
     * @return a short label such as "Staff" or "Visitor"
     */
    public abstract String getPersonType();

    /**
     * Two people are the same individual when they are the same kind of person and
     * their identifiers match. Identifier equality keeps a visitor counted once even
     * when two separate objects describe that visitor.
     *
     * @param other the object to compare with
     * @return true when both describe the same person
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        Person otherPerson = (Person) other;
        return id.equals(otherPerson.id);
    }

    /**
     * Produces a hash code consistent with {@link #equals(Object)}, so that a hash
     * based collection can recognise a duplicate visitor.
     *
     * @return the hash code of the identifier
     */
    @Override
    public int hashCode() {
        return id.hashCode();
    }

    /**
     * Describes the person with every piece of shared information.
     *
     * @return a readable description
     */
    @Override
    public String toString() {
        return getPersonType() + " | ID: " + id + " | Name: " + name + " | Age: " + age;
    }
}