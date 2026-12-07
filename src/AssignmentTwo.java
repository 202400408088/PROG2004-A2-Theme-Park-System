import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The scripted demonstration of the theme park management system.
 *
 * <p>The program has no screen and no menus, so the console output is the only window into
 * the running system. Every part of the brief is demonstrated in its own section, and each
 * section builds the objects it needs so that it can be followed on its own.</p>
 */
public class AssignmentTwo {

    private static final String BACKUP_FILE = "park-backup.txt";
    private static final String CORRUPTED_FILE = "park-corrupted.txt";
    private static final String MISSING_FILE = "park-missing.txt";

    /**
     * Runs the demonstration.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        printBanner();

        // Part 1 - Modelling the park's people
        partOne();

        // Part 2 - Modelling the park's attractions
        partTwo();

        // Part 3 - The waiting line
        partThree();

        // Part 4 - The visit history
        partFour();

        // Part 5 - Operating an attraction
        partFive();

        // Part 6 - Managing the park
        partSix();

        // Part 7 - Backing up and restoring the park
        partSeven();

        // Part 8 - Running the park concurrently
        partEight();

        System.out.println();
        System.out.println("=========================================================");
        System.out.println(" End of demonstration.");
        System.out.println("=========================================================");
    }

    /**
     * Part 1: creates staff and visitors, prints them, and orders the visitors by age.
     */
    private static void partOne() {
        printSection("PART 1 - MODELLING THE PARK'S PEOPLE");
        List<Visitor> visitors = createVisitors();
        List<Staff> staff = createStaff();
        Visitor amelia = visitors.get(0);

        System.out.println(" Staff on duty:");
        for (Staff member : staff) {
            System.out.println("   " + member);
        }
        System.out.println(" Visitors at the gate:");
        for (Visitor visitor : visitors) {
            System.out.println("   " + visitor);
        }

        System.out.println(" Visitors ordered by age, youngest first:");
        Collections.sort(visitors);
        for (Visitor visitor : visitors) {
            System.out.println("   age " + visitor.getAge() + " - " + visitor.getName()
                    + " (id " + visitor.getId() + ")");
        }

        Visitor secondCopy = new Visitor("2001", "Amelia Ford", 34, "Day Pass");
        System.out.println(" A second object describing the same visitor is recognised as the same person: "
                + secondCopy.equals(amelia) + ".");
    }

    /**
     * Part 2: creates a ride, a show and a toilet, changes the operator, and inspects both a
     * ride and a toilet.
     */
    private static void partTwo() {
        printSection("PART 2 - MODELLING THE PARK'S ATTRACTIONS");

        Ride coaster = new Ride("R1", "Thunder Coaster", 4);
        Show magicShow = new Show("S1", "Starlight Magic", 6);
        Toilet plazaToilet = new Toilet("Main Plaza Toilet", "Main Plaza");

        Staff ana = new Staff("1001", "Ana Ruiz", 34, "Ride Operator");
        Staff omar = new Staff("1002", "Omar Haddad", 45, "Safety Inspector");
        Staff nia = new Staff("1003", "Nia Patel", 29, "Show Host");

        System.out.println(" One ride, one show and one facility were created:");
        System.out.println("   " + coaster);
        System.out.println("   " + magicShow);
        System.out.println("   " + plazaToilet);

        System.out.println(" Assigning and removing an operator:");
        coaster.assignOperator(ana);
        coaster.displayStatus();
        coaster.removeOperator();
        coaster.displayStatus();
        coaster.assignOperator(ana);
        magicShow.assignOperator(nia);

        System.out.println(" A staff member inspects a toilet through the same shared contract:");
        omar.performInspection(plazaToilet, "Passed - cleaned and stocked");

        System.out.println(" A ride is closed while it is inspected, so it refuses to run:");
        omar.beginInspection(coaster);
        coaster.displayStatus();
        coaster.runCycle();
        omar.finishInspection(coaster, "Passed - brakes and restraints checked");
        coaster.displayStatus();
        System.out.println(" The ride is open again: " + coaster.isOpen() + ".");
    }

