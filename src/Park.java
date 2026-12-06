import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The whole park, seen as one collection of attractions.
 *
 * <p>The park keeps its attractions in a map keyed by identifier, so any attraction can be
 * found in a single step rather than by walking the whole collection. It can also report
 * how many seats each attraction has filled, and how many different visitors the park has
 * admitted across the day.</p>
 */
public class Park {

    private final Map<String, Attraction> attractions;

    /**
     * Creates an empty park.
     */
    public Park() {
        this.attractions = new HashMap<String, Attraction>();
    }

    /**
     * Adds an attraction to the park and reports what happened.
     *
     * @param attraction the attraction to add
     * @return true when the attraction was added
     */
    public boolean register(Attraction attraction) {
        // A null argument is refused rather than stored, so the map never holds a broken entry.
        if (attraction == null) {
            System.out.println("   [PARK] Nothing registered: no attraction was given.");
            return false;
        }
        String id = attraction.getAttractionId();
        // The identifier is the key, so a second attraction with the same identifier would silently
        // replace the first one; it is refused here instead.
        if (attractions.containsKey(id)) {
            System.out.println("   [PARK] WARNING: an attraction with identifier " + id
                    + " is already registered; " + attraction.getAttractionName() + " was not added.");
            return false;
        }
        attractions.put(id, attraction);
        System.out.println("   [PARK] Registered " + attraction.getAttractionType() + " " + id + " - "
                + attraction.getAttractionName() + ".");
        return true;
    }

    /**
     * Adds an attraction without writing a log line, used when the park is read back from
     * storage.
     *
     * @param attraction the attraction to restore
     * @return true when the attraction was restored
     */
    public boolean restore(Attraction attraction) {
        if (attraction == null || attractions.containsKey(attraction.getAttractionId())) {
            return false;
        }
        attractions.put(attraction.getAttractionId(), attraction);
        return true;
    }

    /**
     * Finds an attraction directly from its identifier.
     *
     * @param attractionId the identifier to look up
     * @return the attraction, or null when the park has no such identifier
     */
    public Attraction find(String attractionId) {
        if (attractionId == null) {
            return null;
        }
        return attractions.get(attractionId.trim());
    }

    /**
     * Finds an attraction and reports the result on the console.
     *
     * @param attractionId the identifier to look up
     * @return the attraction, or null when it was not found
     */
    public Attraction lookUp(String attractionId) {
        Attraction found = find(attractionId);
        if (found == null) {
            System.out.println("   [PARK] Lookup " + attractionId + ": no attraction with that identifier.");
        } else {
            System.out.println("   [PARK] Lookup " + attractionId + ": " + found.getAttractionType()
                    + " - " + found.getAttractionName() + ".");
        }
        return found;
    }

    /**
     * Reports how many seats one attraction has filled. The same visitor attending twice
     * counts as two seats.
     *
     * @param attractionId the identifier to report on
     * @return the number of seats filled, or -1 when the attraction is unknown
     */
    public int seatsServed(String attractionId) {
        Attraction found = find(attractionId);
        if (found == null) {
            return -1;
        }
        return found.getHistorySize();
    }

    /**
     * Reports how many different visitors the park has admitted across the day, counting
     * a visitor who attended several attractions only once.
     *
     * @return the number of distinct visitors
     */
    public int distinctVisitorCount() {
        // A set drops duplicates, and Visitor decides equality by identifier, so one person who
        // visited three attractions still counts once.
        Set<Visitor> distinct = new HashSet<Visitor>();
        for (Attraction attraction : attractions.values()) {
            distinct.addAll(attraction.getServedVisitors());
        }
        return distinct.size();
    }

    /**
     * Prints every attraction with its current counts.
     */
    public void displayAttractions() {
        System.out.println("   [PARK] " + attractions.size() + " attraction(s) registered:");
        if (attractions.isEmpty()) {
            System.out.println("      (none)");
            return;
        }
        for (Attraction attraction : attractions.values()) {
            System.out.println("      " + attraction);
        }
    }

    /**
     * Prints the seats filled by each attraction and the distinct visitor total.
     */
    public void displayVisitorStatistics() {
        System.out.println("   [PARK] Seats served per attraction:");
        for (Attraction attraction : attractions.values()) {
            System.out.println("      " + attraction.getAttractionId() + " " + attraction.getAttractionName()
                    + ": " + attraction.getHistorySize() + " seat(s)");
        }
        System.out.println("   [PARK] Distinct visitors admitted today: " + distinctVisitorCount() + ".");
    }

    /**
     * Reports every attraction in the park, used when saving the park.
     *
     * @return a copy of the attraction collection
     */
    public List<Attraction> getAllAttractions() {
        return new ArrayList<Attraction>(attractions.values());
    }

    /**
     * Reports how many attractions the park holds.
     *
     * @return the number of attractions
     */
    public int size() {
        return attractions.size();
    }
}