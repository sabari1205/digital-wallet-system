package com.digitalwallet.model;

import java.time.LocalDateTime;

/**
 * Concrete Subclass representing cash withdrawal operations.
 * Demonstrates Inheritance and Polymorphism.
 */
public class WithdrawalTransaction extends Transaction {
    private String withdrawalMethod;

    public WithdrawalTransaction(String transactionId, String username, double amount, LocalDateTime timestamp, String status, String description, String withdrawalMethod) {
        super(transactionId, username, amount, timestamp, status, description);
        this.withdrawalMethod = withdrawalMethod;
    }

    public String getWithdrawalMethod() {
        return withdrawalMethod;
    }

    @Override
    public String getTransactionType() {
        return "WITHDRAWAL";
    }

    @Override
    public String getFormattedDetails() {
        return String.format("[%s] WITHDRAWAL: -$%.2f via %s | Status: %s | %s",
                getFormattedTimestamp(), amount, withdrawalMethod, status, description);
    }

    @Override
    public String toCsv() {
        return String.format("%s,WITHDRAWAL,%s,%.2f,%s,%s,%s,%s",
                transactionId, username, amount, timestamp.format(DATE_FORMATTER), status, description, withdrawalMethod);
    }
}
