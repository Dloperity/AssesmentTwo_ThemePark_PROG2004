import java.nio.file.Paths;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Scanner;

// Manage the park through a number menu.
public class ConsoleMenu {
    private ThemePark park = new ThemePark();
    private ConsoleInput input;
    private boolean returnToMain;
    private boolean backToMenu;

    public ConsoleMenu(Scanner scanner) { input = new ConsoleInput(scanner); }

    public ConsoleMenu(ConsoleInput input, ThemePark park) {
        Validation.required(input, "Input"); Validation.required(park, "Park");
        this.input = input;
        this.park = park;
        returnToMain = true;
    }

    public void run() {
        System.out.println("Manage park");
        boolean finished = false;
        boolean showMenu = true;
        while (!finished) {
            if (showMenu) {
                System.out.println("\n1 Staff | 2 Visitors | 3 Attractions | 4 Toilets");
                System.out.println("5 Operators | 6 Queue | 7 Cycles/history");
                System.out.println("8 Inspections | 9 List/statistics");
                System.out.println("10 Files | 11 Threads | 12 Examples");
                System.out.println(returnToMain ? "0 Back" : "0 Exit");
            }
            showMenu = false;
            backToMenu = false;
            int choice = -1;
            // Keep the menu open after an input or file error.
            try {
                choice = input.number("Choice");
                switch (choice) {
                    case 0: finished = true; break;
                    case 1: staffMenu(); break;
                    case 2: visitorMenu(); break;
                    case 3: attractionMenu(); break;
                    case 4: toiletMenu(); break;
                    case 5: operatorMenu(); break;
                    case 6: queueMenu(); break;
                    case 7: operationMenu(); break;
                    case 8: inspectionMenu(); break;
                    case 9: park.displayAll(); park.displayStatistics(); break;
                    case 10: storageMenu(); break;
                    case 11: park.runConcurrent(input.positive("Cycles for each attraction")); break;
                    case 12: AssignmentTwo.runExamples(); break;
                    default: System.out.println("WARNING: Unknown menu choice.");
                }
            // A failed load leaves the old park available in the menu.
            } catch (ParkLoadException ex) {
                System.out.println("LOAD FAILED; current park unchanged.");
                for (String problem : ex.getProblems()) { System.out.println("  " + problem); }
            } catch (IOException ex) {
                System.out.println("FILE ERROR: " + ex.getMessage());
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                System.out.println("Concurrent operation interrupted; no final result is claimed.");
                finished = true;
            } catch (RuntimeException ex) {
                if ("END_OF_INPUT".equals(ex.getMessage())) { finished = true; }
                else { System.out.println("OPERATION FAILED: " + ex.getMessage()); }
            }
            // Do not print the menu over the result of an operation.
            if (!finished && choice >= 1 && choice <= 12) {
                if (!backToMenu) { finished = !input.waitForBack(); }
                showMenu = true;
            }
        }
        if (returnToMain) { System.out.println("Park kept for this session."); }
        else { System.out.println("Session ended."); }
    }

