package com.digitalwallet.exception;

/**
 * Exception thrown when a user lookup by username or ID fails.
 */
public class UserNotFoundException extends WalletException {
    public UserNotFoundException(String message) {
        super(message);
    }
}
