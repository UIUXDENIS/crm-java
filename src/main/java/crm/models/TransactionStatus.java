package crm.models;

/**
 * Enum pentru statusul tranzacției.
 * Proiect realizat de: Stici Denis
 */
public enum TransactionStatus {
    PENDING("În așteptare"),
    COMPLETED("Finalizată"),
    CANCELED("Anulată");

    private final String displayName;

    TransactionStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }

    // Conversie din string în enum
    public static TransactionStatus fromString(String value) {
        for (TransactionStatus status : TransactionStatus.values()) {
            if (status.displayName.equalsIgnoreCase(value) || status.name().equalsIgnoreCase(value)) {
                return status;
            }
        }
        return PENDING; // valoare implicită
    }
}
