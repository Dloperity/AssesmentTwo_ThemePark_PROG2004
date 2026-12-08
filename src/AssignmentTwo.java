import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

// Main menu and example tests.
public class AssignmentTwo {
    private static int allExampleChecks;

    public static void main(String[] args) {
        if (args.length > 1 || (args.length == 1 && !"--all".equals(args[0])
                && !"--verify".equals(args[0]) && !"--interactive".equals(args[0]))) {
            System.out.println("Usage: java -cp bin AssignmentTwo [--all|--verify|--interactive]");
            return;
        }
        try (Scanner scanner = new Scanner(System.in)) {
            input = new ConsoleInput(scanner);
            if (args.length == 0) { runMenu(); }
            else if ("--all".equals(args[0])) { runExamples(); }
            else if ("--interactive".equals(args[0])) { new ConsoleMenu(scanner).run(); }
            else { runVerification(); }
        } catch (IOException | ParkLoadException ex) {
            System.err.println("File operation failed: " + ex.getMessage());
            System.exit(1);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            System.err.println("Operation interrupted.");
            System.exit(1);
        }
    }

    private static void runVerification() throws IOException, ParkLoadException, InterruptedException {
        runExamples();
        checks = 0;
        checkInputErrors();
        checkConsoleInput();
        checkFileErrors();
        int total = allExampleChecks + checks;
        System.out.println("ALL " + total + " PROJECT CHECKS PASSED.");
    }

    private static ConsoleInput input;
    private static ConsoleMenu liveMenu;
    private static int checks;

    private static void runMenu() {
        boolean finished = false;
        boolean showMenu = true;
        while (!finished) {
            if (showMenu) { printMenu(); }
            showMenu = false;
            int choice = -1;
            try {
                choice = input.number("Choice");
                switch (choice) {
                    case 0: finished = true; break;
                    case 1: runModule(1); break;
                    case 2: runModule(2); break;
                    case 3: runModule(3); break;
                    case 4: runModule(4); break;
                    case 5: runModule(5); break;
                    case 6: runModule(6); break;
                    case 7: runModule(7); break;
                    case 8: runModule(8); break;
                    case 9: runModule(9); break;
                    case 10: runModule(10); break;
                    case 11: runModule(11); break;
                    case 12: runExamples(); break;
                    case 13:
                        if (liveMenu == null) {
                            // Create this park once so changes stay when we return to this menu.
                            liveMenu = new ConsoleMenu(input, createRecordedPark());
                            System.out.println("Sample park: staff 101-103; visitors 201-206; R1/R2/S1/T1.");
                        }
                        liveMenu.run();
                        showMenu = true;
                        break;
                    default: System.out.println("Choose 0 through 13.");
                }
            } catch (ParkLoadException ex) {
                System.out.println("DEMO LOAD FAILED: " + ex.getMessage());
            // A file error is reported here, then the user can choose another action.
            } catch (IOException ex) {
                System.out.println("DEMO FILE ERROR: " + ex.getMessage());
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                System.out.println("Demo interrupted after workers were stopped.");
                finished = true;
            } catch (IllegalStateException ex) {
                if ("END_OF_INPUT".equals(ex.getMessage())) { finished = true; }
                else { throw ex; }
            }
            if (!finished && choice >= 1 && choice <= 12) {
                finished = !input.waitForBack();
                showMenu = true;
            }
        }
        System.out.println("Program ended.");
    }

    private static void printMenu() {
        System.out.println("\nTheme Park - Examples");
        System.out.println("1 Staff  | 2 Visitors  | 3 Facilities");
        System.out.println("4 Queue  | 5 Cycles/history");
        System.out.println("6 Safety | 7 Statistics");
        System.out.println("8 Export | 9 Import/recovery");
        System.out.println("10 Threads | 11 Classes/sort");
        System.out.println("12 All examples | 13 Manage park");
        System.out.println("0 Exit");
    }

    public static void runExamples() throws IOException, ParkLoadException, InterruptedException {
        int total = 0;
        for (int module = 1; module <= 11; module++) {
            runModule(module);
            total += checks;
        }
        allExampleChecks = total;
        System.out.println("All examples passed: " + total + " checks.");
    }

