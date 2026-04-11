package com.soviaatelier.controller;

import com.soviaatelier.model.Order;
import com.soviaatelier.model.OrderItem;
import com.soviaatelier.service.OrderService;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;

public class OrdersController {

    @FXML private TableView<Order>              tblOrders;
    @FXML private TableColumn<Order,String>     colOrderId;
    @FXML private TableColumn<Order,String>     colDate;
    @FXML private TableColumn<Order,String>     colCustomer;
    @FXML private TableColumn<Order,String>     colStaff;
    @FXML private TableColumn<Order,Double>     colTotal;
    @FXML private TableColumn<Order,String>     colStatus;
    @FXML private TableView<OrderItem>          tblItems;
    @FXML private TableColumn<OrderItem,String> colItemProduct;
    @FXML private TableColumn<OrderItem,String> colItemQty;
    @FXML private TableColumn<OrderItem,String> colItemPrice;
    @FXML private TableColumn<OrderItem,String> colItemSubtotal;
    @FXML private TextField txtSearch;
    @FXML private DatePicker dpFrom;
    @FXML private DatePicker dpTo;
    @FXML private Label     lblSummary;

    private final OrderService service = new OrderService();

    @FXML
    public void initialize() {
        setupOrderColumns();
        setupItemColumns();
        loadOrders();

        tblOrders.getSelectionModel().selectedItemProperty().addListener((o, ov, nv) -> {
            if (nv != null) loadItems(nv.getOrderId());
        });

        txtSearch.textProperty().addListener((o, ov, nv) -> filterOrders(nv));
    }

    private void setupOrderColumns() {
        colOrderId .setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getOrderId()));
        colDate    .setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDate()));
        colCustomer.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getCustomerName() == null ? "Walk-in" : c.getValue().getCustomerName()));
        colStaff   .setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStaffName()));
        colTotal   .setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().getTotalAmount()).asObject());
        colStatus  .setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));

        colTotal.setCellFactory(tc -> new TableCell<>() {
            protected void updateItem(Double v, boolean e) {
                super.updateItem(v, e);
                setText(e || v == null ? null : String.format("Rs. %,.2f", v));
            }
        });

        colStatus.setCellFactory(tc -> new TableCell<>() {
            protected void updateItem(String s, boolean e) {
                super.updateItem(s, e);
                if (!e && s != null) {
                    setText(s);
                    setStyle("COMPLETED".equals(s)
                            ? "-fx-text-fill: #2ecc71; -fx-font-weight: bold;"
                            : "-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                } else { setText(null); setStyle(""); }
            }
        });
    }

    private void setupItemColumns() {
        colItemProduct .setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getProductName()));
        colItemQty     .setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getQty())));
        colItemPrice   .setCellValueFactory(c -> new SimpleStringProperty(
                String.format("Rs. %,.2f", c.getValue().getUnitPrice())));
        colItemSubtotal.setCellValueFactory(c -> new SimpleStringProperty(
                String.format("Rs. %,.2f", c.getValue().getSubtotal())));
    }

    @FXML
    private void handleFilter() {
        if (dpFrom.getValue() != null && dpTo.getValue() != null) {
            String from = dpFrom.getValue().toString();
            String to   = dpTo.getValue().toString();
            List<Order> filtered = service.getOrdersByDateRange(from, to);
            tblOrders.setItems(FXCollections.observableArrayList(filtered));
            updateSummary(filtered);
        }
    }

    @FXML
    private void handleClearFilter() {
        dpFrom.setValue(null);
        dpTo.setValue(null);
        txtSearch.clear();
        loadOrders();
    }

    private void filterOrders(String keyword) {
        if (keyword == null || keyword.isBlank()) { loadOrders(); return; }
        List<Order> all = service.getAllOrders();
        List<Order> filtered = all.stream()
                .filter(o -> o.getOrderId().toLowerCase().contains(keyword.toLowerCase())
                        || (o.getCustomerName() != null && o.getCustomerName().toLowerCase().contains(keyword.toLowerCase())))
                .toList();
        tblOrders.setItems(FXCollections.observableArrayList(filtered));
        updateSummary(filtered);
    }

    private void loadOrders() {
        List<Order> orders = service.getAllOrders();
        tblOrders.setItems(FXCollections.observableArrayList(orders));
        updateSummary(orders);
    }

    private void loadItems(String orderId) {
        tblItems.setItems(FXCollections.observableArrayList(service.getItemsForOrder(orderId)));
    }

    private void updateSummary(List<Order> orders) {
        double total = orders.stream().mapToDouble(Order::getTotalAmount).sum();
        lblSummary.setText(String.format("Showing %d orders  ·  Total: Rs. %,.2f", orders.size(), total));
    }
}
