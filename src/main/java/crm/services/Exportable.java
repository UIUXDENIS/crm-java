package crm.services;

/**
 * Interfața Exportable definește contractul pentru exportul datelor.
 * Implementată de ExportService.
 *
 * Proiect realizat de: Stici Denis
 */
public interface Exportable {

    /**
     * Exportă datele în format CSV la calea specificată.
     * @param filePath calea fișierului CSV de export
     * @throws Exception dacă exportul eșuează
     */
    void exportToCSV(String filePath) throws Exception;
}
