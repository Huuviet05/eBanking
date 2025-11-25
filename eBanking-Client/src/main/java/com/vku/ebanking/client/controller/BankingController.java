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

        // Register callback for notifications with auto-refresh
        try {
            clientService.registerCallback(account.getAccountNumber(), this::handleNotification);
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

    /**
     * Handle incoming notifications - auto refresh and show popup
     */
    private void handleNotification(String message) {
        Platform.runLater(() -> {
            // Add to notification area
            String timestamp = java.time.LocalTime.now().format(
                    java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")
            );
            notificationArea.appendText("[" + timestamp + "] " + message + "\n");

            // Auto-refresh balance
            refreshAccount();

            // Show popup notification
            showNotificationPopup(message);
        });
    }

    /**
     * Show popup notification for incoming transfer
     */
    private void showNotificationPopup(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("💰 Thông báo giao dịch");
        alert.setHeaderText("Bạn có giao dịch mới!");
        alert.setContentText(message);

        // Auto close after 5 seconds (optional)
        alert.show();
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

                // Add transaction notification
                addNotification("✓ Nạp tiền: +" + formatCurrency(amount) + " VND");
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

                // Add transaction notification
                addNotification("✓ Rút tiền: -" + formatCurrency(amount) + " VND");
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

            // Get recipient info first
            Account recipientAccount = clientService.getAccount(toAccount);
            if (recipientAccount == null) {
                showError("Tài khoản người nhận không tồn tại!");
                return;
            }

            boolean success = clientService.transfer(
                    currentAccount.getAccountNumber(),
                    toAccount,
                    amount,
                    message.isEmpty() ? "Chuyển khoản" : message
            );

            if (success) {
                String transferMsg = String.format(
                        "✓ Chuyển khoản thành công:\n" +
                                "   • Người nhận: %s (%s)\n" +
                                "   • Số tiền: %s VND\n" +
                                "   • Nội dung: %s",
                        recipientAccount.getAccountHolder(),
                        toAccount,
                        formatCurrency(amount),
                        message.isEmpty() ? "Chuyển khoản" : message
                );

                showSuccess(transferMsg);
                refreshAccount();
                transferToAccountField.clear();
                transferAmountField.clear();
                transferMessageField.clear();

                // Add transaction notification
                addNotification(String.format(
                        "✓ Chuyển khoản: -%s VND → %s (%s)",
                        formatCurrency(amount),
                        recipientAccount.getAccountHolder(),
                        toAccount
                ));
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
                // Check if balance changed
                double oldBalance = currentAccount.getBalance();
                double newBalance = updated.getBalance();

                currentAccount = updated;
                updateAccountInfo();

                // Highlight balance change
                if (newBalance != oldBalance) {
                    highlightBalanceChange();
                }
            }
        } catch (Exception e) {
            addNotification("✗ Lỗi làm mới: " + e.getMessage());
        }
    }

    private void highlightBalanceChange() {
        // Add a visual effect to highlight balance change
        FadeTransition ft = new FadeTransition(Duration.millis(300), balanceLabel);
        ft.setFromValue(0.3);
        ft.setToValue(1.0);
        ft.setCycleCount(2);
        ft.play();
    }

    private void updateAccountInfo() {
        if (currentAccount == null) return;

        welcomeLabel.setText("Xin chào, " + currentAccount.getAccountHolder());
        accountNumberLabel.setText("TK: " + currentAccount.getAccountNumber());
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
        });
    }

    private void showError(String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("❌ Lỗi");
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    private void showSuccess(String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("✅ Thành công");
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