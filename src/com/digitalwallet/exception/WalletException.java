package com.digitalwallet.exception;

/**
 * Custom base exception class for Digital Wallet System errors.
 * Demonstrates Inheritance and Exception Handling.
 */
public class WalletException extends Exception {
    public WalletException(String message) {
        super(message);
    }

    public WalletException(String message, Throwable cause) {
        super(message, cause);
    }
}
