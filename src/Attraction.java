import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Queue;

// Common data and methods for rides and shows.
public abstract class Attraction {
    private String id;
    private String name;
    private int capacity; // Limit for one cycle, not for the whole queue.
    private Staff operator;
    private int cyclesRun;
    private Queue<Visitor> waiting = new ArrayDeque<Visitor>();
    private ArrayList<Visitor> history = new ArrayList<Visitor>();
    private ParkStatistics statistics;

    protected Attraction(String id, String name, int capacity, ParkStatistics statistics) {
        this.id = Validation.text(id, "Attraction ID");
        this.name = Validation.text(name, "Attraction name");
        this.capacity = Validation.positive(capacity, "Capacity");
        Validation.required(statistics, "Park statistics");
        this.statistics = statistics;
    }

    public String getId() { return id; }

    public synchronized String getName() { return name; }

    public synchronized int getCapacity() { return capacity; }

    public synchronized Staff getOperator() { return operator; }

    public synchronized int getCyclesRun() { return cyclesRun; }

    public synchronized int getServedCount() { return history.size(); }

    public synchronized int getWaitingCount() { return waiting.size(); }

    // Return a read-only copy to protect the queue.
    public synchronized List<Visitor> getWaitingVisitors() { return Collections.unmodifiableList(new ArrayList<Visitor>(waiting)); }

    public synchronized List<Visitor> getHistory() { return Collections.unmodifiableList(new ArrayList<Visitor>(history)); }

    ParkStatistics getStatistics() { return statistics; }

    public synchronized void setName(String name) {
        this.name = Validation.text(name, "Attraction name");
        log("renamed to " + this.name);
    }

    public synchronized void setCapacity(int capacity) {
        this.capacity = Validation.positive(capacity, "Capacity");
        log("capacity changed to " + capacity);
    }

    public synchronized void assignOperator(Staff staff) {
        Validation.required(staff, "Operator");
        operator = staff;
        log("operator assigned: " + staff.getId());
    }

    public synchronized void removeOperator() {
        if (operator == null) { log("WARNING: no operator to remove"); return; }
        log("operator removed: " + operator.getId());
        operator = null;
    }

    public synchronized void joinQueue(Visitor visitor) {
        Validation.required(visitor, "Visitor");
        if (!isOpenForVisitors()) { throw new IllegalStateException("Attraction " + id + " is closed"); }
        if (waiting.contains(visitor)) { throw new IllegalStateException("Visitor " + visitor.getId() + " is already waiting here"); }
        // New visitors join the back of the queue.
        waiting.offer(visitor);
        log("visitor " + visitor.getId() + " joined queue");
    }

    // Leaving the queue alone does not count as a visit.
    public synchronized Visitor removeNextVisitor() {
        Visitor visitor = waiting.poll();
        log(visitor == null ? "Queue is empty" : "visitor " + visitor.getId() + " left queue front");
        return visitor;
    }

    public synchronized int cancelWaiting(int visitorId) {
        int removed = 0;
        // Use the iterator to remove entries while walking through the queue.
        Iterator<Visitor> iterator = waiting.iterator();
        while (iterator.hasNext()) {
            if (iterator.next().getId() == visitorId) { iterator.remove(); removed++; }
        }
        log(removed == 0 ? "WARNING: no matching waiting visitor" : "cancelled " + removed + " waiting entry");
        return removed;
    }

    // Keep repeat visits in the history.
    public synchronized void recordVisit(Visitor visitor) {
        Validation.required(visitor, "Visitor");
        history.add(visitor);
        // Every visit adds one to the park total, including repeat visits.
        statistics.recordServed(1);
        log("visit recorded: " + visitor.getId());
    }

    public synchronized boolean hasVisited(Visitor visitor) {
        Validation.required(visitor, "Visitor");
        boolean found = history.contains(visitor);
        log("history lookup for " + visitor.getId() + ": " + found);
        return found;
    }

    public synchronized void displayQueue() { printVisitors("Waiting line", waiting.iterator()); }

    // Sort a copy so the service order stays the same.
    public synchronized void displayHistory(boolean byAge) {
        ArrayList<Visitor> copy = new ArrayList<Visitor>(history);
        if (byAge) { Collections.sort(copy); }
        else { Collections.sort(copy, new VisitorNameComparator()); }
        printVisitors(byAge ? "History by age" : "History by name/ticket/ID", copy.iterator());
        log("history service count: " + history.size());
    }

    private void printVisitors(String label, Iterator<Visitor> iterator) {
        log(label);
        if (!iterator.hasNext()) { System.out.println("  (empty)"); }
        while (iterator.hasNext()) {
            Visitor visitor = iterator.next();
            System.out.println("  " + visitor.getId() + " " + visitor.getName()
                + " | age=" + visitor.getAge() + " | " + visitor.getTicketType());
        }
    }

    public abstract String getType();

    protected abstract String cycleProblem();

    protected abstract boolean isOpenForVisitors();

    public synchronized int runCycle() {
        // Rides and shows use different rules but share this batch process.
        String problem = operator == null ? "no operator" : cycleProblem();
        if (problem != null) { log("REFUSED: " + problem); return -1; }
        int served = 0;
        // Take visitors from the front until this batch is full.
        while (served < capacity && !waiting.isEmpty()) {
            Visitor visitor = removeNextVisitor();
            recordVisit(visitor);
            served++;
        }
        // An empty show also counts as a completed cycle.
        cyclesRun++;
        log("cycle " + cyclesRun + " completed; served=" + served + "; waiting=" + waiting.size());
        return served;
    }

    protected void log(String message) {
        String thread = Thread.currentThread().getName();
        String source = "main".equals(thread) ? id : thread + "/" + id;
        System.out.println("[" + source + "] " + message);
    }

    // Load saved data without counting visits again.
    static Attraction restore(String type, String id, String name, int capacity, Staff operator,
            int cycles, List<Visitor> queue, List<Visitor> history, ParkStatistics statistics,
            InspectionState safety) {
        Validation.nonNegative(cycles, "Cycles");
        Attraction result;
        if ("RIDE".equals(type)) {
            Validation.required(safety, "Safety");
            result = new Ride(id, name, capacity, statistics, safety);
        }
        else if ("SHOW".equals(type) && safety == null) { result = new Show(id, name, capacity, statistics); }
        else { throw new IllegalArgumentException("Invalid attraction type/safety combination"); }
        for (Visitor visitor : queue) {
            Validation.required(visitor, "Waiting visitor");
            if (result.waiting.contains(visitor)) { throw new IllegalArgumentException("Duplicate visitor in saved queue"); }
            result.waiting.offer(visitor);
        }
        for (Visitor visitor : history) {
            Validation.required(visitor, "History visitor");
            result.history.add(visitor);
        }
        result.operator = operator;
        result.cyclesRun = cycles;
        return result;
    }

    @Override
    public synchronized String toString() {
        return getType() + "{" + id + ", " + name + ", capacity=" + capacity + ", operator="
            + (operator == null ? "none" : operator.getId()) + ", waiting=" + waiting.size()
            + ", served=" + history.size() + ", cycles=" + cyclesRun + "}";
    }
}
