package com.banking.service;

import com.banking.dao.AdminDao;
import com.banking.dao.StaffDao;
import com.banking.dao.CustomerDao;
import com.banking.dao.impl.AdminDaoImpl;
import com.banking.dao.impl.StaffDaoImpl;
import com.banking.dao.impl.CustomerDaoImpl;
import com.banking.model.Admin;
import com.banking.model.Staff;
import com.banking.model.Customer;
import com.banking.util.PasswordUtil;

/**
 * Authentication service - handles login for all user types
 * Verifies credentials and returns authenticated user objects
 */
public class AuthenticationService {
    
    private final AdminDao adminDao;
    private final StaffDao staffDao;
    private final CustomerDao customerDao;
    
    public AuthenticationService() {
        this.adminDao = new AdminDaoImpl();
        this.staffDao = new StaffDaoImpl();
        this.customerDao = new CustomerDaoImpl();
    }
    
    /**
     * Authenticate admin user
     * @param username Admin username
     * @param password Plain text password
     * @return Admin object if authentication successful, null otherwise
     */
    public Admin authenticateAdmin(String username, String password) {
    if (username == null || password == null) {
        return null;
    }
    
    try {
        Admin admin = adminDao.findByUsername(username.trim());
        if (admin != null && admin.isActive()) {
            // 🔴 Yahan PasswordUtil ki jagah simple equals check
            if (password.equals(admin.getPasswordHash())) {
                System.out.println("Admin authentication successful: " + username);
                return admin;
            }
        }
    } catch (Exception e) {
        System.err.println("Error during admin authentication: " + e.getMessage());
    }
    
    System.out.println("Admin authentication failed: " + username);
    return null;
}

    
  /**
 * Authenticate staff user
 * @param staffCode Staff code (login ID)
 * @param password Plain text password
 * @return Staff object if authentication successful, null otherwise
 */
public Staff authenticateStaff(String staffCode, String password) {
    if (staffCode == null || password == null) {
        return null;
    }
    
    try {
        Staff staff = staffDao.findByStaffCode(staffCode.trim().toUpperCase());
        if (staff != null && staff.isActive()) {
            // 🔴 Plain text password check
            if (password.equals(staff.getPasswordHash())) {
                System.out.println("Staff authentication successful: " + staffCode);
                return staff;
            }
        }
    } catch (Exception e) {
        System.err.println("Error during staff authentication: " + e.getMessage());
    }
    
    System.out.println("Staff authentication failed: " + staffCode);
    return null;
}

/**
 * Authenticate customer user
 * @param accountNumber Customer account number
 * @param pin Customer PIN
 * @return Customer object if authentication successful, null otherwise
 */
public Customer authenticateCustomer(String accountNumber, String pin) {
    if (accountNumber == null || pin == null) {
        return null;
    }
    
    try {
        Customer customer = customerDao.findByAccountNumber(accountNumber.trim().toUpperCase());
        if (customer != null && customer.isActive()) {
            // 🔴 Plain text PIN check
            if (pin.equals(customer.getPinHash())) {
                System.out.println("Customer authentication successful: " + accountNumber);
                return customer;
            }
        }
    } catch (Exception e) {
        System.err.println("Error during customer authentication: " + e.getMessage());
    }
    
    System.out.println("Customer authentication failed: " + accountNumber);
    return null;
}

    
    /**
     * Change customer PIN
     * @param accountNumber Customer account number
     * @param oldPin Current PIN
     * @param newPin New PIN
     * @return true if PIN changed successfully, false otherwise
     */
    public boolean changeCustomerPin(String accountNumber, String oldPin, String newPin) {
        if (!PasswordUtil.isValidPin(newPin)) {
            System.out.println("New PIN is invalid (must be 4 digits)");
            return false;
        }
        
        try {
            Customer customer = customerDao.findByAccountNumber(accountNumber);
            if (customer != null && PasswordUtil.verifyPassword(oldPin, customer.getPinHash())) {
                customer.setPinHash(PasswordUtil.hashPassword(newPin));
                boolean updated = customerDao.update(customer);
                if (updated) {
                    System.out.println("PIN changed successfully for account: " + accountNumber);
                }
                return updated;
            }
        } catch (Exception e) {
            System.err.println("Error changing PIN: " + e.getMessage());
        }
        
        System.out.println("PIN change failed for account: " + accountNumber);
        return false;
    }
    
    /**
     * Validate user input for login
     * @param input User input string
     * @return true if valid, false otherwise
     */
    public boolean isValidLoginInput(String input) {
        return input != null && !input.trim().isEmpty() && input.trim().length() >= 3;
    }
}