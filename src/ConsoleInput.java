import java.util.Scanner;

// Read and check user input.
public class ConsoleInput {
    private Scanner scanner;

    public ConsoleInput(Scanner scanner) {
        Validation.required(scanner, "Scanner");
        this.scanner = scanner;
    }

    public String text(String prompt) {
        while (true) {
            System.out.print(prompt + ": ");
            if (!scanner.hasNextLine()) { throw new IllegalStateException("END_OF_INPUT"); }
            // Read a full line so names may contain spaces.
            try { return Validation.text(scanner.nextLine(), prompt); }
            catch (IllegalArgumentException ex) { System.out.println("INPUT ERROR: " + ex.getMessage()); }
        }
    }

    public int number(String prompt) {
        while (true) {
            try { return Validation.nonNegative(Integer.parseInt(text(prompt)), prompt); }
            catch (NumberFormatException ex) { System.out.println("INPUT ERROR: Enter a whole number within the int range."); }
            catch (IllegalArgumentException ex) { System.out.println("INPUT ERROR: " + ex.getMessage()); }
        }
    }

    public int positive(String prompt) {
        while (true) {
            int value = number(prompt);
            if (value > 0) { return value; }
            System.out.println("INPUT ERROR: The value must be positive.");
        }
    }

    // Leave the result on screen until the user asks to go back.
    public boolean waitForBack() {
        try {
            while (number("0 Back") != 0) {
                System.out.println("Enter 0 to return.");
            }
            return true;
        } catch (IllegalStateException ex) {
            if ("END_OF_INPUT".equals(ex.getMessage())) { return false; }
            throw ex;
        }
    }

    // Ask again instead of treating an unknown answer as no.
    public boolean yesNo(String prompt) {
        while (true) {
            String value = text(prompt + " [y/n]");
            if ("y".equalsIgnoreCase(value)) { return true; }
            if ("n".equalsIgnoreCase(value)) { return false; }
            System.out.println("INPUT ERROR: Enter y or n.");
        }
    }
}
