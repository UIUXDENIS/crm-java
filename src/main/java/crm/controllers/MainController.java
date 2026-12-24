package crm.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller principal care gestionează navigarea între secțiuni.
 * Încarcă dinamic conținutul FXML în zona principală.
 *
 * Proiect realizat de: Stici Denis
 */
public class MainController implements Initializable {

    @FXML private BorderPane mainPane;
    @FXML private AnchorPane contentArea;

    @FXML private Button btnDashboard;
    @FXML private Button btnClients;
    @FXML private Button btnManagers;
    @FXML private Button btnTransactions;
    @FXML private Button btnReports;
    @FXML private Button btnAbout;

    private Button activeButton;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Dashboard este marcat activ în main.fxml
        activeButton = btnDashboard;
        // Pornim cu Dashboard-ul
        handleDashboard();
    }

    @FXML
    public void handleDashboard() {
        loadPage("/fxml/dashboard.fxml");
        setActiveButton(btnDashboard);
    }

    @FXML
    public void handleClients() {
        loadPage("/fxml/clients.fxml");
        setActiveButton(btnClients);
    }

    @FXML
    public void handleManagers() {
        loadPage("/fxml/managers.fxml");
        setActiveButton(btnManagers);
    }

    @FXML
    public void handleTransactions() {
        loadPage("/fxml/transactions.fxml");
        setActiveButton(btnTransactions);
    }

    @FXML
    public void handleReports() {
        loadPage("/fxml/reports.fxml");
        setActiveButton(btnReports);
    }

    @FXML
    public void handleAbout() {
        loadPage("/fxml/about.fxml");
        setActiveButton(btnAbout);
    }

    /**
     * Încarcă un fișier FXML în zona de conținut principal.
     */
    private void loadPage(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            AnchorPane page = loader.load();

            AnchorPane.setTopAnchor(page, 0.0);
            AnchorPane.setBottomAnchor(page, 0.0);
            AnchorPane.setLeftAnchor(page, 0.0);
            AnchorPane.setRightAnchor(page, 0.0);

            contentArea.getChildren().setAll(page);
        } catch (IOException e) {
            System.err.println("❌ Eroare la încărcarea paginii " + fxmlPath + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Marchează butonul activ din meniul lateral.
     */
    private void setActiveButton(Button button) {
        if (activeButton != null) {
            activeButton.getStyleClass().remove("nav-btn-active");
            activeButton.getStyleClass().add("nav-btn");
        }
        activeButton = button;
        if (activeButton != null) {
            activeButton.getStyleClass().remove("nav-btn");
            activeButton.getStyleClass().add("nav-btn-active");
        }
    }
}
