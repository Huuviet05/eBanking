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
 * Controller for Register screen
 */
public class RegisterController {
    
    @FXML private TextField fullNameField;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private Button registerButton;
    @FXML private Hyperlink loginLink;
    @FXML private Label messageLabel;
    
    private BankClientService clientService;
    
    public void setClientService(BankClientService service) {
        this.clientService = service;
    }
    
    @FXML
    private void handleRegister() {
        String fullName = fullNameField.getText().trim();
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        
        // Validation
        if (fullName.isEmpty() || username.isEmpty() || password.isEmpty() || 
            email.isEmpty() || phone.isEmpty()) {
            showMessage("Vui lòng điền đầy đủ thông tin!", "error");
            return;
        }
        
        if (username.length() < 4) {
            showMessage("Tên đăng nhập phải có ít nhất 4 ký tự!", "error");
            return;
        }
        
        if (password.length() < 6) {
            showMessage("Mật khẩu phải có ít nhất 6 ký tự!", "error");
            return;
        }
        
        if (!password.equals(confirmPassword)) {
            showMessage("Mật khẩu xác nhận không khớp!", "error");
            return;
        }
        
        if (!email.contains("@")) {
            showMessage("Email không hợp lệ!", "error");
            return;
        }
        
        if (!phone.matches("\\d{10,11}")) {
            showMessage("Số điện thoại không hợp lệ (phải có 10-11 số)!", "error");
            return;
        }
        
        try {
            Account account = clientService.register(fullName, username, password, email, phone);
            
            if (account == null) {
                showMessage("Đăng ký thất bại! Tên đăng nhập đã tồn tại.", "error");
                return;
            }
            
            // Registration successful
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Đăng ký thành công");
            alert.setHeaderText("Chào mừng bạn đến với eBanking!");
            alert.setContentText(
                "Tài khoản: " + account.getAccountNumber() + "\n" +
                "Số dư ban đầu: 50,000 VND\n\n" +
                "Vui lòng đăng nhập để sử dụng dịch vụ."
            );
            alert.showAndWait();
            
            // Go back to login
            handleBackToLogin();
            
        } catch (Exception e) {
            showMessage("Lỗi: " + e.getMessage(), "error");
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleBackToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login-view.fxml"));
            Parent root = loader.load();
            
            Scene scene = new Scene(root, 450, 600);
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            
            Stage stage = (Stage) loginLink.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("eBanking - Đăng nhập");
            stage.setMinWidth(450);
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