    /**
     * Part 3: adds visitors to a waiting line, prints it, serves the next visitor, and
     * prints it again.
     */
    private static void partThree() {
        printSection("PART 3 - THE WAITING LINE");
        Ride coaster = new Ride("R1", "Thunder Coaster", 2);
        coaster.assignOperator(new Staff("1001", "Ana Ruiz", 34, "Ride Operator"));
        List<Visitor> visitors = createVisitors();

        for (int index = 0; index < 4; index++) {
            coaster.addVisitorToLine(visitors.get(index));
        }
        coaster.displayWaitingLine();

        Visitor firstServed = coaster.serveNextVisitor();
        if (firstServed != null) {
            System.out.println(" " + firstServed.getName() + " joined first and was served first.");
        }
        coaster.displayWaitingLine();

        coaster.serveNextVisitor();
        coaster.serveNextVisitor();
        coaster.serveNextVisitor();
        coaster.displayWaitingLine();
        System.out.println(" Serving again with an empty line shows the failure message:");
        coaster.serveNextVisitor();
    }

    /**
     * Part 4: records visitors in a history, looks one up, reports the count, and prints the
     * history in two different orders.
     */
    private static void partFour() {
        printSection("PART 4 - THE VISIT HISTORY");
        Show magicShow = new Show("S1", "Starlight Magic", 6);
        List<Visitor> visitors = createVisitors();

        for (int index = 0; index < 4; index++) {
            magicShow.recordVisit(visitors.get(index));
        }
        System.out.println(" A visitor served again is recorded again, because the history allows repeats:");
        magicShow.recordVisit(visitors.get(1));

        magicShow.displayHistory();
        magicShow.checkVisitorInHistory(visitors.get(2));
        magicShow.checkVisitorInHistory(new Visitor("2999", "Ghost Guest", 30));
        System.out.println(" History size: " + magicShow.getHistorySize() + " record(s).");

        magicShow.displayHistoryByAge();
        magicShow.displayHistoryByNameThenAge();
    }

    /**
     * Part 5: runs cycles on a ride and a show, including the cases where the ride refuses
     * and the case where the show performs to an empty house.
     */
    private static void partFive() {
        printSection("PART 5 - OPERATING AN ATTRACTION");
        Ride coaster = new Ride("R1", "Thunder Coaster", 2);
        Staff ana = new Staff("1001", "Ana Ruiz", 34, "Ride Operator");
        Staff omar = new Staff("1002", "Omar Haddad", 45, "Safety Inspector");
        List<Visitor> visitors = createVisitors();

        System.out.println(" Before anything runs:");
        System.out.println("   " + coaster);
        System.out.println(" A ride with no operator refuses to run:");
        coaster.runCycle();

        coaster.assignOperator(ana);
        System.out.println(" A ride with an empty line refuses to run:");
        coaster.runCycle();

        for (int index = 0; index < 5; index++) {
            coaster.addVisitorToLine(visitors.get(index));
        }
        coaster.displayWaitingLine();
        coaster.runCycle();
        coaster.runCycle();
        coaster.runCycle();
        coaster.displayHistory();
        coaster.displayWaitingLine();
        System.out.println(" Cycles run so far: " + coaster.getCyclesRun() + ".");

        System.out.println(" A ride closed for inspection refuses to run:");
        omar.beginInspection(coaster);
        coaster.runCycle();
        omar.finishInspection(coaster, "Passed - tracks clear");

        Show magicShow = new Show("S1", "Starlight Magic", 3);
        magicShow.assignOperator(new Staff("1003", "Nia Patel", 29, "Show Host"));
        System.out.println(" A show runs to an empty house, and that still counts as a cycle:");
        magicShow.runCycle();
        magicShow.displayHistory();
        System.out.println(" Cycles run by the show: " + magicShow.getCyclesRun() + ".");
    }

    /**
     * Part 6: registers several attractions, looks one up by identifier, reports the seats
     * each one filled, and reports the distinct visitors across the park.
     */
    private static void partSix() {
        printSection("PART 6 - MANAGING THE PARK");
        Park park = new Park();
        Ride coaster = new Ride("R1", "Thunder Coaster", 3);
        Show magicShow = new Show("S1", "Starlight Magic", 3);
        Ride carousel = new Ride("R2", "Sunset Carousel", 3);

        coaster.assignOperator(new Staff("1001", "Ana Ruiz", 34, "Ride Operator"));
        magicShow.assignOperator(new Staff("1003", "Nia Patel", 29, "Show Host"));
        carousel.assignOperator(new Staff("1004", "Liam Chen", 41, "Ride Operator"));

        List<Visitor> visitors = createVisitors();
        coaster.addVisitorToLine(visitors.get(0));
        coaster.addVisitorToLine(visitors.get(1));
        coaster.addVisitorToLine(visitors.get(2));
        coaster.runCycle();

        magicShow.addVisitorToLine(visitors.get(0));
        magicShow.addVisitorToLine(visitors.get(1));
        magicShow.addVisitorToLine(visitors.get(3));
        magicShow.runCycle();

        carousel.addVisitorToLine(visitors.get(1));
        carousel.runCycle();

        park.register(coaster);
        park.register(magicShow);
        park.register(carousel);
        System.out.println(" Registering a second attraction with the same identifier is refused:");
        park.register(new Ride("R1", "Duplicate Coaster", 2));

        park.displayAttractions();
        park.lookUp("S1");
        park.lookUp("X9");
        park.displayVisitorStatistics();
    }

