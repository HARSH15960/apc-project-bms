package com.banking.dao;

import com.banking.model.Transaction;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Transaction DAO interface - defines database operations for transactions
 * This will be implemented by TransactionDaoImpl class
 */
public interface TransactionDao {
    
    /**
     * Create new transaction record
     * @param transaction Transaction object to create
     * @return true if successful, false otherwise
     */
    boolean create(Transaction transaction);
    
    /**
     * Find transaction by ID
     * @param transactionId Transaction ID
     * @return Transaction object or null if not found
     */
    Transaction findById(String transactionId);
    
    /**
     * Get all transactions for an account
     * @param accountNumber Account number
     * @return List of transactions
     */
    List<Transaction> findByAccountNumber(String accountNumber);
    
    /**
     * Get recent transactions for an account (mini statement)
     * @param accountNumber Account number
     * @param limit Number of transactions to retrieve
     * @return List of recent transactions
     */
    List<Transaction> findRecentByAccountNumber(String accountNumber, int limit);
    
    /**
     * Get transactions for an account within date range
     * @param accountNumber Account number
     * @param startDate Start date
     * @param endDate End date
     * @return List of transactions in date range
     */
    List<Transaction> findByAccountNumberAndDateRange(String accountNumber, 
                                                    LocalDateTime startDate, 
                                                    LocalDateTime endDate);
    
    /**
     * Get all transactions within date range (for admin reports)
     * @param startDate Start date
     * @param endDate End date
     * @return List of all transactions in date range
     */
    List<Transaction> findByDateRange(LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Get transactions for a specific date (daily summary)
     * @param date Date to get transactions for
     * @return List of transactions for the date
     */
    List<Transaction> findByDate(LocalDate date);
    
    /**
     * Get all transactions
     * @return List of all transactions
     */
    List<Transaction> findAll();
    
    /**
     * Generate unique transaction ID
     * @return New transaction ID
     */
    String generateTransactionId();
    
    /**
     * Count transactions for a specific account
     * @param accountNumber Account number
     * @return Number of transactions
     */
    int countByAccountNumber(String accountNumber);
    
    /**
     * Get last transaction for an account
     * @param accountNumber Account number
     * @return Last transaction or null if none found
     */
    Transaction findLastByAccountNumber(String accountNumber);
}