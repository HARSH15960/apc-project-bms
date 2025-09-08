package com.banking.dao.impl;

import com.banking.dao.StaffDao;
import com.banking.model.Staff;
import com.banking.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Staff DAO implementation - handles database operations for staff
 * Implements all methods defined in StaffDao interface
 */
public class StaffDaoImpl implements StaffDao {
    
    // SQL queries as constants
    private static final String FIND_BY_STAFF_CODE = 
            "SELECT * FROM staff WHERE staff_code = ?";
    
    private static final String CREATE_STAFF = 
            "INSERT INTO staff (staff_code, password_hash, full_name, email, phone, branch_code, is_active) VALUES (?, ?, ?, ?, ?, ?, ?)";
    
    private static final String UPDATE_STAFF = 
            "UPDATE staff SET full_name = ?, email = ?, phone = ?, branch_code = ? WHERE staff_id = ?";
    
    private static final String DELETE_STAFF = 
            "DELETE FROM staff WHERE staff_id = ?";
    
    private static final String FIND_BY_ID = 
            "SELECT * FROM staff WHERE staff_id = ?";
    
    private static final String FIND_ALL = 
            "SELECT * FROM staff ORDER BY staff_id";
    
    private static final String FIND_ALL_ACTIVE = 
            "SELECT * FROM staff WHERE is_active = true ORDER BY staff_id";
    
    private static final String STAFF_CODE_EXISTS = 
            "SELECT COUNT(*) FROM staff WHERE staff_code = ?";
    
    private static final String UPDATE_ACTIVE_STATUS = 
            "UPDATE staff SET is_active = ? WHERE staff_id = ?";
    
    @Override
    public Staff findByStaffCode(String staffCode) {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_STAFF_CODE)) {
            
            stmt.setString(1, staffCode);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToStaff(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error finding staff by code: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
    
    @Override
    public boolean create(Staff staff) {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(CREATE_STAFF, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, staff.getStaffCode());
            stmt.setString(2, staff.getPasswordHash());
            stmt.setString(3, staff.getFullName());
            stmt.setString(4, staff.getEmail());
            stmt.setString(5, staff.getPhone());
            stmt.setString(6, staff.getBranchCode());
            stmt.setBoolean(7, staff.isActive());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    staff.setId(generatedKeys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error creating staff: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    @Override
    public boolean update(Staff staff) {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_STAFF)) {
            
            stmt.setString(1, staff.getFullName());
            stmt.setString(2, staff.getEmail());
            stmt.setString(3, staff.getPhone());
            stmt.setString(4, staff.getBranchCode());
            stmt.setInt(5, staff.getId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating staff: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    @Override
    public boolean delete(int staffId) {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(DELETE_STAFF)) {
            
            stmt.setInt(1, staffId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting staff: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    @Override
    public Staff findById(int staffId) {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_ID)) {
            
            stmt.setInt(1, staffId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToStaff(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error finding staff by ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
    
    @Override
    public List<Staff> findAll() {
        List<Staff> staffList = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_ALL);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                staffList.add(mapResultSetToStaff(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding all staff: " + e.getMessage());
            e.printStackTrace();
        }
        return staffList;
    }
    
    @Override
    public List<Staff> findAllActive() {
        List<Staff> staffList = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_ALL_ACTIVE);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                staffList.add(mapResultSetToStaff(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding active staff: " + e.getMessage());
            e.printStackTrace();
        }
        return staffList;
    }
    
    @Override
    public boolean staffCodeExists(String staffCode) {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(STAFF_CODE_EXISTS)) {
            
            stmt.setString(1, staffCode);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking staff code existence: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    @Override
    public boolean updateActiveStatus(int staffId, boolean isActive) {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_ACTIVE_STATUS)) {
            
            stmt.setBoolean(1, isActive);
            stmt.setInt(2, staffId);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating staff active status: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * Helper method to map ResultSet to Staff object
     */
    private Staff mapResultSetToStaff(ResultSet rs) throws SQLException {
        Staff staff = new Staff();
        staff.setId(rs.getInt("staff_id"));
        staff.setStaffCode(rs.getString("staff_code"));
        staff.setPasswordHash(rs.getString("password_hash"));
        staff.setFullName(rs.getString("full_name"));
        staff.setEmail(rs.getString("email"));
        staff.setPhone(rs.getString("phone"));
        staff.setBranchCode(rs.getString("branch_code"));
        staff.setActive(rs.getBoolean("is_active"));
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            staff.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        return staff;
    }
}