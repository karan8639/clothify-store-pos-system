package com.soviaatelier.controller;

import com.soviaatelier.model.Customer;
import com.soviaatelier.service.CustomerService;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.Optional;

public class CustomerController {

    @FXML private TableView<Customer>            tblCustomers;
    @FXML private TableColumn<Customer,String>   colId;
    @FXML private TableColumn<Customer,String>   colName;
    @FXML private TableColumn<Customer,String>   colEmail;
    @FXML private TableColumn<Customer,String>   colPhone;
    @FXML private TableColumn<Customer,Double>   colSpend;
    @FXML private TableColumn<Customer,Integer>  colPoints;
    @FXML private TextField txtSearch;
    @FXML private TextField txtName;
    @FXML private TextField txtEmail;
    @FXML private TextField txtPhone;
    @FXML private Label     lblStatus;
    @FXML private Button    btnSave;
    @FXML private Button    btnDelete;

    private final CustomerService service = new CustomerService();
    private Customer selectedCustomer;

    @FXML
    public void initialize() {
        setupColumns();
        loadCustomers();
        setupSelection();
        txtSearch.textProperty().addListener((o, ov, nv) -> search(nv));
        btnDelete.setDisable(true);
    }

    private void setupColumns() {
        colId    .setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getId()));
        colName  .setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        colEmail .setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        colPhone .setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPhone()));
        colSpend .setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().getTotalSpend()).asObject());
        colPoints.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getLoyaltyPoints()).asObject());

        colSpend.setCellFactory(tc -> new TableCell<>() {
            protected void updateItem(Double v, boolean e) {
                super.updateItem(v, e);
                setText(e || v == null ? null : String.format("Rs. %,.2f", v));
            }
        });
    }

    private void setupSelection() {
        tblCustomers.getSelectionModel().selectedItemProperty().addListener((o, ov, nv) -> {
            if (nv != null) {
                selectedCustomer = nv;
                txtName .setText(nv.getName());
                txtEmail.setText(nv.getEmail() == null ? "" : nv.getEmail());
                txtPhone.setText(nv.getPhone() == null ? "" : nv.getPhone());
                btnDelete.setDisable(false);
                btnSave.setText("Update");
            }
        });
    }

    @FXML
    private void handleSave() {
        String name  = txtName .getText().trim();
        String email = txtEmail.getText().trim();
        String phone = txtPhone.getText().trim();

        if (name.isEmpty()) { statusMsg("⚠ Name is required.", false); return; }

        boolean ok;
        if (selectedCustomer != null) {
            selectedCustomer.setName (name);
            selectedCustomer.setEmail(email);
            selectedCustomer.setPhone(phone);
            ok = service.updateCustomer(selectedCustomer);
            statusMsg(ok ? "✓ Customer updated." : "✗ Update failed.", ok);
        } else {
            ok = service.addCustomer(name, email, phone);
            statusMsg(ok ? "✓ Customer added." : "✗ Add failed.", ok);
        }
        if (ok) { clearForm(); loadCustomers(); }
    }

    @FXML
    private void handleDelete() {
        if (selectedCustomer == null) return;
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete customer \"" + selectedCustomer.getName() + "\"?",
                ButtonType.YES, ButtonType.NO);
        Optional<ButtonType> res = alert.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.YES) {
            boolean ok = service.deleteCustomer(selectedCustomer.getId());
            statusMsg(ok ? "✓ Deleted." : "✗ Failed.", ok);
            if (ok) { clearForm(); loadCustomers(); }
        }
    }

    @FXML private void handleClear() { clearForm(); }

    private void clearForm() {
        txtName.clear(); txtEmail.clear(); txtPhone.clear();
        selectedCustomer = null;
        btnDelete.setDisable(true);
        btnSave.setText("Add Customer");
        tblCustomers.getSelectionModel().clearSelection();
    }

    private void search(String kw) {
        tblCustomers.setItems(FXCollections.observableArrayList(service.search(kw)));
    }

    private void loadCustomers() {
        tblCustomers.setItems(FXCollections.observableArrayList(service.getAllCustomers()));
    }

    private void statusMsg(String msg, boolean success) {
        lblStatus.setText(msg);
        lblStatus.setStyle(success ? "-fx-text-fill: #2ecc71;" : "-fx-text-fill: #e74c3c;");
    }
}
