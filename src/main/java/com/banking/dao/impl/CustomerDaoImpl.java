package com.banking.dao.impl;

import com.banking.dao.CustomerDao;
import com.banking.model.Customer;
import com.banking.util.DatabaseUtil;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Customer DAO implementation - handles database operations for customers
 * Implements all methods defined in CustomerDao interface
 */
public class CustomerDaoImpl implements CustomerDao {
    
    // SQL queries as constants
    private static final String FIND_BY_ACCOUNT_NUMBER = 
            "SELECT * FROM customers WHERE account_number = ?";
    
    private static final String CREATE_CUSTOMER = 
            "INSERT INTO customers (account_number, pin_hash, full_name, email, phone, address, " +
            "balance, account_type, branch_code, created_by, is_active) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    
    private static final String UPDATE_CUSTOMER = 
            "UPDATE customers SET full_name = ?, email = ?, phone = ?, address = ?, account_type = ? WHERE customer_id = ?";
    
    private static final String UPDATE_BALANCE = 
            "UPDATE customers SET balance = ? WHERE account_number = ?";
    
    private static final String DELETE_CUSTOMER = 
            "DELETE FROM customers WHERE customer_id = ?";
    
    private static final String FIND_BY_ID = 
            "SELECT * FROM customers WHERE customer_id = ?";
    
    private static final String FIND_ALL = 
            "SELECT * FROM customers ORDER BY customer_id";
    
    private static final String FIND_ALL_ACTIVE = 
            "SELECT * FROM customers WHERE is_active = true ORDER BY customer_id";
    
    private static final String FIND_BY_NAME_CONTAINING = 
            "SELECT * FROM customers WHERE full_name LIKE ? ORDER BY full_name";
    
    private static final String FIND_BY_EMAIL = 
            "SELECT * FROM customers WHERE email = ?";
    
    private static final String ACCOUNT_NUMBER_EXISTS = 
            "SELECT COUNT(*) FROM customers WHERE account_number = ?";
    
    private static final String UPDATE_ACTIVE_STATUS = 
            "UPDATE customers SET is_active = ? WHERE customer_id = ?";
    
    private static final String GET_LAST_ACCOUNT_NUMBER = 
            "SELECT MAX(account_number) FROM customers WHERE branch_code = ?";
    
    
    // ---------- Implemented Methods ----------
    
    @Override
    public Customer findByAccountNumber(String accountNumber) {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_ACCOUNT_NUMBER)) {
            
            stmt.setString(1, accountNumber);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToCustomer(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error finding customer by account number: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
    
    @Override
    public boolean create(Customer customer) {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(CREATE_CUSTOMER, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, customer.getAccountNumber());
            stmt.setString(2, customer.getPinHash());
            stmt.setString(3, customer.getFullName());
            stmt.setString(4, customer.getEmail());
            stmt.setString(5, customer.getPhone());
            stmt.setString(6, customer.getAddress());
            stmt.setBigDecimal(7, customer.getBalance());
            stmt.setString(8, customer.getAccountType());
            stmt.setString(9, customer.getBranchCode());
            stmt.setInt(10, customer.getCreatedBy());
            stmt.setBoolean(11, customer.isActive());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    customer.setId(generatedKeys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error creating customer: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    @Override
    public boolean update(Customer customer) {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_CUSTOMER)) {
            
            stmt.setString(1, customer.getFullName());
            stmt.setString(2, customer.getEmail());
            stmt.setString(3, customer.getPhone());
            stmt.setString(4, customer.getAddress());
            stmt.setString(5, customer.getAccountType());
            stmt.setInt(6, customer.getId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating customer: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    @Override
    public boolean updateBalance(String accountNumber, BigDecimal newBalance) {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_BALANCE)) {
            
            stmt.setBigDecimal(1, newBalance);
            stmt.setString(2, accountNumber);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating balance: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    @Override
    public boolean delete(int customerId) {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(DELETE_CUSTOMER)) {
            
            stmt.setInt(1, customerId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting customer: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    @Override
    public Customer findById(int customerId) {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_ID)) {
            
            stmt.setInt(1, customerId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToCustomer(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error finding customer by ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
    
    @Override
    public List<Customer> findAll() {
        List<Customer> customers = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_ALL);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                customers.add(mapResultSetToCustomer(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding all customers: " + e.getMessage());
            e.printStackTrace();
        }
        return customers;
    }
    
    @Override
    public List<Customer> findAllActive() {
        List<Customer> customers = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_ALL_ACTIVE);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                customers.add(mapResultSetToCustomer(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding active customers: " + e.getMessage());
            e.printStackTrace();
        }
        return customers;
    }
    
    @Override
    public List<Customer> findByNameContaining(String name) {
        List<Customer> customers = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_NAME_CONTAINING)) {
            
            stmt.setString(1, "%" + name + "%");
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                customers.add(mapResultSetToCustomer(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding customers by name: " + e.getMessage());
            e.printStackTrace();
        }
        return customers;
    }
    
    @Override
    public List<Customer> findByEmail(String email) {
        List<Customer> customers = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_EMAIL)) {
            
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                customers.add(mapResultSetToCustomer(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding customers by email: " + e.getMessage());
            e.printStackTrace();
        }
        return customers;
    }
    
    @Override
    public boolean accountNumberExists(String accountNumber) {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(ACCOUNT_NUMBER_EXISTS)) {
            
            stmt.setString(1, accountNumber);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking account number existence: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    @Override
    public boolean updateActiveStatus(int customerId, boolean isActive) {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_ACTIVE_STATUS)) {
            
            stmt.setBoolean(1, isActive);
            stmt.setInt(2, customerId);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating customer active status: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    @Override
    public String generateAccountNumber(String branchCode) {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(GET_LAST_ACCOUNT_NUMBER)) {
            
            stmt.setString(1, branchCode);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                String lastAccountNumber = rs.getString(1);
                if (lastAccountNumber != null) {
                    String numericPart = lastAccountNumber.substring(5); // Remove branch prefix
                    long nextNumber = Long.parseLong(numericPart) + 1;
                    return branchCode + String.format("%07d", nextNumber);
                }
            }
            return branchCode + "0001001"; // If no existing account
        } catch (SQLException e) {
            System.err.println("Error generating account number: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
    
    
    // ---------- Helper ----------
    private Customer mapResultSetToCustomer(ResultSet rs) throws SQLException {
        Customer customer = new Customer();
        customer.setId(rs.getInt("customer_id"));
        customer.setAccountNumber(rs.getString("account_number"));
        customer.setPinHash(rs.getString("pin_hash"));
        customer.setFullName(rs.getString("full_name"));
        customer.setEmail(rs.getString("email"));
        customer.setPhone(rs.getString("phone"));
        customer.setAddress(rs.getString("address"));
        customer.setBalance(rs.getBigDecimal("balance"));
        customer.setAccountType(rs.getString("account_type"));
        customer.setBranchCode(rs.getString("branch_code"));
        customer.setCreatedBy(rs.getInt("created_by"));
        customer.setActive(rs.getBoolean("is_active"));
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            customer.setCreatedAt(createdAt.toLocalDateTime());
        }
        return customer;
    }
}
