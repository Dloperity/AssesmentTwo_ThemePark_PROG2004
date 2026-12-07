
// Run one attraction in a thread.
public class AttractionTask implements Runnable {
    private Attraction attraction;
    private int cycles;
    private RuntimeException failure;

    public AttractionTask(Attraction attraction, int cycles) {
        Validation.required(attraction, "Attraction");
        this.attraction = attraction;
        this.cycles = Validation.positive(cycles, "Cycles");
    }

    public synchronized RuntimeException getFailure() { return failure; }

    private synchronized void recordFailure(RuntimeException problem) { failure = problem; }

    @Override
    public void run() {
        try {
            System.out.println("Worker started for " + attraction.getId());
            for (int i = 0; i < cycles; i++) {
                // Stop between cycles when shutdown asks this task to end.
                if (Thread.currentThread().isInterrupted()) { return; }
                attraction.runCycle();
                // Give other attraction tasks a chance to run between cycles.
                try { Thread.sleep(10); }
                catch (InterruptedException ex) { Thread.currentThread().interrupt(); return; }
            }
        } catch (RuntimeException ex) {
            // Save task errors for the main thread.
            recordFailure(ex);
            System.err.println("Worker failed for " + attraction.getId() + ": " + ex.getMessage());
        }
    }
}
