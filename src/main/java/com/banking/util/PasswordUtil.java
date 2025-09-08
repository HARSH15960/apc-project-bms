package com.banking.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Password utility class - handles password hashing and verification
 * Uses jBCrypt for secure password storage
 */
public class PasswordUtil {
    
    // Number of hashing rounds (higher = more secure but slower)
    private static final int SALT_ROUNDS = 10;
    
    /**
     * Hash a plain text password using BCrypt
     * @param plainPassword The plain text password
     * @return Hashed password string
     */
    public static String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(SALT_ROUNDS));
    }
    
    /**
     * Verify a plain text password against a hashed password
     * @param plainPassword The plain text password to verify
     * @param hashedPassword The stored hashed password
     * @return true if passwords match, false otherwise
     */
    public static boolean verifyPassword(String plainPassword, String hashedPassword) {
        if (plainPassword == null || hashedPassword == null) {
            return false;
        }
        try {
            return BCrypt.checkpw(plainPassword, hashedPassword);
        } catch (Exception e) {
            // Handle any BCrypt exceptions
            System.err.println("Error verifying password: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Check if password meets minimum requirements
     * @param password Password to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidPassword(String password) {
        if (password == null) return false;
        
        // Minimum requirements: at least 4 characters (for demo purposes)
        // In production, you'd want stronger requirements
        return password.length() >= 4;
    }
    
    /**
     * Check if PIN meets requirements (4 digits)
     * @param pin PIN to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidPin(String pin) {
        if (pin == null) return false;
        
        // PIN must be exactly 4 digits
        return pin.matches("\\d{4}");
    }
}