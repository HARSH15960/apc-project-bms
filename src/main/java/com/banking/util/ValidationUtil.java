package com.banking.util;

import java.math.BigDecimal;
import java.util.regex.Pattern;

/**
 * Validation utility class - handles input validation
 * Provides methods to validate various input types
 */
public class ValidationUtil {
    
    // Regular expression patterns
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@" +
            "(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$");
    
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[0-9]{10}$");
    private static final Pattern ACCOUNT_NUMBER_PATTERN = Pattern.compile("^BR[0-9]{10}$");
    
    /**
     * Validate email address format
     * @param email Email to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email).matches();
    }
    
    /**
     * Validate phone number format (10 digits)
     * @param phone Phone number to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidPhone(String phone) {
        return phone != null && PHONE_PATTERN.matcher(phone).matches();
    }
    
    /**
     * Validate account number format (BR + 10 digits)
     * @param accountNumber Account number to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidAccountNumber(String accountNumber) {
        return accountNumber != null && ACCOUNT_NUMBER_PATTERN.matcher(accountNumber).matches();
    }
    
    /**
     * Validate name (not empty, contains only letters and spaces)
     * @param name Name to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidName(String name) {
        if (name == null || name.trim().isEmpty()) return false;
        
        // Name should contain only letters, spaces, and be 2-100 characters
        return name.trim().length() >= 2 && 
               name.trim().length() <= 100 && 
               name.matches("[a-zA-Z\\s]+");
    }
    
    /**
     * Validate amount (positive number with max 2 decimal places)
     * @param amount Amount to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidAmount(BigDecimal amount) {
        if (amount == null) return false;
        
        // Amount must be positive and have max 2 decimal places
        return amount.compareTo(BigDecimal.ZERO) > 0 && 
               amount.scale() <= 2;
    }
    
    /**
     * Validate amount string and parse to BigDecimal
     * @param amountStr Amount string to validate
     * @return BigDecimal if valid, null otherwise
     */
    public static BigDecimal parseAndValidateAmount(String amountStr) {
        if (amountStr == null || amountStr.trim().isEmpty()) return null;
        
        try {
            BigDecimal amount = new BigDecimal(amountStr.trim());
            return isValidAmount(amount) ? amount : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    /**
     * Check if string is not null and not empty
     * @param str String to check
     * @return true if not empty, false otherwise
     */
    public static boolean isNotEmpty(String str) {
        return str != null && !str.trim().isEmpty();
    }
    
    /**
     * Sanitize string input (trim and remove extra spaces)
     * @param input Input string
     * @return Sanitized string
     */
    public static String sanitizeInput(String input) {
        if (input == null) return null;
        return input.trim().replaceAll("\\s+", " ");
    }
}