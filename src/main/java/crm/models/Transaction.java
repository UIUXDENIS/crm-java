package crm.models;

import java.time.LocalDate;

/**
 * Clasa Transaction reprezintă o tranzacție din sistem.
 * Leagă un Client de un Manager.
 *
 * Proiect realizat de: Stici Denis
 */
public class Transaction {

    private int id;
    private int clientId;
    private int managerId;
    private double amount;
    private TransactionStatus status;
    private LocalDate transactionDate;
    private String description;

    // Câmpuri pentru afișare (join cu alte tabele)
    private String clientName;
    private String managerName;

    // Constructor implicit
    public Transaction() {
        this.transactionDate = LocalDate.now();
        this.status = TransactionStatus.PENDING;
    }

    // Constructor complet
    public Transaction(int id, int clientId, int managerId, double amount,
                       TransactionStatus status, LocalDate transactionDate, String description) {
        this.id = id;
        this.clientId = clientId;
        this.managerId = managerId;
        this.amount = amount;
        this.status = status;
        this.transactionDate = transactionDate;
        this.description = description;
    }

    // Constructor fără id (pentru inserare nouă)
    public Transaction(int clientId, int managerId, double amount,
                       TransactionStatus status, LocalDate transactionDate, String description) {
        this.clientId = clientId;
        this.managerId = managerId;
        this.amount = amount;
        this.status = status;
        this.transactionDate = transactionDate;
        this.description = description;
    }

    // ============ GETTERS ============

    public int getId() { return id; }
    public int getClientId() { return clientId; }
    public int getManagerId() { return managerId; }
    public double getAmount() { return amount; }
    public TransactionStatus getStatus() { return status; }
    public LocalDate getTransactionDate() { return transactionDate; }
    public String getDescription() { return description; }
    public String getClientName() { return clientName; }
    public String getManagerName() { return managerName; }

    // ============ SETTERS ============

    public void setId(int id) { this.id = id; }
    public void setClientId(int clientId) { this.clientId = clientId; }
    public void setManagerId(int managerId) { this.managerId = managerId; }
    public void setAmount(double amount) { this.amount = amount; }
    public void setStatus(TransactionStatus status) { this.status = status; }
    public void setTransactionDate(LocalDate transactionDate) { this.transactionDate = transactionDate; }
    public void setDescription(String description) { this.description = description; }
    public void setClientName(String clientName) { this.clientName = clientName; }
    public void setManagerName(String managerName) { this.managerName = managerName; }

    @Override
    public String toString() {
        return "Transaction{id=" + id + ", amount=" + amount + ", status=" + status + "}";
    }
}