    private static void runModule(int module) throws IOException, ParkLoadException, InterruptedException {
        checks = 0;
        System.out.println("\n--- Example " + module + " ---");
        switch (module) {
            case 1: staffCrud(); break;
            case 2: visitorCrud(); break;
            case 3: facilityCrud(); break;
            case 4: waitingQueue(); break;
            case 5: cyclesAndHistory(); break;
            case 6: operatorsAndSafety(); break;
            case 7: lookupAndStatistics(); break;
            case 8: exportExample(); break;
            case 9: importExample(); break;
            case 10: concurrentExample(); break;
            case 11: objectDesign(); break;
            default: throw new IllegalArgumentException("Unknown example");
        }
        System.out.println("Example " + module + " passed: " + checks + " checks.");
    }

    private static void check(boolean condition, String description) {
        // Stop the example if its expected result is wrong.
        if (!condition) { throw new IllegalStateException("CHECK FAILED: " + description); }
        checks++;
    }

    private static void step(String action) {
        System.out.println("\n" + action);
    }

    // Create a new park for each example.
    private static ThemePark createExamplePark() {
        ThemePark park = new ThemePark();
        park.addStaff(new Staff(101, "Alex Operator", 30, "Ride operator"));
        park.addStaff(new Staff(102, "Morgan Inspector", 40, "Safety inspector"));
        park.addStaff(new Staff(103, "Casey Performer", 25, "Show operator"));
        park.addVisitor(new Visitor(201, "Alex Green", 20, "Standard"));
        park.addVisitor(new Visitor(202, "Alex Green", 35, "VIP"));
        park.addVisitor(new Visitor(203, "Jordan", 12, "Junior"));
        park.addVisitor(new Visitor(204, "Devon", 60, "Senior"));
        park.addVisitor(new Visitor(205, "赵刚", 28, "Standard"));
        park.addVisitor(new Visitor(206, "Riley", 25, "VIP"));
        park.addAttraction(new Ride("R1", "River Ride", 2, park.getStatistics()));
        park.addAttraction(new Ride("R2", "Sky Wheel", 3, park.getStatistics()));
        park.addAttraction(new Show("S1", "Stage Show", 3, park.getStatistics()));
        park.addToilet(new Toilet("T1", "North Toilets"));
        return park;
    }

    // This park has queues, repeat visits and a closed ride.
    private static ThemePark createRecordedPark() {
        ThemePark park = createExamplePark();
        park.assignOperator("R1", 101); park.assignOperator("R2", 101); park.assignOperator("S1", 103);
        park.queueVisitor("R1", 201); park.queueVisitor("R1", 202); park.queueVisitor("R1", 203);
        park.getAttraction("R1").runCycle();
        park.queueVisitor("R1", 201); park.getAttraction("R1").runCycle();
        park.queueVisitor("R1", 206); park.queueVisitor("R1", 203);
        park.queueVisitor("R2", 204); park.getAttraction("R2").runCycle(); park.queueVisitor("R2", 205);
        park.queueVisitor("S1", 201); park.getAttraction("S1").runCycle();
        park.queueVisitor("S1", 202); park.queueVisitor("S1", 206);
        park.startInspection("R1", 102); park.finishInspection("R1", 102, true, "Brakes checked");
        park.startInspection("R2", 102); park.finishInspection("R2", 102, false, "Repair required");
        park.startInspection("T1", 102); park.finishInspection("T1", 102, true, "Clean and safe");
        return park;
    }

    private static void staffCrud() {
        ThemePark park = createExamplePark();
        System.out.println("Staff before: " + park.getStaffMembers().size());
        step("CREATE staff 104");
        park.addStaff(new Staff(104, "Taylor Temporary", 22, "Guide"));
        // A second object must not take an existing staff ID.
        boolean duplicate = false;
        try { park.addStaff(new Staff(104, "Other staff", 30, "Guide")); }
        catch (IllegalArgumentException ex) { duplicate = true; }
        check(duplicate && park.getStaffMembers().size() == 4, "The same staff ID cannot be added twice");
        check(park.getStaffMembers().size() == 4, "Staff count changed from 3 to 4");
        step("READ staff 104 by ID");
        System.out.println(park.getStaff(104));
        check("Guide".equals(park.getStaff(104).getRole()), "ID lookup returns the created employee");
        step("UPDATE staff 104");
        park.updateStaff(104, "Taylor Updated", 23, "Senior guide");
        check("Taylor Updated".equals(park.getStaff(104).getName()) && park.getStaff(104).getAge() == 23,
            "Name and age changed while ID stayed 104");
        step("DELETE unused staff 104");
        park.removeStaff(104);
        check(park.getStaffMembers().size() == 3, "Staff count returned to 3");
        boolean missing = false;
        try { park.getStaff(104); } catch (IllegalArgumentException ex) { missing = true; System.out.println("Expected missing lookup: " + ex.getMessage()); }
        check(missing, "Deleted staff can no longer be found");
        park.assignOperator("R1", 101);
        boolean protectedOperator = false;
        try { park.removeStaff(101); } catch (IllegalStateException ex) { protectedOperator = true; System.out.println("Expected deletion protection: " + ex.getMessage()); }
        check(protectedOperator && park.getStaffMembers().size() == 3, "An assigned operator is retained");
        System.out.println("Staff after: " + park.getStaffMembers().size());
    }

