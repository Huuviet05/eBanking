package com.vku.ebanking.client.controller;

import com.vku.ebanking.client.BankClientService;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

/**
 * Controller for Forgot Password screen
 */
public class ForgotPasswordController {
    
    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private PasswordField newPasswordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Button resetButton;
    @FXML private Hyperlink backToLoginLink;
    @FXML private Label messageLabel;
    
    private BankClientService clientService;
    
    public void setClientService(BankClientService service) {
        this.clientService = service;
    }
    
    @FXML
    private void handleResetPassword() {
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String newPassword = newPasswordField.getText();
        String confirmPassword = confirmPasswordField.getText();
        
        // Validation
        if (username.isEmpty() || email.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
            showMessage("Vui lòng điền đầy đủ thông tin!", "error");
            return;
        }
        
        if (!email.contains("@")) {
            showMessage("Email không hợp lệ!", "error");
            return;
        }
        
        if (newPassword.length() < 6) {
            showMessage("Mật khẩu mới phải có ít nhất 6 ký tự!", "error");
            return;
        }
        
        if (!newPassword.equals(confirmPassword)) {
            showMessage("Mật khẩu xác nhận không khớp!", "error");
            return;
        }
        
        try {
            boolean success = clientService.resetPassword(username, email, newPassword);
            
            if (!success) {
                showMessage("Không thể đặt lại mật khẩu! Kiểm tra lại username và email.", "error");
                return;
            }
            
            // Reset successful
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Thành công");
            alert.setHeaderText("Đặt lại mật khẩu thành công!");
            alert.setContentText("Bạn có thể đăng nhập với mật khẩu mới.");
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
            
            Stage stage = (Stage) backToLoginLink.getScene().getWindow();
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
