package crm.controllers;

import crm.services.ExportService;
import crm.services.ReportService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;

import java.io.File;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controller pentru Rapoarte și Export.
 * Generează cele 3 rapoarte și exportă date în CSV/TXT.
 *
 * Proiect realizat de: Stici Denis
 */
public class ReportController implements Initializable {

    // ============ FXML FIELDS ============

    @FXML private TableView<ObservableList<String>> tableReport1;
    @FXML private TableView<ObservableList<String>> tableReport2;
    @FXML private TableView<ObservableList<String>> tableReport3;
    @FXML private ComboBox<String> cmbStatusFilter;
    @FXML private Label lblStatus;
    @FXML private TextArea txtReportSummary;

    // ============ STATE ============

    private final ReportService reportService;
    private final ExportService exportService;

    public ReportController() {
        this.reportService = new ReportService();
        this.exportService = new ExportService();
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setupStatusComboBox();
        loadReport1();
        loadReport2();
        loadReport3("COMPLETED");
        loadSummary();
    }

    // ============================================================
    // SETUP
    // ============================================================

    private void setupStatusComboBox() {
        if (cmbStatusFilter != null) {
            cmbStatusFilter.setItems(FXCollections.observableArrayList(
                "COMPLETED", "PENDING", "CANCELED"
            ));
            cmbStatusFilter.setValue("COMPLETED");
        }
    }

    // ============================================================
    // RAPORT 1: Clienți și tranzacțiile lor
    // ============================================================

    @FXML
    public void loadReport1() {
        if (tableReport1 == null) return;
        tableReport1.getColumns().clear();
        tableReport1.getItems().clear();

        String[] headers = {"ID", "Nume Client", "Companie", "Tip", "Nr. Tranzacții", "Total (MDL)"};
        setupDynamicTable(tableReport1, headers);

        List<String[]> data = reportService.getClientTransactionReport();
        for (String[] row : data) {
            tableReport1.getItems().add(FXCollections.observableArrayList(row));
        }
        setStatus("Raport 1 încărcat: " + data.size() + " clienți.", false);
    }

    // ============================================================
    // RAPORT 2: Total vânzări pe manager
    // ============================================================

    @FXML
    public void loadReport2() {
        if (tableReport2 == null) return;
        tableReport2.getColumns().clear();
        tableReport2.getItems().clear();

        String[] headers = {"ID", "Manager", "Departament", "Nr. Tranzacții", "Total Vânzări (MDL)", "Finalizate"};
        setupDynamicTable(tableReport2, headers);

        List<String[]> data = reportService.getManagerSalesReport();
        for (String[] row : data) {
            tableReport2.getItems().add(FXCollections.observableArrayList(row));
        }
        setStatus("Raport 2 încărcat: " + data.size() + " manageri.", false);
    }

    // ============================================================
    // RAPORT 3: Tranzacții după status
    // ============================================================

    @FXML
    public void loadReport3() {
        String status = cmbStatusFilter != null ? cmbStatusFilter.getValue() : "COMPLETED";
        loadReport3(status);
    }

    private void loadReport3(String status) {
        if (tableReport3 == null) return;
        tableReport3.getColumns().clear();
        tableReport3.getItems().clear();

        String[] headers = {"ID", "Client", "Manager", "Sumă (MDL)", "Status", "Data", "Descriere"};
        setupDynamicTable(tableReport3, headers);

        List<String[]> data = reportService.getTransactionsByStatusReport(status);
        for (String[] row : data) {
            tableReport3.getItems().add(FXCollections.observableArrayList(row));
        }
        setStatus("Raport 3 (" + status + "): " + data.size() + " tranzacții.", false);
    }

    // ============================================================
    // SUMAR GENERAL
    // ============================================================

    private void loadSummary() {
        if (txtReportSummary == null) return;
        int[] stats = reportService.getDashboardStats();
        double totalSales = reportService.getTotalCompletedSales();
        List<String[]> top5 = reportService.getTop5ClientsByValue();

        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════════════════════════\n");
        sb.append("   SUMAR GENERAL CRM - Stici Denis\n");
        sb.append("═══════════════════════════════════════════\n\n");
        sb.append("📊 STATISTICI GENERALE:\n");
        sb.append("   • Total Clienți:       ").append(stats[0]).append("\n");
        sb.append("   • Total Manageri:      ").append(stats[1]).append("\n");
        sb.append("   • Total Tranzacții:    ").append(stats[2]).append("\n");
        sb.append(String.format("   • Total Vânzări:       %.2f MDL\n\n", totalSales));

        sb.append("🏆 TOP 5 CLIENȚI DUPĂ VALOARE:\n");
        int rank = 1;
        for (String[] row : top5) {
            sb.append(String.format("   %d. %-20s %-15s %s MDL\n",
                rank++, row[0], row[2], row[3]));
        }

        List<String[]> monthly = reportService.getMonthlySalesReport();
        sb.append("\n📅 VÂNZĂRI LUNARE (ultimele 6 luni):\n");
        int count = 0;
        for (String[] row : monthly) {
            if (count++ >= 6) break;
            sb.append(String.format("   %s: %s tranzacții | %s MDL\n", row[0], row[1], row[2]));
        }

        txtReportSummary.setText(sb.toString());
    }