    private static void visitorCrud() {
        ThemePark park = createExamplePark();
        System.out.println("Visitors before: " + park.getVisitors().size());
        step("CREATE visitor 207");
        park.addVisitor(new Visitor(207, "Taylor Visitor", 18, "Standard"));
        boolean duplicate = false;
        try { park.addVisitor(new Visitor(207, "Other visitor", 20, "VIP")); }
        catch (IllegalArgumentException ex) { duplicate = true; }
        check(duplicate && park.getVisitors().size() == 7, "The same visitor ID cannot be added twice");
        check(park.getVisitors().size() == 7, "Visitor count changed from 6 to 7");
        step("READ visitor 207");
        System.out.println(park.getVisitor(207));
        check(park.getVisitor(207).getAge() == 18, "New visitor details can be queried");
        step("UPDATE visitor 207");
        park.updateVisitor(207, "Taylor VIP", 19, "VIP");
        check("VIP".equals(park.getVisitor(207).getTicketType()) && park.getVisitor(207).getAge() == 19,
            "Visitor name, age and ticket can be updated");
        boolean rejected = false;
        // A bad age must not change the stored name.
        try { park.updateVisitor(207, "Should not be stored", -1, "VIP"); }
        catch (IllegalArgumentException ex) { rejected = true; System.out.println("Expected invalid update: " + ex.getMessage()); }
        check(rejected && "Taylor VIP".equals(park.getVisitor(207).getName()), "Invalid update preserves all prior details");
        step("DELETE visitor 207");
        park.removeVisitor(207);
        check(park.getVisitors().size() == 6, "Unused visitor deleted");
        boolean missing = false;
        try { park.getVisitor(207); } catch (IllegalArgumentException ex) { missing = true; }
        check(missing, "Deleted visitor is absent from ID lookup");
        park.queueVisitor("R1", 201);
        rejected = false;
        try { park.removeVisitor(201); } catch (IllegalStateException ex) { rejected = true; System.out.println("Expected reference protection: " + ex.getMessage()); }
        check(rejected && park.getVisitors().size() == 6, "Queued visitor cannot be deleted accidentally");
        System.out.println("Visitors after: " + park.getVisitors().size());
    }

    private static void facilityCrud() {
        ThemePark park = createExamplePark();
        System.out.println("Facilities before: " + (park.getAttractions().size() + park.getToilets().size()));
        step("CREATE ride, show and toilet");
        park.addAttraction(new Ride("R9", "Temporary Ride", 1, park.getStatistics()));
        park.addAttraction(new Show("S9", "Temporary Show", 2, park.getStatistics()));
        park.addToilet(new Toilet("T9", "Temporary Toilets"));
        check(park.getAttractions().size() == 5 && park.getToilets().size() == 2, "Three facility types added");
        step("READ facilities by ID");
        System.out.println(park.getAttraction("R9")); System.out.println(park.getAttraction("S9")); System.out.println(park.getToilet("T9"));
        check("SHOW".equals(park.getAttraction("S9").getType()), "Lookup preserves the concrete attraction type");
        step("UPDATE facility names and capacity");
        park.updateAttraction("R9", "Renamed Ride", 4); park.updateAttraction("S9", "Renamed Show", 5);
        park.getToilet("T9").setName("Renamed Toilets");
        check(park.getAttraction("R9").getCapacity() == 4 && park.getAttraction("S9").getCapacity() == 5,
            "Both attraction capacities changed");
        check("Renamed Toilets".equals(park.getToilet("T9").getName()), "Toilet name changed");
        boolean rejected = false;
        try { park.updateAttraction("R9", "Bad change", 0); }
        catch (IllegalArgumentException ex) { rejected = true; }
        check(rejected && "Renamed Ride".equals(park.getAttraction("R9").getName()), "Bad capacity does not change the name");
        rejected = false;
        try { park.addToilet(new Toilet("R1", "Other facility")); }
        catch (IllegalArgumentException ex) { rejected = true; }
        check(rejected, "Different facility types cannot use the same ID");
        step("DELETE the three unused facilities");
        // These new facilities have no visits, so they can be deleted.
        park.removeAttraction("R9"); park.removeAttraction("S9"); park.removeToilet("T9");
        check(park.getAttractions().size() == 3 && park.getToilets().size() == 1, "Original facility counts restored");
        boolean missing = false;
        try { park.getAttraction("R9"); } catch (IllegalArgumentException ex) { missing = true; }
        check(missing, "Deleted facility lookup fails clearly");
        park.queueVisitor("R1", 201);
        boolean protectedQueue = false;
        try { park.removeAttraction("R1"); } catch (IllegalStateException ex) { protectedQueue = true; System.out.println("Expected facility protection: " + ex.getMessage()); }
        check(protectedQueue, "A facility with waiting visitors is retained");
        System.out.println("Facilities after: " + (park.getAttractions().size() + park.getToilets().size()));
    }

