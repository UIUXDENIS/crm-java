package crm.controllers;

import crm.dao.ClientDAO;
import crm.dao.ManagerDAO;
import crm.dao.TransactionDAO;
import crm.models.Client;
import crm.models.Manager;
import crm.models.Transaction;
import crm.models.TransactionStatus;
import crm.utils.ValidationUtils;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;

import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * Controller pentru gestionarea Tranzacțiilor.
 * Oferă CRUD complet, filtrare după status/manager/dată/sumă.
 *
 * Proiect realizat de: Stici Denis
 */
public class TransactionController implements Initializable {

    // ============ FXML FIELDS - Form ============

    @FXML private ComboBox<Client> cmbClient;
    @FXML private ComboBox<Manager> cmbManager;
    @FXML private TextField txtAmount;
    @FXML private ComboBox<TransactionStatus> cmbStatus;
    @FXML private DatePicker dpDate;
    @FXML private TextArea txtDescription;

    // ============ FXML FIELDS - Filters ============

    @FXML private ComboBox<String> cmbFilterStatus;
    @FXML private ComboBox<Manager> cmbFilterManager;
    @FXML private DatePicker dpFilterFrom;
    @FXML private DatePicker dpFilterTo;
    @FXML private TextField txtMinAmount;
    @FXML private TextField txtMaxAmount;

    // ============ FXML FIELDS - Table ============

    @FXML private TableView<Transaction> tableTransactions;
    @FXML private TableColumn<Transaction, Integer> colId;
    @FXML private TableColumn<Transaction, String> colClient;
    @FXML private TableColumn<Transaction, String> colManager;
    @FXML private TableColumn<Transaction, Double> colAmount;
    @FXML private TableColumn<Transaction, TransactionStatus> colStatus;
    @FXML private TableColumn<Transaction, LocalDate> colDate;
    @FXML private TableColumn<Transaction, String> colDescription;

    @FXML private Label lblStatus;
    @FXML private Label lblTotalAmount;

    // ============ STATE ============

    private final TransactionDAO transactionDAO;
    private final ClientDAO clientDAO;
    private final ManagerDAO managerDAO;
    private final ObservableList<Transaction> transactionList;
    private Transaction selectedTransaction = null;
    private boolean editMode = false;

    public TransactionController() {
        this.transactionDAO = new TransactionDAO();
        this.clientDAO = new ClientDAO();
        this.managerDAO = new ManagerDAO();
        this.transactionList = FXCollections.observableArrayList();
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setupTable();
        setupComboBoxes();
        loadAllTransactions();
        setupTableSelection();
    }

    // ============================================================
    // SETUP
    // ============================================================

