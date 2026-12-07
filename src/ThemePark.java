import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

// Store and manage staff, visitors and facilities.
public class ThemePark {
    private HashMap<Integer, Staff> staff = new HashMap<Integer, Staff>();
    private HashMap<Integer, Visitor> visitors = new HashMap<Integer, Visitor>();
    private HashMap<String, Attraction> attractions = new HashMap<String, Attraction>();
    private HashMap<String, Toilet> toilets = new HashMap<String, Toilet>();
    private ParkStatistics statistics;
    private boolean running;

    public ThemePark() { statistics = new ParkStatistics(); }

    public ParkStatistics getStatistics() { return statistics; }

    public synchronized boolean isRunning() { return running; }

    public synchronized void requireIdle() {
        if (running) { throw new IllegalStateException("Wait for concurrent attraction tasks to finish"); }
    }

    public synchronized void addStaff(Staff employee) {
        requireIdle();
        Validation.required(employee, "Staff");
        if (staff.containsKey(employee.getId())) { throw new IllegalArgumentException("Duplicate staff ID"); }
        staff.put(employee.getId(), employee);
        System.out.println("Added staff " + employee.getId() + ": " + employee.getName());
    }

    public synchronized void addVisitor(Visitor visitor) {
        requireIdle();
        Validation.required(visitor, "Visitor");
        if (visitors.containsKey(visitor.getId())) { throw new IllegalArgumentException("Duplicate visitor ID"); }
        visitors.put(visitor.getId(), visitor);
        System.out.println("Added visitor " + visitor.getId() + ": " + visitor.getName());
    }

    public synchronized void addAttraction(Attraction attraction) {
        requireIdle();
        Validation.required(attraction, "Attraction");
        checkFacilityId(attraction.getId());
        // All attractions in this park must share the same visit counter.
        if (attraction.getStatistics() != statistics || attraction.getServedCount() != 0
                || attraction.getWaitingCount() != 0 || attraction.getCyclesRun() != 0
                || attraction.getOperator() != null) {
            throw new IllegalArgumentException("Register a new empty attraction with this park's statistics");
        }
        if (attraction instanceof Inspectable) {
            Inspectable item = (Inspectable) attraction;
            if (item.isInspectionInProgress() || !item.getInspectionRecords().isEmpty()) {
                throw new IllegalArgumentException("Register the attraction before inspecting it");
            }
        }
        attractions.put(attraction.getId(), attraction);
        System.out.println("Added " + attraction.getType() + " " + attraction.getId() + ": " + attraction.getName());
    }

    public synchronized void addToilet(Toilet toilet) {
        requireIdle();
        Validation.required(toilet, "Toilet");
        checkFacilityId(toilet.getId());
        if (toilet.isInspectionInProgress() || !toilet.getInspectionRecords().isEmpty()) {
            throw new IllegalArgumentException("Register the toilet before inspecting it");
        }
        toilets.put(toilet.getId(), toilet);
        System.out.println("Added toilet " + toilet.getId() + ": " + toilet.getName());
    }
    private void checkFacilityId(String id) {
        if (attractions.containsKey(id) || toilets.containsKey(id)) {
            throw new IllegalArgumentException("Duplicate facility ID: " + id);
        }
    }

    public synchronized Staff getStaff(int id) {
        Staff result = staff.get(id);
        if (result == null) { throw new IllegalArgumentException("Unknown staff ID: " + id); }
        return result;
    }

    public synchronized Visitor getVisitor(int id) {
        Visitor result = visitors.get(id);
        if (result == null) { throw new IllegalArgumentException("Unknown visitor ID: " + id); }
        return result;
    }

    public synchronized Attraction getAttraction(String id) {
        Attraction result = attractions.get(id);
        if (result == null) { throw new IllegalArgumentException("Unknown attraction ID: " + id); }
        return result;
    }

    public synchronized Toilet getToilet(String id) {
        Toilet result = toilets.get(id);
        if (result == null) { throw new IllegalArgumentException("Unknown toilet ID: " + id); }
        return result;
    }

    public synchronized Inspectable getInspectable(String id) {
        if (toilets.containsKey(id)) { return toilets.get(id); }
        Attraction attraction = getAttraction(id);
        if (!(attraction instanceof Inspectable)) { throw new IllegalArgumentException("This attraction cannot be inspected"); }
        return (Inspectable) attraction;
    }

    public synchronized List<Staff> getStaffMembers() { return Collections.unmodifiableList(new ArrayList<Staff>(staff.values())); }

