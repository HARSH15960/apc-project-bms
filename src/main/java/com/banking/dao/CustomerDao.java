package com.banking.dao;

import com.banking.model.Customer;
import java.math.BigDecimal;
import java.util.List;

/**
 * Customer DAO interface - defines database operations for customers
 * This will be implemented by CustomerDaoImpl class
 */
public interface CustomerDao {
    
    /**
     * Find customer by account number
     * @param accountNumber Account number
     * @return Customer object or null if not found
     */
    Customer findByAccountNumber(String accountNumber);
    
    /**
     * Create new customer account
     * @param customer Customer object to create
     * @return true if successful, false otherwise
     */
    boolean create(Customer customer);
    
    /**
     * Update existing customer
     * @param customer Customer object with updated data
     * @return true if successful, false otherwise
     */
    boolean update(Customer customer);
    
    /**
     * Delete customer by ID
     * @param customerId Customer ID to delete
     * @return true if successful, false otherwise
     */
    boolean delete(int customerId);
    
    /**
     * Find customer by ID
     * @param customerId Customer ID
     * @return Customer object or null if not found
     */
    Customer findById(int customerId);
    
    /**
     * Get all customers
     * @return List of all customers
     */
    List<Customer> findAll();
    
    /**
     * Get active customers only
     * @return List of active customers
     */
    List<Customer> findAllActive();
    
    /**
     * Search customers by name (partial match)
     * @param name Name to search for
     * @return List of matching customers
     */
    List<Customer> findByNameContaining(String name);
    
    /**
     * Search customers by email
     * @param email Email to search for
     * @return List of matching customers
     */
    List<Customer> findByEmail(String email);
    
    /**
     * Update customer balance (used during transactions)
     * @param accountNumber Account number
     * @param newBalance New balance amount
     * @return true if successful, false otherwise
     */
    boolean updateBalance(String accountNumber, BigDecimal newBalance);
    
    /**
     * Check if account number exists
     * @param accountNumber Account number to check
     * @return true if exists, false otherwise
     */
    boolean accountNumberExists(String accountNumber);
    
    /**
     * Activate/deactivate customer account
     * @param customerId Customer ID
     * @param isActive New status
     * @return true if successful, false otherwise
     */
    boolean updateActiveStatus(int customerId, boolean isActive);
    
    /**
     * Generate next account number for a branch
     * @param branchCode Branch code
     * @return New account number
     */
    String generateAccountNumber(String branchCode);
}