package crm.models;

/**
 * Enum pentru tipul clientului.
 * Proiect realizat de: Stici Denis
 */
public enum ClientType {
    REGULAR("Regular"),
    PREMIUM("Premium"),
    VIP("VIP");

    private final String displayName;

    ClientType(String displayName) {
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
    public static ClientType fromString(String value) {
        for (ClientType type : ClientType.values()) {
            if (type.displayName.equalsIgnoreCase(value) || type.name().equalsIgnoreCase(value)) {
                return type;
            }
        }
        return REGULAR; // valoare implicită
    }
}