    private void setupTable() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colClient.setCellValueFactory(new PropertyValueFactory<>("clientName"));
        colManager.setCellValueFactory(new PropertyValueFactory<>("managerName"));
        colAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("transactionDate"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));

        // Format sumă în tabel
        colAmount.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double amount, boolean empty) {
                super.updateItem(amount, empty);
                setText(empty || amount == null ? null : String.format("%.2f MDL", amount));
            }
        });

        // Culori pentru status în tabel
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(TransactionStatus status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(status.getDisplayName());
                    switch (status) {
                        case COMPLETED -> setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                        case PENDING   -> setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold;");
                        case CANCELED  -> setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                    }
                }
            }
        });

        tableTransactions.setItems(transactionList);
    }

    private void setupComboBoxes() {
        // Clienți ComboBox
        List<Client> clients = clientDAO.getAllClients();
        cmbClient.setItems(FXCollections.observableArrayList(clients));
        cmbClient.setConverter(new StringConverter<>() {
            @Override public String toString(Client c) { return c != null ? c.getName() + " (" + c.getCompany() + ")" : ""; }
            @Override public Client fromString(String s) { return null; }
        });

        // Manageri ComboBox
        List<Manager> managers = managerDAO.getAllManagers();
        cmbManager.setItems(FXCollections.observableArrayList(managers));
        cmbManager.setConverter(new StringConverter<>() {
            @Override public String toString(Manager m) { return m != null ? m.getName() + " [" + m.getDepartment() + "]" : ""; }
            @Override public Manager fromString(String s) { return null; }
        });

        // Status ComboBox
        cmbStatus.setItems(FXCollections.observableArrayList(TransactionStatus.values()));
        cmbStatus.setValue(TransactionStatus.PENDING);
        cmbStatus.setConverter(new StringConverter<>() {
            @Override public String toString(TransactionStatus s) { return s != null ? s.getDisplayName() : ""; }
            @Override public TransactionStatus fromString(String s) { return TransactionStatus.fromString(s); }
        });

        // Filter Status
        if (cmbFilterStatus != null) {
            cmbFilterStatus.setItems(FXCollections.observableArrayList(
                "Toate", "COMPLETED", "PENDING", "CANCELED"
            ));
            cmbFilterStatus.setValue("Toate");
        }

        // Filter Manager
        if (cmbFilterManager != null) {
            ObservableList<Manager> filterManagers = FXCollections.observableArrayList();
            filterManagers.add(new Manager(0, "Toți managerii", "", "", ""));
            filterManagers.addAll(managers);
            cmbFilterManager.setItems(filterManagers);
            cmbFilterManager.setValue(filterManagers.get(0));
            cmbFilterManager.setConverter(new StringConverter<>() {
                @Override public String toString(Manager m) { return m != null ? m.getName() : ""; }
                @Override public Manager fromString(String s) { return null; }
            });
        }

        // Date picker implicit
        if (dpDate != null) dpDate.setValue(LocalDate.now());
    }

    private void setupTableSelection() {
        tableTransactions.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                populateForm(newVal);
                selectedTransaction = newVal;
                editMode = true;
            }
        });
    }

    // ============================================================
    // LOAD DATA
    // ============================================================

    private void loadAllTransactions() {
        List<Transaction> transactions = transactionDAO.getAllTransactions();
        transactionList.setAll(transactions);
        updateTotalLabel(transactions);
        setStatus("Încărcate " + transactions.size() + " tranzacții.", false);
    }

    private void updateTotalLabel(List<Transaction> transactions) {
        double total = transactions.stream()
            .filter(t -> t.getStatus() == TransactionStatus.COMPLETED)
            .mapToDouble(Transaction::getAmount)
            .sum();
        if (lblTotalAmount != null) {
            lblTotalAmount.setText(String.format("Total finalizate: %.2f MDL", total));
        }
    }

    // ============================================================
    // CRUD OPERATIONS
    // ============================================================

    @FXML
    public void handleSave() {
        if (!validateForm()) return;

        Transaction t = buildTransactionFromForm();

        if (editMode && selectedTransaction != null) {
            t.setId(selectedTransaction.getId());
            boolean success = transactionDAO.updateTransaction(t);
            if (success) {
                setStatus("✅ Tranzacția #" + t.getId() + " a fost actualizată.", false);
                loadAllTransactions();
                handleClear();
            } else {
                setStatus("❌ Eroare la actualizarea tranzacției.", true);
            }
        } else {
            boolean success = transactionDAO.addTransaction(t);
            if (success) {
                setStatus("✅ Tranzacție nouă adăugată cu succes.", false);
                loadAllTransactions();
                handleClear();
            } else {
                setStatus("❌ Eroare la adăugarea tranzacției.", true);
            }
        }
    }

    @FXML
    public void handleDelete() {
        if (selectedTransaction == null) {
            setStatus("⚠️ Selectați o tranzacție din tabel.", true);
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmare ștergere");
        confirm.setHeaderText("Ștergeți tranzacția #" + selectedTransaction.getId() + "?");
        confirm.setContentText("Client: " + selectedTransaction.getClientName()
            + "\nSumă: " + String.format("%.2f MDL", selectedTransaction.getAmount()));

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            boolean success = transactionDAO.deleteTransaction(selectedTransaction.getId());
            if (success) {
                setStatus("✅ Tranzacția a fost ștearsă.", false);
                loadAllTransactions();
                handleClear();
            } else {
                setStatus("❌ Eroare la ștergerea tranzacției.", true);
            }
        }
    }

    @FXML
    public void handleClear() {
        cmbClient.setValue(null);
        cmbManager.setValue(null);
        txtAmount.clear();
        cmbStatus.setValue(TransactionStatus.PENDING);
        dpDate.setValue(LocalDate.now());
        if (txtDescription != null) txtDescription.clear();
        selectedTransaction = null;
        editMode = false;
        tableTransactions.getSelectionModel().clearSelection();
        setStatus("Formular curățat.", false);
    }

    // ============================================================
    // FILTERS
    // ============================================================

    @FXML
    public void handleFilterStatus() {
        String status = cmbFilterStatus != null ? cmbFilterStatus.getValue() : "Toate";
        if (status == null || status.equals("Toate")) {
            loadAllTransactions();
            return;
        }
        List<Transaction> filtered = transactionDAO.filterByStatus(TransactionStatus.fromString(status));
        transactionList.setAll(filtered);
        updateTotalLabel(filtered);
        setStatus("Filtrate " + filtered.size() + " tranzacții cu status " + status + ".", false);
    }

    @FXML
    public void handleFilterManager() {
        if (cmbFilterManager == null) return;
        Manager m = cmbFilterManager.getValue();
        if (m == null || m.getId() == 0) {
            loadAllTransactions();
            return;
        }
        List<Transaction> filtered = transactionDAO.filterByManager(m.getId());
        transactionList.setAll(filtered);
        updateTotalLabel(filtered);
        setStatus("Filtrate " + filtered.size() + " tranzacții pentru managerul " + m.getName() + ".", false);
    }

    @FXML
    public void handleFilterDate() {
        if (dpFilterFrom == null || dpFilterTo == null) return;
        LocalDate from = dpFilterFrom.getValue();
        LocalDate to = dpFilterTo.getValue();
        if (from == null || to == null) {
            setStatus("⚠️ Selectați ambele date pentru filtrare.", true);
            return;
        }
        if (from.isAfter(to)) {
            setStatus("⚠️ Data de început trebuie să fie înainte de data de sfârșit.", true);
            return;
        }
        List<Transaction> filtered = transactionDAO.filterByDateRange(from, to);
        transactionList.setAll(filtered);
        updateTotalLabel(filtered);
        setStatus("Filtrate " + filtered.size() + " tranzacții între " + from + " și " + to + ".", false);
    }

    @FXML
    public void handleFilterAmount() {
        if (txtMinAmount == null || txtMaxAmount == null) return;
        String minStr = txtMinAmount.getText().trim();
        String maxStr = txtMaxAmount.getText().trim();

        if (minStr.isEmpty() || maxStr.isEmpty()) {
            setStatus("⚠️ Introduceți suma minimă și maximă.", true);
            return;
        }
        if (!ValidationUtils.isPositiveNumber(minStr) || !ValidationUtils.isPositiveNumber(maxStr)) {
            setStatus("⚠️ Sumele trebuie să fie numere pozitive.", true);
            return;
        }
        double min = Double.parseDouble(minStr);
        double max = Double.parseDouble(maxStr);
        if (min > max) {
            setStatus("⚠️ Suma minimă trebuie să fie mai mică decât suma maximă.", true);
            return;
        }
        List<Transaction> filtered = transactionDAO.filterByAmountRange(min, max);
        transactionList.setAll(filtered);
        updateTotalLabel(filtered);
        setStatus("Filtrate " + filtered.size() + " tranzacții între " + min + " și " + max + " MDL.", false);
    }

    @FXML
    public void handleShowAll() {
        if (cmbFilterStatus != null) cmbFilterStatus.setValue("Toate");
        if (dpFilterFrom != null) dpFilterFrom.setValue(null);
        if (dpFilterTo != null) dpFilterTo.setValue(null);
        if (txtMinAmount != null) txtMinAmount.clear();
        if (txtMaxAmount != null) txtMaxAmount.clear();
        loadAllTransactions();
    }

    // ============================================================
    // HELPERS
    // ============================================================

    private void populateForm(Transaction t) {
        // Selectăm clientul în ComboBox
        cmbClient.getItems().stream()
            .filter(c -> c.getId() == t.getClientId())
            .findFirst().ifPresent(cmbClient::setValue);

        // Selectăm managerul în ComboBox
        cmbManager.getItems().stream()
            .filter(m -> m.getId() == t.getManagerId())
            .findFirst().ifPresent(cmbManager::setValue);

        txtAmount.setText(String.valueOf(t.getAmount()));
        cmbStatus.setValue(t.getStatus());
        dpDate.setValue(t.getTransactionDate());
        if (txtDescription != null) txtDescription.setText(t.getDescription());
    }

    private Transaction buildTransactionFromForm() {
        Transaction t = new Transaction();
        t.setClientId(cmbClient.getValue().getId());
        t.setManagerId(cmbManager.getValue().getId());
        t.setAmount(Double.parseDouble(txtAmount.getText().replace(",", ".")));
        t.setStatus(cmbStatus.getValue());
        t.setTransactionDate(dpDate.getValue() != null ? dpDate.getValue() : LocalDate.now());
        t.setDescription(txtDescription != null ? ValidationUtils.sanitize(txtDescription.getText()) : "");
        return t;
    }

    private boolean validateForm() {
        StringBuilder errors = new StringBuilder();

        if (cmbClient.getValue() == null)
            errors.append("• Selectați un client.\n");

        if (cmbManager.getValue() == null)
            errors.append("• Selectați un manager.\n");

        if (!ValidationUtils.isValidAmount(txtAmount.getText()))
            errors.append("• Suma trebuie să fie un număr pozitiv mai mare decât 0.\n");

        if (cmbStatus.getValue() == null)
            errors.append("• Selectați statusul tranzacției.\n");

        if (dpDate.getValue() == null)
            errors.append("• Selectați data tranzacției.\n");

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
