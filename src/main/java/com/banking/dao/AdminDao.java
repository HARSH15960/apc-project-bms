package com.banking.dao;

import com.banking.model.Admin;
import java.util.List;

/**
 * Admin DAO interface - defines database operations for admins
 * This will be implemented by AdminDaoImpl class
 */
public interface AdminDao {
    
    /**
     * Find admin by username
     * @param username Admin username
     * @return Admin object or null if not found
     */
    Admin findByUsername(String username);
    
    /**
     * Create new admin
     * @param admin Admin object to create
     * @return true if successful, false otherwise
     */
    boolean create(Admin admin);
    
    /**
     * Update existing admin
     * @param admin Admin object with updated data
     * @return true if successful, false otherwise
     */
    boolean update(Admin admin);
    
    /**
     * Delete admin by ID
     * @param adminId Admin ID to delete
     * @return true if successful, false otherwise
     */
    boolean delete(int adminId);
    
    /**
     * Find admin by ID
     * @param adminId Admin ID
     * @return Admin object or null if not found
     */
    Admin findById(int adminId);
    
    /**
     * Get all admins
     * @return List of all admins
     */
    List<Admin> findAll();
    
    /**
     * Check if username exists
     * @param username Username to check
     * @return true if exists, false otherwise
     */
    boolean usernameExists(String username);
}