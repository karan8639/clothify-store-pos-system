package com.soviaatelier.controller;

import com.soviaatelier.model.Product;
import com.soviaatelier.service.ProductService;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.Optional;

public class InventoryController {

    @FXML private TableView<Product>          tblProducts;
    @FXML private TableColumn<Product,String> colId;
    @FXML private TableColumn<Product,String> colName;
    @FXML private TableColumn<Product,String> colCategory;
    @FXML private TableColumn<Product,String> colFabric;
    @FXML private TableColumn<Product,String> colSize;
    @FXML private TableColumn<Product,Integer>colQty;
    @FXML private TableColumn<Product,Double> colPrice;
    @FXML private TextField   txtSearch;
    @FXML private TextField   txtName;
    @FXML private TextField   txtCategory;
    @FXML private TextField   txtFabric;
    @FXML private TextField   txtSize;
    @FXML private TextField   txtQty;
    @FXML private TextField   txtPrice;
    @FXML private TextArea    txtDesc;
    @FXML private Label       lblStatus;
    @FXML private Button      btnSave;
    @FXML private Button      btnClear;
    @FXML private Button      btnDelete;

    private final ProductService service = new ProductService();
    private Product selectedProduct;

    @FXML
    public void initialize() {
        setupColumns();
        loadProducts();
        setupTableSelection();
        txtSearch.textProperty().addListener((o, ov, nv) -> search(nv));
        btnDelete.setDisable(true);
    }

    private void setupColumns() {
        colId.setCellValueFactory       (c -> new SimpleStringProperty(c.getValue().getId()));
        colName.setCellValueFactory     (c -> new SimpleStringProperty(c.getValue().getName()));
        colCategory.setCellValueFactory (c -> new SimpleStringProperty(c.getValue().getCategory()));
        colFabric.setCellValueFactory   (c -> new SimpleStringProperty(c.getValue().getFabricType()));
        colSize.setCellValueFactory     (c -> new SimpleStringProperty(c.getValue().getSize()));
        colQty.setCellValueFactory      (c -> new SimpleIntegerProperty(c.getValue().getQtyOnHand()).asObject());
        colPrice.setCellValueFactory    (c -> new SimpleDoubleProperty(c.getValue().getUnitPrice()).asObject());

        // Color low-stock rows red
        tblProducts.setRowFactory(tv -> new TableRow<>() {
            @Override protected void updateItem(Product p, boolean empty) {
                super.updateItem(p, empty);
                if (!empty && p != null && p.getQtyOnHand() <= 5)
                    setStyle("-fx-background-color: rgba(255,80,80,0.15);");
                else
                    setStyle("");
            }
        });
    }

    private void setupTableSelection() {
        tblProducts.getSelectionModel().selectedItemProperty().addListener((o, ov, nv) -> {
            if (nv != null) {
                selectedProduct = nv;
                populateForm(nv);
                btnDelete.setDisable(false);
                btnSave.setText("Update");
            }
        });
    }

    private void populateForm(Product p) {
        txtName    .setText(p.getName());
        txtCategory.setText(p.getCategory());
        txtFabric  .setText(p.getFabricType() == null ? "" : p.getFabricType());
        txtSize    .setText(p.getSize()        == null ? "" : p.getSize());
        txtQty     .setText(String.valueOf(p.getQtyOnHand()));
        txtPrice   .setText(String.valueOf(p.getUnitPrice()));
        txtDesc    .setText(p.getDescription() == null ? "" : p.getDescription());
    }

    @FXML
    private void handleSave() {
        try {
            String name     = txtName.getText().trim();
            String category = txtCategory.getText().trim();
            String fabric   = txtFabric.getText().trim();
            String size     = txtSize.getText().trim();
            int    qty      = Integer.parseInt(txtQty.getText().trim());
            double price    = Double.parseDouble(txtPrice.getText().trim());
            String desc     = txtDesc.getText().trim();

            if (name.isEmpty() || category.isEmpty()) {
                statusMsg("⚠ Name and Category are required.", false);
                return;
            }

            boolean ok;
            if (selectedProduct != null) {
                selectedProduct.setName       (name);
                selectedProduct.setCategory   (category);
                selectedProduct.setFabricType (fabric);
                selectedProduct.setSize       (size);
                selectedProduct.setQtyOnHand  (qty);
                selectedProduct.setUnitPrice  (price);
                selectedProduct.setDescription(desc);
                ok = service.updateProduct(selectedProduct);
                statusMsg(ok ? "✓ Product updated." : "✗ Update failed.", ok);
            } else {
                ok = service.addProduct(name, category, fabric, size, qty, price, desc);
                statusMsg(ok ? "✓ Product added." : "✗ Add failed.", ok);
            }
            if (ok) { clearForm(); loadProducts(); }

        } catch (NumberFormatException e) {
            statusMsg("⚠ Invalid quantity or price.", false);
        }
    }

    @FXML
    private void handleDelete() {
        if (selectedProduct == null) return;
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete \"" + selectedProduct.getName() + "\"?",
                ButtonType.YES, ButtonType.NO);
        alert.setTitle("Confirm Delete");
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.YES) {
            boolean ok = service.deleteProduct(selectedProduct.getId());
            statusMsg(ok ? "✓ Deleted." : "✗ Failed to delete.", ok);
            if (ok) { clearForm(); loadProducts(); }
        }
    }

    @FXML
    private void handleClear() { clearForm(); }

    private void clearForm() {
        txtName.clear(); txtCategory.clear(); txtFabric.clear();
        txtSize.clear(); txtQty.clear(); txtPrice.clear(); txtDesc.clear();
        selectedProduct = null;
        btnDelete.setDisable(true);
        btnSave.setText("Add Product");
        tblProducts.getSelectionModel().clearSelection();
    }

    private void search(String keyword) {
        tblProducts.setItems(FXCollections.observableArrayList(service.search(keyword)));
    }

    private void loadProducts() {
        tblProducts.setItems(FXCollections.observableArrayList(service.getAllProducts()));
    }

    private void statusMsg(String msg, boolean success) {
        lblStatus.setText(msg);
        lblStatus.setStyle(success
                ? "-fx-text-fill: #2ecc71;"
                : "-fx-text-fill: #e74c3c;");
    }
}
