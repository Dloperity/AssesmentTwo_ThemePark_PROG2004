
// Shared checks for names, numbers and missing objects.
public class Validation {
    private Validation() { }

    public static String text(String value, String field) {
        if (value == null) {
            throw new NullPointerException(field + " must not be null");
        }
        String result = value.trim();
        if (result.isEmpty() || result.contains(",") || result.contains(";")
                || result.contains("\n") || result.contains("\r")) {
            throw new IllegalArgumentException(field + " must be nonblank and contain no comma, semicolon or newline");
        }
        return result;
    }

    public static int nonNegative(int value, String field) {
        if (value < 0) {
            throw new IllegalArgumentException(field + " must not be negative");
        }
        return value;
    }

    public static int positive(int value, String field) {
        if (value <= 0) {
            throw new IllegalArgumentException(field + " must be positive");
        }
        return value;
    }

    public static void required(Object value, String field) {
        if (value == null) {
            throw new NullPointerException(field + " must not be null");
        }
    }
}
