
// A staff member can run and check a facility.
public class Staff extends Person {
    private String role;

    public Staff(int id, String name, int age, String role) {
        super(id, name, age);
        this.role = Validation.text(role, "Staff role");
    }

    public Staff(int id, String name, int age) { this(id, name, age, "Park attendant"); }

    public String getRole() { return role; }

    public void setRole(String role) {
        this.role = Validation.text(role, "Staff role");
        System.out.println("Staff " + getId() + " role updated to " + this.role);
    }

    // The interface lets staff check both rides and toilets.
    public void startInspection(Inspectable target) {
        Validation.required(target, "Inspection target");
        target.startInspection(this);
    }

    public void finishInspection(Inspectable target, boolean passed, String notes) {
        Validation.required(target, "Inspection target");
        target.finishInspection(this, passed, notes);
    }

    @Override
    public String toString() { return "Staff{" + super.toString() + ", role=" + role + "}"; }
}
