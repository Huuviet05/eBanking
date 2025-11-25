package com.vku.ebanking.client.controller;

import com.vku.ebanking.client.BankClientService;
import com.vku.ebanking.common.Account;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

/**
 * Controller for Login screen
 */
public class LoginController {
    
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private Hyperlink registerLink;
    @FXML private Hyperlink forgotPasswordLink;
    @FXML private Label messageLabel;
    
    private BankClientService clientService;
    
    public void initialize() {
        clientService = new BankClientService();
        
        // Connect to server
        try {
            clientService.connect();
            showMessage("Đã kết nối đến server", "success");
        } catch (Exception e) {
            showMessage("Không thể kết nối đến server: " + e.getMessage(), "error");
        }
        
        // Enter key to login
        passwordField.setOnAction(e -> handleLogin());
    }
    
    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        
        if (username.isEmpty() || password.isEmpty()) {
            showMessage("Vui lòng nhập đầy đủ thông tin!", "error");
            return;
        }
        
        try {
            Account account = clientService.login(username, password);
            
            if (account == null) {
                showMessage("Sai tên đăng nhập hoặc mật khẩu!", "error");
                return;
            }
            
            // Login successful - open main banking screen
            openBankingScreen(account);
            
        } catch (Exception e) {
            showMessage("Lỗi: " + e.getMessage(), "error");
        }
    }
    
    @FXML
    private void handleRegister() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/register-view.fxml"));
            Parent root = loader.load();
            
            RegisterController controller = loader.getController();
            controller.setClientService(clientService);
            
            Scene scene = new Scene(root, 450, 600);
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            
            Stage stage = (Stage) registerLink.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("eBanking - Đăng ký");
            stage.setMinWidth(450);
            stage.setMinHeight(600);
            
        } catch (Exception e) {
            showMessage("Lỗi: " + e.getMessage(), "error");
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleForgotPassword() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/forgot-password-view.fxml"));
            Parent root = loader.load();
            
            ForgotPasswordController controller = loader.getController();
            controller.setClientService(clientService);
            
            Scene scene = new Scene(root, 450, 600);
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            
            Stage stage = (Stage) forgotPasswordLink.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("eBanking - Quên mật khẩu");
            stage.setMinWidth(450);
            stage.setMinHeight(600);
            
        } catch (Exception e) {
            showMessage("Lỗi: " + e.getMessage(), "error");
            e.printStackTrace();
        }
    }
    
    private void openBankingScreen(Account account) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/banking-view.fxml"));
            Parent root = loader.load();
            
            BankingController controller = loader.getController();
            controller.setClientService(clientService);
            controller.setAccount(account);
            
            Scene scene = new Scene(root, 900, 700);
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            
            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("eBanking - " + account.getAccountHolder());
            stage.setMinWidth(800);
            stage.setMinHeight(600);
            
        } catch (Exception e) {
            showMessage("Lỗi: " + e.getMessage(), "error");
            e.printStackTrace();
        }
    }
    
    private void showMessage(String message, String type) {
        Platform.runLater(() -> {
            messageLabel.setText(message);
            messageLabel.getStyleClass().clear();
            messageLabel.getStyleClass().add("message-" + type);
        });
    }
}
