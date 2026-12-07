
// Store visitor details and sort visitors by age.
public class Visitor extends Person implements Comparable<Visitor> {
    private String ticketType;
    private static final String DEFAULT_TICKET = "Standard";

    public Visitor(int id, String name, int age, String ticketType) {
        super(id, name, age);
        this.ticketType = Validation.text(ticketType, "Ticket type");
    }

    public Visitor(int id, String name, int age) { this(id, name, age, DEFAULT_TICKET); }

    public String getTicketType() { return ticketType; }

    public void setTicketType(String type) {
        ticketType = Validation.text(type, "Ticket type");
        System.out.println("Visitor " + getId() + " ticket updated to " + ticketType);
    }

    @Override
    public int compareTo(Visitor other) {
        int result = Integer.compare(getAge(), other.getAge());
        // Use the ID to break a tie when two visitors have the same age.
        return result != 0 ? result : Integer.compare(getId(), other.getId());
    }

    @Override
    public String toString() { return "Visitor{" + super.toString() + ", ticket=" + ticketType + "}"; }
}
