package com.vku.ebanking.client;

import com.vku.ebanking.common.ClientCallback;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * Implementation of ClientCallback for receiving notifications
 */
public class ClientCallbackImpl extends UnicastRemoteObject implements ClientCallback {
    private String accountNumber;
    private Consumer<String> notificationHandler;
    private NumberFormat currencyFormatter;

    public ClientCallbackImpl(String accountNumber, Consumer<String> notificationHandler) throws RemoteException {
        super();
        this.accountNumber = accountNumber;
        this.notificationHandler = notificationHandler;
        this.currencyFormatter = NumberFormat.getInstance(new Locale("vi", "VN"));
        this.currencyFormatter.setGroupingUsed(true);
    }

    @Override
    public void notifyTransferReceived(String fromAccount, double amount, String message) throws RemoteException {
        String formattedAmount = currencyFormatter.format(amount);

        String notification = String.format(
                "🎉 NHẬN TIỀN\n" +
                        "   • Từ tài khoản: %s\n" +
                        "   • Số tiền: +%s VND\n" +
                        "   • Nội dung: %s",
                fromAccount,
                formattedAmount,
                message != null && !message.isEmpty() ? message : "Không có"
        );

        if (notificationHandler != null) {
            notificationHandler.accept(notification);
        }
    }

    @Override
    public String getAccountNumber() throws RemoteException {
        return accountNumber;
    }
}