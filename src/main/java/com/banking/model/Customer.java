package com.banking.model;

import java.math.BigDecimal;

/**
 * Customer model class - represents bank customers/account holders
 * Extends User class with customer-specific properties
 */
public class Customer extends User {
    private String accountNumber;
    private String pinHash;
    private String phone;
    private String address;
    private BigDecimal balance;
    private String accountType;
    private String branchCode;
    private int createdBy; // Staff ID who created this account
    
    // Constructors
    public Customer() {
        super();
        this.balance = BigDecimal.ZERO;
        this.accountType = "SAVINGS";
    }
    
    public Customer(String accountNumber, String fullName, String email, String phone,
                   String address, String accountType, String branchCode, 
                   String pinHash, int createdBy) {
        super(fullName, email, null); // Customer uses PIN, not password
        this.accountNumber = accountNumber;
        this.phone = phone;
        this.address = address;
        this.balance = BigDecimal.ZERO;
        this.accountType = accountType;
        this.branchCode = branchCode;
        this.pinHash = pinHash;
        this.createdBy = createdBy;
    }
    
    // Getters and Setters
    public String getAccountNumber() {
        return accountNumber;
    }
    
    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }
    
    public String getPinHash() {
        return pinHash;
    }
    
    public void setPinHash(String pinHash) {
        this.pinHash = pinHash;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
    }
    
    public BigDecimal getBalance() {
        return balance;
    }
    
    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
    
    public String getAccountType() {
        return accountType;
    }
    
    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }
    
    public String getBranchCode() {
        return branchCode;
    }
    
    public void setBranchCode(String branchCode) {
        this.branchCode = branchCode;
    }
    
    public int getCreatedBy() {
        return createdBy;
    }
    
    public void setCreatedBy(int createdBy) {
        this.createdBy = createdBy;
    }
    
    @Override
    public String toString() {
        return "Customer{" +
                "id=" + id +
                ", accountNumber='" + accountNumber + '\'' +
                ", fullName='" + fullName + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", balance=" + balance +
                ", accountType='" + accountType + '\'' +
                ", branchCode='" + branchCode + '\'' +
                ", isActive=" + isActive +
                ", createdAt=" + createdAt +
                '}';
    }
}