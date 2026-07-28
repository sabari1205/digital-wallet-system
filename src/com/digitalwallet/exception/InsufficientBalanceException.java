package com.digitalwallet.exception;

/**
 * Exception thrown when a user attempts a transaction with insufficient balance.
 */
public class InsufficientBalanceException extends WalletException {
    public InsufficientBalanceException(String message) {
        super(message);
    }
}