    private static void waitingQueue() {
        ThemePark park = createExamplePark(); Attraction ride = park.getAttraction("R1");
        step("JOIN in arrival order, then DISPLAY");
        park.queueVisitor("R1", 202); park.queueVisitor("R1", 203); park.queueVisitor("R1", 201);
        ride.displayQueue();
        check(ride.getWaitingCount() == 3 && ride.getCapacity() == 2, "Waiting queue may exceed batch capacity");
        boolean duplicate = false;
        try { park.queueVisitor("R1", 202); } catch (IllegalStateException ex) { duplicate = true; System.out.println("Expected duplicate rejection: " + ex.getMessage()); }
        check(duplicate && ride.getWaitingCount() == 3, "Duplicate waiting identity does not change queue");
        boolean rejected = false;
        try { ride.joinQueue(null); } catch (NullPointerException ex) { rejected = true; }
        check(rejected && ride.getWaitingCount() == 3, "A null visitor cannot enter the queue");
        rejected = false;
        // This list must not let us clear the real queue.
        try { ride.getWaitingVisitors().clear(); } catch (UnsupportedOperationException ex) { rejected = true; }
        check(rejected && ride.getWaitingCount() == 3, "The queue copy cannot change the real queue");
        check(ride.cancelWaiting(999) == 0, "An unknown visitor is not removed");
        step("CANCEL visitor 203");
        check(ride.cancelWaiting(203) == 1, "Selected waiting entry removed"); ride.displayQueue();
        step("REMOVE NEXT");
        check(ride.removeNextVisitor().getId() == 202, "FIFO removes the earliest remaining visitor"); ride.displayQueue();
        check(ride.getWaitingVisitors().get(0).getId() == 201 && ride.getServedCount() == 0,
            "Remaining order is preserved; removal alone is not a service");
        ride.removeNextVisitor(); check(ride.removeNextVisitor() == null, "Empty queue is handled safely");
    }

    private static int runAndShow(Attraction attraction) {
        int served = attraction.runCycle();
        System.out.println(attraction.getId() + ": cycles=" + attraction.getCyclesRun()
            + ", waiting=" + attraction.getWaitingCount() + ", visits=" + attraction.getServedCount());
        return served;
    }

    private static void cyclesAndHistory() {
        ThemePark park = createExamplePark(); Attraction ride = park.getAttraction("R1"); Attraction show = park.getAttraction("S1");
        park.assignOperator("R1", 101); park.assignOperator("S1", 103);
        park.queueVisitor("R1", 201); park.queueVisitor("R1", 202); park.queueVisitor("R1", 203);
        step("RUN with a capacity of two");
        check(runAndShow(ride) == 2, "First cycle serves two visitors");
        check(ride.getWaitingCount() == 1 && ride.getServedCount() == 2, "One visitor remains waiting");
        check(runAndShow(ride) == 1 && ride.getCyclesRun() == 2, "Second cycle serves the remaining visitor");
        // Let the same visitor join again to test repeat visits.
        park.queueVisitor("R1", 201); check(runAndShow(ride) == 1, "A previous visitor may queue and ride again");
        check(ride.getServedCount() == 4 && ride.hasVisited(park.getVisitor(201)), "History retains the repeat visit");
        step("DISPLAY both history orders");
        List<Visitor> original = ride.getHistory(); ride.displayHistory(true); ride.displayHistory(false);
        check(original.equals(ride.getHistory()), "Sorting the display leaves original history unchanged");
        boolean rejected = false;
        try { ride.getHistory().clear(); } catch (UnsupportedOperationException ex) { rejected = true; }
        check(rejected && ride.getServedCount() == 4, "The history copy cannot change saved visits");
        check(runAndShow(ride) == -1 && ride.getCyclesRun() == 3, "Empty ride refuses without another cycle");
        check(runAndShow(show) == 0 && show.getCyclesRun() == 1, "Empty show still performs once");
        check(park.getStatistics().getTotalServed() == 4 && park.getDistinctVisitorCount() == 3,
            "Four services represent three different visitors");
    }

