package com.banking.model;

/**
 * Staff model class - represents bank staff/employees
 * Extends User class with staff-specific properties
 */
public class Staff extends User {
    private String staffCode;
    private String phone;
    private String branchCode;
    
    // Constructors
    public Staff() {
        super();
    }
    
    public Staff(String staffCode, String fullName, String email, String phone, 
                String branchCode, String passwordHash) {
        super(fullName, email, passwordHash);
        this.staffCode = staffCode;
        this.phone = phone;
        this.branchCode = branchCode;
    }
    
    // Getters and Setters
    public String getStaffCode() {
        return staffCode;
    }
    
    public void setStaffCode(String staffCode) {
        this.staffCode = staffCode;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public String getBranchCode() {
        return branchCode;
    }
    
    public void setBranchCode(String branchCode) {
        this.branchCode = branchCode;
    }
    
    @Override
    public String toString() {
        return "Staff{" +
                "id=" + id +
                ", staffCode='" + staffCode + '\'' +
                ", fullName='" + fullName + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", branchCode='" + branchCode + '\'' +
                ", isActive=" + isActive +
                ", createdAt=" + createdAt +
                '}';
    }
}