package crm.models;

/**
 * Clasa Manager moștenește Person.
 * Demonstrează moștenirea OOP.
 *
 * Proiect realizat de: Stici Denis
 */
public class Manager extends Person {

    private String department;

    // Constructor implicit
    public Manager() {
        super();
    }

    // Constructor complet
    public Manager(int id, String name, String phone, String email, String department) {
        super(id, name, phone, email);
        this.department = department;
    }

    // Constructor fără id (pentru inserare nouă)
    public Manager(String name, String phone, String email, String department) {
        super(name, phone, email);
        this.department = department;
    }

    // ============ GETTERS ============

    public String getDepartment() { return department; }

    // ============ SETTERS ============

    public void setDepartment(String department) { this.department = department; }

    /**
     * Implementarea polimorfismului din Person.
     * Returnează rolul specific al managerului.
     */
    @Override
    public String getRole() {
        return "Manager";
    }

    @Override
    public String toString() {
        return name + " [" + department + "]";
    }
}