    private static void operatorsAndSafety() {
        ThemePark park = createExamplePark(); Attraction ride = park.getAttraction("R1");
        park.queueVisitor("R1", 201);
        check(ride.runCycle() == -1, "An unstaffed ride refuses to run");
        check(park.getAttraction("S1").runCycle() == -1, "A show also needs an operator");
        step("ASSIGN then REMOVE operator");
        park.assignOperator("R1", 101); check(ride.getOperator() == park.getStaff(101), "Registered operator assigned");
        ride.removeOperator(); check(ride.runCycle() == -1, "Removing operator prevents operation"); park.assignOperator("R1", 101);
        step("START inspection; try operating while closed");
        park.startInspection("R1", 102);
        // Only the starting inspector should be allowed to finish.
        boolean wrongStaff = false;
        try { park.finishInspection("R1", 101, true, "Wrong staff"); }
        catch (IllegalStateException ex) { wrongStaff = true; }
        check(wrongStaff && park.getInspectable("R1").isInspectionInProgress(), "Only the staff member who started a check may finish it");
        check(ride.runCycle() == -1 && ride.getWaitingCount() == 1, "Inspection closes ride and preserves waiting visitor");
        park.finishInspection("R1", 102, false, "Repair needed");
        check(!park.getInspectable("R1").isAvailable(), "Failed inspection keeps ride closed");
        step("REINSPECT and REOPEN");
        park.startInspection("R1", 102); park.finishInspection("R1", 102, true, "Repair verified");
        check(ride.runCycle() == 1, "Passed reinspection permits service");
        park.startInspection("T1", 102); check(!park.getToilet("T1").use(), "Same inspection contract closes a toilet");
        park.finishInspection("T1", 102, true, "Clean and safe"); check(park.getToilet("T1").use(), "Toilet reopens after passing");
        System.out.println("Ride checks recorded: " + park.getInspectable("R1").getInspectionRecords().size());
    }

    private static void lookupAndStatistics() {
        ThemePark park = createExamplePark();
        park.assignOperator("R1", 101); park.assignOperator("S1", 103);
        park.queueVisitor("R1", 201); park.getAttraction("R1").runCycle();
        park.queueVisitor("R1", 201); park.queueVisitor("R1", 202); park.getAttraction("R1").runCycle();
        park.queueVisitor("S1", 201); park.getAttraction("S1").runCycle();
        step("LOOK UP by ID and REPORT totals");
        park.displayStatistics();
        check(park.getAttraction("R1").getServedCount() == 3, "R1 has three service events");
        check(park.getAttraction("S1").getServedCount() == 1, "S1 has one service event");
        check(park.getStatistics().getTotalServed() == 4 && park.getHistoryServiceTotal() == 4,
            "Shared counter equals all history events");
        check(park.getDistinctVisitorCount() == 2, "Cross-attraction repeats count once in the distinct total");
        // Both histories should show changes to this visitor.
        park.updateVisitor(201, "Alex Updated", 21, "VIP");
        check("Alex Updated".equals(park.getAttraction("R1").getHistory().get(0).getName())
            && park.getAttraction("S1").getHistory().get(0) == park.getVisitor(201), "A visitor update is shared by all visit records");
        boolean missing = false;
        try { park.getAttraction("UNKNOWN"); } catch (IllegalArgumentException ex) { missing = true; System.out.println("Expected missing lookup: " + ex.getMessage()); }
        check(missing, "Unknown identifier produces a clear lookup error");
    }

    // Write a real file and read it back.
    private static void exportExample() throws IOException, ParkLoadException {
        ThemePark park = createRecordedPark();
        Path target = Paths.get("data", "examples", "exported-park.txt");
        step("EXPORT complete park");
        ParkIO.save(park, target);
        List<String> lines = Files.readAllLines(target, StandardCharsets.UTF_8);
        // A short preview leaves room for the result and file path.
        System.out.println("File preview (first 6 of " + lines.size() + " rows):");
        for (int i = 0; i < Math.min(6, lines.size()); i++) { System.out.println(lines.get(i)); }
        check(lines.contains("PARK,1,6"), "Actual output includes all six service events");
        ThemePark restored = ParkIO.load(target);
        check(restored.getStaffMembers().size() == 3 && restored.getVisitors().size() == 6,
            "Export includes complete staff and visitor entities");
        check(restored.getAttractions().size() == 3 && restored.getToilets().size() == 1,
            "Export includes all facility types");
        check(restored.getAttraction("R1").getHistory().equals(park.getAttraction("R1").getHistory()),
            "Export round trip preserves repeated history identities and order");
        check(!restored.getInspectable("R2").isAvailable(), "Export preserves failed inspection and closed status");
    }

