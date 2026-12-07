
// Shows may run with an empty queue, but still need an operator.
public class Show extends Attraction {

    public Show(String id, String name, int capacity, ParkStatistics statistics) {
        super(id, name, capacity, statistics);
    }
    @Override
    public String getType() { return "SHOW"; }
    @Override
    protected String cycleProblem() { return null; }
    @Override
    protected boolean isOpenForVisitors() { return true; }
}
