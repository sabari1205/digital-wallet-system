package com.digitalwallet.app;

import com.digitalwallet.exception.WalletException;
import com.digitalwallet.model.Transaction;
import com.digitalwallet.model.User;
import com.digitalwallet.repository.FileDataRepository;
import com.digitalwallet.service.WalletService;
import com.digitalwallet.util.InputValidator;

import java.util.List;
import java.util.Scanner;

/**
 * Main application class providing a menu-driven console user interface.
 * Handles menu navigation, inputs, and invokes service methods.
 */
public class Main {
    private static WalletService walletService;
    private static Scanner scanner;
    private static User loggedInUser = null;

    public static void main(String[] args) {
        // Initialize Data Repository (File-based persistence) and Service
        FileDataRepository repository = new FileDataRepository();
        walletService = new WalletService(repository);
        scanner = new Scanner(System.in);

        printHeader();

        boolean running = true;
        while (running) {
            if (loggedInUser == null) {
                running = showGuestMenu();
            } else {
                running = showUserMenu();
            }
        }

        System.out.println("\n==================================================");
        System.out.println("   Thank you for using Digital Wallet System!     ");
        System.out.println("==================================================");
        scanner.close();
    }

    private static void printHeader() {
        System.out.println("==================================================");
        System.out.println("          DIGITAL WALLET SYSTEM (CORE JAVA)       ");
        System.out.println("==================================================");
    }