    // Read the supplied files and check the result.
    private static void importExample() throws IOException, ParkLoadException {
        Path source = Paths.get("examples", "park-valid.txt");
        Path damaged = Paths.get("examples", "park-damaged.txt");
        // Keep a copy to check that loading leaves the file unchanged.
        List<String> original = Files.readAllLines(source, StandardCharsets.UTF_8);
        step("IMPORT supplied example, without first choosing export");
        ThemePark restored = ParkIO.load(source); restored.displayStatistics();
        System.out.println("Imported visitor: " + restored.getVisitor(205));
        Attraction ride = restored.getAttraction("R1");
        check(restored.getStatistics().getTotalServed() == 6 && restored.getDistinctVisitorCount() == 4,
            "Imported service and distinct totals match the supplied file");
        check(ride.getWaitingCount() == 2 && ride.getWaitingVisitors().get(0).getId() == 206
            && ride.getWaitingVisitors().get(1).getId() == 203, "Import preserves exact FIFO order");
        check(ride.getHistory().size() == 4 && ride.getHistory().get(0) == ride.getHistory().get(3),
            "Import preserves duplicate visits and canonical object identity");
        check("赵刚".equals(restored.getVisitor(205).getName()), "UTF-8 visitor details import correctly");
        check(ride.runCycle() == 2 && restored.getStatistics().getTotalServed() == 8,
            "Imported park remains usable and counts new visits once");
        check(original.equals(Files.readAllLines(source, StandardCharsets.UTF_8)), "Import does not rewrite the source example");
        boolean strictRejected = false;
        try { ParkIO.load(damaged); } catch (ParkLoadException ex) { strictRejected = true; System.out.println("Expected complete-load refusal: " + ex.getMessage()); }
        check(strictRejected, "Complete loading clearly rejects a damaged snapshot");
        step("RECOVER valid records from a supplied damaged file");
        // Keep recovery separate from the park already being used.
        RecoveryResult result = ParkIO.recover(damaged); result.displayReport();
        check(result.getWarnings().size() >= 4, "Skipped rows, unknown visitor and repaired total are reported");
        check(result.getPark().getStatistics().getTotalServed() == 6 && restored.getStatistics().getTotalServed() == 8,
            "Recovery candidate has correct totals and does not mutate the previously imported park");
        Path output = Paths.get("data", "examples", "recovered-park.txt");
        ParkIO.save(result.getPark(), output);
        check(ParkIO.load(output).getHistoryServiceTotal() == 6, "Recovered data can be exported and imported again");
    }

    private static void concurrentExample() throws InterruptedException {
        ThemePark park = createExamplePark();
        park.assignOperator("R1", 101); park.assignOperator("R2", 102); park.assignOperator("S1", 103);
        for (Attraction attraction : park.getAttractions()) {
            for (int id = 201; id <= 206; id++) { park.queueVisitor(attraction.getId(), id); }
        }
        step("RUN three attractions concurrently");
        // Each attraction serves the same six visitors: 18 visits in total.
        park.runConcurrent(3);
        check(!park.isRunning(), "All workers finished before final results are read");
        check(park.getHistoryServiceTotal() == 18 && park.getStatistics().getTotalServed() == 18,
            "Three attractions each served six visitors without losing increments");
        check(park.getDistinctVisitorCount() == 6, "Eighteen services correspond to six visitor identities");
        check(park.getAttraction("R1").getCyclesRun() == 3 && park.getAttraction("R2").getCyclesRun() == 2
            && park.getAttraction("S1").getCyclesRun() == 3, "Ride and show empty-cycle rules remain different under concurrency");
    }

