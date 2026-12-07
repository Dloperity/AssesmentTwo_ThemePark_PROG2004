import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

// Save and load park data.
public class ParkIO {
    private ParkIO() { }

    public static RecoveryResult recover(Path path) throws ParkLoadException { return ParkRecovery.recover(path); }

    public static void save(ThemePark park, Path path) throws IOException {
        Validation.required(park, "Park"); Validation.required(path, "Path");
        ArrayList<String> lines = new ArrayList<String>();
        // Copy a stable set of records before writing them to disk.
        synchronized (park) {
            park.validateSnapshot();
            // Write people before records that use their IDs.
            lines.add("PARK,1," + park.getStatistics().getTotalServed());

            for (Staff employee : park.getStaffMembers()) {
                lines.add("STAFF," + employee.getId() + "," + employee.getName() + ","
                    + employee.getAge() + "," + employee.getRole());
            }
            for (Visitor visitor : park.getVisitors()) {
                lines.add("VISITOR," + visitor.getId() + "," + visitor.getName() + ","
                    + visitor.getAge() + "," + visitor.getTicketType());
            }
            for (Attraction attraction : park.getAttractions()) {
                String available = attraction instanceof Inspectable
                    ? Boolean.toString(((Inspectable) attraction).isAvailable()) : "";
                lines.add("ATTRACTION," + attraction.getType() + "," + attraction.getId() + ","
                    + attraction.getName() + "," + attraction.getCapacity() + ","
                    + (attraction.getOperator() == null ? "" : attraction.getOperator().getId())
                    + "," + attraction.getCyclesRun() + "," + available);
            }
            for (Toilet toilet : park.getToilets()) {
                lines.add("TOILET," + toilet.getId() + "," + toilet.getName() + "," + toilet.isAvailable());
            }
            for (Attraction attraction : park.getAttractions()) {
                lines.add("QUEUE," + attraction.getId() + "," + visitorIds(attraction.getWaitingVisitors()));
                lines.add("HISTORY," + attraction.getId() + "," + visitorIds(attraction.getHistory()));
                if (attraction instanceof Inspectable) { saveInspections(lines, (Inspectable) attraction); }
            }
            for (Toilet toilet : park.getToilets()) { saveInspections(lines, toilet); }
        }
        Path parent = path.toAbsolutePath().getParent();
        if (parent != null) { Files.createDirectories(parent); }
        // UTF-8 keeps Chinese names readable after loading.
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            for (String line : lines) { writer.write(line); writer.newLine(); }
        }
        System.out.println("Saved park to " + path.toAbsolutePath() + " (" + lines.size() + " records)");
    }

    private static String visitorIds(List<Visitor> visitors) {
        ArrayList<String> ids = new ArrayList<String>();
        for (Visitor visitor : visitors) { ids.add(Integer.toString(visitor.getId())); }
        return String.join(";", ids);
    }
    private static void saveInspections(List<String> lines, Inspectable item) {
        for (InspectionRecord record : item.getInspectionRecords()) {
            lines.add("INSPECTION," + item.getId() + "," + record.getSequence() + ","
                + record.getInspector().getId() + "," + record.isPassed() + "," + record.getNotes());
        }
    }
    private static void fields(String[] values, int count) {
        if (values.length != count) { throw new IllegalArgumentException("Expected " + count + " fields; got " + values.length); }
    }
    private static boolean bool(String value) {
        if (!"true".equals(value) && !"false".equals(value)) { throw new IllegalArgumentException("Expected true or false"); }
        return Boolean.parseBoolean(value);
    }
    private static Staff staffReference(HashMap<Integer, Staff> employees, String id) {
        Staff result = employees.get(Integer.parseInt(id));
        if (result == null) { throw new IllegalArgumentException("Unknown staff reference: " + id); }
        return result;
    }
    private static List<Visitor> visitorReferences(HashMap<Integer, Visitor> people, String value) {
        ArrayList<Visitor> result = new ArrayList<Visitor>();
        if (value.isEmpty()) { return result; }
        // The file stores IDs here, not full copies of visitors.
        for (String id : value.split(";", -1)) {
            Visitor visitor = people.get(Integer.parseInt(id));
            if (visitor == null) { throw new IllegalArgumentException("Unknown visitor reference: " + id); }
            result.add(visitor);
        }
        return result;
    }

    // Build a new park so a failed load does not change current data.
    public static ThemePark load(Path path) throws ParkLoadException {
        Validation.required(path, "Path");
        ArrayList<String> errors = new ArrayList<String>();
        // Read into local data first; the current park is not changed here.
        HashMap<Integer, Staff> employees = new HashMap<Integer, Staff>();
        HashMap<Integer, Visitor> people = new HashMap<Integer, Visitor>();
        HashMap<String, String[]> attractionRows = new HashMap<String, String[]>();
        HashMap<String, String[]> toiletRows = new HashMap<String, String[]>();
        HashMap<String, List<Visitor>> queues = new HashMap<String, List<Visitor>>();
        HashMap<String, List<Visitor>> histories = new HashMap<String, List<Visitor>>();
        HashMap<String, ArrayList<InspectionRecord>> checks = new HashMap<String, ArrayList<InspectionRecord>>();
        Long savedTotal = null;
        int lineNumber = 0;
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) { continue; }
                try {
                    // Keep empty fields, such as a missing operator.
                    String[] values = line.split(",", -1);
                    switch (values[0]) {
                        case "PARK":
                            fields(values, 3);
                            if (savedTotal != null || lineNumber != 1 || !"1".equals(values[1])) {
                                throw new IllegalArgumentException("Expected a single PARK version 1 header on line 1");
                            }
                            long total = Long.parseLong(values[2]);
                            if (total < 0) { throw new IllegalArgumentException("Negative service total"); }
                            savedTotal = total;
                            break;
                        case "STAFF":
                            fields(values, 5);
                            Staff employee = new Staff(Integer.parseInt(values[1]), values[2], Integer.parseInt(values[3]), values[4]);
                            if (employees.containsKey(employee.getId())) { throw new IllegalArgumentException("Duplicate staff ID"); }
                            employees.put(employee.getId(), employee);
                            break;
                        case "VISITOR":
                            fields(values, 5);
                            Visitor visitor = new Visitor(Integer.parseInt(values[1]), values[2], Integer.parseInt(values[3]), values[4]);
                            if (people.containsKey(visitor.getId())) { throw new IllegalArgumentException("Duplicate visitor ID"); }
                            people.put(visitor.getId(), visitor);
                            break;
                        case "ATTRACTION":
                            fields(values, 8);
                            if (!"RIDE".equals(values[1]) && !"SHOW".equals(values[1])) { throw new IllegalArgumentException("Unknown attraction type"); }
                            Validation.text(values[2], "Facility ID"); Validation.text(values[3], "Facility name");
                            Validation.positive(Integer.parseInt(values[4]), "Capacity");
                            Validation.nonNegative(Integer.parseInt(values[6]), "Cycles");
                            if (!values[5].isEmpty()) { staffReference(employees, values[5]); }
                            if ("RIDE".equals(values[1])) { bool(values[7]); }
                            else if (!values[7].isEmpty()) { throw new IllegalArgumentException("Shows have no inspection status"); }
                            if (attractionRows.containsKey(values[2]) || toiletRows.containsKey(values[2])) { throw new IllegalArgumentException("Duplicate facility ID"); }
                            attractionRows.put(values[2], values);
                            break;
                        case "TOILET":
                            fields(values, 4);
                            Validation.text(values[1], "Facility ID"); Validation.text(values[2], "Facility name"); bool(values[3]);
                            if (attractionRows.containsKey(values[1]) || toiletRows.containsKey(values[1])) { throw new IllegalArgumentException("Duplicate facility ID"); }
                            toiletRows.put(values[1], values);
                            break;
                        case "QUEUE":
                        case "HISTORY":
                            fields(values, 3);
                            if (!attractionRows.containsKey(values[1])) { throw new IllegalArgumentException("Unknown attraction reference: " + values[1]); }
                            List<Visitor> records = visitorReferences(people, values[2]);
                            HashMap<String, List<Visitor>> destination = "QUEUE".equals(values[0]) ? queues : histories;
                            if (destination.containsKey(values[1])) { throw new IllegalArgumentException("Duplicate " + values[0] + " record"); }
                            if ("QUEUE".equals(values[0])) {
                                for (int i = 0; i < records.size(); i++) {
                                    if (records.subList(0, i).contains(records.get(i))) { throw new IllegalArgumentException("Duplicate waiting visitor"); }
                                }
                            }
                            destination.put(values[1], records);
                            break;
                        case "INSPECTION":
                            fields(values, 6);
                            if (!toiletRows.containsKey(values[1]) && (!attractionRows.containsKey(values[1])
                                    || !"RIDE".equals(attractionRows.get(values[1])[1]))) {
                                throw new IllegalArgumentException("Unknown or non-inspectable facility");
                            }
                            InspectionRecord record = new InspectionRecord(Integer.parseInt(values[2]),
                                staffReference(employees, values[3]), bool(values[4]), values[5]);
                            if (!checks.containsKey(values[1])) { checks.put(values[1], new ArrayList<InspectionRecord>()); }
                            checks.get(values[1]).add(record);
                            break;
                        default:
                            throw new IllegalArgumentException("Unknown record tag: " + values[0]);
                    }
                } catch (RuntimeException ex) {
                    errors.add("Line " + lineNumber + ": " + ex.getMessage());
                }
            }
        } catch (IOException ex) {
            errors.add("Cannot read " + path.toAbsolutePath() + ": " + ex.getMessage());
        }
        if (savedTotal == null) { errors.add("Missing valid PARK header"); }
        ParkStatistics statistics = new ParkStatistics(savedTotal == null ? 0 : savedTotal);
        ArrayList<Attraction> attractions = new ArrayList<Attraction>();
        ArrayList<Toilet> toilets = new ArrayList<Toilet>();
        // Rebuild the facilities after all file records have been read.
        for (String[] row : attractionRows.values()) {
            try {
                String id = row[2];
                if (!queues.containsKey(id) || !histories.containsKey(id)) { throw new IllegalArgumentException("Missing QUEUE or HISTORY record"); }
                InspectionState safety = "RIDE".equals(row[1]) ? InspectionState.restore(bool(row[7]), inspectionList(checks, id)) : null;
                attractions.add(Attraction.restore(row[1], id, row[3], Integer.parseInt(row[4]),
                    row[5].isEmpty() ? null : staffReference(employees, row[5]), Integer.parseInt(row[6]),
                    queues.get(id), histories.get(id), statistics, safety));
            } catch (RuntimeException ex) { errors.add("Attraction " + row[2] + ": " + ex.getMessage()); }
        }
        for (String[] row : toiletRows.values()) {
            try { toilets.add(new Toilet(row[1], row[2], InspectionState.restore(bool(row[3]), inspectionList(checks, row[1])))); }
            catch (RuntimeException ex) { errors.add("Toilet " + row[1] + ": " + ex.getMessage()); }
        }
        // Do not return a partly loaded park.
        if (!errors.isEmpty()) { throw new ParkLoadException(errors); }
        try {
            ThemePark result = ThemePark.restore(new ArrayList<Staff>(employees.values()),
                new ArrayList<Visitor>(people.values()), attractions, toilets, statistics);
            System.out.println("Restored park from " + path.toAbsolutePath() + "; attractions=" + attractions.size()
                + "; service events=" + statistics.getTotalServed());
            return result;
        } catch (RuntimeException ex) {
            errors.add("Snapshot validation: " + ex.getMessage());
            throw new ParkLoadException(errors);
        }
    }

    private static List<InspectionRecord> inspectionList(HashMap<String, ArrayList<InspectionRecord>> checks, String id) {
        return checks.containsKey(id) ? checks.get(id) : new ArrayList<InspectionRecord>();
    }
}
