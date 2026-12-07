
// Count all completed visits.
public class ParkStatistics {
    private long totalServed;

    public ParkStatistics() { this(0); }

    ParkStatistics(long total) {
        if (total < 0) { throw new IllegalArgumentException("Service total cannot be negative"); }
        totalServed = total;
    }

    // Different attraction threads update this shared count.
    public synchronized void recordServed(int number) {
        Validation.nonNegative(number, "Number served");
        totalServed += number;
        System.out.println("[" + Thread.currentThread().getName() + "][PARK] service total=" + totalServed);
    }

    public synchronized long getTotalServed() { return totalServed; }
}
