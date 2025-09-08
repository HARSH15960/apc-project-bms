package com.banking.dao.impl;

import com.banking.dao.AdminDao;
import com.banking.model.Admin;
import com.banking.util.DatabaseUtil;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Admin DAO implementation - handles database operations for admins
 * Implements all methods defined in AdminDao interface
 */
public class AdminDaoImpl implements AdminDao {
    
    // SQL queries as constants
    private static final String FIND_BY_USERNAME = 
            "SELECT * FROM admins WHERE username = ?";
    
    private static final String CREATE_ADMIN = 
            "INSERT INTO admins (username, password_hash, full_name, email, is_active) VALUES (?, ?, ?, ?, ?)";
    
    private static final String UPDATE_ADMIN = 
            "UPDATE admins SET full_name = ?, email = ?, is_active = ? WHERE admin_id = ?";
    
    private static final String DELETE_ADMIN = 
            "DELETE FROM admins WHERE admin_id = ?";
    
    private static final String FIND_BY_ID = 
            "SELECT * FROM admins WHERE admin_id = ?";
    
    private static final String FIND_ALL = 
            "SELECT * FROM admins ORDER BY admin_id";
    
    private static final String USERNAME_EXISTS = 
            "SELECT COUNT(*) FROM admins WHERE username = ?";
    
    @Override
    public Admin findByUsername(String username) {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_USERNAME)) {
            
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToAdmin(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error finding admin by username: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
    
    @Override
    public boolean create(Admin admin) {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(CREATE_ADMIN, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, admin.getUsername());
            stmt.setString(2, admin.getPasswordHash());
            stmt.setString(3, admin.getFullName());
            stmt.setString(4, admin.getEmail());
            stmt.setBoolean(5, admin.isActive());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                // Get the generated admin ID
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    admin.setId(generatedKeys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error creating admin: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    @Override
    public boolean update(Admin admin) {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_ADMIN)) {
            
            stmt.setString(1, admin.getFullName());
            stmt.setString(2, admin.getEmail());
            stmt.setBoolean(3, admin.isActive());
            stmt.setInt(4, admin.getId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating admin: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    @Override
    public boolean delete(int adminId) {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(DELETE_ADMIN)) {
            
            stmt.setInt(1, adminId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting admin: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    @Override
    public Admin findById(int adminId) {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_ID)) {
            
            stmt.setInt(1, adminId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToAdmin(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error finding admin by ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
    
    @Override
    public List<Admin> findAll() {
        List<Admin> admins = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_ALL);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                admins.add(mapResultSetToAdmin(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding all admins: " + e.getMessage());
            e.printStackTrace();
        }
        return admins;
    }
    
    @Override
    public boolean usernameExists(String username) {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(USERNAME_EXISTS)) {
            
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking username existence: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * Helper method to map ResultSet to Admin object
     * @param rs ResultSet from database query
     * @return Admin object
     * @throws SQLException if database error occurs
     */
    private Admin mapResultSetToAdmin(ResultSet rs) throws SQLException {
        Admin admin = new Admin();
        admin.setId(rs.getInt("admin_id"));
        admin.setUsername(rs.getString("username"));
        admin.setPasswordHash(rs.getString("password_hash"));
        admin.setFullName(rs.getString("full_name"));
        admin.setEmail(rs.getString("email"));
        admin.setActive(rs.getBoolean("is_active"));
        
        // Handle timestamp conversion
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            admin.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        return admin;
    }
}