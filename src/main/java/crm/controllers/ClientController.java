package crm.controllers;

import crm.dao.ClientDAO;
import crm.models.Client;
import crm.models.ClientType;
import crm.utils.ValidationUtils;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * Controller pentru gestionarea Clienților.
 * Oferă operații CRUD complete, căutare și filtrare.
 *
 * Proiect realizat de: Stici Denis
 */
public class ClientController implements Initializable {

    // ============ FXML FIELDS ============

    @FXML private TextField txtName;
    @FXML private TextField txtPhone;
    @FXML private TextField txtEmail;
    @FXML private TextField txtCompany;
    @FXML private ComboBox<ClientType> cmbClientType;
    @FXML private DatePicker dpCreatedAt;

    @FXML private TextField txtSearch;
    @FXML private ComboBox<String> cmbFilterType;

    @FXML private TableView<Client> tableClients;
    @FXML private TableColumn<Client, Integer> colId;
    @FXML private TableColumn<Client, String> colName;
    @FXML private TableColumn<Client, String> colPhone;
    @FXML private TableColumn<Client, String> colEmail;
    @FXML private TableColumn<Client, String> colCompany;
    @FXML private TableColumn<Client, ClientType> colType;
    @FXML private TableColumn<Client, LocalDate> colCreatedAt;

    @FXML private Label lblStatus;

    // ============ STATE ============

    private final ClientDAO clientDAO;
    private final ObservableList<Client> clientList;
    private Client selectedClient = null;
    private boolean editMode = false;

    public ClientController() {
        this.clientDAO = new ClientDAO();
        this.clientList = FXCollections.observableArrayList();
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setupTable();
        setupComboBoxes();
        loadAllClients();
        setupTableSelection();
    }

    // ============================================================
    // SETUP
    // ============================================================

