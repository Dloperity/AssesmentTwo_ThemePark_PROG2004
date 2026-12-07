import java.util.Collections;
import java.util.ArrayList;
import java.util.List;

// Store safety status and check records.
public class InspectionState {
    private boolean available = true;
    private Staff currentInspector;
    private ArrayList<InspectionRecord> records = new ArrayList<InspectionRecord>();

    public synchronized boolean isAvailable() { return available; }

    public synchronized boolean isInProgress() { return currentInspector != null; }

    public synchronized Staff getCurrentInspector() { return currentInspector; }

    public synchronized List<InspectionRecord> getRecords() { return Collections.unmodifiableList(new ArrayList<InspectionRecord>(records)); }

    public synchronized void start(Staff inspector) {
        Validation.required(inspector, "Inspector");
        if (currentInspector != null) { throw new IllegalStateException("An inspection is already in progress"); }
        currentInspector = inspector;
        // Normal use must stop as soon as the check starts.
        available = false;
    }

    public synchronized void finish(Staff inspector, boolean passed, String notes) {
        Validation.required(inspector, "Inspector");
        // Check the notes before adding a record or changing the open state.
        String validNotes = Validation.text(notes, "Inspection notes");
        if (currentInspector == null || !currentInspector.equals(inspector)) {
            throw new IllegalStateException("Only the employee who started this inspection may finish it");
        }
        records.add(new InspectionRecord(records.size() + 1, inspector, passed, validNotes));
        currentInspector = null;
        // A failed check keeps the facility closed.
        available = passed;
    }

    static InspectionState restore(boolean available, List<InspectionRecord> history) {
        Validation.required(history, "Inspection history");
        for (int i = 0; i < history.size(); i++) {
            if (history.get(i).getSequence() != i + 1) {
                throw new IllegalArgumentException("Inspection sequences must be consecutive");
            }
        }
        boolean expected = history.isEmpty() || history.get(history.size() - 1).isPassed();
        if (available != expected) { throw new IllegalArgumentException("Safety status disagrees with inspection history"); }
        InspectionState result = new InspectionState();
        result.available = available;
        result.records.addAll(history);
        return result;
    }
}