    public synchronized List<Visitor> getVisitors() { return Collections.unmodifiableList(new ArrayList<Visitor>(visitors.values())); }

    public synchronized List<Attraction> getAttractions() { return Collections.unmodifiableList(new ArrayList<Attraction>(attractions.values())); }

    public synchronized List<Toilet> getToilets() { return Collections.unmodifiableList(new ArrayList<Toilet>(toilets.values())); }

    public synchronized void assignOperator(String attractionId, int staffId) {
        requireIdle();
        getAttraction(attractionId).assignOperator(getStaff(staffId));
    }

    public synchronized void queueVisitor(String attractionId, int visitorId) {
        requireIdle();
        getAttraction(attractionId).joinQueue(getVisitor(visitorId));
    }

    public synchronized void startInspection(String id, int staffId) {
        requireIdle();
        getStaff(staffId).startInspection(getInspectable(id));
    }

    public synchronized void finishInspection(String id, int staffId, boolean passed, String notes) {
        requireIdle();
        getStaff(staffId).finishInspection(getInspectable(id), passed, notes);
    }

    public synchronized void updateStaff(int id, String name, int age, String role) {
        requireIdle();
        Validation.text(name, "Name"); Validation.nonNegative(age, "Age"); Validation.text(role, "Role");
        Staff employee = getStaff(id);
        employee.setName(name); employee.setAge(age); employee.setRole(role);
    }

    // Check the new values before changing any stored fields.
    public synchronized void updateVisitor(int id, String name, int age, String ticket) {
        requireIdle();
        Validation.text(name, "Name"); Validation.nonNegative(age, "Age"); Validation.text(ticket, "Ticket");
        Visitor visitor = getVisitor(id);
        visitor.setName(name); visitor.setAge(age); visitor.setTicketType(ticket);
    }

    public synchronized void updateAttraction(String id, String name, int capacity) {
        requireIdle();
        Validation.text(name, "Name"); Validation.positive(capacity, "Capacity");
        Attraction attraction = getAttraction(id);
        attraction.setName(name); attraction.setCapacity(capacity);
    }

    // Keep visitors who are still used by a queue or history.
    public synchronized void removeVisitor(int id) {
        requireIdle();
        Visitor visitor = getVisitor(id);
        for (Attraction attraction : attractions.values()) {
            if (attraction.getWaitingVisitors().contains(visitor) || attraction.getHistory().contains(visitor)) {
                throw new IllegalStateException("Visitor is referenced by a queue or history; no data was deleted");
            }
        }
        visitors.remove(id);
        System.out.println("Removed visitor " + id);
    }

    public synchronized void removeStaff(int id) {
        requireIdle();
        Staff employee = getStaff(id);
        for (Attraction attraction : attractions.values()) {
            if (employee.equals(attraction.getOperator())) { throw new IllegalStateException("Staff member is an operator"); }
            if (attraction instanceof Inspectable) { checkInspectorUnused((Inspectable) attraction, employee); }
        }
        for (Toilet toilet : toilets.values()) { checkInspectorUnused(toilet, employee); }
        staff.remove(id);
        System.out.println("Removed staff " + id);
    }
    // Old safety records still need the staff member's details.
    private void checkInspectorUnused(Inspectable item, Staff employee) {
        if (employee.equals(item.getCurrentInspector())) { throw new IllegalStateException("Staff member is inspecting a facility"); }
        for (InspectionRecord record : item.getInspectionRecords()) {
            if (employee.equals(record.getInspector())) { throw new IllegalStateException("Staff member is referenced by inspection history"); }
        }
    }

    public synchronized void removeAttraction(String id) {
        requireIdle();
        Attraction attraction = getAttraction(id);
        if (attraction.getWaitingCount() != 0 || attraction.getServedCount() != 0
                || attraction.getCyclesRun() != 0 || attraction.getOperator() != null) {
            throw new IllegalStateException("Only an unused attraction without an operator may be deleted");
        }
        if (attraction instanceof Inspectable) {
            Inspectable item = (Inspectable) attraction;
            if (item.isInspectionInProgress() || !item.getInspectionRecords().isEmpty()) {
                throw new IllegalStateException("Attraction has inspection state to preserve");
            }
        }
        attractions.remove(id);
        System.out.println("Removed attraction " + id);
    }

