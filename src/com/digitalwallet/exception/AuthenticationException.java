package com.digitalwallet.exception;

/**
 * Exception thrown when login authentication fails (invalid username or password).
 */
public class AuthenticationException extends WalletException {
    public AuthenticationException(String message) {
        super(message);
    }
}