    private static boolean showGuestMenu() {
        System.out.println("\n--- MAIN MENU ---");
        System.out.println("1. Register New User");
        System.out.println("2. User Login");
        System.out.println("3. Exit Application");
        System.out.print("Select an option (1-3): ");

        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1":
                handleRegistration();
                break;
            case "2":
                handleLogin();
                break;
            case "3":
                return false;
            default:
                System.out.println("❌ Invalid option. Please enter 1, 2, or 3.");
        }
        return true;
    }

    private static boolean showUserMenu() {
        System.out.println("\n==================================================");
        System.out.printf(" WELCOME, %s (Balance: $%.2f)\n", loggedInUser.getFullName().toUpperCase(), loggedInUser.getBalance());
        System.out.println("==================================================");
        System.out.println("1. Check Balance");
        System.out.println("2. Add Money (Deposit)");
        System.out.println("3. Withdraw Money");
        System.out.println("4. Transfer Money");
        System.out.println("5. View Transaction History");
        System.out.println("6. Logout");
        System.out.print("Select an option (1-6): ");

        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1":
                handleCheckBalance();
                break;
            case "2":
                handleAddMoney();
                break;
            case "3":
                handleWithdrawMoney();
                break;
            case "4":
                handleTransferMoney();
                break;
            case "5":
                handleViewTransactionHistory();
                break;
            case "6":
                handleLogout();
                break;
            default:
                System.out.println("❌ Invalid option. Please select between 1 and 6.");
        }
        return true;
    }

    private static void handleRegistration() {
        System.out.println("\n--- USER REGISTRATION ---");
        System.out.print("Enter Username (3-20 alphanumeric characters): ");
        String username = scanner.nextLine().trim();

        System.out.print("Enter Password (min 4 characters): ");
        String password = scanner.nextLine().trim();

        System.out.print("Enter Full Name: ");
        String fullName = scanner.nextLine().trim();

        System.out.print("Enter Email Address: ");
        String email = scanner.nextLine().trim();

        System.out.print("Enter Phone Number: ");
        String phone = scanner.nextLine().trim();

        System.out.print("Enter Initial Deposit Amount ($): ");
        String balanceStr = scanner.nextLine().trim();

        try {
            double initialBalance = 0.0;
            if (!balanceStr.isEmpty()) {
                initialBalance = InputValidator.parseAmount(balanceStr);
            }
            User newUser = walletService.registerUser(username, password, fullName, email, phone, initialBalance);
            System.out.println("✅ Registration Successful! Account created with User ID: " + newUser.getUserId());
            System.out.println("You can now log in with your credentials.");
        } catch (WalletException e) {
            System.out.println("❌ Registration Failed: " + e.getMessage());
        }
    }

    private static void handleLogin() {
        System.out.println("\n--- USER LOGIN ---");
        System.out.print("Enter Username: ");
        String username = scanner.nextLine().trim();

        System.out.print("Enter Password: ");
        String password = scanner.nextLine().trim();

        try {
            loggedInUser = walletService.authenticateUser(username, password);
            System.out.printf("✅ Login Successful! Welcome back, %s.\n", loggedInUser.getFullName());
        } catch (WalletException e) {
            System.out.println("❌ Login Failed: " + e.getMessage());
        }
    }

    private static void handleCheckBalance() {
        try {
            double currentBalance = walletService.getBalance(loggedInUser.getUsername());
            // Sync current balance in session model
            loggedInUser = walletService.authenticateUser(loggedInUser.getUsername(), loggedInUser.getPassword());
            System.out.println("\n--------------------------------------------------");
            System.out.printf("  ACCOUNT BALANCE: $%.2f\n", currentBalance);
            System.out.println("--------------------------------------------------");
        } catch (WalletException e) {
            System.out.println("❌ Error fetching balance: " + e.getMessage());
        }
    }

    private static void handleAddMoney() {
        System.out.println("\n--- ADD MONEY (DEPOSIT) ---");
        System.out.print("Enter amount to deposit ($): ");
        String amountInput = scanner.nextLine().trim();

        System.out.print("Enter payment source (e.g. Bank Account, Debit Card, UPI): ");
        String source = scanner.nextLine().trim();
        if (source.isEmpty()) source = "Bank Deposit";

        try {
            double amount = InputValidator.parseAmount(amountInput);
            walletService.addMoney(loggedInUser.getUsername(), amount, source);
            refreshUserSession();
            System.out.printf("✅ Successfully added $%.2f to your wallet! New Balance: $%.2f\n", amount, loggedInUser.getBalance());
        } catch (WalletException e) {
            System.out.println("❌ Deposit Failed: " + e.getMessage());
        }
    }

    private static void handleWithdrawMoney() {
        System.out.println("\n--- WITHDRAW MONEY ---");
        System.out.print("Enter amount to withdraw ($): ");
        String amountInput = scanner.nextLine().trim();

        System.out.print("Enter withdrawal target (e.g. Bank Account, ATM): ");
        String method = scanner.nextLine().trim();
        if (method.isEmpty()) method = "Bank Transfer";

        try {
            double amount = InputValidator.parseAmount(amountInput);
            walletService.withdrawMoney(loggedInUser.getUsername(), amount, method);
            refreshUserSession();
            System.out.printf("✅ Successfully withdrew $%.2f from your wallet! Remaining Balance: $%.2f\n", amount, loggedInUser.getBalance());
        } catch (WalletException e) {
            System.out.println("❌ Withdrawal Failed: " + e.getMessage());
        }
    }

    private static void handleTransferMoney() {
        System.out.println("\n--- TRANSFER MONEY (P2P) ---");
        System.out.print("Enter recipient's username: ");
        String recipient = scanner.nextLine().trim();

        System.out.print("Enter transfer amount ($): ");
        String amountInput = scanner.nextLine().trim();

        System.out.print("Enter note/memo (optional): ");
        String note = scanner.nextLine().trim();

        try {
            double amount = InputValidator.parseAmount(amountInput);
            walletService.transferMoney(loggedInUser.getUsername(), recipient, amount, note);
            refreshUserSession();
            System.out.printf("✅ Successfully transferred $%.2f to '%s'! New Balance: $%.2f\n", amount, recipient, loggedInUser.getBalance());
        } catch (WalletException e) {
            System.out.println("❌ Transfer Failed: " + e.getMessage());
        }
    }

    private static void handleViewTransactionHistory() {
        System.out.println("\n--- TRANSACTION HISTORY ---");
        try {
            List<Transaction> transactions = walletService.getTransactionHistory(loggedInUser.getUsername());
            if (transactions.isEmpty()) {
                System.out.println("ℹ️ No transactions recorded yet.");
                return;
            }

            System.out.println("--------------------------------------------------------------------------------------------------");
            System.out.printf("%-18s | %-10s | %-10s | %-10s | %-30s\n", "Date & Time", "Type", "Amount", "Status", "Details");
            System.out.println("--------------------------------------------------------------------------------------------------");

            for (Transaction t : transactions) {
                // Polymorphic method call
                System.out.printf("%-18s | %-10s | $%-9.2f | %-10s | %s\n",
                        t.getFormattedTimestamp(),
                        t.getTransactionType(),
                        t.getAmount(),
                        t.getStatus(),
                        t.getDescription());
            }
            System.out.println("--------------------------------------------------------------------------------------------------");
        } catch (WalletException e) {
            System.out.println("❌ Error retrieving transactions: " + e.getMessage());
        }
    }

    private static void handleLogout() {
        System.out.printf("👋 User '%s' logged out successfully.\n", loggedInUser.getUsername());
        loggedInUser = null;
    }

    private static void refreshUserSession() {
        try {
            loggedInUser = walletService.authenticateUser(loggedInUser.getUsername(), loggedInUser.getPassword());
        } catch (Exception ignored) {}
    }
}
