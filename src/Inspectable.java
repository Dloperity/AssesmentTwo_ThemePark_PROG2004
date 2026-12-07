import java.util.List;

// Shared methods for safety checks.
public interface Inspectable {

    String getId();

    String getName();

    boolean isAvailable();

    boolean isInspectionInProgress();

    Staff getCurrentInspector();

    List<InspectionRecord> getInspectionRecords();

    void startInspection(Staff inspector);

    void finishInspection(Staff inspector, boolean passed, String notes);
}