    public synchronized void removeToilet(String id) {
        requireIdle();
        Toilet toilet = getToilet(id);
        if (toilet.isInspectionInProgress() || !toilet.getInspectionRecords().isEmpty()) {
            throw new IllegalStateException("Toilet has inspection state to preserve");
        }
        toilets.remove(id);
        System.out.println("Removed toilet " + id);
    }

    // Count each visitor ID only once.
    public synchronized int getDistinctVisitorCount() {
        HashSet<Visitor> unique = new HashSet<Visitor>();
        for (Attraction attraction : attractions.values()) { unique.addAll(attraction.getHistory()); }
        return unique.size();
    }

    public synchronized long getHistoryServiceTotal() {
        long total = 0;
        for (Attraction attraction : attractions.values()) { total += attraction.getServedCount(); }
        return total;
    }

    public synchronized void displayStatistics() {
        for (Attraction attraction : attractions.values()) {
            System.out.println(attraction.getId() + ": visits=" + attraction.getServedCount()
                + ", waiting=" + attraction.getWaitingCount() + ", cycles=" + attraction.getCyclesRun());
        }
        System.out.println("Total visits=" + statistics.getTotalServed() + ", history total=" + getHistoryServiceTotal());
        System.out.println("Distinct visitors=" + getDistinctVisitorCount());
    }

    public synchronized void displayAll() {
        displayStaffMembers();
        displayVisitors();
        displayAttractions();
        displayToilets();
    }

    // Keep each record separate so a long list is easier to read.
    public synchronized void displayStaffMembers() {
        System.out.println("Staff (" + staff.size() + "):");
        if (staff.isEmpty()) { System.out.println("  (empty)"); }
        for (Staff employee : staff.values()) {
            System.out.println("  " + employee.getId() + " " + employee.getName()
                + " | age=" + employee.getAge() + " | " + employee.getRole());
        }
    }

    public synchronized void displayVisitors() {
        System.out.println("Visitors (" + visitors.size() + "):");
        if (visitors.isEmpty()) { System.out.println("  (empty)"); }
        for (Visitor visitor : visitors.values()) {
            System.out.println("  " + visitor.getId() + " " + visitor.getName()
                + " | age=" + visitor.getAge() + " | " + visitor.getTicketType());
        }
    }

    public synchronized void displayAttractions() {
        System.out.println("Attractions (" + attractions.size() + "):");
        if (attractions.isEmpty()) { System.out.println("  (empty)"); }
        for (Attraction attraction : attractions.values()) {
            Staff operator = attraction.getOperator();
            System.out.println("  " + attraction.getId() + " " + attraction.getName()
                + " [" + attraction.getType() + "], capacity=" + attraction.getCapacity());
            System.out.println("    operator=" + (operator == null ? "none" : operator.getId())
                + ", waiting=" + attraction.getWaitingCount());
            String safety = attraction instanceof Inspectable
                ? ", open=" + ((Inspectable) attraction).isAvailable() : "";
            System.out.println("    visits=" + attraction.getServedCount()
                + ", cycles=" + attraction.getCyclesRun() + safety);
        }
    }

    public synchronized void displayToilets() {
        System.out.println("Toilets (" + toilets.size() + "):");
        if (toilets.isEmpty()) { System.out.println("  (empty)"); }
        for (Toilet toilet : toilets.values()) {
            System.out.println("  " + toilet.getId() + " " + toilet.getName()
                + " | open=" + toilet.isAvailable());
        }
    }

    public synchronized void requireStableSnapshot() {
        requireIdle();
        for (Attraction attraction : attractions.values()) {
            if (attraction instanceof Inspectable && ((Inspectable) attraction).isInspectionInProgress()) {
                throw new IllegalStateException("Finish inspections before saving or replacing the park");
            }
        }
        for (Toilet toilet : toilets.values()) {
            if (toilet.isInspectionInProgress()) { throw new IllegalStateException("Finish inspections before saving or replacing the park"); }
        }
    }

    // Check saved links before writing the file.
    synchronized void validateSnapshot() {
        requireStableSnapshot();
        for (Attraction attraction : attractions.values()) {
            if (attraction.getStatistics() != statistics) { throw new IllegalStateException("Wrong attraction counter"); }
            if (attraction.getOperator() != null) { requireStaffReference(attraction.getOperator()); }
            for (Visitor visitor : attraction.getWaitingVisitors()) { requireVisitorReference(visitor); }
            for (Visitor visitor : attraction.getHistory()) { requireVisitorReference(visitor); }
            if (attraction instanceof Inspectable) { validateInspections((Inspectable) attraction); }
        }
        for (Toilet toilet : toilets.values()) { validateInspections(toilet); }
        if (getHistoryServiceTotal() != statistics.getTotalServed()) {
            throw new IllegalStateException("Cannot save inconsistent service statistics");
        }
    }

