package com.digitalwallet.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Abstract class representing a general wallet transaction.
 * Demonstrates Abstraction and serves as the parent for Inheritance and Polymorphism.
 */
public abstract class Transaction {
    protected String transactionId;
    protected String username;
    protected double amount;
    protected LocalDateTime timestamp;
    protected String status;
    protected String description;

    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public Transaction(String transactionId, String username, double amount, LocalDateTime timestamp, String status, String description) {
        this.transactionId = transactionId;
        this.username = username;
        this.amount = amount;
        this.timestamp = (timestamp != null) ? timestamp : LocalDateTime.now();
        this.status = status;
        this.description = description;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getUsername() {
        return username;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getFormattedTimestamp() {
        return timestamp.format(DATE_FORMATTER);
    }

    public String getStatus() {
        return status;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Abstract method to get transaction category/type name.
     * Implemented polymorphically by subclasses.
     */
    public abstract String getTransactionType();

    /**
     * Abstract method to produce a readable summary line for UI display.
     * Implemented polymorphically by subclasses.
     */
    public abstract String getFormattedDetails();

    /**
     * Abstract method for CSV storage serialization.
     */
    public abstract String toCsv();
}
