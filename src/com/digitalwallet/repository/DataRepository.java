package com.digitalwallet.repository;

import com.digitalwallet.model.Transaction;
import com.digitalwallet.model.User;

import java.util.List;
import java.util.Optional;

/**
 * Data Repository interface defining storage contract for Users and Transactions.
 * Demonstrates Abstraction and Interface Polymorphism.
 */
public interface DataRepository {
    void saveUser(User user) throws Exception;
    Optional<User> findUserByUsername(String username) throws Exception;
    List<User> getAllUsers() throws Exception;
    void updateUser(User user) throws Exception;

    void saveTransaction(Transaction transaction) throws Exception;
    List<Transaction> getTransactionsForUser(String username) throws Exception;
    List<Transaction> getAllTransactions() throws Exception;
}
