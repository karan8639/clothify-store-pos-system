package com.soviaatelier.controller;

import com.soviaatelier.Starter;
import com.soviaatelier.service.AuthService;
import javafx.animation.FadeTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class LoginController {

    @FXML private TextField     txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private Button        btnLogin;
    @FXML private Label         lblError;
    @FXML private VBox          loginCard;

    private final AuthService authService = AuthService.getInstance();

    @FXML
    public void initialize() {
        lblError.setVisible(false);
        // Fade-in animation on load
        FadeTransition ft = new FadeTransition(Duration.millis(800), loginCard);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.play();

        // Allow Enter key to submit
        txtPassword.setOnAction(this::handleLogin);
        txtUsername.setOnAction(e -> txtPassword.requestFocus());
    }

    @FXML
    private void handleLogin(ActionEvent event) {
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter username and password.");
            return;
        }

        btnLogin.setDisable(true);
        btnLogin.setText("Signing in…");

        boolean success = authService.login(username, password);
        if (success) {
            navigateToDashboard();
        } else {
            showError("Invalid username or password.");
            btnLogin.setDisable(false);
            btnLogin.setText("Sign In");
            shakeField(txtPassword);
        }
    }

    private void navigateToDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/MainDashBoard.fxml"));
            Scene scene = new Scene(loader.load());
            Starter.primaryStage.setScene(scene);
            Starter.primaryStage.setTitle("Clothify POS — Dashboard");
            Starter.primaryStage.setResizable(true);
            Starter.primaryStage.setMaximized(true);
        } catch (Exception e) {
            showError("Failed to load dashboard: " + e.getMessage());
            btnLogin.setDisable(false);
            btnLogin.setText("Sign In");
            e.printStackTrace();
        }
    }

    private void showError(String msg) {
        lblError.setText(msg);
        lblError.setVisible(true);
    }

    private void shakeField(javafx.scene.Node node) {
        javafx.animation.TranslateTransition tt = new javafx.animation.TranslateTransition(Duration.millis(60), node);
        tt.setCycleCount(6);
        tt.setAutoReverse(true);
        tt.setByX(8);
        tt.play();
    }
}