    private static void objectDesign() {
        ThemePark park = createExamplePark();
        step("DISPLAY mixed subtypes through Attraction references");
        for (Attraction attraction : park.getAttractions()) { System.out.println(attraction); }
        check(park.getAttraction("R1") instanceof Inspectable && !(park.getAttraction("S1") instanceof Inspectable),
            "Inspection capability is separate from attraction inheritance");
        ArrayList<Visitor> sorted = new ArrayList<Visitor>(park.getVisitors()); Collections.sort(sorted);
        printVisitorOrder("Visitors by age", sorted);
        check(sorted.get(0).getId() == 203 && sorted.get(sorted.size() - 1).getId() == 204,
            "Comparable orders the child and senior correctly");
        Collections.sort(sorted, new VisitorNameComparator()); printVisitorOrder("Visitors by name/ticket", sorted);
        check(sorted.get(0).getId() == 201 && sorted.get(1).getId() == 202,
            "Same-name visitors are ordered by ticket category");
        Visitor sameIdentity = new Visitor(201, "Different details", 99, "VIP");
        check(park.getVisitor(201).equals(sameIdentity) && park.getVisitor(201).hashCode() == sameIdentity.hashCode(),
            "Identity depends on stable ID rather than mutable details");
        check(!park.getVisitor(201).equals(new Staff(201, "Staff", 30, "Guide")), "Staff and visitor IDs are kept separate");
    }

    private static void printVisitorOrder(String label, List<Visitor> visitors) {
        System.out.println(label + ":");
        for (Visitor visitor : visitors) {
            System.out.println("  " + visitor.getId() + " " + visitor.getName()
                + " | age " + visitor.getAge() + " | " + visitor.getTicketType());
        }
    }

    // Keep a few common input error checks.
    private static void checkInputErrors() {
        boolean rejected = false;
        try { new Visitor(-1, "Bad ID", 20); }
        catch (IllegalArgumentException ex) { rejected = true; }
        check(rejected, "Negative ID is refused");
        rejected = false;
        try { new Staff(1, " ", 30, "Guide"); }
        catch (IllegalArgumentException ex) { rejected = true; }
        check(rejected, "Blank name is refused");
        rejected = false;
        try { new Visitor(1, "Bad age", -1); }
        catch (IllegalArgumentException ex) { rejected = true; }
        check(rejected, "Negative age is refused");
        rejected = false;
        try { new Visitor(1, "Bad,Name", 20); }
        catch (IllegalArgumentException ex) { rejected = true; }
        check(rejected, "Names cannot contain the file separator");
    }

    // Use fixed input to check the return prompt without typing each time.
    private static void checkConsoleInput() {
        step("CHECK console input and return");
        try (Scanner scanner = new Scanner("0\n5\n")) {
            ConsoleInput sample = new ConsoleInput(scanner);
            check(sample.waitForBack() && sample.number("Next choice") == 5,
                "Returning with 0 leaves the next choice unread");
        }
        try (Scanner scanner = new Scanner("text\n-1\n3\n0\n7\n")) {
            ConsoleInput sample = new ConsoleInput(scanner);
            check(sample.waitForBack() && sample.number("Next choice") == 7,
                "The return prompt skips bad input and waits for 0");
        }
        // Ending input should close the wait instead of asking forever.
        try (Scanner scanner = new Scanner("")) {
            check(!new ConsoleInput(scanner).waitForBack(), "Empty input ends the return wait safely");
        }
        try (Scanner scanner = new Scanner("3\n")) {
            check(!new ConsoleInput(scanner).waitForBack(), "Input ending before 0 also ends the wait");
        }
        try (Scanner scanner = new Scanner("text\n2147483648\n-1\n6\n")) {
            check(new ConsoleInput(scanner).number("Number") == 6,
                "Number input rejects text, overflow and negative values");
        }
        try (Scanner scanner = new Scanner("0\ntext\n-1\n2\n")) {
            check(new ConsoleInput(scanner).positive("Capacity") == 2,
                "Positive input keeps asking until the value is above 0");
        }
        try (Scanner scanner = new Scanner("maybe\nY\nn\n")) {
            ConsoleInput sample = new ConsoleInput(scanner);
            check(sample.yesNo("Confirm") && !sample.yesNo("Confirm again"),
                "Confirmation rejects unknown answers and reads yes or no");
        }
        try (Scanner scanner = new Scanner("\n   \n  赵 刚  \n")) {
            check("赵 刚".equals(new ConsoleInput(scanner).text("Name")),
                "Text input rejects blank lines and keeps spaces inside a name");
        }
        System.out.println("Console input checks passed: 8.");
    }

