package com.digitalwallet.service;

import com.digitalwallet.exception.*;
import com.digitalwallet.model.*;
import com.digitalwallet.repository.DataRepository;
import com.digitalwallet.util.InputValidator;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Service class handling core business logic for Digital Wallet operations.
 * Coordinates domain models, persistence repository, and transaction processing.
 */
public class WalletService {
    private final DataRepository repository;

    public WalletService(DataRepository repository) {
        this.repository = repository;
    }

    /**
     * Registers a new user account.
     */
    public User registerUser(String username, String password, String fullName, String email, String phoneNumber, double initialBalance) throws WalletException {
        if (!InputValidator.isValidUsername(username)) {
            throw new WalletException("Invalid username! Must be 3-20 alphanumeric characters or underscores.");
        }
        if (!InputValidator.isValidPassword(password)) {
            throw new WalletException("Password must be at least 4 characters long.");
        }
        if (initialBalance < 0) {
            throw new InvalidAmountException("Initial balance cannot be negative.");
        }

        try {
            if (repository.findUserByUsername(username).isPresent()) {
                throw new UserAlreadyExistsException("Username '" + username + "' is already registered. Please choose another.");
            }

            String userId = "USR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            User newUser = new User(userId, username, password, fullName, email, phoneNumber, initialBalance);
            repository.saveUser(newUser);

            if (initialBalance > 0) {
                Transaction initialDeposit = new DepositTransaction(
                        generateTxId(), username, initialBalance, LocalDateTime.now(), "SUCCESS", "Initial Account Balance", "REGISTRATION_BONUS"
                );
                repository.saveTransaction(initialDeposit);
            }

            return newUser;
        } catch (WalletException e) {
            throw e;
        } catch (Exception e) {
            throw new WalletException("Failed to complete user registration: " + e.getMessage(), e);
        }
    }

    /**
     * Authenticates user login credentials.
     */
    public User authenticateUser(String username, String password) throws WalletException {
        try {
            User user = repository.findUserByUsername(username)
                    .orElseThrow(() -> new AuthenticationException("Invalid username or password."));

            if (!user.getPassword().equals(password)) {
                throw new AuthenticationException("Invalid username or password.");
            }

            return user;
        } catch (WalletException e) {
            throw e;
        } catch (Exception e) {
            throw new WalletException("Authentication error: " + e.getMessage(), e);
        }
    }

    /**
     * Adds funds (deposit) to user's wallet.
     */
    public void addMoney(String username, double amount, String paymentSource) throws WalletException {
        try {
            User user = repository.findUserByUsername(username)
                    .orElseThrow(() -> new UserNotFoundException("User '" + username + "' not found."));

            user.credit(amount);
            repository.updateUser(user);

            Transaction depositTx = new DepositTransaction(
                    generateTxId(), username, amount, LocalDateTime.now(), "SUCCESS", "Added money to wallet", paymentSource
            );
            repository.saveTransaction(depositTx);
        } catch (WalletException e) {
            throw e;
        } catch (Exception e) {
            throw new WalletException("Failed to add money: " + e.getMessage(), e);
        }
    }

    /**
     * Withdraws funds from user's wallet.
     */
    public void withdrawMoney(String username, double amount, String withdrawalMethod) throws WalletException {
        try {
            User user = repository.findUserByUsername(username)
                    .orElseThrow(() -> new UserNotFoundException("User '" + username + "' not found."));

            user.debit(amount);
            repository.updateUser(user);

            Transaction withdrawTx = new WithdrawalTransaction(
                    generateTxId(), username, amount, LocalDateTime.now(), "SUCCESS", "Withdrawal from wallet", withdrawalMethod
            );
            repository.saveTransaction(withdrawTx);
        } catch (WalletException e) {
            throw e;
        } catch (Exception e) {
            throw new WalletException("Failed to withdraw money: " + e.getMessage(), e);
        }
    }

    /**
     * Executes atomic P2P money transfer between two wallet accounts.
     */
    public void transferMoney(String senderUsername, String recipientUsername, double amount, String note) throws WalletException {
        if (senderUsername.equalsIgnoreCase(recipientUsername)) {
            throw new WalletException("Cannot transfer money to yourself.");
        }

        try {
            User sender = repository.findUserByUsername(senderUsername)
                    .orElseThrow(() -> new UserNotFoundException("Sender user not found."));
            User recipient = repository.findUserByUsername(recipientUsername)
                    .orElseThrow(() -> new UserNotFoundException("Recipient user '" + recipientUsername + "' does not exist."));

            // Debit sender and credit recipient
            sender.debit(amount);
            recipient.credit(amount);

            repository.updateUser(sender);
            repository.updateUser(recipient);

            String description = (note != null && !note.trim().isEmpty()) ? note.trim() : "P2P Transfer";
            Transaction transferTx = new TransferTransaction(
                    generateTxId(), senderUsername, recipientUsername, amount, LocalDateTime.now(), "SUCCESS", description
            );
            repository.saveTransaction(transferTx);
        } catch (WalletException e) {
            throw e;
        } catch (Exception e) {
            throw new WalletException("Transfer failed: " + e.getMessage(), e);
        }
    }

    /**
     * Fetches current account balance.
     */
    public double getBalance(String username) throws WalletException {
        try {
            User user = repository.findUserByUsername(username)
                    .orElseThrow(() -> new UserNotFoundException("User '" + username + "' not found."));
            return user.getBalance();
        } catch (WalletException e) {
            throw e;
        } catch (Exception e) {
            throw new WalletException("Failed to retrieve balance: " + e.getMessage(), e);
        }
    }

    /**
     * Retrieves transaction log for user.
     */
    public List<Transaction> getTransactionHistory(String username) throws WalletException {
        try {
            return repository.getTransactionsForUser(username);
        } catch (Exception e) {
            throw new WalletException("Failed to load transaction history: " + e.getMessage(), e);
        }
    }

    private String generateTxId() {
        return "TXN-" + System.currentTimeMillis() + "-" + (int)(Math.random() * 1000);
    }
}