    private int crudChoice() {
        System.out.println("1 Add | 2 List | 3 Find");
        System.out.println("4 Update | 5 Delete | 0 Back");
        int action = input.number("Action");
        backToMenu = action == 0;
        return action;
    }
    private void staffMenu() {
        switch (crudChoice()) {
            case 0: break;
            case 1: park.addStaff(new Staff(input.number("Staff ID"), input.text("Name"), input.number("Age"), input.text("Role"))); break;
            case 2: park.displayStaffMembers(); break;
            case 3: System.out.println(park.getStaff(input.number("Staff ID"))); break;
            case 4: park.updateStaff(input.number("Staff ID"), input.text("New name"), input.number("New age"), input.text("New role")); break;
            case 5: park.removeStaff(input.number("Staff ID")); break;
            default: System.out.println("WARNING: Unknown action.");
        }
    }
    private void visitorMenu() {
        switch (crudChoice()) {
            case 0: break;
            case 1: park.addVisitor(new Visitor(input.number("Visitor ID"), input.text("Name"), input.number("Age"), input.text("Ticket type"))); break;
            case 2: park.displayVisitors(); break;
            case 3: System.out.println(park.getVisitor(input.number("Visitor ID"))); break;
            case 4: park.updateVisitor(input.number("Visitor ID"), input.text("New name"), input.number("New age"), input.text("New ticket")); break;
            case 5: park.removeVisitor(input.number("Visitor ID")); break;
            default: System.out.println("WARNING: Unknown action.");
        }
    }
    private void attractionMenu() {
        switch (crudChoice()) {
            case 0: break;
            case 1:
                String type = input.text("Type [RIDE/SHOW]");
                if (!"RIDE".equalsIgnoreCase(type) && !"SHOW".equalsIgnoreCase(type)) { throw new IllegalArgumentException("Expected RIDE or SHOW"); }
                String id = input.text("Attraction ID"); String name = input.text("Name"); int capacity = input.positive("Capacity");
                Attraction attraction = "RIDE".equalsIgnoreCase(type)
                    ? new Ride(id, name, capacity, park.getStatistics()) : new Show(id, name, capacity, park.getStatistics());
                park.addAttraction(attraction); break;
            case 2: park.displayAttractions(); break;
            case 3: System.out.println(park.getAttraction(input.text("Attraction ID"))); break;
            case 4: park.updateAttraction(input.text("Attraction ID"), input.text("New name"), input.positive("New capacity")); break;
            case 5: park.removeAttraction(input.text("Attraction ID")); break;
            default: System.out.println("WARNING: Unknown action.");
        }
    }
    private void toiletMenu() {
        switch (crudChoice()) {
            case 0: break;
            case 1: park.addToilet(new Toilet(input.text("Toilet ID"), input.text("Name"))); break;
            case 2: park.displayToilets(); break;
            case 3: System.out.println(park.getToilet(input.text("Toilet ID"))); break;
            case 4: park.getToilet(input.text("Toilet ID")).setName(input.text("New name")); break;
            case 5: park.removeToilet(input.text("Toilet ID")); break;
            default: System.out.println("WARNING: Unknown action.");
        }
    }
    private void operatorMenu() {
        System.out.println("1 Assign | 2 Remove | 0 Back");
        int action = input.number("Action");
        backToMenu = action == 0;
        if (action == 1) { park.assignOperator(input.text("Attraction ID"), input.number("Staff ID")); }
        else if (action == 2) { park.getAttraction(input.text("Attraction ID")).removeOperator(); }
        else if (action != 0) { System.out.println("WARNING: Unknown action."); }
    }
    private void queueMenu() {
        System.out.println("1 Join | 2 Display | 3 Remove front");
        System.out.println("4 Cancel | 0 Back");
        int action = input.number("Action");
        if (action == 0) { backToMenu = true; return; }
        Attraction attraction = park.getAttraction(input.text("Attraction ID"));
        switch (action) {
            case 1: park.queueVisitor(attraction.getId(), input.number("Visitor ID")); break;
            case 2: attraction.displayQueue(); break;
            case 3: attraction.removeNextVisitor(); break;
            case 4: attraction.cancelWaiting(input.number("Visitor ID")); break;
            default: System.out.println("WARNING: Unknown action.");
        }
    }
    private void operationMenu() {
        System.out.println("1 Run cycle | 2 History: age | 3 History: name");
        System.out.println("4 Find visit | 5 Use toilet | 0 Back");
        int action = input.number("Action");
        if (action == 0) { backToMenu = true; return; }
        if (action == 5) { park.getToilet(input.text("Toilet ID")).use(); return; }
        Attraction attraction = park.getAttraction(input.text("Attraction ID"));
        switch (action) {
            case 1: attraction.runCycle(); break;
            case 2: attraction.displayHistory(true); break;
            case 3: attraction.displayHistory(false); break;
            case 4: attraction.hasVisited(park.getVisitor(input.number("Visitor ID"))); break;
            default: System.out.println("WARNING: Unknown action.");
        }
    }
    private void inspectionMenu() {
        System.out.println("1 Start | 2 Finish | 3 Status/history | 0 Back");
        int action = input.number("Action");
        if (action == 0) { backToMenu = true; return; }
        String id = input.text("Ride or toilet ID");
        switch (action) {
            case 1: park.startInspection(id, input.number("Inspector staff ID")); break;
            case 2: park.finishInspection(id, input.number("Inspector staff ID"), input.yesNo("Passed"), input.text("Notes")); break;
            case 3:
                Inspectable item = park.getInspectable(id);
                System.out.println("Available=" + item.isAvailable() + "; inspection in progress=" + item.isInspectionInProgress());
                if (item.getInspectionRecords().isEmpty()) { System.out.println("  (no checks recorded)"); }
                for (InspectionRecord record : item.getInspectionRecords()) { System.out.println("  " + record); }
                break;
            default: System.out.println("WARNING: Unknown action.");
        }
    }
    private void storageMenu() throws IOException, ParkLoadException {
        System.out.println("1 Save | 2 Load | 3 Recover (preview)");
        System.out.println("0 Back");
        int action = input.number("Action");
        if (action == 0) { backToMenu = true; return; }
        if (action < 1 || action > 3) { throw new IllegalArgumentException("Unknown storage action"); }
        Path path = Paths.get(input.text("File path"));
        if (action == 1) {
            if (java.nio.file.Files.exists(path) && !input.yesNo("Overwrite this existing file")) { return; }
            ParkIO.save(park, path);
        } else if (action == 2) {
            park.requireStableSnapshot();
            if (input.yesNo("Replace current unsaved data if loading succeeds")) { park = ParkIO.load(path); }
        } else {
            park.requireStableSnapshot();
            // Show the new data before changing the current park.
            RecoveryResult result = ParkIO.recover(path);
            result.displayReport();
            if (input.yesNo("Apply this recovery candidate and replace current unsaved data")) {
                park = result.getPark();
                System.out.println("RECOVERY APPLIED. Save to a new file to preserve the source snapshot.");
            } else { System.out.println("RECOVERY CANCELLED; current park unchanged."); }
        }
    }
}
