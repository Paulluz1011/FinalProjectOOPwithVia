package models;

public class Employee extends Person {
    private final String id, department, position;

    public Employee(String id, String first, String last, String department, String position) {
        super(first, last, "", "", "", "", null, "", "", "", "", "", "", "");
        this.id = id;
        this.department = department;
        this.position = position;
    }

    public String getId() { return id; }
    public String getDetails() { return getFullName() + " | " + id + " | " + department + " | " + position; }

    @Override
    public void displayInformation() {
        System.out.println("ID: " + id + " | Name: " + getFullName() + " | Department: " + department + " | Position: " + position);
    }
}
