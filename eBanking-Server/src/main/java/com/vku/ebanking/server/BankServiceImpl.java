package com.vku.ebanking.server;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.vku.ebanking.common.Account;
import com.vku.ebanking.common.BankService;
import com.vku.ebanking.common.ClientCallback;

import java.io.*;
import java.lang.reflect.Type;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Implementation of BankService using RMI
 */
public class BankServiceImpl extends UnicastRemoteObject implements BankService {
    private static final String ACCOUNTS_FILE = "accounts.json";
    private Map<String, Account> accounts; // accountNumber -> Account
    private Map<String, String> usernameToAccountNumber; // username -> accountNumber
    private Map<String, ClientCallback> callbacks;
    private Gson gson;
    private int accountCounter = 10000;

    public BankServiceImpl() throws RemoteException {
        super();
        this.accounts = new ConcurrentHashMap<>();
        this.usernameToAccountNumber = new ConcurrentHashMap<>();
        this.callbacks = new ConcurrentHashMap<>();
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        loadAccounts();
    }

    /**
     * Load accounts from JSON file
     */
    private void loadAccounts() {
        File file = new File(ACCOUNTS_FILE);
        if (!file.exists()) {
            // Create initial demo accounts
            createDemoAccounts();
            saveAccounts();
            return;
        }

        try (Reader reader = new FileReader(file)) {
            Type type = new TypeToken<Map<String, Account>>(){}.getType();
            Map<String, Account> loadedAccounts = gson.fromJson(reader, type);
            if (loadedAccounts != null) {
                accounts.putAll(loadedAccounts);
                // Build username index
                for (Account account : loadedAccounts.values()) {
                    if (account.getUsername() != null) {
                        usernameToAccountNumber.put(account.getUsername(), account.getAccountNumber());
                    }
                    // Update account counter
                    try {
                        int accNum = Integer.parseInt(account.getAccountNumber());
                        if (accNum >= accountCounter) {
                            accountCounter = accNum + 1;
                        }
                    } catch (NumberFormatException e) {
                        // Ignore
                    }
                }
            }
            System.out.println("✓ Loaded " + accounts.size() + " accounts from file");
        } catch (IOException e) {
            System.err.println("Error loading accounts: " + e.getMessage());
            createDemoAccounts();
        }
    }

    /**
     * Save accounts to JSON file
     */
    private synchronized void saveAccounts() {
        try (Writer writer = new FileWriter(ACCOUNTS_FILE)) {
            gson.toJson(accounts, writer);
        } catch (IOException e) {
            System.err.println("Error saving accounts: " + e.getMessage());
        }
    }

    /**
     * Create demo accounts for testing
     */
    private void createDemoAccounts() {
        String date = java.time.LocalDate.now().toString();

        Account acc1 = new Account("10001", "Nguyen Van A", "nguyenvana", "123456", "nguyenvana@gmail.com", 5000000, "0901234567", date);
        Account acc2 = new Account("10002", "Tran Thi B", "tranthib", "123456", "tranthib@gmail.com", 10000000, "0912345678", date);
        Account acc3 = new Account("10003", "Le Van C", "levanc", "123456", "levanc@gmail.com", 7500000, "0923456789", date);

        accounts.put("10001", acc1);
        accounts.put("10002", acc2);
        accounts.put("10003", acc3);

        usernameToAccountNumber.put("nguyenvana", "10001");
        usernameToAccountNumber.put("tranthib", "10002");
        usernameToAccountNumber.put("levanc", "10003");

        accountCounter = 10004;
        System.out.println("✓ Created " + accounts.size() + " demo accounts");
    }

    @Override
    public Account login(String username, String password) throws RemoteException {
        String accountNumber = usernameToAccountNumber.get(username);
        if (accountNumber == null) {
            System.out.println("✗ Login failed - Username not found: " + username);
            return null;
        }

        Account account = accounts.get(accountNumber);
        if (account != null && account.getPassword().equals(password)) {
            System.out.println("✓ Login successful: " + username + " (" + account.getAccountHolder() + ")");
            return account;
        }

        System.out.println("✗ Login failed - Invalid password for: " + username);
        return null;
    }

    @Override
    public synchronized Account register(String accountHolder, String username, String password,
                                         String email, String phoneNumber) throws RemoteException {
        // Check if username already exists
        if (usernameToAccountNumber.containsKey(username)) {
            System.out.println("✗ Registration failed - Username already exists: " + username);
            return null;
        }

        // Generate new account number
        String accountNumber = String.valueOf(accountCounter++);
        String createdDate = java.time.LocalDate.now().toString();

        // Create new account with initial balance of 50,000 VND
        Account newAccount = new Account(accountNumber, accountHolder, username, password,
                email, 50000, phoneNumber, createdDate);

        accounts.put(accountNumber, newAccount);
        usernameToAccountNumber.put(username, accountNumber);
        saveAccounts();

        System.out.println("✓ Registration successful: " + username + " - Account: " + accountNumber);
        return newAccount;
    }