    private static ArrayList<String> fileRows() {
        return new ArrayList<String>(Arrays.asList("PARK,1,3", "STAFF,1,Sam,30,Operator",
            "VISITOR,2,Taylor,20,Standard", "VISITOR,3,Jordan,15,Junior",
            "ATTRACTION,RIDE,R1,Test Ride,2,1,1,true", "ATTRACTION,SHOW,S1,Test Show,2,1,1,",
            "QUEUE,R1,3;2", "HISTORY,R1,2;2", "QUEUE,S1,", "HISTORY,S1,3", "TOILET,T1,Toilets,true"));
    }

    private static void rejectFile(String name, List<String> rows) throws IOException {
        Path file = Paths.get("verification", name + ".txt");
        Files.write(file, rows, StandardCharsets.UTF_8);
        boolean rejected = false;
        try { ParkIO.load(file); } catch (ParkLoadException ex) { rejected = true; }
        check(rejected, name + " is refused by complete loading");
    }

    // Keep file errors that could change or lose park data.
    private static void checkFileErrors() throws IOException, ParkLoadException {
        Path directory = Paths.get("verification");
        Files.createDirectories(directory);
        boolean rejected = false;
        try { ParkIO.load(directory.resolve("missing.txt")); }
        catch (ParkLoadException ex) { rejected = true; }
        check(rejected, "Missing file is reported");
        rejectFile("empty-file", new ArrayList<String>());
        // Start with valid data and change one field for each error test.
        ArrayList<String> rows = fileRows(); rows.set(6, "QUEUE,R1,999");
        rejectFile("unknown-visitor", rows);
        rows = fileRows(); rows.set(4, "ATTRACTION,RIDE,R1,Test Ride,0,1,1,true");
        rejectFile("bad-capacity", rows);
        rows = fileRows(); rows.add("VISITOR,2,Other visitor,21,VIP");
        rejectFile("same-id", rows);
        rows = fileRows(); rows.set(0, "PARK,1,99");
        rejectFile("wrong-total", rows);

        // Bad safety data must not reopen a ride during recovery.
        rows = fileRows(); rows.add("INSPECTION,R1,1,999,true,Unknown staff");
        Path damaged = directory.resolve("bad-safety.txt");
        Files.write(damaged, rows, StandardCharsets.UTF_8);
        RecoveryResult result = ParkIO.recover(damaged);
        check(result.getPark().getAttractions().size() == 1
            && result.getPark().getStatistics().getTotalServed() == 1,
            "A ride with bad safety data is skipped; the show is kept");
        check(rows.equals(Files.readAllLines(damaged, StandardCharsets.UTF_8)), "Recovery does not rewrite the source file");

        rows = fileRows(); rows.set(4, "ATTRACTION,RIDE,R1,Test Ride,2,999,1,true");
        Files.write(damaged, rows, StandardCharsets.UTF_8);
        result = ParkIO.recover(damaged);
        check(result.getPark().getAttraction("R1").getOperator() == null
            && result.getPark().getAttraction("R1").runCycle() == -1,
            "A missing operator is cleared and the ride cannot run");
        rows = fileRows(); rows.remove("QUEUE,R1,3;2");
        Files.write(damaged, rows, StandardCharsets.UTF_8);
        result = ParkIO.recover(damaged);
        check(result.getPark().getAttractions().size() == 1
            && result.getPark().getStatistics().getTotalServed() == 1,
            "A ride with a missing queue is skipped");
        Files.write(damaged, Arrays.asList("PARK,2,0"), StandardCharsets.UTF_8);
        rejected = false;
        try { ParkIO.recover(damaged); } catch (ParkLoadException ex) { rejected = true; }
        check(rejected, "Unknown file version is refused");

        ThemePark park = createExamplePark();
        Path saved = directory.resolve("unchanged.txt"); ParkIO.save(park, saved);
        // Check later that a refused save leaves the old file unchanged.
        List<String> before = Files.readAllLines(saved, StandardCharsets.UTF_8);
        // Try saving over the file while a safety check is still open.
        park.startInspection("T1", 102);
        rejected = false;
        try { ParkIO.save(park, saved); } catch (IllegalStateException ex) { rejected = true; }
        check(rejected && before.equals(Files.readAllLines(saved, StandardCharsets.UTF_8)),
            "An unfinished check cannot overwrite a saved file");
        park.finishInspection("T1", 102, true, "Check finished");
        Attraction ride = park.getAttraction("R1");
        ride.recordVisit(new Visitor(999, "Not registered", 20));
        rejected = false;
        try { ParkIO.save(park, saved); } catch (IllegalArgumentException ex) { rejected = true; }
        check(rejected && before.equals(Files.readAllLines(saved, StandardCharsets.UTF_8)),
            "A visitor outside the park cannot enter a saved file");
    }
}
