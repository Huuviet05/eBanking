package com.vku.ebanking.common;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * RMI interface for Banking operations
 */
public interface BankService extends Remote {
    /**
     * Login to account
     * @param username username
     * @param password password
     * @return Account object if login successful, null otherwise
     * @throws RemoteException
     */
    Account login(String username, String password) throws RemoteException;
    
    /**
     * Register new account
     * @param accountHolder full name
     * @param username username
     * @param password password
     * @param email email
     * @param phoneNumber phone number
     * @return Account object if registration successful, null otherwise
     * @throws RemoteException
     */
    Account register(String accountHolder, String username, String password, String email, String phoneNumber) throws RemoteException;
    
    /**
     * Reset password - verify username and email, then set new password
     * @param username username
     * @param email email for verification
     * @param newPassword new password
     * @return true if successful, false if username/email not match
     * @throws RemoteException
     */
    boolean resetPassword(String username, String email, String newPassword) throws RemoteException;
    
    /**
     * Get account information by account number
     * @param accountNumber account number to query
     * @return Account object or null if not found
     * @throws RemoteException
     */
    Account getAccount(String accountNumber) throws RemoteException;
    
    /**
     * Deposit money to an account
     * @param accountNumber target account
     * @param amount amount to deposit
     * @return true if successful
     * @throws RemoteException
     */
    boolean deposit(String accountNumber, double amount) throws RemoteException;
    
    /**
     * Withdraw money from an account
     * @param accountNumber source account
     * @param amount amount to withdraw
     * @return true if successful
     * @throws RemoteException
     */
    boolean withdraw(String accountNumber, double amount) throws RemoteException;
    
    /**
     * Transfer money between accounts
     * @param fromAccount source account
     * @param toAccount destination account
     * @param amount amount to transfer
     * @param message transfer message
     * @return true if successful
     * @throws RemoteException
     */
    boolean transfer(String fromAccount, String toAccount, double amount, String message) throws RemoteException;
    
    /**
     * Register a client callback for notifications
     * @param callback client callback interface
     * @throws RemoteException
     */
    void registerCallback(ClientCallback callback) throws RemoteException;
    
    /**
     * Unregister a client callback
     * @param accountNumber account number to unregister
     * @throws RemoteException
     */
    void unregisterCallback(String accountNumber) throws RemoteException;
}
