package crm.utils;

/**
 * Utilitar pentru validarea datelor introduse de utilizator.
 * Asigură integritatea datelor înainte de salvarea în baza de date.
 *
 * Proiect realizat de: Stici Denis
 */
public class ValidationUtils {

    /**
     * Verifică dacă un câmp text nu este gol sau null.
     */
    public static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    /**
     * Validează formatul unui număr de telefon.
     * Acceptă doar cifre, spații, liniuțe și semnul +.
     * Lungime: 9-15 caractere.
     */
    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) return false;
        String cleaned = phone.replaceAll("[\\s\\-]", "");
        return cleaned.matches("[+]?[0-9]{9,15}");
    }

    /**
     * Validează formatul unui email.
     * Trebuie să conțină @ și un domeniu valid.
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) return false;
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    /**
     * Validează că suma tranzacției este pozitivă și mai mare decât 0.
     */
    public static boolean isValidAmount(String amountStr) {
        if (amountStr == null || amountStr.trim().isEmpty()) return false;
        try {
            double amount = Double.parseDouble(amountStr.replace(",", "."));
            return amount > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Validează că un string poate fi convertit în număr pozitiv.
     */
    public static boolean isPositiveNumber(String value) {
        try {
            return Double.parseDouble(value) >= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Validează că un ID este valid (> 0).
     */
    public static boolean isValidId(int id) {
        return id > 0;
    }

    /**
     * Curăță spațiile de la început și sfârșit.
     */
    public static String sanitize(String value) {
        return value != null ? value.trim() : "";
    }

    /**
     * Validează că textul nu depășește o lungime maximă.
     */
    public static boolean isValidLength(String value, int maxLength) {
        return value != null && value.length() <= maxLength;
    }
}
