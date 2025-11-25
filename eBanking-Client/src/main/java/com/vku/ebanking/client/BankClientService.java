package com.vku.ebanking.client;

import com.vku.ebanking.common.Account;
import com.vku.ebanking.common.BankService;
import com.vku.ebanking.common.ClientCallback;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.function.Consumer;

/**
 * Service class to handle RMI communication
 */
public class BankClientService {
    private static final String RMI_HOST = "localhost";
    private static final int RMI_PORT = 1099;
    private static final String SERVICE_NAME = "BankService";
    
    private BankService bankService;
    private ClientCallback clientCallback;
    private String currentAccountNumber;
    
    /**
     * Connect to the RMI server
     * @throws RemoteException
     * @throws NotBoundException
     */
    public void connect() throws RemoteException, NotBoundException {
        Registry registry = LocateRegistry.getRegistry(RMI_HOST, RMI_PORT);
        bankService = (BankService) registry.lookup(SERVICE_NAME);
    }
    
    /**
     * Login to account
     * @param username username
     * @param password password
     * @return Account object if successful, null otherwise
     * @throws RemoteException
     */
    public Account login(String username, String password) throws RemoteException {
        return bankService.login(username, password);
    }
    
    /**
     * Register new account
     * @param accountHolder full name
     * @param username username
     * @param password password
     * @param email email
     * @param phoneNumber phone number
     * @return Account object if successful, null otherwise
     * @throws RemoteException
     */
    public Account register(String accountHolder, String username, String password, 
                           String email, String phoneNumber) throws RemoteException {
        return bankService.register(accountHolder, username, password, email, phoneNumber);
    }
    
    /**
     * Reset password
     * @param username username
     * @param email email for verification
     * @param newPassword new password
     * @return true if successful
     * @throws RemoteException
     */
    public boolean resetPassword(String username, String email, String newPassword) throws RemoteException {
        return bankService.resetPassword(username, email, newPassword);
    }
    
    /**
     * Register callback for the current account
     * @param accountNumber account number
     * @param notificationHandler handler for notifications
     * @throws RemoteException
     */
    public void registerCallback(String accountNumber, Consumer<String> notificationHandler) throws RemoteException {
        this.currentAccountNumber = accountNumber;
        this.clientCallback = new ClientCallbackImpl(accountNumber, notificationHandler);
        bankService.registerCallback(clientCallback);
    }
    
    /**
     * Unregister callback
     * @throws RemoteException
     */
    public void unregisterCallback() throws RemoteException {
        if (currentAccountNumber != null && bankService != null) {
            bankService.unregisterCallback(currentAccountNumber);
        }
    }
    
    /**
     * Get account information
     * @param accountNumber account number
     * @return Account object or null
     * @throws RemoteException
     */
    public Account getAccount(String accountNumber) throws RemoteException {
        return bankService.getAccount(accountNumber);
    }
    
    /**
     * Deposit money
     * @param accountNumber account number
     * @param amount amount to deposit
     * @return true if successful
     * @throws RemoteException
     */
    public boolean deposit(String accountNumber, double amount) throws RemoteException {
        return bankService.deposit(accountNumber, amount);
    }
    
    /**
     * Withdraw money
     * @param accountNumber account number
     * @param amount amount to withdraw
     * @return true if successful
     * @throws RemoteException
     */
    public boolean withdraw(String accountNumber, double amount) throws RemoteException {
        return bankService.withdraw(accountNumber, amount);
    }
    
    /**
     * Transfer money
     * @param fromAccount source account
     * @param toAccount destination account
     * @param amount amount to transfer
     * @param message transfer message
     * @return true if successful
     * @throws RemoteException
     */
    public boolean transfer(String fromAccount, String toAccount, double amount, String message) throws RemoteException {
        return bankService.transfer(fromAccount, toAccount, amount, message);
    }
}
