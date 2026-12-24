package crm.models;

/**
 * Clasa abstractă de bază pentru Client și Manager.
 * Demonstrează moștenirea și polimorfismul în OOP.
 *
 * Proiect realizat de: Stici Denis
 */
public abstract class Person {

    protected int id;
    protected String name;
    protected String phone;
    protected String email;

    // Constructor implicit
    public Person() {}

    // Constructor cu parametri
    public Person(int id, String name, String phone, String email) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
    }

    // Constructor fără id (pentru inserare nouă)
    public Person(String name, String phone, String email) {
        this.name = name;
        this.phone = phone;
        this.email = email;
    }

    // ============ GETTERS ============

    public int getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }

    // ============ SETTERS ============

    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setEmail(String email) { this.email = email; }

    /**
     * Metodă abstractă pentru polimorfism.
     * Fiecare subclasă returnează rolul său specific.
     */
    public abstract String getRole();

    @Override
    public String toString() {
        return "Person{id=" + id + ", name='" + name + "', phone='" + phone + "', email='" + email + "'}";
    }
}
