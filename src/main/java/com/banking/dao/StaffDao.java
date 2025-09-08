package com.banking.dao;

import com.banking.model.Staff;
import java.util.List;

/**
 * Staff DAO interface - defines database operations for staff members
 * This will be implemented by StaffDaoImpl class
 */
public interface StaffDao {
    
    /**
     * Find staff by staff code
     * @param staffCode Staff code (login ID)
     * @return Staff object or null if not found
     */
    Staff findByStaffCode(String staffCode);
    
    /**
     * Create new staff member
     * @param staff Staff object to create
     * @return true if successful, false otherwise
     */
    boolean create(Staff staff);
    
    /**
     * Update existing staff member
     * @param staff Staff object with updated data
     * @return true if successful, false otherwise
     */
    boolean update(Staff staff);
    
    /**
     * Delete staff member by ID
     * @param staffId Staff ID to delete
     * @return true if successful, false otherwise
     */
    boolean delete(int staffId);
    
    /**
     * Find staff by ID
     * @param staffId Staff ID
     * @return Staff object or null if not found
     */
    Staff findById(int staffId);
    
    /**
     * Get all staff members
     * @return List of all staff members
     */
    List<Staff> findAll();
    
    /**
     * Get active staff members only
     * @return List of active staff members
     */
    List<Staff> findAllActive();
    
    /**
     * Check if staff code exists
     * @param staffCode Staff code to check
     * @return true if exists, false otherwise
     */
    boolean staffCodeExists(String staffCode);
    
    /**
     * Activate/deactivate staff member
     * @param staffId Staff ID
     * @param isActive New status
     * @return true if successful, false otherwise
     */
    boolean updateActiveStatus(int staffId, boolean isActive);
}