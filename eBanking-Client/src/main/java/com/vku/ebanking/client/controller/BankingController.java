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
import javafx.animation.FadeTransition;
import javafx.util.Duration;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Controller for the main banking interface (after login)
 */
public class BankingController {
    
    @FXML private Label welcomeLabel;
    @FXML private Label accountNumberLabel;
    @FXML private Label balanceLabel;
    @FXML private Label emailLabel;
    @FXML private Label phoneLabel;
    
    @FXML private TextField depositAmountField;
    @FXML private TextField withdrawAmountField;
    
    @FXML private TextField transferToAccountField;
    @FXML private TextField transferAmountField;
    @FXML private TextField transferMessageField;
    
    @FXML private TextArea notificationArea;
    @FXML private Button logoutButton;
    
    private BankClientService clientService;
    private Account currentAccount;
    private NumberFormat currencyFormatter;
    
    public BankingController() {
        currencyFormatter = NumberFormat.getInstance(new Locale("vi", "VN"));
        currencyFormatter.setGroupingUsed(true);
    }
    
    public void setAccount(Account account) {
        this.currentAccount = account;
        updateAccountInfo();
        
        // Register callback for notifications
        try {
            clientService.registerCallback(account.getAccountNumber(), this::addNotification);
            addNotification("✓ Đăng nhập thành công! Chào mừng " + account.getAccountHolder());
        } catch (Exception e) {
            addNotification("✗ Lỗi đăng ký callback: " + e.getMessage());
        }
    }
    
    public void setClientService(BankClientService service) {
        this.clientService = service;
    }
    
    @FXML
    public void initialize() {
        // Setup number formatters for amount fields
        setupNumberField(depositAmountField);
        setupNumberField(withdrawAmountField);
        setupNumberField(transferAmountField);
    }
    
    private void setupNumberField(TextField field) {
        field.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                field.setText(newValue.replaceAll("[^\\d]", ""));
            }
        });
    }
    
    @FXML
    private void handleDeposit() {
        String amountStr = depositAmountField.getText().trim();
        if (amountStr.isEmpty()) {
            showError("Vui lòng nhập số tiền nạp!");
            return;
        }
        
        try {
            double amount = Double.parseDouble(amountStr);
            
            if (amount <= 0) {
                showError("Số tiền phải lớn hơn 0!");
                return;
            }
            
            boolean success = clientService.deposit(currentAccount.getAccountNumber(), amount);
            
            if (success) {
                showSuccess("✓ Nạp tiền thành công: " + formatCurrency(amount) + " VND");
                refreshAccount();
                depositAmountField.clear();
            } else {
                showError("Nạp tiền thất bại!");
            }
            
        } catch (NumberFormatException e) {
            showError("Số tiền không hợp lệ!");
        } catch (Exception e) {
            showError("Lỗi: " + e.getMessage());
        }
    }
    
    @FXML
    private void handleWithdraw() {
        String amountStr = withdrawAmountField.getText().trim();
        if (amountStr.isEmpty()) {
            showError("Vui lòng nhập số tiền rút!");
            return;
        }
        
        try {
            double amount = Double.parseDouble(amountStr);
            
            if (amount <= 0) {
                showError("Số tiền phải lớn hơn 0!");
                return;
            }
            
            boolean success = clientService.withdraw(currentAccount.getAccountNumber(), amount);
            
            if (success) {
                showSuccess("✓ Rút tiền thành công: " + formatCurrency(amount) + " VND");
                refreshAccount();
                withdrawAmountField.clear();
            } else {
                showError("Rút tiền thất bại! Số dư không đủ.");
            }
            
        } catch (NumberFormatException e) {
            showError("Số tiền không hợp lệ!");
        } catch (Exception e) {
            showError("Lỗi: " + e.getMessage());
        }
    }
    
    @FXML
    private void handleTransfer() {
        String toAccount = transferToAccountField.getText().trim();
        String amountStr = transferAmountField.getText().trim();
        String message = transferMessageField.getText().trim();
        
        if (toAccount.isEmpty()) {
            showError("Vui lòng nhập tài khoản người nhận!");
            return;
        }
        
        if (amountStr.isEmpty()) {
            showError("Vui lòng nhập số tiền chuyển!");
            return;
        }
        
        try {
            double amount = Double.parseDouble(amountStr);
            
            if (amount <= 0) {
                showError("Số tiền phải lớn hơn 0!");
                return;
            }
            
            if (toAccount.equals(currentAccount.getAccountNumber())) {
                showError("Không thể chuyển tiền cho chính mình!");
                return;
            }
            
            boolean success = clientService.transfer(
                currentAccount.getAccountNumber(),
                toAccount,
                amount,
                message.isEmpty() ? "Chuyển khoản" : message
            );
            
            if (success) {
                showSuccess("✓ Chuyển khoản thành công: " + formatCurrency(amount) + " VND đến TK " + toAccount);
                refreshAccount();
                transferToAccountField.clear();
                transferAmountField.clear();
                transferMessageField.clear();
            } else {
                showError("Chuyển khoản thất bại! Kiểm tra số dư hoặc tài khoản người nhận.");
            }
            
        } catch (NumberFormatException e) {
            showError("Số tiền không hợp lệ!");
        } catch (Exception e) {
            showError("Lỗi: " + e.getMessage());
        }
    }
    
    @FXML
    private void handleLogout() {
        try {
            clientService.unregisterCallback();
            
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login-view.fxml"));
            Parent root = loader.load();
            
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            
            Stage stage = (Stage) logoutButton.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("eBanking - Đăng nhập");
            
        } catch (Exception e) {
            showError("Lỗi: " + e.getMessage());
        }
    }
    
    private void refreshAccount() {
        if (currentAccount == null) return;
        
        try {
            Account updated = clientService.getAccount(currentAccount.getAccountNumber());
            if (updated != null) {
                currentAccount = updated;
                updateAccountInfo();
            }
        } catch (Exception e) {
            showError("Lỗi làm mới: " + e.getMessage());
        }
    }
    
    private void updateAccountInfo() {
        if (currentAccount == null) return;
        
        welcomeLabel.setText("Xin chào, " + currentAccount.getAccountHolder());
        accountNumberLabel.setText(currentAccount.getAccountNumber());
        balanceLabel.setText(formatCurrency(currentAccount.getBalance()) + " VND");
        emailLabel.setText(currentAccount.getEmail());
        phoneLabel.setText(currentAccount.getPhoneNumber());
    }
    
    private String formatCurrency(double amount) {
        return currencyFormatter.format(amount);
    }
    
    private void addNotification(String message) {
        Platform.runLater(() -> {
            String timestamp = java.time.LocalTime.now().format(
                java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")
            );
            notificationArea.appendText("[" + timestamp + "] " + message + "\n");
            
            // Auto-refresh balance when receiving transfer notification
            if (message.contains("nhận được") || message.contains("chuyển khoản")) {
                refreshAccount();
            }
        });
    }
    
    private void showError(String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Lỗi");
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }
    
    private void showSuccess(String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Thành công");
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }
    
    public void shutdown() {
        try {
            clientService.unregisterCallback();
        } catch (Exception e) {
            // Ignore
        }
    }
}
