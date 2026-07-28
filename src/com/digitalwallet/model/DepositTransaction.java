package com.digitalwallet.model;

import java.time.LocalDateTime;

/**
 * Concrete Subclass representing cash deposit operations.
 * Demonstrates Inheritance and Polymorphism.
 */
public class DepositTransaction extends Transaction {
    private String paymentSource;

    public DepositTransaction(String transactionId, String username, double amount, LocalDateTime timestamp, String status, String description, String paymentSource) {
        super(transactionId, username, amount, timestamp, status, description);
        this.paymentSource = paymentSource;
    }

    public String getPaymentSource() {
        return paymentSource;
    }

    @Override
    public String getTransactionType() {
        return "DEPOSIT";
    }

    @Override
    public String getFormattedDetails() {
        return String.format("[%s] DEPOSIT: +$%.2f via %s | Status: %s | %s",
                getFormattedTimestamp(), amount, paymentSource, status, description);
    }

    @Override
    public String toCsv() {
        return String.format("%s,DEPOSIT,%s,%.2f,%s,%s,%s,%s",
                transactionId, username, amount, timestamp.format(DATE_FORMATTER), status, description, paymentSource);
    }
}
