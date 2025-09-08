package com.banking.service;

import com.banking.dao.CustomerDao;
import com.banking.dao.TransactionDao;
import com.banking.dao.impl.CustomerDaoImpl;
import com.banking.dao.impl.TransactionDaoImpl;
import com.banking.model.Customer;
import com.banking.model.Transaction;
import com.banking.util.DatabaseUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Banking service - handles core banking operations
 * Includes deposits, withdrawals, transfers with transaction safety
 */
public class BankingService {
    
    private final CustomerDao customerDao;
    private final TransactionDao transactionDao;
    
    // Transaction limits (configurable in production)
    private static final BigDecimal MIN_TRANSACTION_AMOUNT = new BigDecimal("1.00");
    private static final BigDecimal MAX_WITHDRAWAL_AMOUNT = new BigDecimal("50000.00");
    private static final BigDecimal MAX_TRANSFER_AMOUNT = new BigDecimal("100000.00");
    private static final BigDecimal MIN_BALANCE_REQUIRED = new BigDecimal("100.00");
    
    public BankingService() {
        this.customerDao = new CustomerDaoImpl();
        this.transactionDao = new TransactionDaoImpl();
    }
    
    /**
     * Deposit money to customer account
     * @param accountNumber Target account number
     * @param amount Amount to deposit
     * @param performedBy Who performed the transaction
     * @param remarks Transaction remarks
     * @return true if successful, false otherwise
     */
    public boolean deposit(String accountNumber, BigDecimal amount, String performedBy, String remarks) {
        // Validate inputs
        if (accountNumber == null || amount == null || performedBy == null) {
            System.out.println("Invalid input parameters for deposit");
            return false;
        }
        
        if (amount.compareTo(MIN_TRANSACTION_AMOUNT) < 0) {
            System.out.println("Minimum deposit amount is " + MIN_TRANSACTION_AMOUNT);
            return false;
        }
        
        try (Connection conn = DatabaseUtil.getConnection()) {
            // Start transaction
            conn.setAutoCommit(false);
            
            try {
                // Get current customer details
                Customer customer = customerDao.findByAccountNumber(accountNumber);
                if (customer == null || !customer.isActive()) {
                    System.out.println("Account not found or inactive: " + accountNumber);
                    conn.rollback();
                    return false;
                }
                
                // Calculate new balance
                BigDecimal newBalance = customer.getBalance().add(amount);
                
                // Update customer balance
                boolean balanceUpdated = customerDao.updateBalance(accountNumber, newBalance);
                if (!balanceUpdated) {
                    System.out.println("Failed to update balance");
                    conn.rollback();
                    return false;
                }
                
                // Create transaction record
                Transaction transaction = new Transaction();
                transaction.setTransactionId(transactionDao.generateTransactionId());
                transaction.setAccountNumber(accountNumber);
                transaction.setTransactionType(Transaction.TransactionType.DEPOSIT);
                transaction.setAmount(amount);
                transaction.setBalanceAfter(newBalance);
                transaction.setRemarks(remarks != null ? remarks : "Cash deposit");
                transaction.setPerformedBy(performedBy);
                
                boolean transactionCreated = transactionDao.create(transaction);
                if (!transactionCreated) {
                    System.out.println("Failed to create transaction record");
                    conn.rollback();
                    return false;
                }
                
                // Commit transaction
                conn.commit();
                System.out.println("Deposit successful: " + amount + " to account " + accountNumber);
                return true;
                
            } catch (Exception e) {
                conn.rollback();
                System.err.println("Error during deposit: " + e.getMessage());
                e.printStackTrace();
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
            
        } catch (SQLException e) {
            System.err.println("Database connection error during deposit: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Withdraw money from customer account
     * @param accountNumber Source account number
     * @param amount Amount to withdraw
     * @param performedBy Who performed the transaction
     * @param remarks Transaction remarks
     * @return true if successful, false otherwise
     */
    public boolean withdraw(String accountNumber, BigDecimal amount, String performedBy, String remarks) {
        // Validate inputs
        if (accountNumber == null || amount == null || performedBy == null) {
            System.out.println("Invalid input parameters for withdrawal");
            return false;
        }
        
        if (amount.compareTo(MIN_TRANSACTION_AMOUNT) < 0) {
            System.out.println("Minimum withdrawal amount is " + MIN_TRANSACTION_AMOUNT);
            return false;
        }
        
        if (amount.compareTo(MAX_WITHDRAWAL_AMOUNT) > 0) {
            System.out.println("Maximum withdrawal amount is " + MAX_WITHDRAWAL_AMOUNT);
            return false;
        }
        
        try (Connection conn = DatabaseUtil.getConnection()) {
            // Start transaction
            conn.setAutoCommit(false);
            
            try {
                // Get current customer details
                Customer customer = customerDao.findByAccountNumber(accountNumber);
                if (customer == null || !customer.isActive()) {
                    System.out.println("Account not found or inactive: " + accountNumber);
                    conn.rollback();
                    return false;
                }
                
                // Check sufficient balance
                BigDecimal newBalance = customer.getBalance().subtract(amount);
                if (newBalance.compareTo(MIN_BALANCE_REQUIRED) < 0) {
                    System.out.println("Insufficient balance. Minimum balance required: " + MIN_BALANCE_REQUIRED);
                    System.out.println("Current balance: " + customer.getBalance() + ", Withdrawal amount: " + amount);
                    conn.rollback();
                    return false;
                }
                
                // Update customer balance
                boolean balanceUpdated = customerDao.updateBalance(accountNumber, newBalance);
                if (!balanceUpdated) {
                    System.out.println("Failed to update balance");
                    conn.rollback();
                    return false;
                }
                
                // Create transaction record
                Transaction transaction = new Transaction();
                transaction.setTransactionId(transactionDao.generateTransactionId());
                transaction.setAccountNumber(accountNumber);
                transaction.setTransactionType(Transaction.TransactionType.WITHDRAWAL);
                transaction.setAmount(amount);
                transaction.setBalanceAfter(newBalance);
                transaction.setRemarks(remarks != null ? remarks : "Cash withdrawal");
                transaction.setPerformedBy(performedBy);
                
                boolean transactionCreated = transactionDao.create(transaction);
                if (!transactionCreated) {
                    System.out.println("Failed to create transaction record");
                    conn.rollback();
                    return false;
                }
                
                // Commit transaction
                conn.commit();
                System.out.println("Withdrawal successful: " + amount + " from account " + accountNumber);
                return true;
                
            } catch (Exception e) {
                conn.rollback();
                System.err.println("Error during withdrawal: " + e.getMessage());
                e.printStackTrace();
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
            
        } catch (SQLException e) {
            System.err.println("Database connection error during withdrawal: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Transfer money between accounts (atomic operation)
     * @param fromAccount Source account number
     * @param toAccount Destination account number
     * @param amount Amount to transfer
     * @param performedBy Who performed the transaction
     * @param remarks Transfer remarks
     * @return true if successful, false otherwise
     */
    public boolean transfer(String fromAccount, String toAccount, BigDecimal amount, 
                           String performedBy, String remarks) {
        // Validate inputs
        if (fromAccount == null || toAccount == null || amount == null || performedBy == null) {
            System.out.println("Invalid input parameters for transfer");
            return false;
        }
        
        if (fromAccount.equals(toAccount)) {
            System.out.println("Cannot transfer to the same account");
            return false;
        }
        
        if (amount.compareTo(MIN_TRANSACTION_AMOUNT) < 0) {
            System.out.println("Minimum transfer amount is " + MIN_TRANSACTION_AMOUNT);
            return false;
        }
        
        if (amount.compareTo(MAX_TRANSFER_AMOUNT) > 0) {
            System.out.println("Maximum transfer amount is " + MAX_TRANSFER_AMOUNT);
            return false;
        }
        
        try (Connection conn = DatabaseUtil.getConnection()) {
            // Start transaction
            conn.setAutoCommit(false);
            
            try {
                // Get source account details
                Customer fromCustomer = customerDao.findByAccountNumber(fromAccount);
                if (fromCustomer == null || !fromCustomer.isActive()) {
                    System.out.println("Source account not found or inactive: " + fromAccount);
                    conn.rollback();
                    return false;
                }
                
                // Get destination account details
                Customer toCustomer = customerDao.findByAccountNumber(toAccount);
                if (toCustomer == null || !toCustomer.isActive()) {
                    System.out.println("Destination account not found or inactive: " + toAccount);
                    conn.rollback();
                    return false;
                }
                
                // Check sufficient balance in source account
                BigDecimal fromNewBalance = fromCustomer.getBalance().subtract(amount);
                if (fromNewBalance.compareTo(MIN_BALANCE_REQUIRED) < 0) {
                    System.out.println("Insufficient balance in source account");
                    System.out.println("Current balance: " + fromCustomer.getBalance() + ", Transfer amount: " + amount);
                    conn.rollback();
                    return false;
                }
                
                // Calculate new balance for destination account
                BigDecimal toNewBalance = toCustomer.getBalance().add(amount);
                
                // Update source account balance
                boolean fromBalanceUpdated = customerDao.updateBalance(fromAccount, fromNewBalance);
                if (!fromBalanceUpdated) {
                    System.out.println("Failed to update source account balance");
                    conn.rollback();
                    return false;
                }
                
                // Update destination account balance
                boolean toBalanceUpdated = customerDao.updateBalance(toAccount, toNewBalance);
                if (!toBalanceUpdated) {
                    System.out.println("Failed to update destination account balance");
                    conn.rollback();
                    return false;
                }
                
                // Create transaction record for source account (outgoing)
                Transaction outTransaction = new Transaction();
                outTransaction.setTransactionId(transactionDao.generateTransactionId());
                outTransaction.setAccountNumber(fromAccount);
                outTransaction.setTransactionType(Transaction.TransactionType.TRANSFER_OUT);
                outTransaction.setAmount(amount);
                outTransaction.setBalanceAfter(fromNewBalance);
                outTransaction.setToAccountNumber(toAccount);
                outTransaction.setRemarks(remarks != null ? remarks : "Transfer to " + toAccount);
                outTransaction.setPerformedBy(performedBy);
                
                boolean outTransactionCreated = transactionDao.create(outTransaction);
                if (!outTransactionCreated) {
                    System.out.println("Failed to create outgoing transaction record");
                    conn.rollback();
                    return false;
                }
                
                // Create transaction record for destination account (incoming)
                Transaction inTransaction = new Transaction();
                inTransaction.setTransactionId(transactionDao.generateTransactionId());
                inTransaction.setAccountNumber(toAccount);
                inTransaction.setTransactionType(Transaction.TransactionType.TRANSFER_IN);
                inTransaction.setAmount(amount);
                inTransaction.setBalanceAfter(toNewBalance);
                inTransaction.setToAccountNumber(fromAccount); // Reference to source account
                inTransaction.setRemarks(remarks != null ? remarks : "Transfer from " + fromAccount);
                inTransaction.setPerformedBy(performedBy);
                
                boolean inTransactionCreated = transactionDao.create(inTransaction);
                if (!inTransactionCreated) {
                    System.out.println("Failed to create incoming transaction record");
                    conn.rollback();
                    return false;
                }
                
                // Commit transaction
                conn.commit();
                System.out.println("Transfer successful: " + amount + " from " + fromAccount + " to " + toAccount);
                return true;
                
            } catch (Exception e) {
                conn.rollback();
                System.err.println("Error during transfer: " + e.getMessage());
                e.printStackTrace();
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
            
        } catch (SQLException e) {
            System.err.println("Database connection error during transfer: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Get customer account balance
     * @param accountNumber Account number
     * @return Current balance or null if account not found
     */
    public BigDecimal getAccountBalance(String accountNumber) {
        try {
            Customer customer = customerDao.findByAccountNumber(accountNumber);
            return customer != null ? customer.getBalance() : null;
        } catch (Exception e) {
            System.err.println("Error getting account balance: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Check if account exists and is active
     * @param accountNumber Account number to check
     * @return true if exists and active, false otherwise
     */
    public boolean isAccountActive(String accountNumber) {
        try {
            Customer customer = customerDao.findByAccountNumber(accountNumber);
            return customer != null && customer.isActive();
        } catch (Exception e) {
            System.err.println("Error checking account status: " + e.getMessage());
            return false;
        }
    }
}