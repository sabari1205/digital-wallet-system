package com.digitalwallet.exception;

/**
 * Exception thrown when attempting to register a username that is already taken.
 */
public class UserAlreadyExistsException extends WalletException {
    public UserAlreadyExistsException(String message) {
        super(message);
    }
}
