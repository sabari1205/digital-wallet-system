package com.digitalwallet.model;

import java.time.LocalDateTime;

/**
 * Concrete Subclass representing P2P money transfers between wallet users.
 * Demonstrates Inheritance and Polymorphism.
 */
public class TransferTransaction extends Transaction {
    private String recipientUsername;

    public TransferTransaction(String transactionId, String senderUsername, String recipientUsername, double amount, LocalDateTime timestamp, String status, String description) {
        super(transactionId, senderUsername, amount, timestamp, status, description);
        this.recipientUsername = recipientUsername;
    }

    public String getRecipientUsername() {
        return recipientUsername;
    }

    @Override
    public String getTransactionType() {
        return "TRANSFER";
    }

    @Override
    public String getFormattedDetails() {
        return String.format("[%s] TRANSFER: $%.2f from '%s' to '%s' | Status: %s | %s",
                getFormattedTimestamp(), amount, username, recipientUsername, status, description);
    }

    @Override
    public String toCsv() {
        return String.format("%s,TRANSFER,%s,%.2f,%s,%s,%s,%s",
                transactionId, username, amount, timestamp.format(DATE_FORMATTER), status, description, recipientUsername);
    }
}
