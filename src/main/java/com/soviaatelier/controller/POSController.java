package com.soviaatelier.controller;

import com.soviaatelier.model.Customer;
import com.soviaatelier.model.Order;
import com.soviaatelier.model.OrderItem;
import com.soviaatelier.model.Product;
import com.soviaatelier.service.AuthService;
import com.soviaatelier.service.CustomerService;
import com.soviaatelier.service.OrderService;
import com.soviaatelier.service.ProductService;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

public class POSController {

    // Product search panel
    @FXML private TextField                    txtProductSearch;
    @FXML private ListView<Product>            lstProducts;

    // Cart
    @FXML private TableView<OrderItem>              tblCart;
    @FXML private TableColumn<OrderItem,String>     colCartProduct;
    @FXML private TableColumn<OrderItem,Integer>    colCartQty;
    @FXML private TableColumn<OrderItem,Double>     colCartPrice;
    @FXML private TableColumn<OrderItem,Double>     colCartSubtotal;

    // Checkout panel
    @FXML private ComboBox<Customer>   cmbCustomer;
    @FXML private TextField            txtDiscount;
    @FXML private Label                lblSubtotal;
    @FXML private Label                lblDiscount;
    @FXML private Label                lblTotal;
    @FXML private Label                lblStatus;
    @FXML private Button               btnCheckout;
    @FXML private VBox                 receiptBox;
    @FXML private Label                lblReceiptContent;

    private final ProductService  productService  = new ProductService();
    private final CustomerService customerService = new CustomerService();
    private final OrderService    orderService    = new OrderService();
    private final AuthService     authService     = AuthService.getInstance();

    private final ObservableList<OrderItem> cartItems = FXCollections.observableArrayList();
    private final ObservableList<Product>   productList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupCartColumns();
        setupProductList();
        loadCustomers();
        receiptBox.setVisible(false);

        txtProductSearch.textProperty().addListener((o, ov, nv) -> filterProducts(nv));
        txtDiscount.textProperty().addListener((o, ov, nv) -> recalculate());