    /**
     * Part 7: saves a park, reads it back, compares the two, and copes with a missing file
     * and a damaged file.
     */
    private static void partSeven() {
        printSection("PART 7 - BACKING UP AND RESTORING THE PARK");
        Park original = buildDemoPark();
        System.out.println(" The park before the backup:");
        original.displayAttractions();

        ParkBackup.save(original, BACKUP_FILE);
        Park restored = ParkBackup.load(BACKUP_FILE);

        System.out.println(" The park after being read back:");
        restored.displayAttractions();
        compareParks(original, restored);

        System.out.println(" The restored ride can still run, so the park is a working park again:");
        Attraction restoredRide = restored.find("R1");
        if (restoredRide != null) {
            restoredRide.runCycle();
        }

        System.out.println(" Case 1 - the file does not exist:");
        ParkBackup.load(MISSING_FILE);

        System.out.println(" Case 2 - the file holds two good records and two bad lines:");
        writeCorruptedFile(CORRUPTED_FILE);
        Park recovered = ParkBackup.load(CORRUPTED_FILE);
        System.out.println(" The park recovered from the damaged file holds " + recovered.size()
                + " attraction(s).");
    }

    /**
     * Part 8: runs a ride and a show at the same time and reports the park-wide total.
     */
    private static void partEight() {
        printSection("PART 8 - RUNNING THE PARK CONCURRENTLY");
        Ride coaster = new Ride("R1", "Thunder Coaster", 2);
        Show magicShow = new Show("S1", "Starlight Magic", 4);
        coaster.assignOperator(new Staff("1001", "Ana Ruiz", 34, "Ride Operator"));
        magicShow.assignOperator(new Staff("1003", "Nia Patel", 29, "Show Host"));

        List<Visitor> visitors = createVisitors();
        for (int index = 0; index < 6; index++) {
            coaster.addVisitorToLine(visitors.get(index));
        }
        for (int index = 0; index < 8; index++) {
            magicShow.addVisitorToLine(visitors.get(index % visitors.size()));
        }

        List<Attraction> attractions = new ArrayList<Attraction>();
        attractions.add(coaster);
        attractions.add(magicShow);

        System.out.println(" Two attractions now run three cycles each at the same time:");
        ParkRunner runner = new ParkRunner();
        int total = runner.runConcurrently(attractions, 3);
        System.out.println(" Park-wide total served: " + total + ".");
    }

    /**
     * Compares a park with the copy read back from storage.
     *
     * @param original the park before the backup
     * @param restored the park after the restore
     */
    private static void compareParks(Park original, Park restored) {
        for (Attraction before : original.getAllAttractions()) {
            Attraction after = restored.find(before.getAttractionId());
            if (after == null) {
                System.out.println("   " + before.getAttractionId() + " is missing from the restored park.");
                continue;
            }
            String operatorBefore = (before.getOperator() == null) ? "none" : before.getOperator().getId();
            String operatorAfter = (after.getOperator() == null) ? "none" : after.getOperator().getId();
            String waitingBefore = visitorIds(before.getWaitingVisitors());
            String waitingAfter = visitorIds(after.getWaitingVisitors());
            String historyBefore = visitorIds(before.getServedVisitors());
            String historyAfter = visitorIds(after.getServedVisitors());
            // The details are compared as well as the counts, because the brief asks whether the
            // visitors in each line and each history are the same people after the restore.
            boolean matches = operatorBefore.equals(operatorAfter)
                    && waitingBefore.equals(waitingAfter)
                    && historyBefore.equals(historyAfter);
            System.out.println("   " + before.getAttractionId() + " " + before.getAttractionName()
                    + " | operator " + operatorBefore + " -> " + operatorAfter);
            System.out.println("      waiting " + waitingBefore + " -> " + waitingAfter);
            System.out.println("      served  " + historyBefore + " -> " + historyAfter);
            System.out.println("      details match: " + matches);
        }
        System.out.println(" Attractions restored: " + restored.size() + " of " + original.size() + ".");
    }