    // ============================================================
    // EXPORT
    // ============================================================

    @FXML
    public void handleExportClients() {
        FileChooser chooser = createFileChooser("Exportă Clienți", "clients.csv");
        File file = chooser.showSaveDialog(null);
        if (file != null) {
            try {
                exportService.exportClientsToCSV(file.getAbsolutePath());
                showSuccess("Clienții au fost exportați în:\n" + file.getAbsolutePath());
                setStatus("✅ Clienți exportați cu succes.", false);
            } catch (Exception e) {
                showError("Eroare la exportul clienților:\n" + e.getMessage());
                setStatus("❌ Eroare la export.", true);
            }
        }
    }

    @FXML
    public void handleExportManagers() {
        FileChooser chooser = createFileChooser("Exportă Manageri", "managers.csv");
        File file = chooser.showSaveDialog(null);
        if (file != null) {
            try {
                exportService.exportManagersToCSV(file.getAbsolutePath());
                showSuccess("Managerii au fost exportați în:\n" + file.getAbsolutePath());
                setStatus("✅ Manageri exportați cu succes.", false);
            } catch (Exception e) {
                showError("Eroare la exportul managerilor:\n" + e.getMessage());
                setStatus("❌ Eroare la export.", true);
            }
        }
    }

    @FXML
    public void handleExportTransactions() {
        FileChooser chooser = createFileChooser("Exportă Tranzacții", "transactions.csv");
        File file = chooser.showSaveDialog(null);
        if (file != null) {
            try {
                exportService.exportTransactionsToCSV(file.getAbsolutePath());
                showSuccess("Tranzacțiile au fost exportate în:\n" + file.getAbsolutePath());
                setStatus("✅ Tranzacții exportate cu succes.", false);
            } catch (Exception e) {
                showError("Eroare la exportul tranzacțiilor:\n" + e.getMessage());
                setStatus("❌ Eroare la export.", true);
            }
        }
    }

    @FXML
    public void handleExportReports() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Exportă Rapoarte");
        chooser.setInitialFileName("reports.txt");
        chooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Text Files", "*.txt")
        );
        File file = chooser.showSaveDialog(null);
        if (file != null) {
            try {
                exportService.exportReportsToTxt(file.getAbsolutePath());
                showSuccess("Rapoartele au fost exportate în:\n" + file.getAbsolutePath());
                setStatus("✅ Rapoarte exportate cu succes.", false);
            } catch (Exception e) {
                showError("Eroare la exportul rapoartelor:\n" + e.getMessage());
                setStatus("❌ Eroare la export.", true);
            }
        }
    }

    @FXML
    public void handleExportAll() {
        DirectoryChooser dirChooser = new DirectoryChooser();
        dirChooser.setTitle("Selectați dosarul pentru export");
        File dir = dirChooser.showDialog(null);
        if (dir != null) {
            int success = 0;
            try {
                exportService.exportClientsToCSV(dir + "/clients.csv");
                success++;
                exportService.exportManagersToCSV(dir + "/managers.csv");
                success++;
                exportService.exportTransactionsToCSV(dir + "/transactions.csv");
                success++;
                exportService.exportReportsToTxt(dir + "/reports.txt");
                success++;
                showSuccess("Export complet! " + success + " fișiere salvate în:\n" + dir.getAbsolutePath());
                setStatus("✅ Export complet în: " + dir.getAbsolutePath(), false);
            } catch (Exception e) {
                showError("Eroare la exportul complet:\n" + e.getMessage());
                setStatus("❌ Eroare la export complet.", true);
            }
        }
    }

    // ============================================================
    // HELPERS
    // ============================================================

    /**
     * Creează dinamic coloanele unui TableView generic.
     */
    @SuppressWarnings("unchecked")
    private void setupDynamicTable(TableView<ObservableList<String>> table, String[] headers) {
        for (int i = 0; i < headers.length; i++) {
            final int colIndex = i;
            TableColumn<ObservableList<String>, String> col = new TableColumn<>(headers[i]);
            col.setCellValueFactory(param -> {
                ObservableList<String> row = param.getValue();
                return new javafx.beans.property.SimpleStringProperty(
                    colIndex < row.size() ? row.get(colIndex) : ""
                );
            });
            col.setMinWidth(100);
            table.getColumns().add(col);
        }
    }

    private FileChooser createFileChooser(String title, String defaultName) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(title);
        chooser.setInitialFileName(defaultName);
        chooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("CSV Files", "*.csv")
        );
        return chooser;
    }

    private void setStatus(String message, boolean isError) {
        if (lblStatus != null) {
            lblStatus.setText(message);
            lblStatus.setStyle(isError ? "-fx-text-fill: #e74c3c;" : "-fx-text-fill: #27ae60;");
        }
    }

    private void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Export Reușit");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Eroare Export");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
