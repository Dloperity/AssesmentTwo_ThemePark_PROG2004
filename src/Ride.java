import java.util.List;

// A ride needs an operator and waiting visitors.
public class Ride extends Attraction implements Inspectable {
    private InspectionState safety;

    public Ride(String id, String name, int capacity, ParkStatistics statistics) {
        this(id, name, capacity, statistics, new InspectionState());
    }

    Ride(String id, String name, int capacity, ParkStatistics statistics, InspectionState safety) {
        super(id, name, capacity, statistics);
        Validation.required(safety, "Safety state");
        this.safety = safety;
    }

    @Override
    public String getType() { return "RIDE"; }
    @Override
    protected String cycleProblem() {
        if (!safety.isAvailable()) { return "closed for inspection or after a failed inspection"; }
        return getWaitingCount() == 0 ? "no visitors waiting" : null;
    }
    @Override
    protected boolean isOpenForVisitors() { return safety.isAvailable(); }
    @Override
    public synchronized boolean isAvailable() { return safety.isAvailable(); }
    @Override
    public synchronized boolean isInspectionInProgress() { return safety.isInProgress(); }
    @Override
    public synchronized Staff getCurrentInspector() { return safety.getCurrentInspector(); }
    @Override
    public synchronized List<InspectionRecord> getInspectionRecords() { return safety.getRecords(); }
    @Override
    public synchronized void startInspection(Staff inspector) {
        safety.start(inspector);
        log("inspection started by " + inspector.getId() + "; CLOSED");
    }
    @Override
    public synchronized void finishInspection(Staff inspector, boolean passed, String notes) {
        safety.finish(inspector, passed, notes);
        log("inspection finished: " + (passed ? "PASS; OPEN" : "FAIL; CLOSED") + "; " + notes);
    }
    @Override
    public synchronized String toString() { return super.toString() + " available=" + isAvailable(); }
}
