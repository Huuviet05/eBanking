package com.vku.ebanking.common;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * Callback interface for clients to receive notifications
 */
public interface ClientCallback extends Remote {
    /**
     * Notify client about a transfer received
     * @param fromAccount sender's account number
     * @param amount transfer amount
     * @param message transfer message
     * @throws RemoteException
     */
    void notifyTransferReceived(String fromAccount, double amount, String message) throws RemoteException;
    
    /**
     * Get the account number of this callback client
     * @return account number
     * @throws RemoteException
     */
    String getAccountNumber() throws RemoteException;
}