    @Override
    public synchronized boolean resetPassword(String username, String email, String newPassword) throws RemoteException {
        String accountNumber = usernameToAccountNumber.get(username);
        if (accountNumber == null) {
            System.out.println("✗ Reset password failed - Username not found: " + username);
            return false;
        }

        Account account = accounts.get(accountNumber);
        if (account == null) {
            System.out.println("✗ Reset password failed - Account not found: " + accountNumber);
            return false;
        }

        // Verify email
        if (!account.getEmail().equalsIgnoreCase(email)) {
            System.out.println("✗ Reset password failed - Email not match for: " + username);
            return false;
        }

        // Update password
        account.setPassword(newPassword);
        saveAccounts();

        System.out.println("✓ Password reset successful for: " + username);
        return true;
    }

    @Override
    public Account getAccount(String accountNumber) throws RemoteException {
        Account account = accounts.get(accountNumber);
        if (account != null) {
            System.out.println("✓ Query account: " + accountNumber + " - Balance: " + account.getBalance());
        } else {
            System.out.println("✗ Account not found: " + accountNumber);
        }
        return account;
    }

    @Override
    public synchronized boolean deposit(String accountNumber, double amount) throws RemoteException {
        if (amount <= 0) {
            System.out.println("✗ Invalid deposit amount: " + amount);
            return false;
        }

        Account account = accounts.get(accountNumber);
        if (account == null) {
            System.out.println("✗ Deposit failed - Account not found: " + accountNumber);
            return false;
        }

        double oldBalance = account.getBalance();
        account.setBalance(oldBalance + amount);
        saveAccounts();

        System.out.println(String.format("✓ Deposit: %s - Amount: %.0f - Balance: %.0f → %.0f",
                accountNumber, amount, oldBalance, account.getBalance()));

        return true;
    }

    @Override
    public synchronized boolean withdraw(String accountNumber, double amount) throws RemoteException {
        if (amount <= 0) {
            System.out.println("✗ Invalid withdraw amount: " + amount);
            return false;
        }

        Account account = accounts.get(accountNumber);
        if (account == null) {
            System.out.println("✗ Withdraw failed - Account not found: " + accountNumber);
            return false;
        }

        if (account.getBalance() < amount) {
            System.out.println("✗ Withdraw failed - Insufficient balance: " + accountNumber);
            return false;
        }

        double oldBalance = account.getBalance();
        account.setBalance(oldBalance - amount);
        saveAccounts();

        System.out.println(String.format("✓ Withdraw: %s - Amount: %.0f - Balance: %.0f → %.0f",
                accountNumber, amount, oldBalance, account.getBalance()));

        return true;
    }

    @Override
    public synchronized boolean transfer(String fromAccount, String toAccount, double amount, String message) throws RemoteException {
        if (amount <= 0) {
            System.out.println("✗ Invalid transfer amount: " + amount);
            return false;
        }

        if (fromAccount.equals(toAccount)) {
            System.out.println("✗ Cannot transfer to same account");
            return false;
        }

        Account from = accounts.get(fromAccount);
        Account to = accounts.get(toAccount);

        if (from == null || to == null) {
            System.out.println("✗ Transfer failed - Account not found");
            return false;
        }

        if (from.getBalance() < amount) {
            System.out.println("✗ Transfer failed - Insufficient balance");
            return false;
        }

        // Perform transfer
        double fromOldBalance = from.getBalance();
        double toOldBalance = to.getBalance();

        from.setBalance(fromOldBalance - amount);
        to.setBalance(toOldBalance + amount);
        saveAccounts();

        System.out.println(String.format(
                "✓ Transfer: %s → %s - Amount: %.0f\n" +
                        "  From: %s (%.0f → %.0f)\n" +
                        "  To: %s (%.0f → %.0f)\n" +
                        "  Message: %s",
                fromAccount, toAccount, amount,
                from.getAccountHolder(), fromOldBalance, from.getBalance(),
                to.getAccountHolder(), toOldBalance, to.getBalance(),
                message
        ));

        // Notify recipient via callback
        ClientCallback callback = callbacks.get(toAccount);
        if (callback != null) {
            try {
                // Send notification with sender's name
                String notificationMessage = String.format("%s (%s)",
                        from.getAccountHolder(), fromAccount);
                callback.notifyTransferReceived(notificationMessage, amount, message);
                System.out.println("✓ Callback notification sent to: " + toAccount);
            } catch (RemoteException e) {
                System.out.println("✗ Failed to send callback notification: " + e.getMessage());
                callbacks.remove(toAccount);
            }
        } else {
            System.out.println("ℹ No active callback for recipient: " + toAccount);
        }

        return true;
    }

    @Override
    public void registerCallback(ClientCallback callback) throws RemoteException {
        String accountNumber = callback.getAccountNumber();
        callbacks.put(accountNumber, callback);
        System.out.println("✓ Registered callback for account: " + accountNumber +
                " (Total active: " + callbacks.size() + ")");
    }

    @Override
    public void unregisterCallback(String accountNumber) throws RemoteException {
        callbacks.remove(accountNumber);
        System.out.println("✓ Unregistered callback for account: " + accountNumber +
                " (Total active: " + callbacks.size() + ")");
    }
}