    public void runConcurrent(int cyclesPerAttraction) throws InterruptedException {
        Validation.positive(cyclesPerAttraction, "Cycles per attraction");
        List<Attraction> work;
        ExecutorService pool;
        ArrayList<AttractionTask> tasks = new ArrayList<AttractionTask>();
        synchronized (this) {
            requireIdle();
            work = new ArrayList<Attraction>(attractions.values());
            if (work.isEmpty()) { throw new IllegalStateException("No attractions registered"); }
            pool = Executors.newFixedThreadPool(Math.min(4, work.size()));
            // Block new park changes until these tasks have finished.
            running = true;
        }
        try {
            for (Attraction attraction : work) {
                AttractionTask task = new AttractionTask(attraction, cyclesPerAttraction);
                tasks.add(task);
                pool.execute(task);
            }
            pool.shutdown();
            // Wait for every attraction before reporting the final total.
            while (!pool.awaitTermination(1, TimeUnit.SECONDS)) {
                System.out.println("Waiting for attraction workers...");
            }
        } finally {

            // Stop all workers before allowing changes to the park.
            pool.shutdownNow();
            boolean interrupted = false;
            while (!pool.isTerminated()) {
                try { pool.awaitTermination(1, TimeUnit.SECONDS); }
                catch (InterruptedException ex) { interrupted = true; }
            }
            synchronized (this) { running = false; }
            if (interrupted) { Thread.currentThread().interrupt(); }
        }
        for (AttractionTask task : tasks) {
            if (task.getFailure() != null) {
                throw new IllegalStateException("An attraction worker failed", task.getFailure());
            }
        }
        if (statistics.getTotalServed() != getHistoryServiceTotal()) {
            throw new IllegalStateException("Concurrent service total disagrees with histories");
        }
        System.out.println("All attraction workers finished.");
        displayStatistics();
    }

    static ThemePark restore(List<Staff> employees, List<Visitor> people, List<Attraction> rides,
            List<Toilet> facilities, ParkStatistics savedStatistics) {
        ThemePark result = new ThemePark();
        result.statistics = savedStatistics;
        for (Staff employee : employees) {
            if (result.staff.put(employee.getId(), employee) != null) { throw new IllegalArgumentException("Duplicate restored staff"); }
        }
        // Queues and histories must use these same visitor objects.
        for (Visitor visitor : people) {
            if (result.visitors.put(visitor.getId(), visitor) != null) { throw new IllegalArgumentException("Duplicate restored visitor"); }
        }
        for (Attraction attraction : rides) {
            result.checkFacilityId(attraction.getId());
            if (attraction.getStatistics() != savedStatistics) { throw new IllegalArgumentException("Wrong shared counter"); }
            if (attraction.getOperator() != null) { result.requireStaffReference(attraction.getOperator()); }
            for (Visitor visitor : attraction.getWaitingVisitors()) { result.requireVisitorReference(visitor); }
            for (Visitor visitor : attraction.getHistory()) { result.requireVisitorReference(visitor); }
            if (attraction instanceof Inspectable) { result.validateInspections((Inspectable) attraction); }
            result.attractions.put(attraction.getId(), attraction);
        }
        for (Toilet toilet : facilities) {
            result.checkFacilityId(toilet.getId());
            result.validateInspections(toilet);
            result.toilets.put(toilet.getId(), toilet);
        }
        if (result.getHistoryServiceTotal() != savedStatistics.getTotalServed()) {
            throw new IllegalArgumentException("Saved park service total disagrees with visit histories");
        }
        return result;
    }
    private void requireVisitorReference(Visitor visitor) {
        if (visitors.get(visitor.getId()) != visitor) { throw new IllegalArgumentException("Visitor reference is not canonical"); }
    }
    private void requireStaffReference(Staff employee) {
        if (staff.get(employee.getId()) != employee) { throw new IllegalArgumentException("Staff reference is not canonical"); }
    }
    private void validateInspections(Inspectable item) {
        if (item.isInspectionInProgress()) { throw new IllegalArgumentException("Cannot restore an unfinished inspection"); }
        for (InspectionRecord record : item.getInspectionRecords()) { requireStaffReference(record.getInspector()); }
    }
}
