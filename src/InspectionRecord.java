
// Result of a finished safety check.
public class InspectionRecord {
    private int sequence;
    private Staff inspector;
    private boolean passed;
    private String notes;

    public InspectionRecord(int sequence, Staff inspector, boolean passed, String notes) {
        this.sequence = Validation.positive(sequence, "Inspection sequence");
        Validation.required(inspector, "Inspector");
        this.inspector = inspector;
        this.passed = passed;
        this.notes = Validation.text(notes, "Inspection notes");
    }

    public int getSequence() { return sequence; }

    public Staff getInspector() { return inspector; }

    public boolean isPassed() { return passed; }

    public String getNotes() { return notes; }

    @Override
    public String toString() {
        return "Inspection #" + sequence + " by " + inspector.getName() + " (" + inspector.getId()
            + "): " + (passed ? "PASS" : "FAIL") + " - " + notes;
    }
}
