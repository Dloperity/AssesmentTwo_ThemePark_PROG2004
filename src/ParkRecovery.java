import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

// Read valid data from a damaged file.
final class ParkRecovery {
    private ParkRecovery() { }

    static RecoveryResult recover(Path path) throws ParkLoadException {
        Validation.required(path, "Path");
        List<String> lines;
        try { lines = Files.readAllLines(path, StandardCharsets.UTF_8); }
        catch (IOException ex) { throw failure("Cannot read " + path + ": " + ex.getMessage()); }

        // Check the file version first.
        if (lines.isEmpty()) { throw failure("Missing PARK version 1 header"); }
        String[] header = lines.get(0).split(",", -1);
        if (header.length != 3 || !"PARK".equals(header[0]) || !"1".equals(header[1])) {
            throw failure("Missing PARK version 1 header on line 1");
        }
        ArrayList<String> warnings = new ArrayList<String>();
        ArrayList<RecoveryRow> related = new ArrayList<RecoveryRow>();
        HashMap<Integer, Staff> staff = new HashMap<Integer, Staff>();
        HashMap<Integer, Visitor> visitors = new HashMap<Integer, Visitor>();
        HashMap<String, RecoveryRow> facilities = new HashMap<String, RecoveryRow>();
        HashSet<String> unsafe = new HashSet<String>();
        boolean unidentifiedInspection = false;
        for (int index = 1; index < lines.size(); index++) {
            if (lines.get(index).trim().isEmpty()) { continue; }
            String[] v = lines.get(index).split(",", -1);
            RecoveryRow row = new RecoveryRow(v, index + 1);
            try {
                switch (v[0]) {
                    case "STAFF":
                        fields(v, 5);
                        Staff employee = new Staff(integer(v[1]), v[2], integer(v[3]), v[4]);
                        if (staff.containsKey(employee.getId())) { throw new IllegalArgumentException("Duplicate staff ID; first valid record retained"); }
                        staff.put(employee.getId(), employee); break;
                    case "VISITOR":
                        fields(v, 5);
                        Visitor visitor = new Visitor(integer(v[1]), v[2], integer(v[3]), v[4]);
                        if (visitors.containsKey(visitor.getId())) { throw new IllegalArgumentException("Duplicate visitor ID; first valid record retained"); }
                        visitors.put(visitor.getId(), visitor); break;
                    case "ATTRACTION":
                        fields(v, 8);
                        if (!"RIDE".equals(v[1]) && !"SHOW".equals(v[1])) { throw new IllegalArgumentException("Unknown attraction type"); }
                        v[2] = Validation.text(v[2], "Facility ID"); v[3] = Validation.text(v[3], "Name");
                        Validation.positive(integer(v[4]), "Capacity"); Validation.nonNegative(integer(v[6]), "Cycles");
                        if ("RIDE".equals(v[1])) { bool(v[7]); }
                        else if (!v[7].isEmpty()) { throw new IllegalArgumentException("Show cannot have safety status"); }
                        addFacility(facilities, v[2], row); break;
                    case "TOILET":
                        fields(v, 4);
                        v[1] = Validation.text(v[1], "Facility ID"); v[2] = Validation.text(v[2], "Name"); bool(v[3]);
                        addFacility(facilities, v[1], row); break;
                    case "QUEUE": case "HISTORY":
                        fields(v, 3); related.add(row); break;
                    case "INSPECTION":
                        fields(v, 6); related.add(row); break;
                    default: throw new IllegalArgumentException("Unknown or duplicate record tag: " + v[0]);
                }
            } catch (RuntimeException ex) {
                // Record the line error and keep reading the rest of the file.
                warn(warnings, row, "record skipped: " + ex.getMessage());
                if ("INSPECTION".equals(v[0])) {
                    if (v.length > 1 && !v[1].trim().isEmpty()) { unsafe.add(v[1].trim()); }
                    else { unidentifiedInspection = true; }
                }
            }
        }
        HashMap<String, List<Visitor>> queues = new HashMap<String, List<Visitor>>();
        HashMap<String, List<Visitor>> histories = new HashMap<String, List<Visitor>>();
        HashMap<String, ArrayList<InspectionRecord>> inspections = new HashMap<String, ArrayList<InspectionRecord>>();

        // Read all people before following their IDs.
        for (RecoveryRow row : related) {
            String[] v = row.getValues();
            try {
                RecoveryRow facility = facilities.get(v[1]);
                if (facility == null) { throw new IllegalArgumentException("Unknown facility: " + v[1]); }
                boolean attraction = "ATTRACTION".equals(facility.getValues()[0]);
                if ("INSPECTION".equals(v[0])) {
                    if (attraction && !"RIDE".equals(facility.getValues()[1])) { throw new IllegalArgumentException("Show is not inspectable"); }
                    Staff inspector = staff.get(integer(v[3]));
                    InspectionRecord record = new InspectionRecord(integer(v[2]), inspector, bool(v[4]), v[5]);
                    if (!inspections.containsKey(v[1])) { inspections.put(v[1], new ArrayList<InspectionRecord>()); }
                    inspections.get(v[1]).add(record);
                } else {
                    if (!attraction) { throw new IllegalArgumentException("Toilet cannot have queue/history records"); }
                    HashMap<String, List<Visitor>> destination = "QUEUE".equals(v[0]) ? queues : histories;
                    if (destination.containsKey(v[1])) { throw new IllegalArgumentException("Duplicate " + v[0] + "; first valid record retained"); }
                    ArrayList<Visitor> valid = new ArrayList<Visitor>();
                    if (!v[2].isEmpty()) {
                        for (String id : v[2].split(";", -1)) {
                            // Drop a bad visitor ID without losing the other valid entries.
                            try {
                                Visitor visitor = visitors.get(integer(id));
                                Validation.required(visitor, "Visitor reference " + id);
                                if ("QUEUE".equals(v[0]) && valid.contains(visitor)) { throw new IllegalArgumentException("Duplicate waiting visitor " + id); }
                                valid.add(visitor);
                            } catch (RuntimeException ex) { warn(warnings, row, "visitor entry '" + id + "' skipped: " + ex.getMessage()); }
                        }
                    }
                    destination.put(v[1], valid);
                }
            } catch (RuntimeException ex) {
                warn(warnings, row, "record skipped: " + ex.getMessage());
                if ("INSPECTION".equals(v[0])) { unsafe.add(v[1]); }
            }
        }
        HashMap<String, InspectionState> safetyStates = new HashMap<String, InspectionState>();
        HashMap<String, Staff> operators = new HashMap<String, Staff>();
        ArrayList<RecoveryRow> retained = new ArrayList<RecoveryRow>();
        long total = 0;
        for (RecoveryRow row : facilities.values()) {
            String[] v = row.getValues();
            boolean attraction = "ATTRACTION".equals(v[0]);
            String id = attraction ? v[2] : v[1];
            try {
                if (!attraction || "RIDE".equals(v[1])) {
                    // Do not guess the safety state after a bad record.
                    if (unsafe.contains(id) || unidentifiedInspection) { throw new IllegalArgumentException("Damaged inspection record; safety cannot be established"); }
                    List<InspectionRecord> records = inspections.containsKey(id) ? inspections.get(id) : new ArrayList<InspectionRecord>();
                    safetyStates.put(id, InspectionState.restore(bool(attraction ? v[7] : v[3]), records));
                }
                if (attraction) {
                    // Do not guess the contents of a missing whole list.
                    if (!queues.containsKey(id) || !histories.containsKey(id)) { throw new IllegalArgumentException("Missing valid QUEUE or HISTORY record"); }
                    if (!v[5].isEmpty()) {
                        try {
                            Staff operator = staff.get(integer(v[5]));
                            Validation.required(operator, "Operator " + v[5]);
                            operators.put(id, operator);
                        } catch (RuntimeException ex) { warn(warnings, row, "operator cleared: " + ex.getMessage()); }
                    }
                    total += histories.get(id).size();
                }
                retained.add(row);
            } catch (RuntimeException ex) { warn(warnings, row, "facility " + id + " and its dependent records skipped: " + ex.getMessage()); }
        }
        if (retained.isEmpty() && staff.isEmpty() && visitors.isEmpty() && !warnings.isEmpty()) {
            throw failure("No valid entities could be recovered; current park must be retained");
        }
        try {
            long savedTotal = Long.parseLong(header[2]);
            if (savedTotal < 0 || savedTotal != total) { warnings.add("PARK total " + header[2] + " replaced with retained history total " + total); }
        } catch (NumberFormatException ex) { warnings.add("Invalid PARK total replaced with retained history total " + total); }
        // Count only visits in the data kept.
        ParkStatistics statistics = new ParkStatistics(total);
        ArrayList<Attraction> attractions = new ArrayList<Attraction>();
        ArrayList<Toilet> toilets = new ArrayList<Toilet>();
        for (RecoveryRow row : retained) {
            String[] v = row.getValues();
            if ("ATTRACTION".equals(v[0])) {
                attractions.add(Attraction.restore(v[1], v[2], v[3], integer(v[4]), operators.get(v[2]),
                    integer(v[6]), queues.get(v[2]), histories.get(v[2]), statistics, safetyStates.get(v[2])));
            } else { toilets.add(new Toilet(v[1], v[2], safetyStates.get(v[1]))); }
        }
        ThemePark park = ThemePark.restore(new ArrayList<Staff>(staff.values()), new ArrayList<Visitor>(visitors.values()),
            attractions, toilets, statistics);
        return new RecoveryResult(park, warnings);
    }

    private static void addFacility(HashMap<String, RecoveryRow> rows, String id, RecoveryRow row) {
        if (rows.containsKey(id)) { throw new IllegalArgumentException("Duplicate facility ID; first valid record retained"); }
        rows.put(id, row);
    }
    private static int integer(String value) { return Integer.parseInt(value); }
    private static boolean bool(String value) {
        if (!"true".equals(value) && !"false".equals(value)) { throw new IllegalArgumentException("Expected true or false"); }
        return Boolean.parseBoolean(value);
    }
    private static void fields(String[] values, int expected) {
        if (values.length != expected) { throw new IllegalArgumentException("Expected " + expected + " fields"); }
    }
    private static void warn(List<String> warnings, RecoveryRow row, String message) { warnings.add("Line " + row.getNumber() + ": " + message); }
    private static ParkLoadException failure(String message) {
        ArrayList<String> problems = new ArrayList<String>(); problems.add(message);
        return new ParkLoadException(problems);
    }
}
