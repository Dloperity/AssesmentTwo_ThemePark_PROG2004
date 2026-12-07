import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Store loaded data and its warning messages.
public class RecoveryResult {
    private ThemePark park;
    private List<String> warnings;

    RecoveryResult(ThemePark park, List<String> warnings) {
        this.park = park;
        // Copy the warnings so the caller cannot remove the recovery messages.
        this.warnings = Collections.unmodifiableList(new ArrayList<String>(warnings));
    }

    public ThemePark getPark() { return park; }

    public List<String> getWarnings() { return warnings; }

    public void displayReport() {
        System.out.println("RECOVERY PREVIEW: " + warnings.size() + " warning(s)");
        for (String warning : warnings) { System.out.println("  " + warning); }
        System.out.println("Recovered: " + park.getStaffMembers().size() + " staff, "
            + park.getVisitors().size() + " visitors, "
            + (park.getAttractions().size() + park.getToilets().size()) + " facilities");
        park.displayStatistics();
    }
}

