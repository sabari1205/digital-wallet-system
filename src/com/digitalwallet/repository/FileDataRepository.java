package com.digitalwallet.repository;

import com.digitalwallet.model.*;

import java.io.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * File-based implementation of DataRepository.
 * Handles reading and writing data to local text files ('data/users.txt' and 'data/transactions.txt').
 * Demonstrates File Handling and Runtime Polymorphic Reconstruction.
 */
public class FileDataRepository implements DataRepository {
    private final String usersFilePath;
    private final String transactionsFilePath;

    public FileDataRepository() {
        this("data/users.txt", "data/transactions.txt");
    }

    public FileDataRepository(String usersFilePath, String transactionsFilePath) {
        this.usersFilePath = usersFilePath;
        this.transactionsFilePath = transactionsFilePath;
        ensureDataDirectoryAndFilesExist();
    }

    private void ensureDataDirectoryAndFilesExist() {
        try {
            File usersFile = new File(usersFilePath);
            File transactionsFile = new File(transactionsFilePath);

            File parentDir = usersFile.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs();
            }

            if (!usersFile.exists()) {
                usersFile.createNewFile();
            }
            if (!transactionsFile.exists()) {
                transactionsFile.createNewFile();
            }
        } catch (IOException e) {
            System.err.println("Warning: Could not initialize data storage files: " + e.getMessage());
        }
    }

    @Override
    public synchronized void saveUser(User user) throws IOException {
        List<User> users = getAllUsers();
        users.add(user);
        writeAllUsers(users);
    }

    @Override
    public synchronized Optional<User> findUserByUsername(String username) throws IOException {
        if (username == null) return Optional.empty();
        return getAllUsers().stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(username.trim()))
                .findFirst();
    }

    @Override
    public synchronized List<User> getAllUsers() throws IOException {
        List<User> users = new ArrayList<>();
        File file = new File(usersFilePath);
        if (!file.exists()) return users;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                User user = User.fromCsv(line);
                if (user != null) {
                    users.add(user);
                }
            }
        }
        return users;
    }

    @Override
    public synchronized void updateUser(User user) throws IOException {
        List<User> users = getAllUsers();
        boolean updated = false;
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getUsername().equalsIgnoreCase(user.getUsername())) {
                users.set(i, user);
                updated = true;
                break;
            }
        }
        if (!updated) {
            users.add(user);
        }
        writeAllUsers(users);
    }

    private void writeAllUsers(List<User> users) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(usersFilePath, false))) {
            for (User u : users) {
                writer.write(u.toCsv());
                writer.newLine();
            }
        }
    }

    @Override
    public synchronized void saveTransaction(Transaction transaction) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(transactionsFilePath, true))) {
            writer.write(transaction.toCsv());
            writer.newLine();
        }
    }

    @Override
    public synchronized List<Transaction> getTransactionsForUser(String username) throws IOException {
        List<Transaction> all = getAllTransactions();
        List<Transaction> userTxns = new ArrayList<>();
        for (Transaction t : all) {
            if (t.getUsername().equalsIgnoreCase(username)) {
                userTxns.add(t);
            } else if (t instanceof TransferTransaction) {
                TransferTransaction tt = (TransferTransaction) t;
                if (tt.getRecipientUsername().equalsIgnoreCase(username)) {
                    userTxns.add(tt);
                }
            }
        }
        return userTxns;
    }

    @Override
    public synchronized List<Transaction> getAllTransactions() throws IOException {
        List<Transaction> transactions = new ArrayList<>();
        File file = new File(transactionsFilePath);
        if (!file.exists()) return transactions;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                Transaction t = parseTransactionCsv(line);
                if (t != null) {
                    transactions.add(t);
                }
            }
        }
        return transactions;
    }

    /**
     * Reconstructs polymorphic Transaction instances based on transaction type tag.
     */
    private Transaction parseTransactionCsv(String line) {
        try {
            String[] parts = line.split(",", -1);
            if (parts.length < 8) return null;

            String txId = parts[0].trim();
            String type = parts[1].trim();
            String username = parts[2].trim();
            double amount = Double.parseDouble(parts[3].trim());
            LocalDateTime timestamp = LocalDateTime.parse(parts[4].trim(), Transaction.DATE_FORMATTER);
            String status = parts[5].trim();
            String description = parts[6].trim();
            String extraField = parts[7].trim();

            switch (type.toUpperCase()) {
                case "DEPOSIT":
                    return new DepositTransaction(txId, username, amount, timestamp, status, description, extraField);
                case "WITHDRAWAL":
                    return new WithdrawalTransaction(txId, username, amount, timestamp, status, description, extraField);
                case "TRANSFER":
                    return new TransferTransaction(txId, username, extraField, amount, timestamp, status, description);
                default:
                    return null;
            }
        } catch (Exception e) {
            return null;
        }
    }
}
