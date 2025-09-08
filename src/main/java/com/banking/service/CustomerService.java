package com.banking.service;

import com.banking.dao.CustomerDao;
import com.banking.dao.TransactionDao;
import com.banking.dao.impl.CustomerDaoImpl;
import com.banking.dao.impl.TransactionDaoImpl;
import com.banking.model.Customer;
import com.banking.model.Transaction;
import com.banking.util.PasswordUtil;
import com.banking.util.ValidationUtil;

import java.math.BigDecimal;
import java.util.List;

/**
 * Customer service - handles customer management operations
 * Used by staff and admin for customer account management
 */
public class CustomerService {
    
    private final CustomerDao customerDao;
    private final TransactionDao transactionDao;
    
    public CustomerService() {
        this.customerDao = new CustomerDaoImpl();
        this.transactionDao = new TransactionDaoImpl();
    }
    
    /**
     * Create new customer account
     * @param fullName Customer full name
     * @param email Customer email
     * @param phone Customer phone number
     * @param address Customer address
     * @param accountType Account type (SAVINGS/CURRENT)
     * @param branchCode Branch code
     * @param pin 4-digit PIN
     * @param createdBy Staff ID who created the account
     * @return Created customer object or null if failed
     */
    public Customer createCustomerAccount(String fullName, String email, String phone, 
                                        String address, String accountType, String branchCode, 
                                        String pin, int createdBy) {
        // Validate inputs
        if (!ValidationUtil.isValidName(fullName)) {
            System.out.println("Invalid customer name");
            return null;
        }
        
        if (!ValidationUtil.isValidEmail(email)) {
            System.out.println("Invalid email format");
            return null;
        }
        
        if (!ValidationUtil.isValidPhone(phone)) {
            System.out.println("Invalid phone number format (must be 10 digits)");
            return null;
        }
        
        if (!PasswordUtil.isValidPin(pin)) {
            System.out.println("Invalid PIN format (must be 4 digits)");
            return null;
        }
        
        if (address == null || address.trim().length() < 10) {
            System.out.println("Address must be at least 10 characters long");
            return null;
        }
        
        // Validate account type
        if (!accountType.equals("SAVINGS") && !accountType.equals("CURRENT")) {
            accountType = "SAVINGS"; // Default to SAVINGS
        }
        
        try {
            // Generate account number
            String accountNumber = customerDao.generateAccountNumber(branchCode);
            if (accountNumber == null) {
                System.out.println("Failed to generate account number");
                return null;
            }
            
            // Hash PIN
            String pinHash = PasswordUtil.hashPassword(pin);
            
            // Create customer object
            Customer customer = new Customer();
            customer.setAccountNumber(accountNumber);
            customer.setFullName(ValidationUtil.sanitizeInput(fullName));
            customer.setEmail(email.toLowerCase().trim());
            customer.setPhone(phone);
            customer.setAddress(ValidationUtil.sanitizeInput(address));
            customer.setAccountType(accountType);
            customer.setBranchCode(branchCode);
            customer.setPinHash(pinHash);
            customer.setBalance(BigDecimal.ZERO);
            customer.setCreatedBy(createdBy);
            customer.setActive(true);
            
            // Save to database
            boolean created = customerDao.create(customer);
            if (created) {
                System.out.println("Customer account created successfully: " + accountNumber);
                return customer;
            } else {
                System.out.println("Failed to create customer account");
                return null;
            }
            
        } catch (Exception e) {
            System.err.println("Error creating customer account: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Update customer details
     * @param customer Customer object with updated information
     * @return true if successful, false otherwise
     */
    public boolean updateCustomer(Customer customer) {
        if (customer == null || customer.getId() <= 0) {
            System.out.println("Invalid customer object");
            return false;
        }
        
        // Validate updated data
        if (!ValidationUtil.isValidName(customer.getFullName())) {
            System.out.println("Invalid customer name");
            return false;
        }
        
        if (!ValidationUtil.isValidEmail(customer.getEmail())) {
            System.out.println("Invalid email format");
            return false;
        }
        
        if (!ValidationUtil.isValidPhone(customer.getPhone())) {
            System.out.println("Invalid phone number format");
            return false;
        }
        
        try {
            // Sanitize inputs
            customer.setFullName(ValidationUtil.sanitizeInput(customer.getFullName()));
            customer.setEmail(customer.getEmail().toLowerCase().trim());
            customer.setAddress(ValidationUtil.sanitizeInput(customer.getAddress()));
            
            boolean updated = customerDao.update(customer);
            if (updated) {
                System.out.println("Customer details updated successfully: " + customer.getAccountNumber());
            } else {
                System.out.println("Failed to update customer details");
            }
            return updated;
            
        } catch (Exception e) {
            System.err.println("Error updating customer: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Get customer by account number
     * @param accountNumber Account number
     * @return Customer object or null if not found
     */
    public Customer getCustomerByAccountNumber(String accountNumber) {
        if (!ValidationUtil.isNotEmpty(accountNumber)) {
            return null;
        }
        
        try {
            return customerDao.findByAccountNumber(accountNumber.trim().toUpperCase());
        } catch (Exception e) {
            System.err.println("Error finding customer: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Search customers by name
     * @param name Name to search for (partial match)
     * @return List of matching customers
     */
    public List<Customer> searchCustomersByName(String name) {
        if (!ValidationUtil.isNotEmpty(name)) {
            return List.of();
        }
        
        try {
            return customerDao.findByNameContaining(name.trim());
        } catch (Exception e) {
            System.err.println("Error searching customers by name: " + e.getMessage());
            return List.of();
        }
    }
    
    /**
     * Search customers by email
     * @param email Email to search for
     * @return List of matching customers
     */
    public List<Customer> searchCustomersByEmail(String email) {
        if (!ValidationUtil.isValidEmail(email)) {
            return List.of();
        }
        
        try {
            return customerDao.findByEmail(email.toLowerCase().trim());
        } catch (Exception e) {
            System.err.println("Error searching customers by email: " + e.getMessage());
            return List.of();
        }
    }
    
    /**
     * Get all customers
     * @return List of all customers
     */
    public List<Customer> getAllCustomers() {
        try {
            return customerDao.findAll();
        } catch (Exception e) {
            System.err.println("Error getting all customers: " + e.getMessage());
            return List.of();
        }
    }
    
    /**
     * Get all active customers
     * @return List of active customers
     */
    public List<Customer> getActiveCustomers() {
        try {
            return customerDao.findAllActive();
        } catch (Exception e) {
            System.err.println("Error getting active customers: " + e.getMessage());
            return List.of();
        }
    }
    
    /**
     * Activate/deactivate customer account
     * @param customerId Customer ID
     * @param isActive New status
     * @return true if successful, false otherwise
     */
    public boolean updateCustomerStatus(int customerId, boolean isActive) {
        try {
            Customer customer = customerDao.findById(customerId);
            if (customer == null) {
                System.out.println("Customer not found with ID: " + customerId);
                return false;
            }
            
            boolean updated = customerDao.updateActiveStatus(customerId, isActive);
            if (updated) {
                String status = isActive ? "activated" : "deactivated";
                System.out.println("Customer account " + status + ": " + customer.getAccountNumber());
            }
            return updated;
            
        } catch (Exception e) {
            System.err.println("Error updating customer status: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Get customer transaction history
     * @param accountNumber Account number
     * @param limit Maximum number of transactions to retrieve (0 for all)
     * @return List of transactions
     */
    public List<Transaction> getCustomerTransactionHistory(String accountNumber, int limit) {
        if (!ValidationUtil.isNotEmpty(accountNumber)) {
            return List.of();
        }
        
        try {
            if (limit > 0) {
                return transactionDao.findRecentByAccountNumber(accountNumber, limit);
            } else {
                return transactionDao.findByAccountNumber(accountNumber);
            }
        } catch (Exception e) {
            System.err.println("Error getting transaction history: " + e.getMessage());
            return List.of();
        }
    }
    
    /**
     * Check if account number is valid format
     * @param accountNumber Account number to validate
     * @return true if valid format, false otherwise
     */
    public boolean isValidAccountNumberFormat(String accountNumber) {
        return ValidationUtil.isValidAccountNumber(accountNumber);
    }
    
    /**
     * Check if account number exists in database
     * @param accountNumber Account number to check
     * @return true if exists, false otherwise
     */
    public boolean accountNumberExists(String accountNumber) {
        if (!ValidationUtil.isNotEmpty(accountNumber)) {
            return false;
        }
        
        try {
            return customerDao.accountNumberExists(accountNumber.trim().toUpperCase());
        } catch (Exception e) {
            System.err.println("Error checking account existence: " + e.getMessage());
            return false;
        }
    }
}