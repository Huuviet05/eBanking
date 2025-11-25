package com.vku.ebanking.client.controller;

import com.vku.ebanking.client.BankClientService;
import com.vku.ebanking.common.Account;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.animation.FadeTransition;
import javafx.util.Duration;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Controller for the main banking interface
 */
public class BankController {
    
    @FXML private TextField accountNumberField;
    @FXML private Label accountHolderLabel;
    @FXML private Label balanceLabel;
    @FXML private Label phoneLabel;
    @FXML private VBox accountInfoBox;
    
    @FXML private TextField depositAmountField;
    @FXML private TextField withdrawAmountField;
    
    @FXML private TextField transferToAccountField;
    @FXML private TextField transferAmountField;
    @FXML private TextField transferMessageField;
    
    @FXML private TextArea notificationArea;
    
    private BankClientService clientService;
    private Account currentAccount;
    private NumberFormat currencyFormatter;
    
    public BankController() {
        clientService = new BankClientService();
        currencyFormatter = NumberFormat.getInstance(new Locale("vi", "VN"));
        currencyFormatter.setGroupingUsed(true);
    }
    
    @FXML
    public void initialize() {
        accountInfoBox.setVisible(false);
        
        // Connect to server
        try {
            clientService.connect();
            addNotification("✓ Đã kết nối đến server thành công!");
        } catch (Exception e) {
            showError("Không thể kết nối đến server: " + e.getMessage());
        }
        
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
    private void handleQueryAccount() {
        String accountNumber = accountNumberField.getText().trim();
        
        if (accountNumber.isEmpty()) {
            showError("Vui lòng nhập số tài khoản!");
            return;
        }
        
        try {
            Account account = clientService.getAccount(accountNumber);
            
            if (account == null) {
                showError("Không tìm thấy tài khoản: " + accountNumber);
                accountInfoBox.setVisible(false);
                currentAccount = null;
                return;
            }
            
            currentAccount = account;
            updateAccountInfo();
            accountInfoBox.setVisible(true);
            fadeIn(accountInfoBox);
            
            // Register callback for notifications
            clientService.registerCallback(accountNumber, this::addNotification);
            
            addNotification("✓ Đã tra cứu tài khoản: " + accountNumber);
            
        } catch (Exception e) {
            showError("Lỗi tra cứu: " + e.getMessage());
        }
    }
    
    @FXML
    private void handleDeposit() {
        if (currentAccount == null) {
            showError("Vui lòng tra cứu tài khoản trước!");
            return;
        }
        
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
        if (currentAccount == null) {
            showError("Vui lòng tra cứu tài khoản trước!");
            return;
        }
        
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
                showError("Rút tiền thất bại! Có thể số dư không đủ.");
            }
            
        } catch (NumberFormatException e) {
            showError("Số tiền không hợp lệ!");
        } catch (Exception e) {
            showError("Lỗi: " + e.getMessage());
        }
    }
    
    @FXML
    private void handleTransfer() {
        if (currentAccount == null) {
            showError("Vui lòng tra cứu tài khoản trước!");
            return;
        }
        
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
    private void handleRefresh() {
        if (currentAccount != null) {
            refreshAccount();
            showSuccess("✓ Đã làm mới thông tin tài khoản");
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
        accountHolderLabel.setText(currentAccount.getAccountHolder());
        balanceLabel.setText(formatCurrency(currentAccount.getBalance()) + " VND");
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
    
    private void fadeIn(VBox node) {
        FadeTransition ft = new FadeTransition(Duration.millis(500), node);
        ft.setFromValue(0.0);
        ft.setToValue(1.0);
        ft.play();
    }
    
    public void shutdown() {
        try {
            clientService.unregisterCallback();
        } catch (Exception e) {
            // Ignore
        }
    }
}
