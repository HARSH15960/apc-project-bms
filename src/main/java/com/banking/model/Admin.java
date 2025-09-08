package com.banking.model;

/**
 * Admin model class - represents system administrators
 * Extends User class with admin-specific properties
 */
public class Admin extends User {
    private String username;
    
    // Constructors
    public Admin() {
        super();
    }
    
    public Admin(String username, String fullName, String email, String passwordHash) {
        super(fullName, email, passwordHash);
        this.username = username;
    }
    
    // Getters and Setters
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    @Override
    public String toString() {
        return "Admin{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", fullName='" + fullName + '\'' +
                ", email='" + email + '\'' +
                ", isActive=" + isActive +
                ", createdAt=" + createdAt +
                '}';
    }
}