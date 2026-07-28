package com.digitalwallet.model;

import com.digitalwallet.exception.InsufficientBalanceException;
import com.digitalwallet.exception.InvalidAmountException;

/**
 * User model representing a Digital Wallet account holder.
 * Demonstrates Encapsulation by protecting internal state (balance, password)
 * and enforcing business logic rules via controlled public methods.
 */
public class User {
    private String userId;
    private String username;
    private String password;
    private String fullName;
    private String email;
    private String phoneNumber;
    private double balance;

    public User(String userId, String username, String password, String fullName, String email, String phoneNumber, double initialBalance) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.balance = Math.max(0.0, initialBalance);
    }

    // Getters and Setters (Encapsulation)
    public String getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String newPassword) {
        if (newPassword != null && !newPassword.trim().isEmpty()) {
            this.password = newPassword;
        }
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public double getBalance() {
        return balance;
    }

    /**
     * Adds funds to the user's wallet.
     * @param amount positive monetary value to deposit
     * @throws InvalidAmountException if amount is non-positive
     */
    public void credit(double amount) throws InvalidAmountException {
        if (amount <= 0) {
            throw new InvalidAmountException("Deposit amount must be strictly greater than 0.00.");
        }
        this.balance += amount;
    }

    /**
     * Deducts funds from the user's wallet.
     * @param amount monetary value to withdraw/transfer
     * @throws InvalidAmountException if amount is non-positive
     * @throws InsufficientBalanceException if wallet has insufficient balance
     */
    public void debit(double amount) throws InvalidAmountException, InsufficientBalanceException {
        if (amount <= 0) {
            throw new InvalidAmountException("Transaction amount must be strictly greater than 0.00.");
        }
        if (amount > this.balance) {
            throw new InsufficientBalanceException(
                String.format("Insufficient funds! Current balance: $%.2f, Requested: $%.2f", this.balance, amount)
            );
        }
        this.balance -= amount;
    }

    /**
     * Serializes User state to a clean CSV line for storage in users.txt.
     */
    public String toCsv() {
        return String.format("%s,%s,%s,%s,%s,%s,%.2f",
                userId, escapeCsv(username), escapeCsv(password), escapeCsv(fullName),
                escapeCsv(email), escapeCsv(phoneNumber), balance);
    }

    /**
     * Reconstructs a User object from a CSV record line.
     */
    public static User fromCsv(String line) {
        if (line == null || line.trim().isEmpty()) return null;
        String[] parts = line.split(",", -1);
        if (parts.length < 7) return null;
        String uId = parts[0].trim();
        String uName = unescapeCsv(parts[1].trim());
        String pwd = unescapeCsv(parts[2].trim());
        String name = unescapeCsv(parts[3].trim());
        String email = unescapeCsv(parts[4].trim());
        String phone = unescapeCsv(parts[5].trim());
        double bal = Double.parseDouble(parts[6].trim());
        return new User(uId, uName, pwd, name, email, phone, bal);
    }

    private static String escapeCsv(String str) {
        if (str == null) return "";
        return str.replace(",", "\\,");
    }

    private static String unescapeCsv(String str) {
        if (str == null) return "";
        return str.replace("\\,", ",");
    }

    @Override
    public String toString() {
        return String.format("User[ID='%s', Username='%s', Name='%s', Balance=$%.2f]",
                userId, username, fullName, balance);
    }
}
