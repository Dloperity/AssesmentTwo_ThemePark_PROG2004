
// Keep the fields and line number of one file record.
class RecoveryRow {
    private String[] values;
    private int number;

    RecoveryRow(String[] values, int number) { this.values = values; this.number = number; }
    String[] getValues() { return values; }
    int getNumber() { return number; }
}
