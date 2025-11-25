package com.vku.ebanking.server;

import com.vku.ebanking.common.BankService;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * RMI Server for eBanking system
 */
public class BankServer {
    private static final int RMI_PORT = 1099;
    private static final String SERVICE_NAME = "BankService";
    
    public static void main(String[] args) {
        try {
            System.out.println("═══════════════════════════════════════════");
            System.out.println("    eBanking RMI Server");
            System.out.println("═══════════════════════════════════════════");
            
            // Create and export the BankService implem entation
            BankService bankService = new BankServiceImpl();
            
            // Create RMI registry
            try {
                Registry registry = LocateRegistry.createRegistry(RMI_PORT);
                System.out.println("✓ RMI Registry created on port " + RMI_PORT);
            } catch (Exception e) {
                System.out.println("✓ RMI Registry already running on port " + RMI_PORT);
            }
            
            // Get registry and bind the service
            Registry registry = LocateRegistry.getRegistry(RMI_PORT);
            registry.rebind(SERVICE_NAME, bankService);
            
            System.out.println("✓ BankService bound to registry");
            System.out.println("═══════════════════════════════════════════");
            System.out.println("  Server is ready and listening...");
            System.out.println("  Service Name: " + SERVICE_NAME);
            System.out.println("  RMI Port: " + RMI_PORT);
            System.out.println("═══════════════════════════════════════════\n");
            
            // Keep server running
            Thread.currentThread().join();
            
        } catch (Exception e) {
            System.err.println("Server error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
