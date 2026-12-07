
// Shared details for staff and visitors.
public abstract class Person {
    private int id;
    private String name;
    private int age;

    protected Person(int id, String name, int age) {
        this.id = Validation.nonNegative(id, "Person ID");
        this.name = Validation.text(name, "Name");
        this.age = Validation.nonNegative(age, "Age");
    }

    public int getId() { return id; }

    public String getName() { return name; }

    public int getAge() { return age; }

    public void setName(String name) {
        this.name = Validation.text(name, "Name");
        System.out.println("Person " + id + " renamed to " + this.name);
    }

    public void setAge(int age) {
        this.age = Validation.nonNegative(age, "Age");
        System.out.println("Person " + id + " age updated to " + age);
    }

    @Override
    // People in different roles use separate IDs.
    public boolean equals(Object other) {
        if (this == other) { return true; }
        if (other == null || getClass() != other.getClass()) { return false; }
        return id == ((Person) other).id;
    }

    @Override
    // Use only the stable ID because names and ages can change.
    public int hashCode() { return id; }

    @Override
    public String toString() { return "ID=" + id + ", name=" + name + ", age=" + age; }
}
