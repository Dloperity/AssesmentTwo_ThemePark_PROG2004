import java.util.Comparator;

// Use ticket type to order visitors with the same name.
public class VisitorNameComparator implements Comparator<Visitor> {
    @Override
    public int compare(Visitor first, Visitor second) {
        int result = first.getName().compareToIgnoreCase(second.getName());
        if (result == 0) {
            result = first.getTicketType().compareToIgnoreCase(second.getTicketType());
        }
        return result != 0 ? result : Integer.compare(first.getId(), second.getId());
    }
}
