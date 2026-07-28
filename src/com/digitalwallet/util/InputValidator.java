package com.digitalwallet.util;

import com.digitalwallet.exception.InvalidAmountException;

/**
 * Utility class for validating user input.
 */
public class InputValidator {

    public static boolean isValidUsername(String username) {
        return username != null && username.trim().matches("^[a-zA-Z0-9_]{3,20}$");
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.trim().length() >= 4;
    }

    public static double parseAmount(String input) throws InvalidAmountException {
        if (input == null || input.trim().isEmpty()) {
            throw new InvalidAmountException("Amount cannot be empty.");
        }
        try {
            double amount = Double.parseDouble(input.trim());
            if (amount <= 0) {
                throw new InvalidAmountException("Amount must be greater than zero.");
            }
            return amount;
        } catch (NumberFormatException e) {
            throw new InvalidAmountException("Invalid numeric format. Please enter a valid number (e.g. 100.50).");
        }
    }
}
