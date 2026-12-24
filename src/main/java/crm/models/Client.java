package crm.models;

import java.time.LocalDate;

/**
 * Clasa Client moștenește Person.
 * Demonstrează moștenirea OOP.
 *
 * Proiect realizat de: Stici Denis
 */
public class Client extends Person {

    private String company;
    private ClientType clientType;
    private LocalDate createdAt;

    // Constructor implicit
    public Client() {
        super();
        this.createdAt = LocalDate.now();
        this.clientType = ClientType.REGULAR;
    }

    // Constructor complet
    public Client(int id, String name, String phone, String email,
                  String company, ClientType clientType, LocalDate createdAt) {
        super(id, name, phone, email);
        this.company = company;
        this.clientType = clientType;
        this.createdAt = createdAt;
    }

    // Constructor fără id (pentru inserare nouă)
    public Client(String name, String phone, String email,
                  String company, ClientType clientType) {
        super(name, phone, email);
        this.company = company;
        this.clientType = clientType;
        this.createdAt = LocalDate.now();
    }

    // ============ GETTERS ============

    public String getCompany() { return company; }
    public ClientType getClientType() { return clientType; }
    public LocalDate getCreatedAt() { return createdAt; }

    // ============ SETTERS ============

    public void setCompany(String company) { this.company = company; }
    public void setClientType(ClientType clientType) { this.clientType = clientType; }
    public void setCreatedAt(LocalDate createdAt) { this.createdAt = createdAt; }

    /**
     * Implementarea polimorfismului din Person.
     * Returnează rolul specific al clientului.
     */
    @Override
    public String getRole() {
        return "Client";
    }

    @Override
    public String toString() {
        return name + " (" + company + ")";
    }
}
