package crm.controllers;

import crm.services.ReportService;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller pentru Dashboard - pagina principală a aplicației.
 * Afișează statisticile generale ale sistemului CRM.
 *
 * Proiect realizat de: Stici Denis
 */
public class DashboardController implements Initializable {

    @FXML private Label lblTotalClients;
    @FXML private Label lblTotalManagers;
    @FXML private Label lblTotalTransactions;
    @FXML private Label lblTotalSales;
    @FXML private Label lblAuthor;
    @FXML private Label lblVersion;

    private final ReportService reportService;

    public DashboardController() {
        this.reportService = new ReportService();
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        loadDashboardStats();
        if (lblAuthor != null) {
            lblAuthor.setText("Realizat de: Stici Denis");
        }
        if (lblVersion != null) {
            lblVersion.setText("CRM System v1.0 | Stici Denis");
        }
    }

    /**
     * Încarcă și afișează statisticile generale pe Dashboard.
     */
    public void loadDashboardStats() {
        try {
            int[] stats = reportService.getDashboardStats();
            double totalSales = reportService.getTotalCompletedSales();

            if (lblTotalClients != null)
                lblTotalClients.setText(String.valueOf(stats[0]));
            if (lblTotalManagers != null)
                lblTotalManagers.setText(String.valueOf(stats[1]));
            if (lblTotalTransactions != null)
                lblTotalTransactions.setText(String.valueOf(stats[2]));
            if (lblTotalSales != null)
                lblTotalSales.setText(String.format("%.2f MDL", totalSales));

        } catch (Exception e) {
            System.err.println("❌ Eroare la încărcarea Dashboard: " + e.getMessage());
        }
    }

    /**
     * Buton Refresh - reîncarcă statisticile.
     */
    @FXML
    public void handleRefresh() {
        loadDashboardStats();
    }
}