        lstProducts.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) addSelectedToCart();
        });

        tblCart.setItems(cartItems);
        recalculate();
    }

    private void setupCartColumns() {
        colCartProduct.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getProductName()));
        colCartQty    .setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getQty()).asObject());
        colCartPrice  .setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().getUnitPrice()).asObject());
        colCartSubtotal.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().getSubtotal()).asObject());

        // Format price columns
        colCartPrice   .setCellFactory(tc -> new TableCell<>() {
            protected void updateItem(Double v, boolean e) {
                super.updateItem(v, e);
                setText(e || v == null ? null : String.format("Rs. %,.2f", v));
            }
        });
        colCartSubtotal.setCellFactory(tc -> new TableCell<>() {
            protected void updateItem(Double v, boolean e) {
                super.updateItem(v, e);
                setText(e || v == null ? null : String.format("Rs. %,.2f", v));
            }
        });
    }

    private void setupProductList() {
        productList.setAll(productService.getAllProducts());
        lstProducts.setItems(productList);
        lstProducts.setCellFactory(lv -> new ListCell<>() {
            protected void updateItem(Product p, boolean empty) {
                super.updateItem(p, empty);
                if (empty || p == null) { setText(null); return; }
                setText(p.getName() + "  ·  " + p.getSize() + "  ·  Rs. " +
                        String.format("%,.2f", p.getUnitPrice()) +
                        "  [Stock: " + p.getQtyOnHand() + "]");
                setStyle(p.getQtyOnHand() == 0 ? "-fx-text-fill: #e74c3c;" : "");
            }
        });
    }

    private void loadCustomers() {
        cmbCustomer.setItems(FXCollections.observableArrayList(customerService.getAllCustomers()));
        cmbCustomer.setButtonCell(new ListCell<>() {
            protected void updateItem(Customer c, boolean e) {
                super.updateItem(c, e);
                setText(e || c == null ? "Walk-in Customer" : c.getName() + " (" + c.getPhone() + ")");
            }
        });
        cmbCustomer.setCellFactory(lv -> new ListCell<>() {
            protected void updateItem(Customer c, boolean e) {
                super.updateItem(c, e);
                setText(e || c == null ? "No customer" : c.getName() + " (" + c.getPhone() + ")");
            }
        });
    }

    private void filterProducts(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            productList.setAll(productService.getAllProducts());
        } else {
            productList.setAll(productService.search(keyword));
        }
    }

    @FXML
    private void addSelectedToCart() {
        Product p = lstProducts.getSelectionModel().getSelectedItem();
        if (p == null) return;
        if (p.getQtyOnHand() <= 0) {
            statusMsg("⚠ \"" + p.getName() + "\" is out of stock.", false);
            return;
        }
        // If already in cart, increment qty
        for (OrderItem item : cartItems) {
            if (item.getProductId().equals(p.getId())) {
                if (item.getQty() >= p.getQtyOnHand()) {
                    statusMsg("⚠ Not enough stock.", false); return;
                }
                item.setQty(item.getQty() + 1);
                item.setSubtotal(item.getQty() * item.getUnitPrice());
                tblCart.refresh();
                recalculate();
                return;
            }
        }
        OrderItem item = new OrderItem();
        item.setProductId  (p.getId());
        item.setProductName(p.getName());
        item.setQty        (1);
        item.setUnitPrice  (p.getUnitPrice());
        item.setSubtotal   (p.getUnitPrice());
        cartItems.add(item);
        recalculate();
        statusMsg("✓ Added: " + p.getName(), true);
    }

    @FXML
    private void removeSelectedFromCart() {
        OrderItem selected = tblCart.getSelectionModel().getSelectedItem();
        if (selected != null) { cartItems.remove(selected); recalculate(); }
    }

    @FXML
    private void clearCart() {
        cartItems.clear();
        recalculate();
        receiptBox.setVisible(false);
    }

    private void recalculate() {
        double subtotal = cartItems.stream().mapToDouble(OrderItem::getSubtotal).sum();
        double discount = parseDiscount();
        double total    = Math.max(0, subtotal - discount);
        lblSubtotal.setText(String.format("Rs. %,.2f", subtotal));
        lblDiscount.setText(String.format("Rs. %,.2f", discount));
        lblTotal   .setText(String.format("Rs. %,.2f", total));
    }

    @FXML
    private void handleCheckout() {
        if (cartItems.isEmpty()) {
            statusMsg("⚠ Cart is empty.", false); return;
        }
        String customerId = cmbCustomer.getValue() == null ? null : cmbCustomer.getValue().getId();
        String staffId    = authService.getCurrentUser().getId();
        double discount   = parseDiscount();

        List<OrderItem> items = new ArrayList<>(cartItems);
        Order order = orderService.placeOrder(customerId, staffId, items, discount);

        if (order != null) {
            showReceipt(order);
            statusMsg("✓ Order " + order.getOrderId() + " placed!", true);
            cartItems.clear();
            recalculate();
            setupProductList();  // refresh stock
        } else {
            statusMsg("✗ Checkout failed. Check stock levels.", false);
        }
    }

    private void showReceipt(Order order) {
        StringBuilder sb = new StringBuilder();
        sb.append("─────────────────────────────\n");
        sb.append("    SOVIA ATELIER CLOTHIFY\n");
        sb.append("─────────────────────────────\n");
        sb.append("Order ID : ").append(order.getOrderId()).append("\n");
        sb.append("Date     : ").append(order.getDate()).append("\n");
        sb.append("─────────────────────────────\n");
        for (OrderItem item : order.getItems()) {
            sb.append(String.format("%-20s x%d\n", item.getProductName(), item.getQty()));
            sb.append(String.format("  @ Rs.%,.2f = Rs.%,.2f%n", item.getUnitPrice(), item.getSubtotal()));
        }
        sb.append("─────────────────────────────\n");
        sb.append(String.format("Discount : Rs. %,.2f%n", order.getDiscount()));
        sb.append(String.format("TOTAL    : Rs. %,.2f%n", order.getTotalAmount()));
        sb.append("─────────────────────────────\n");
        sb.append("    Thank you for shopping!\n");
        lblReceiptContent.setText(sb.toString());
        receiptBox.setVisible(true);
    }

    private double parseDiscount() {
        try { return Double.parseDouble(txtDiscount.getText().trim()); }
        catch (Exception e) { return 0; }
    }

    private void statusMsg(String msg, boolean success) {
        lblStatus.setText(msg);
        lblStatus.setStyle(success ? "-fx-text-fill: #2ecc71;" : "-fx-text-fill: #e74c3c;");
    }
}