    private void setupTable() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colCompany.setCellValueFactory(new PropertyValueFactory<>("company"));
        colType.setCellValueFactory(new PropertyValueFactory<>("clientType"));
        colCreatedAt.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        tableClients.setItems(clientList);
    }

    private void setupComboBoxes() {
        cmbClientType.setItems(FXCollections.observableArrayList(ClientType.values()));
        cmbClientType.setValue(ClientType.REGULAR);

        cmbFilterType.setItems(FXCollections.observableArrayList(
            "Toți clienții", "REGULAR", "PREMIUM", "VIP"
        ));
        cmbFilterType.setValue("Toți clienții");
    }

    private void setupTableSelection() {
        tableClients.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                populateForm(newVal);
                selectedClient = newVal;
                editMode = true;
            }
        });
    }

    // ============================================================
    // LOAD DATA
    // ============================================================

    private void loadAllClients() {
        List<Client> clients = clientDAO.getAllClients();
        clientList.setAll(clients);
        setStatus("Încărcat " + clients.size() + " clienți.", false);
    }

    // ============================================================
    // CRUD OPERATIONS
    // ============================================================

    /**
     * Adaugă un client nou sau actualizează unul existent.
     */
    @FXML
    public void handleSave() {
        if (!validateForm()) return;

        Client client = buildClientFromForm();

        if (editMode && selectedClient != null) {
            // UPDATE
            client.setId(selectedClient.getId());
            client.setCreatedAt(selectedClient.getCreatedAt());
            boolean success = clientDAO.updateClient(client);
            if (success) {
                setStatus("✅ Clientul '" + client.getName() + "' a fost actualizat.", false);
                loadAllClients();
                handleClear();
            } else {
                setStatus("❌ Eroare la actualizarea clientului.", true);
            }
        } else {
            // INSERT
            boolean success = clientDAO.addClient(client);
            if (success) {
                setStatus("✅ Clientul '" + client.getName() + "' a fost adăugat.", false);
                loadAllClients();
                handleClear();
            } else {
                setStatus("❌ Eroare la adăugarea clientului.", true);
            }
        }
    }

    /**
     * Șterge clientul selectat din tabel.
     */
    @FXML
    public void handleDelete() {
        if (selectedClient == null) {
            setStatus("⚠️ Selectați un client din tabel.", true);
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmare ștergere");
        confirm.setHeaderText("Ștergeți clientul: " + selectedClient.getName() + "?");
        confirm.setContentText("Această acțiune va șterge și toate tranzacțiile asociate!");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            boolean success = clientDAO.deleteClient(selectedClient.getId());
            if (success) {
                setStatus("✅ Clientul '" + selectedClient.getName() + "' a fost șters.", false);
                loadAllClients();
                handleClear();
            } else {
                setStatus("❌ Eroare la ștergerea clientului.", true);
            }
        }
    }

    /**
     * Curăță formularul și resetează starea de editare.
     */
    @FXML
    public void handleClear() {
        txtName.clear();
        txtPhone.clear();
        txtEmail.clear();
        txtCompany.clear();
        cmbClientType.setValue(ClientType.REGULAR);
        dpCreatedAt.setValue(LocalDate.now());
        selectedClient = null;
        editMode = false;
        tableClients.getSelectionModel().clearSelection();
        setStatus("Formular curățat.", false);
    }

    // ============================================================
    // SEARCH & FILTER
    // ============================================================

    /**
     * Caută clienți după text introdus (nume sau telefon).
     */
    @FXML
    public void handleSearch() {
        String query = txtSearch.getText().trim();
        if (query.isEmpty()) {
            loadAllClients();
            return;
        }

        // Caută după nume
        List<Client> byName = clientDAO.searchByName(query);
        // Dacă nu găsim, caută după telefon
        List<Client> byPhone = clientDAO.searchByPhone(query);

        // Combină rezultatele (fără duplicate)
        byName.addAll(byPhone.stream()
            .filter(p -> byName.stream().noneMatch(n -> n.getId() == p.getId()))
            .toList());

        clientList.setAll(byName);
        setStatus("Găsiți " + byName.size() + " clienți pentru '" + query + "'.", false);
    }

    /**
     * Filtrează clienții după tipul selectat.
     */
    @FXML
    public void handleFilter() {
        String filterValue = cmbFilterType.getValue();
        if (filterValue == null || filterValue.equals("Toți clienții")) {
            loadAllClients();
            return;
        }
        ClientType type = ClientType.fromString(filterValue);
        List<Client> filtered = clientDAO.filterByType(type);
        clientList.setAll(filtered);
        setStatus("Filtrat " + filtered.size() + " clienți de tip " + filterValue + ".", false);
    }

    /**
     * Afișează toți clienții (reset filtre).
     */
    @FXML
    public void handleShowAll() {
        txtSearch.clear();
        cmbFilterType.setValue("Toți clienții");
        loadAllClients();
    }

    // ============================================================
    // HELPERS
    // ============================================================

    private void populateForm(Client client) {
        txtName.setText(client.getName());
        txtPhone.setText(client.getPhone());
        txtEmail.setText(client.getEmail());
        txtCompany.setText(client.getCompany());
        cmbClientType.setValue(client.getClientType());
        dpCreatedAt.setValue(client.getCreatedAt());
    }

    private Client buildClientFromForm() {
        String name = ValidationUtils.sanitize(txtName.getText());
        String phone = ValidationUtils.sanitize(txtPhone.getText());
        String email = ValidationUtils.sanitize(txtEmail.getText());
        String company = ValidationUtils.sanitize(txtCompany.getText());
        ClientType type = cmbClientType.getValue() != null ? cmbClientType.getValue() : ClientType.REGULAR;
        LocalDate date = dpCreatedAt.getValue() != null ? dpCreatedAt.getValue() : LocalDate.now();

        Client client = new Client();
        client.setName(name);
        client.setPhone(phone);
        client.setEmail(email);
        client.setCompany(company);
        client.setClientType(type);
        client.setCreatedAt(date);
        return client;
    }

    /**
     * Validează câmpurile formularului.
     * @return true dacă toate câmpurile sunt valide
     */
    private boolean validateForm() {
        StringBuilder errors = new StringBuilder();

        if (!ValidationUtils.isNotEmpty(txtName.getText()))
            errors.append("• Numele nu poate fi gol.\n");

        if (!ValidationUtils.isNotEmpty(txtPhone.getText()) ||
            !ValidationUtils.isValidPhone(txtPhone.getText()))
            errors.append("• Telefonul trebuie să fie valid (9-15 cifre).\n");

        if (!ValidationUtils.isNotEmpty(txtEmail.getText()) ||
            !ValidationUtils.isValidEmail(txtEmail.getText()))
            errors.append("• Email-ul trebuie să fie valid (conține @).\n");

        if (!ValidationUtils.isNotEmpty(txtCompany.getText()))
            errors.append("• Compania nu poate fi goală.\n");

        if (cmbClientType.getValue() == null)
            errors.append("• Selectați tipul clientului.\n");

        if (errors.length() > 0) {
            showAlert("Erori de validare", errors.toString(), Alert.AlertType.WARNING);
            return false;
        }
        return true;
    }

    private void setStatus(String message, boolean isError) {
        if (lblStatus != null) {
            lblStatus.setText(message);
            lblStatus.setStyle(isError ? "-fx-text-fill: #e74c3c;" : "-fx-text-fill: #27ae60;");
        }
    }

    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
