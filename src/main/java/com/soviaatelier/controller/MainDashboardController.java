package com.soviaatelier.controller;

import com.soviaatelier.Starter;
import com.soviaatelier.service.AuthService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MainDashboardController {

    // Shell UI fields — must match fx:id in MainDashBoard.fxml
    @FXML private Label      lblWelcome;
    @FXML private Label      lblDate;
    @FXML private Label      lblRole;
    @FXML private Label      lblRoleHeader;
    @FXML private StackPane  contentPane;
    @FXML private AnchorPane navDashboard;
    @FXML private AnchorPane navInventory;
    @FXML private AnchorPane navPOS;
    @FXML private AnchorPane navCustomers;
    @FXML private AnchorPane navOrders;
    @FXML private AnchorPane navReports;

    private final AuthService authService = AuthService.getInstance();

    @FXML
    public void initialize() {
        var user = authService.getCurrentUser();
        if (user != null) {
            lblWelcome.setText(user.getFullName());
            lblRole.setText(user.getRole());
            lblRoleHeader.setText(user.getRole());
        }
        lblDate.setText(LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy")));

        // Load dashboard overview as the default page
        loadPage("/view/DashboardOverview.fxml");
        setActiveNav(navDashboard);
    }

    // Navigation handlers
    @FXML private void navDashboard() { loadPage("/view/DashboardOverview.fxml"); setActiveNav(navDashboard); }
    @FXML private void navInventory()  { loadPage("/view/InventoryPage.fxml");    setActiveNav(navInventory); }
    @FXML private void navPOS()        { loadPage("/view/POSPage.fxml");          setActiveNav(navPOS); }
    @FXML private void navCustomers()  { loadPage("/view/CustomerPage.fxml");     setActiveNav(navCustomers); }
    @FXML private void navOrders()     { loadPage("/view/OrdersPage.fxml");       setActiveNav(navOrders); }
    @FXML private void navReports()    { loadPage("/view/ReportsPage.fxml");      setActiveNav(navReports); }

    @FXML
    private void handleLogout() {
        try {
            authService.logout();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/LoginPage.fxml"));
            Starter.primaryStage.setScene(new Scene(loader.load()));
            Starter.primaryStage.setResizable(false);
            Starter.primaryStage.setMaximized(false);
            Starter.primaryStage.centerOnScreen();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadPage(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            javafx.scene.Node page = loader.load();
            contentPane.getChildren().setAll(page);
        } catch (IOException e) {
            System.err.println("Failed to load page: " + fxmlPath);
            e.printStackTrace();
        }
    }

    private void setActiveNav(AnchorPane active) {
        for (AnchorPane nav : new AnchorPane[]{navDashboard, navInventory, navPOS, navCustomers, navOrders, navReports}) {
            nav.getStyleClass().remove("nav-item-active");
        }
        if (active != null) active.getStyleClass().add("nav-item-active");
    }
}
