import java.util.List;

// A toilet can be closed for a safety check.
public class Toilet implements Inspectable {
    private String id;
    private String name;
    private InspectionState safety;

    public Toilet(String id, String name) { this(id, name, new InspectionState()); }

    Toilet(String id, String name, InspectionState safety) {
        this.id = Validation.text(id, "Toilet ID");
        this.name = Validation.text(name, "Toilet name");
        Validation.required(safety, "Safety state");
        this.safety = safety;
    }
    @Override
    public String getId() { return id; }
    @Override
    public synchronized String getName() { return name; }

    public synchronized void setName(String name) {
        this.name = Validation.text(name, "Toilet name");
        System.out.println("[" + id + "] renamed to " + this.name);
    }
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
        System.out.println("[" + id + "] inspection started by " + inspector.getId() + "; CLOSED");
    }
    @Override
    public synchronized void finishInspection(Staff inspector, boolean passed, String notes) {
        safety.finish(inspector, passed, notes);
        System.out.println("[" + id + "] inspection finished: " + (passed ? "PASS; OPEN" : "FAIL; CLOSED"));
    }

    public synchronized boolean use() {
        System.out.println("[" + id + "] " + (isAvailable() ? "facility used" : "REFUSED: facility is closed"));
        return isAvailable();
    }
    @Override
    public synchronized String toString() { return "TOILET{" + id + ", " + name + ", available=" + isAvailable() + "}"; }
}
