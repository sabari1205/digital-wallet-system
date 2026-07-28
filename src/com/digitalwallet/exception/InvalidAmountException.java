package com.digitalwallet.exception;

/**
 * Exception thrown when a monetary amount provided is negative, zero, or formatted invalidly.
 */
public class InvalidAmountException extends WalletException {
    public InvalidAmountException(String message) {
        super(message);
    }
}
