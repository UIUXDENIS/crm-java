package crm.controllers;

import crm.dao.ManagerDAO;
import crm.models.Manager;
import crm.utils.ValidationUtils;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * Controller pentru gestionarea Managerilor.
 * Oferă operații CRUD complete și căutare.
 *
 * Proiect realizat de: Stici Denis
 */
public class ManagerController implements Initializable {

    // ============ FXML FIELDS ============

    @FXML private TextField txtName;
    @FXML private TextField txtPhone;
    @FXML private TextField txtEmail;
    @FXML private TextField txtDepartment;
    @FXML private TextField txtSearch;
    @FXML private ComboBox<String> cmbFilterDepartment;

    @FXML private TableView<Manager> tableManagers;
    @FXML private TableColumn<Manager, Integer> colId;
    @FXML private TableColumn<Manager, String> colName;
    @FXML private TableColumn<Manager, String> colPhone;
    @FXML private TableColumn<Manager, String> colEmail;
    @FXML private TableColumn<Manager, String> colDepartment;

    @FXML private Label lblStatus;

    // ============ STATE ============

    private final ManagerDAO managerDAO;
    private final ObservableList<Manager> managerList;
    private Manager selectedManager = null;
    private boolean editMode = false;

    public ManagerController() {
        this.managerDAO = new ManagerDAO();
        this.managerList = FXCollections.observableArrayList();
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setupTable();
        setupComboBoxes();
        loadAllManagers();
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
        colDepartment.setCellValueFactory(new PropertyValueFactory<>("department"));
        tableManagers.setItems(managerList);
    }

    private void setupComboBoxes() {
        cmbFilterDepartment.setItems(FXCollections.observableArrayList(
            "Toate departamentele", "Vânzări", "Marketing", "Suport Clienți", "Tehnic", "HR", "Financiar"
        ));
        cmbFilterDepartment.setValue("Toate departamentele");
    }

    private void setupTableSelection() {
        tableManagers.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                populateForm(newVal);
                selectedManager = newVal;
                editMode = true;
            }
        });
    }

    // ============================================================
    // LOAD DATA
    // ============================================================

    private void loadAllManagers() {
        List<Manager> managers = managerDAO.getAllManagers();
        managerList.setAll(managers);
        setStatus("Încărcați " + managers.size() + " manageri.", false);
    }

    // ============================================================
    // CRUD OPERATIONS
    // ============================================================

    /**
     * Adaugă un manager nou sau actualizează unul existent.
     */
    @FXML
    public void handleSave() {
        if (!validateForm()) return;

        Manager manager = buildManagerFromForm();

        if (editMode && selectedManager != null) {
            manager.setId(selectedManager.getId());
            boolean success = managerDAO.updateManager(manager);
            if (success) {
                setStatus("✅ Managerul '" + manager.getName() + "' a fost actualizat.", false);
                loadAllManagers();
                handleClear();
            } else {
                setStatus("❌ Eroare la actualizarea managerului.", true);
            }
        } else {
            boolean success = managerDAO.addManager(manager);
            if (success) {
                setStatus("✅ Managerul '" + manager.getName() + "' a fost adăugat.", false);
                loadAllManagers();
                handleClear();
            } else {
                setStatus("❌ Eroare la adăugarea managerului.", true);
            }
        }
    }

    /**
     * Șterge managerul selectat din tabel.
     */
    @FXML
    public void handleDelete() {
        if (selectedManager == null) {
            setStatus("⚠️ Selectați un manager din tabel.", true);
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmare ștergere");
        confirm.setHeaderText("Ștergeți managerul: " + selectedManager.getName() + "?");
        confirm.setContentText("Tranzacțiile asociate acestui manager vor fi de asemenea șterse!");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            boolean success = managerDAO.deleteManager(selectedManager.getId());
            if (success) {
                setStatus("✅ Managerul '" + selectedManager.getName() + "' a fost șters.", false);
                loadAllManagers();
                handleClear();
            } else {
                setStatus("❌ Eroare la ștergerea managerului.", true);
            }
        }
    }

    /**
     * Curăță formularul și resetează starea.
     */
    @FXML
    public void handleClear() {
        txtName.clear();
        txtPhone.clear();
        txtEmail.clear();
        txtDepartment.clear();
        selectedManager = null;
        editMode = false;
        tableManagers.getSelectionModel().clearSelection();
        setStatus("Formular curățat.", false);
    }

    // ============================================================
    // SEARCH & FILTER
    // ============================================================

    @FXML
    public void handleSearch() {
        String query = txtSearch.getText().trim();
        if (query.isEmpty()) {
            loadAllManagers();
            return;
        }
        List<Manager> results = managerDAO.searchByName(query);
        managerList.setAll(results);
        setStatus("Găsiți " + results.size() + " manageri pentru '" + query + "'.", false);
    }

    @FXML
    public void handleFilter() {
        String dept = cmbFilterDepartment.getValue();
        if (dept == null || dept.equals("Toate departamentele")) {
            loadAllManagers();
            return;
        }
        List<Manager> filtered = managerDAO.filterByDepartment(dept);
        managerList.setAll(filtered);
        setStatus("Filtrat " + filtered.size() + " manageri din departamentul '" + dept + "'.", false);
    }

    @FXML
    public void handleShowAll() {
        txtSearch.clear();
        cmbFilterDepartment.setValue("Toate departamentele");
        loadAllManagers();
    }

    // ============================================================
    // HELPERS
    // ============================================================

    private void populateForm(Manager manager) {
        txtName.setText(manager.getName());
        txtPhone.setText(manager.getPhone());
        txtEmail.setText(manager.getEmail());
        txtDepartment.setText(manager.getDepartment());
    }

    private Manager buildManagerFromForm() {
        Manager m = new Manager();
        m.setName(ValidationUtils.sanitize(txtName.getText()));
        m.setPhone(ValidationUtils.sanitize(txtPhone.getText()));
        m.setEmail(ValidationUtils.sanitize(txtEmail.getText()));
        m.setDepartment(ValidationUtils.sanitize(txtDepartment.getText()));
        return m;
    }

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

        if (!ValidationUtils.isNotEmpty(txtDepartment.getText()))
            errors.append("• Departamentul nu poate fi gol.\n");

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