    /**
     * Joins the identifiers of a list of visitors into one readable line.
     *
     * @param visitors the visitors to list
     * @return the identifiers between square brackets
     */
    private static String visitorIds(List<Visitor> visitors) {
        StringBuilder builder = new StringBuilder("[");
        for (int index = 0; index < visitors.size(); index++) {
            if (index > 0) {
                builder.append(", ");
            }
            builder.append(visitors.get(index).getId());
        }
        return builder.append("]").toString();
    }

    /**
     * Builds a small park with visitors waiting and visitors already served, used by the
     * backup demonstration.
     *
     * @return the prepared park
     */
    private static Park buildDemoPark() {
        Park park = new Park();
        Ride coaster = new Ride("R1", "Thunder Coaster", 2);
        Show magicShow = new Show("S1", "Starlight Magic", 3);
        coaster.assignOperator(new Staff("1001", "Ana Ruiz", 34, "Ride Operator"));
        magicShow.assignOperator(new Staff("1003", "Nia Patel", 29, "Show Host"));

        List<Visitor> visitors = createVisitors();
        for (int index = 0; index < 4; index++) {
            coaster.addVisitorToLine(visitors.get(index));
        }
        coaster.runCycle();
        for (int index = 0; index < 5; index++) {
            magicShow.addVisitorToLine(visitors.get(index));
        }
        magicShow.runCycle();

        park.register(coaster);
        park.register(magicShow);
        return park;
    }

    /**
     * Writes a deliberately damaged file so the restore logic can be seen coping with it.
     *
     * @param fileName the file to write
     */
    private static void writeCorruptedFile(String fileName) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            writer.write("ATTRACTION,Ride,R1,Valid Ride,2,0,,,,");
            writer.newLine();
            writer.write("ATTRACTION,Ride,R2");
            writer.newLine();
            writer.write("THIS IS NOT A RECORD");
            writer.newLine();
            writer.write("ATTRACTION,Show,S1,Valid Show,3,0,,,,");
            writer.newLine();
            System.out.println("   [TEST] A damaged file was written with two good records and two bad lines.");
        } catch (IOException exception) {
            System.out.println("   [TEST] The damaged file could not be written: " + exception.getMessage() + ".");
        }
    }

    /**
     * Builds the visitors used throughout the demonstration.
     *
     * @return a fresh list of visitors
     */
    private static List<Visitor> createVisitors() {
        List<Visitor> visitors = new ArrayList<Visitor>();
        visitors.add(new Visitor("2001", "Amelia Ford", 34, "Day Pass"));
        visitors.add(new Visitor("2002", "Ben Carter", 19));
        visitors.add(new Visitor("2003", "Chloe Nguyen", 41, "Family Pass"));
        visitors.add(new Visitor("2004", "Dylan Reed", 19, "Day Pass"));
        visitors.add(new Visitor("2005", "Eva Moreau", 27, "Annual Pass"));
        visitors.add(new Visitor("2006", "Farid Haddad", 52, "Day Pass"));
        return visitors;
    }

    /**
     * Builds the members of staff used throughout the demonstration.
     *
     * @return a fresh list of staff
     */
    private static List<Staff> createStaff() {
        List<Staff> staff = new ArrayList<Staff>();
        staff.add(new Staff("1001", "Ana Ruiz", 34, "Ride Operator"));
        staff.add(new Staff("1002", "Omar Haddad", 45, "Safety Inspector"));
        staff.add(new Staff("1003", "Nia Patel", 29, "Show Host"));
        return staff;
    }

    /**
     * Prints the heading of the whole demonstration.
     */
    private static void printBanner() {
        System.out.println("=========================================================");
        System.out.println(" PROG2004 Assessment 2 - Theme Park Management System");
        System.out.println(" Student: Juding Lin (25259052)");
        System.out.println("=========================================================");
    }

    /**
     * Prints the heading of one part.
     *
     * @param title the title of the part
     */
    private static void printSection(String title) {
        System.out.println();
        System.out.println("---------------------------------------------------------");
        System.out.println(" " + title);
        System.out.println("---------------------------------------------------------");
    }
}