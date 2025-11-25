package com.vku.ebanking.client;

import com.vku.ebanking.common.ClientCallback;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.function.Consumer;

/**
 * Implementation of ClientCallback for receiving notifications
 */
public class ClientCallbackImpl extends UnicastRemoteObject implements ClientCallback {
    private String accountNumber;
    private Consumer<String> notificationHandler;
    
    public ClientCallbackImpl(String accountNumber, Consumer<String> notificationHandler) throws RemoteException {
        super();
        this.accountNumber = accountNumber;
        this.notificationHandler = notificationHandler;
    }
    
    @Override
    public void notifyTransferReceived(String fromAccount, double amount, String message) throws RemoteException {
        String notification = String.format(
            "🎉 Bạn đã nhận được %,.0f VND từ tài khoản %s\nNội dung: %s",
            amount, fromAccount, message != null ? message : "Không có"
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
