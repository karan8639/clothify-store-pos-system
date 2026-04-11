package com.soviaatelier.controller;

import com.soviaatelier.service.CustomerService;
import com.soviaatelier.service.OrderService;
import com.soviaatelier.service.ProductService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.time.LocalDateTime;

public class DashboardOverviewController {

    @FXML private Label lblTodaySales;
    @FXML private Label lblMonthlySales;
    @FXML private Label lblTodayOrders;
    @FXML private Label lblTotalProducts;
    @FXML private Label lblLowStock;
    @FXML private Label lblTotalCustomers;
    @FXML private Label lblGreeting;

    private final OrderService    orderService    = new OrderService();
    private final ProductService  productService  = new ProductService();
    private final CustomerService customerService = new CustomerService();

    @FXML
    public void initialize() {
        int hour = LocalDateTime.now().getHour();
        String greeting = hour < 12 ? "Good Morning" : hour < 17 ? "Good Afternoon" : "Good Evening";
        lblGreeting.setText(greeting + " — Here's your store at a glance");
        loadStats();
    }

    private void loadStats() {
        lblTodaySales   .setText(String.format("Rs. %,.2f", orderService.getTodaySales()));
        lblMonthlySales .setText(String.format("Rs. %,.2f", orderService.getMonthlySales()));
        lblTodayOrders  .setText(String.valueOf(orderService.getTodayOrderCount()));
        lblTotalProducts.setText(String.valueOf(productService.getTotalProducts()));
        lblLowStock     .setText(String.valueOf(productService.getLowStockCount()));
        lblTotalCustomers.setText(String.valueOf(customerService.getTotalCustomers()));
    }
}
