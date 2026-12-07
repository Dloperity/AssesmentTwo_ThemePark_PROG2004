import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Keep file errors together for the caller to read.
public class ParkLoadException extends Exception {
    private static final long serialVersionUID = 1L;

    private List<String> problems;

    public ParkLoadException(List<String> problems) {
        super("Park load failed: " + String.join(" | ", problems));
        this.problems = Collections.unmodifiableList(new ArrayList<String>(problems));
    }

    public List<String> getProblems() { return problems; }
}
