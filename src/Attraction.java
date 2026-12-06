import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * The machinery every attraction in the park shares.
 *
 * <p>An attraction has an identifier, a name, a waiting line, a record of the visitors
 * it has already served, the member of staff operating it, the number of visitors it can
 * take in one cycle, and a count of the cycles it has run during the day.</p>
 *
 * <p>The class is abstract because there is no such thing as a generic attraction: the
 * park only has rides and shows, and the two disagree about when a cycle may run. The
 * shared work lives here once; each subclass supplies its own rule through
 * {@link #canRunCycle()} and {@link #refusalReason()}.</p>
 */
public abstract class Attraction {

    private final String attractionId;
    private final String attractionName;
    private final Queue<Visitor> waitingLine;
    private final List<Visitor> visitHistory;
    private final int visitorsPerCycle;

    private Staff operator;
    private int cyclesRun;

    /**
     * Creates an attraction with no operator yet.
     *
     * @param attractionId    the unique identifier used to look this attraction up
     * @param attractionName  the public name of the attraction
     * @param visitorsPerCycle how many visitors one cycle can take, at least one
     */
    public Attraction(String attractionId, String attractionName, int visitorsPerCycle) {
        if (attractionId == null || attractionId.trim().isEmpty()) {
            throw new IllegalArgumentException("An attraction identifier is required.");
        }
        if (attractionName == null || attractionName.trim().isEmpty()) {
            throw new IllegalArgumentException("An attraction name is required.");
        }
        if (visitorsPerCycle < 1) {
            throw new IllegalArgumentException("An attraction must take at least one visitor per cycle: " + visitorsPerCycle);
        }
        this.attractionId = attractionId.trim();
        this.attractionName = attractionName.trim();
        this.visitorsPerCycle = visitorsPerCycle;
        this.waitingLine = new LinkedList<Visitor>();
        this.visitHistory = new ArrayList<Visitor>();
        this.operator = null;
        this.cyclesRun = 0;
    }

    /**
     * Adds a visitor to the end of the waiting line.
     *
     * @param visitor the visitor who has decided to queue
     * @return true when the visitor joined the line
     */
    public boolean addVisitorToLine(Visitor visitor) {
        if (visitor == null) {
            System.out.println("   [" + attractionName + "] Nobody can join the line: no visitor was given.");
            return false;
        }
        waitingLine.add(visitor);
        System.out.println("   [" + attractionName + "] " + visitor.getName() + " (id " + visitor.getId()
                + ") joined the line; " + waitingLine.size() + " waiting.");
        return true;
    }

    /**
     * Takes the visitor at the front of the line, who is the one that arrived first.
     *
     * @return the visitor removed from the line, or null when nobody was waiting
     */
    public Visitor serveNextVisitor() {
        if (waitingLine.isEmpty()) {
            System.out.println("   [" + attractionName + "] Nobody is waiting, so nobody can be taken from the line.");
            return null;
        }
        Visitor next = waitingLine.poll();
        System.out.println("   [" + attractionName + "] " + next.getName() + " (id " + next.getId()
                + ") is next to be served; " + waitingLine.size() + " still waiting.");
        return next;
    }

    /**
     * Prints the waiting line in the order the visitors joined it.
     */
    public void displayWaitingLine() {
        System.out.println("   [" + attractionName + "] Waiting line (" + waitingLine.size() + " visitor(s)):");
        if (waitingLine.isEmpty()) {
            System.out.println("      (empty)");
            return;
        }
        int position = 1;
        for (Visitor visitor : waitingLine) {
            System.out.println("      " + position + ". " + visitor.getName() + " (id " + visitor.getId()
                    + ", age " + visitor.getAge() + ")");
            position++;
        }
    }

    /**
     * Records a visitor in the history of visitors this attraction has served.
     *
     * @param visitor the visitor who has just been served
     * @return true when the visitor was recorded
     */
    public boolean recordVisit(Visitor visitor) {
        if (visitor == null) {
            System.out.println("   [" + attractionName + "] Nobody can be recorded: no visitor was given.");
            return false;
        }
        visitHistory.add(visitor);
        System.out.println("   [" + attractionName + "] " + visitor.getName() + " (id " + visitor.getId()
                + ") added to the visit history; " + visitHistory.size() + " record(s).");
        return true;
    }

    /**
     * Reports whether a visitor already appears in the history. The comparison uses the
     * visitor's own idea of identity, so the same person is found even when a different
     * object describes them.
     *
     * @param visitor the visitor to look for
     * @return true when the visitor appears at least once
     */
    public boolean isVisitorInHistory(Visitor visitor) {
        if (visitor == null) {
            return false;
        }
        for (Visitor recorded : visitHistory) {
            if (recorded.equals(visitor)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Prints the outcome of looking one visitor up in the history.
     *
     * @param visitor the visitor to look for
     */
    public void checkVisitorInHistory(Visitor visitor) {
        boolean found = isVisitorInHistory(visitor);
        String name = (visitor == null) ? "nobody" : visitor.getName();
        System.out.println("   [" + attractionName + "] " + name + " appears in the history: " + found + ".");
    }

    /**
     * Prints the history in the order the visitors were served.
     */
    public void displayHistory() {
        System.out.println("   [" + attractionName + "] Visit history in served order ("
                + visitHistory.size() + " record(s)):");
        printVisitors(visitHistory);
    }

    /**
     * Prints the history ordered by age, youngest first, using the ordering the visitor
     * class already provides.
     */
    public void displayHistoryByAge() {
        List<Visitor> sorted = new ArrayList<Visitor>(visitHistory);
        Collections.sort(sorted);
        System.out.println("   [" + attractionName + "] Visit history ordered by age:");
        printVisitors(sorted);
    }

    /**
     * Prints the history ordered by name, and by age when two visitors share a name.
     * This order is supplied by a comparator, which keeps it independent of the natural
     * ordering used for age.
     */
    public void displayHistoryByNameThenAge() {
        List<Visitor> sorted = new ArrayList<Visitor>(visitHistory);
        Collections.sort(sorted, new Comparator<Visitor>() {
            @Override
            public int compare(Visitor first, Visitor second) {
                int byName = first.getName().compareTo(second.getName());
                if (byName != 0) {
                    return byName;
                }
                if (first.getAge() < second.getAge()) {
                    return -1;
                }
                if (first.getAge() > second.getAge()) {
                    return 1;
                }
                return first.getId().compareTo(second.getId());
            }
        });
        System.out.println("   [" + attractionName + "] Visit history ordered by name, then age:");
        printVisitors(sorted);
    }

    /**
     * Prints a list of visitors, or a note when the list is empty.
     *
     * @param visitors the visitors to print
     */
    private void printVisitors(List<Visitor> visitors) {
        if (visitors.isEmpty()) {
            System.out.println("      (no visitors)");
            return;
        }
        for (Visitor visitor : visitors) {
            System.out.println("      " + visitor.getName() + " (id " + visitor.getId()
                    + ", age " + visitor.getAge() + ", ticket " + visitor.getTicketType() + ")");
        }
    }

    /**
     * Assigns the member of staff who will operate this attraction.
     *
     * @param newOperator the member of staff taking over
     * @return true when the operator was assigned
     */
    public boolean assignOperator(Staff newOperator) {
        if (newOperator == null) {
            System.out.println("   [" + attractionName + "] No operator assigned: no member of staff was given.");
            return false;
        }
        operator = newOperator;
        System.out.println("   [" + attractionName + "] Operator assigned: " + newOperator.getName()
                + " (" + newOperator.getId() + ", " + newOperator.getRole() + ").");
        return true;
    }

    /**
     * Removes the current operator, leaving the attraction unable to run.
     */
    public void removeOperator() {
        if (operator == null) {
            System.out.println("   [" + attractionName + "] No operator to remove.");
            return;
        }
        System.out.println("   [" + attractionName + "] Operator removed: " + operator.getName()
                + " (" + operator.getId() + ").");
        operator = null;
    }

    /**
     * Runs one cycle if this attraction's own rule allows it. The shared steps are the
     * same for every attraction: check the rule, take visitors from the front of the
     * line, move them into the history, and count the cycle.
     *
     * @return the number of visitors served, zero for an empty but valid cycle, or -1
     *         when the cycle was refused
     */
    public int runCycle() {
        // The rule belongs to the subclass, so the parent asks for a decision instead of making one.
        // A refusal returns -1 rather than 0, so the caller can tell it apart from an empty cycle.
        if (!canRunCycle()) {
            System.out.println("   [" + attractionName + "] Cycle refused: " + refusalReason() + ".");
            return -1;
        }
        int served = 0;
        // Take visitors from the front of the line, never more than one cycle can hold, and stop
        // as soon as the line runs out so a half-full cycle is still a valid cycle.
        while (served < visitorsPerCycle && !waitingLine.isEmpty()) {
            Visitor next = waitingLine.poll();
            visitHistory.add(next);
            served++;
            System.out.println("   [" + attractionName + "] Took " + next.getName() + " (id " + next.getId()
                    + ") from the line.");
        }
        // A cycle that serves nobody still counts, which is what lets a show perform to an empty house.
        cyclesRun++;
        System.out.println("   [CYCLE " + cyclesRun + "] " + attractionName + " completed a cycle with "
                + served + " visitor(s); " + waitingLine.size() + " still waiting.");
        return served;
    }

    /**
     * Reports whether this attraction may run a cycle right now. Each kind answers in its
     * own way.
     *
     * @return true when a cycle may run
     */
    public abstract boolean canRunCycle();

    /**
     * Explains why a cycle may not run, in words that suit this kind of attraction.
     *
     * @return the reason shown on the console
     */
    public abstract String refusalReason();

    /**
     * Reports which kind of attraction this is.
     *
     * @return "Ride" or "Show"
     */
    public abstract String getAttractionType();

    /**
     * Restores a waiting visitor without writing a log line, used when the park is read
     * back from storage.
     *
     * @param visitor the visitor to put back in the line
     */
    public void restoreWaitingVisitor(Visitor visitor) {
        if (visitor != null) {
            waitingLine.add(visitor);
        }
    }

    /**
     * Restores a served visitor without writing a log line, used when the park is read
     * back from storage.
     *
     * @param visitor the visitor to put back in the history
     */
    public void restoreServedVisitor(Visitor visitor) {
        if (visitor != null) {
            visitHistory.add(visitor);
        }
    }

    /**
     * Restores the cycle count read back from storage.
     *
     * @param restoredCycles the number of cycles already run
     */
    public void restoreCycleCount(int restoredCycles) {
        if (restoredCycles >= 0) {
            this.cyclesRun = restoredCycles;
        }
    }

    /**
     * Reports the unique identifier of this attraction.
     *
     * @return the identifier
     */
    public String getAttractionId() {
        return attractionId;
    }

    /**
     * Reports the public name of this attraction.
     *
     * @return the name
     */
    public String getAttractionName() {
        return attractionName;
    }

    /**
     * Reports how many visitors one cycle can take.
     *
     * @return the batch size
     */
    public int getVisitorsPerCycle() {
        return visitorsPerCycle;
    }

    /**
     * Reports how many cycles this attraction has run today.
     *
     * @return the cycle count
     */
    public int getCyclesRun() {
        return cyclesRun;
    }

    /**
     * Reports how many visitors are waiting right now.
     *
     * @return the size of the waiting line
     */
    public int getWaitingCount() {
        return waitingLine.size();
    }

    /**
     * Reports how many visitors this attraction has served.
     *
     * @return the size of the visit history
     */
    public int getHistorySize() {
        return visitHistory.size();
    }

    /**
     * Reports the current operator.
     *
     * @return the member of staff operating this attraction, or null
     */
    public Staff getOperator() {
        return operator;
    }

    /**
     * Reports whether an operator is currently assigned.
     *
     * @return true when someone is operating this attraction
     */
    public boolean hasOperator() {
        return operator != null;
    }

    /**
     * Reports whether any visitor is waiting.
     *
     * @return true when the line is not empty
     */
    protected boolean hasWaitingVisitors() {
        return !waitingLine.isEmpty();
    }

    /**
     * Reports a copy of the waiting visitors, used when saving the park.
     *
     * @return the visitors in the order they will be served
     */
    public List<Visitor> getWaitingVisitors() {
        return new ArrayList<Visitor>(waitingLine);
    }

    /**
     * Reports a copy of the served visitors, used when saving the park.
     *
     * @return the visitors in the order they were served
     */
    public List<Visitor> getServedVisitors() {
        return new ArrayList<Visitor>(visitHistory);
    }

    /**
     * Describes the attraction and its current state.
     *
     * @return a readable description
     */
    @Override
    public String toString() {
        String operatorText = (operator == null) ? "none" : operator.getName() + " (" + operator.getId() + ")";
        return getAttractionType() + " | ID: " + attractionId + " | Name: " + attractionName
                + " | Per cycle: " + visitorsPerCycle + " | Waiting: " + waitingLine.size()
                + " | Served: " + visitHistory.size() + " | Cycles: " + cyclesRun
                + " | Operator: " + operatorText;
    }
}