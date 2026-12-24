package crm.services;

import crm.dao.ClientDAO;
import crm.dao.ManagerDAO;
import crm.dao.TransactionDAO;
import crm.models.Client;
import crm.models.Manager;
import crm.models.Transaction;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Serviciu de export al datelor în fișiere CSV și TXT.
 * Implementează interfața Exportable.
 *
 * Proiect realizat de: Stici Denis
 */
public class ExportService implements Exportable {

    private final ClientDAO clientDAO;
    private final ManagerDAO managerDAO;
    private final TransactionDAO transactionDAO;
    private final ReportService reportService;

    public ExportService() {
        this.clientDAO = new ClientDAO();
        this.managerDAO = new ManagerDAO();
        this.transactionDAO = new TransactionDAO();
        this.reportService = new ReportService();
    }

    // ============================================================
    // Implementarea interfeței Exportable
    // ============================================================

    /**
     * Exportă clienții în format CSV.
     * @param filePath calea fișierului de export
     */
    @Override
    public void exportToCSV(String filePath) throws Exception {
        exportClientsToCSV(filePath);
    }

    // ============================================================
    // Export Clienți
    // ============================================================

    /**
     * Exportă lista clienților în fișier CSV.
     */
    public void exportClientsToCSV(String filePath) throws IOException {
        List<Client> clients = clientDAO.getAllClients();
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(filePath), "UTF-8"))) {

            // Antet CSV
            writer.write("\uFEFF"); // BOM pentru UTF-8 (compatibil Excel)
            writer.write("ID,Nume,Telefon,Email,Companie,Tip Client,Data Înregistrării");
            writer.newLine();

            // Date
            for (Client c : clients) {
                writer.write(String.format("%d,\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"",
                    c.getId(),
                    escapeCsv(c.getName()),
                    escapeCsv(c.getPhone()),
                    escapeCsv(c.getEmail()),
                    escapeCsv(c.getCompany()),
                    c.getClientType().getDisplayName(),
                    c.getCreatedAt() != null ? c.getCreatedAt().toString() : ""
                ));
                writer.newLine();
            }
            System.out.println("✅ Clienți exportați în: " + filePath);
        }
    }

    // ============================================================
    // Export Manageri
    // ============================================================

    /**
     * Exportă lista managerilor în fișier CSV.
     */
    public void exportManagersToCSV(String filePath) throws IOException {
        List<Manager> managers = managerDAO.getAllManagers();
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(filePath), "UTF-8"))) {

            writer.write("\uFEFF");
            writer.write("ID,Nume,Telefon,Email,Departament");
            writer.newLine();

            for (Manager m : managers) {
                writer.write(String.format("%d,\"%s\",\"%s\",\"%s\",\"%s\"",
                    m.getId(),
                    escapeCsv(m.getName()),
                    escapeCsv(m.getPhone()),
                    escapeCsv(m.getEmail()),
                    escapeCsv(m.getDepartment())
                ));
                writer.newLine();
            }
            System.out.println("✅ Manageri exportați în: " + filePath);
        }
    }

    // ============================================================
    // Export Tranzacții
    // ============================================================

    /**
     * Exportă lista tranzacțiilor în fișier CSV.
     */
    public void exportTransactionsToCSV(String filePath) throws IOException {
        List<Transaction> transactions = transactionDAO.getAllTransactions();
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(filePath), "UTF-8"))) {

            writer.write("\uFEFF");
            writer.write("ID,Client,Manager,Sumă,Status,Data,Descriere");
            writer.newLine();

            for (Transaction t : transactions) {
                writer.write(String.format("%d,\"%s\",\"%s\",%.2f,\"%s\",\"%s\",\"%s\"",
                    t.getId(),
                    escapeCsv(t.getClientName()),
                    escapeCsv(t.getManagerName()),
                    t.getAmount(),
                    t.getStatus().getDisplayName(),
                    t.getTransactionDate().toString(),
                    escapeCsv(t.getDescription())
                ));
                writer.newLine();
            }
            System.out.println("✅ Tranzacții exportate în: " + filePath);
        }
    }

    // ============================================================
    // Export Rapoarte
    // ============================================================

    /**
     * Exportă toate rapoartele într-un fișier TXT.
     */
    public void exportReportsToTxt(String filePath) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(filePath), "UTF-8"))) {

            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"));

            writer.write("═══════════════════════════════════════════════════════════");
            writer.newLine();
            writer.write("         RAPOARTE CRM - SISTEM GESTIONARE CLIENȚI");
            writer.newLine();
            writer.write("         Realizat de: Stici Denis");
            writer.newLine();
            writer.write("         Generat la: " + timestamp);
            writer.newLine();
            writer.write("═══════════════════════════════════════════════════════════");
            writer.newLine();
            writer.newLine();

            // RAPORT 1
            writer.write("───────────────────────────────────────────────────────────");
            writer.newLine();
            writer.write("RAPORT 1: CLIENȚI ȘI TRANZACȚIILE LOR");
            writer.newLine();
            writer.write("───────────────────────────────────────────────────────────");
            writer.newLine();
            writer.write(String.format("%-5s %-25s %-20s %-10s %-8s %-12s",
                "ID", "Nume", "Companie", "Tip", "Nr.Tranz.", "Total (MDL)"));
            writer.newLine();
            writer.write("-".repeat(85));
            writer.newLine();

            List<String[]> r1 = reportService.getClientTransactionReport();
            for (String[] row : r1) {
                writer.write(String.format("%-5s %-25s %-20s %-10s %-8s %-12s",
                    row[0], truncate(row[1], 24), truncate(row[2], 19),
                    row[3], row[4], row[5]));
                writer.newLine();
            }
            writer.newLine();

            // RAPORT 2
            writer.write("───────────────────────────────────────────────────────────");
            writer.newLine();
            writer.write("RAPORT 2: TOTAL VÂNZĂRI PE MANAGER");
            writer.newLine();
            writer.write("───────────────────────────────────────────────────────────");
            writer.newLine();
            writer.write(String.format("%-5s %-25s %-18s %-8s %-14s %-10s",
                "ID", "Manager", "Departament", "Nr.Tr.", "Total Vânzări", "Finalizate"));
            writer.newLine();
            writer.write("-".repeat(85));
            writer.newLine();

            List<String[]> r2 = reportService.getManagerSalesReport();
            for (String[] row : r2) {
                writer.write(String.format("%-5s %-25s %-18s %-8s %-14s %-10s",
                    row[0], truncate(row[1], 24), truncate(row[2], 17),
                    row[3], row[4], row[5]));
                writer.newLine();
            }
            writer.newLine();

            // RAPORT 3 - Finalizate
            writer.write("───────────────────────────────────────────────────────────");
            writer.newLine();
            writer.write("RAPORT 3a: TRANZACȚII FINALIZATE (COMPLETED)");
            writer.newLine();
            writer.write("───────────────────────────────────────────────────────────");
            writer.newLine();
            writeTransactionReport(writer, reportService.getTransactionsByStatusReport("COMPLETED"));
            writer.newLine();

            // RAPORT 3 - În așteptare
            writer.write("RAPORT 3b: TRANZACȚII ÎN AȘTEPTARE (PENDING)");
            writer.newLine();
            writer.write("───────────────────────────────────────────────────────────");
            writer.newLine();
            writeTransactionReport(writer, reportService.getTransactionsByStatusReport("PENDING"));
            writer.newLine();

            // RAPORT 3 - Anulate
            writer.write("RAPORT 3c: TRANZACȚII ANULATE (CANCELED)");
            writer.newLine();
            writer.write("───────────────────────────────────────────────────────────");
            writer.newLine();
            writeTransactionReport(writer, reportService.getTransactionsByStatusReport("CANCELED"));
            writer.newLine();

            // TOP 5
            writer.write("───────────────────────────────────────────────────────────");
            writer.newLine();
            writer.write("TOP 5 CLIENȚI DUPĂ VALOAREA TRANZACȚIILOR");
            writer.newLine();
            writer.write("───────────────────────────────────────────────────────────");
            writer.newLine();
            List<String[]> top5 = reportService.getTop5ClientsByValue();
            int rank = 1;
            for (String[] row : top5) {
                writer.write(String.format("#%d %-25s %-20s %-10s %s MDL",
                    rank++, truncate(row[0], 24), truncate(row[1], 19), row[2], row[3]));
                writer.newLine();
            }
            writer.newLine();

            writer.write("═══════════════════════════════════════════════════════════");
            writer.newLine();
            writer.write("                     SFÂRȘITUL RAPORTULUI");
            writer.newLine();
            writer.write("═══════════════════════════════════════════════════════════");
            writer.newLine();

            System.out.println("✅ Rapoarte exportate în: " + filePath);
        }
    }

    private void writeTransactionReport(BufferedWriter writer, List<String[]> rows) throws IOException {
        writer.write(String.format("%-5s %-22s %-22s %-12s %-12s",
            "ID", "Client", "Manager", "Sumă", "Data"));
        writer.newLine();
        writer.write("-".repeat(75));
        writer.newLine();
        for (String[] row : rows) {
            writer.write(String.format("%-5s %-22s %-22s %-12s %-12s",
                row[0], truncate(row[1], 21), truncate(row[2], 21), row[3], row[5]));
            writer.newLine();
        }
    }

    // ============================================================
    // HELPER METHODS
    // ============================================================

    private String escapeCsv(String value) {
        if (value == null) return "";
        return value.replace("\"", "\"\"");
    }

    private String truncate(String value, int maxLen) {
        if (value == null) return "";
        return value.length() > maxLen ? value.substring(0, maxLen - 2) + ".." : value;
    }
}
