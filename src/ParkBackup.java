import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

/**
 * Backs the park up to a text file and reads it back again.
 *
 * <p>The file holds one record per line. Every line starts with a record type, and the
 * values that follow are separated by commas. Attractions are written first so that the
 * visitor lines that follow can be attached to an attraction that already exists.</p>
 *
 * <p>Storage is not perfectly reliable, so none of the methods here let a problem escape:
 * a missing file, an unreadable file and a malformed line are each reported and the rest of
 * the data is kept. Every file is opened in a try-with-resources block, which closes it
 * whether the work succeeds or fails.</p>
 */
public class ParkBackup {

    private static final String RECORD_ATTRACTION = "ATTRACTION";
    private static final String RECORD_WAITING = "WAITING";
    private static final String RECORD_SERVED = "SERVED";
    private static final String SEPARATOR = ",";

    /**
     * Prevents the class from being instantiated, since it only offers static operations.
     */
    private ParkBackup() {
    }

    /**
     * Writes the whole park, including every waiting visitor and every served visitor.
     *
     * @param park     the park to save
     * @param fileName the file to write
     * @return true when the file was written completely
     */
    public static boolean save(Park park, String fileName) {
        if (park == null || fileName == null || fileName.trim().isEmpty()) {
            System.out.println("   [BACKUP] Save failed: the park or the file name is missing.");
            return false;
        }
        int attractionCount = 0;
        int waitingCount = 0;
        int servedCount = 0;
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            for (Attraction attraction : park.getAllAttractions()) {
                writer.write(attractionRecord(attraction));
                writer.newLine();
                attractionCount++;
            }
            for (Attraction attraction : park.getAllAttractions()) {
                for (Visitor visitor : attraction.getWaitingVisitors()) {
                    writer.write(visitorRecord(RECORD_WAITING, attraction, visitor));
                    writer.newLine();
                    waitingCount++;
                }
                for (Visitor visitor : attraction.getServedVisitors()) {
                    writer.write(visitorRecord(RECORD_SERVED, attraction, visitor));
                    writer.newLine();
                    servedCount++;
                }
            }
            System.out.println("   [BACKUP] Saved " + attractionCount + " attraction(s), " + waitingCount
                    + " waiting and " + servedCount + " served record(s) to " + fileName + ".");
            return true;
        } catch (IOException exception) {
            System.out.println("   [BACKUP] Could not write " + fileName + ": " + exception.getMessage() + ".");
            return false;
        }
    }

    /**
     * Reads a park back from a file. A missing file produces an empty park rather than a
     * crash, and a malformed line is reported and skipped so that one bad record does not
     * cost the rest of the park.
     *
     * @param fileName the file to read
     * @return the restored park, which is empty when nothing could be read
     */
    public static Park load(String fileName) {
        Park park = new Park();
        if (fileName == null || fileName.trim().isEmpty()) {
            System.out.println("   [RESTORE] Restore failed: no file name was given. An empty park was created.");
            return park;
        }
        File file = new File(fileName);
        if (!file.exists()) {
            System.out.println("   [RESTORE] The file " + fileName + " does not exist. An empty park was created.");
            return park;
        }
        if (!file.canRead()) {
            System.out.println("   [RESTORE] The file " + fileName + " cannot be read. An empty park was created.");
            return park;
        }

        int attractionCount = 0;
        int waitingCount = 0;
        int servedCount = 0;
        int skippedCount = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] fields = line.split(SEPARATOR, -1);
                // Each line is guarded on its own, so one damaged line costs one record and never
                // the rest of the file. The limit -1 keeps empty trailing fields, which is what lets
                // an attraction with no operator be recognised as such.
                try {
                    if (RECORD_ATTRACTION.equals(fields[0])) {
                        Attraction attraction = readAttraction(fields);
                        if (park.restore(attraction)) {
                            attractionCount++;
                        } else {
                            skippedCount++;
                            System.out.println("   [RESTORE] Line " + lineNumber
                                    + " was skipped: attraction " + attraction.getAttractionId()
                                    + " is duplicated.");
                        }
                    } else if (RECORD_WAITING.equals(fields[0]) || RECORD_SERVED.equals(fields[0])) {
                        if (readVisitorLine(park, fields, lineNumber)) {
                            if (RECORD_WAITING.equals(fields[0])) {
                                waitingCount++;
                            } else {
                                servedCount++;
                            }
                        } else {
                            skippedCount++;
                        }
                    } else {
                        skippedCount++;
                        System.out.println("   [RESTORE] Line " + lineNumber
                                + " was skipped: unknown record type " + fields[0] + ".");
                    }
                } catch (RuntimeException exception) {
                    skippedCount++;
                    System.out.println("   [RESTORE] Line " + lineNumber + " was skipped because it is malformed ("
                            + exception.getMessage() + ").");
                }
            }
            System.out.println("   [RESTORE] Restored " + attractionCount + " attraction(s), " + waitingCount
                    + " waiting and " + servedCount + " served record(s) from " + fileName
                    + "; " + skippedCount + " line(s) skipped.");
            return park;
        } catch (IOException exception) {
            System.out.println("   [RESTORE] Could not read " + fileName + ": " + exception.getMessage()
                    + ". The park holds whatever was read before the failure.");
            return park;
        }
    }

    /**
     * Builds one attraction record.
     *
     * @param attraction the attraction to write
     * @return the record as a single line
     */
    private static String attractionRecord(Attraction attraction) {
        Staff operator = attraction.getOperator();
        String operatorId = (operator == null) ? "" : operator.getId();
        String operatorName = (operator == null) ? "" : operator.getName();
        String operatorAge = (operator == null) ? "" : String.valueOf(operator.getAge());
        String operatorRole = (operator == null) ? "" : operator.getRole();
        String inspectionResult = "";
        if (attraction instanceof Ride) {
            inspectionResult = ((Ride) attraction).getLastInspectionResult();
        }
        return RECORD_ATTRACTION
                + SEPARATOR + attraction.getAttractionType()
                + SEPARATOR + attraction.getAttractionId()
                + SEPARATOR + attraction.getAttractionName()
                + SEPARATOR + attraction.getVisitorsPerCycle()
                + SEPARATOR + attraction.getCyclesRun()
                + SEPARATOR + operatorId
                + SEPARATOR + operatorName
                + SEPARATOR + operatorAge
                + SEPARATOR + operatorRole
                + SEPARATOR + inspectionResult;
    }

    /**
     * Builds one visitor record attached to an attraction.
     *
     * @param recordType the record type to write
     * @param attraction the attraction the visitor belongs to
     * @param visitor    the visitor to write
     * @return the record as a single line
     */
    private static String visitorRecord(String recordType, Attraction attraction, Visitor visitor) {
        return recordType
                + SEPARATOR + attraction.getAttractionId()
                + SEPARATOR + visitor.getId()
                + SEPARATOR + visitor.getName()
                + SEPARATOR + visitor.getAge()
                + SEPARATOR + visitor.getTicketType();
    }

    /**
     * Rebuilds an attraction from an attraction record.
     *
     * @param fields the fields of the record
     * @return the restored attraction
     */
    private static Attraction readAttraction(String[] fields) {
        if (fields.length < 6) {
            throw new IllegalArgumentException("an attraction record needs at least six fields");
        }
        String type = fields[1];
        String id = fields[2];
        String name = fields[3];
        int perCycle = Integer.parseInt(fields[4]);
        int cycles = Integer.parseInt(fields[5]);

        Attraction attraction;
        if ("Ride".equals(type)) {
            attraction = new Ride(id, name, perCycle);
        } else if ("Show".equals(type)) {
            attraction = new Show(id, name, perCycle);
        } else {
            throw new IllegalArgumentException("unknown attraction type " + type);
        }
        attraction.restoreCycleCount(cycles);

        if (fields.length >= 10 && !fields[6].trim().isEmpty()) {
            int operatorAge = Integer.parseInt(fields[8]);
            Staff operator = new Staff(fields[6], fields[7], operatorAge, fields[9]);
            attraction.assignOperator(operator);
        }
        if (attraction instanceof Ride && fields.length >= 11) {
            ((Ride) attraction).restoreInspectionResult(fields[10]);
        }
        return attraction;
    }

    /**
     * Attaches one waiting or served visitor to the attraction named in the record.
     *
     * @param park       the park being restored
     * @param fields     the fields of the record
     * @param lineNumber the line the record came from, used in messages
     * @return true when the visitor was attached
     */
    private static boolean readVisitorLine(Park park, String[] fields, int lineNumber) {
        if (fields.length < 6) {
            System.out.println("   [RESTORE] Line " + lineNumber
                    + " was skipped because it is malformed (a visitor record needs six fields).");
            return false;
        }
        Attraction attraction = park.find(fields[1]);
        if (attraction == null) {
            System.out.println("   [RESTORE] Line " + lineNumber + " was skipped: attraction " + fields[1]
                    + " has not been read yet.");
            return false;
        }
        int age = Integer.parseInt(fields[4]);
        Visitor visitor = new Visitor(fields[2], fields[3], age, fields[5]);
        if (RECORD_WAITING.equals(fields[0])) {
            attraction.restoreWaitingVisitor(visitor);
        } else {
            attraction.restoreServedVisitor(visitor);
        }
        return true;
    }
}