package com.banking.dao.impl;

import com.banking.dao.TransactionDao;
import com.banking.model.Transaction;
import com.banking.util.DatabaseUtil;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Transaction DAO implementation - handles database operations for transactions
 * Implements all methods defined in TransactionDao interface
 */
public class TransactionDaoImpl implements TransactionDao {
    
    // SQL queries as constants
    private static final String CREATE_TRANSACTION = 
            "INSERT INTO transactions (transaction_id, account_number, transaction_type, amount, " +
            "balance_after, to_account_number, remarks, performed_by) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    
    private static final String FIND_BY_ID = 
            "SELECT * FROM transactions WHERE transaction_id = ?";
    
    private static final String FIND_BY_ACCOUNT_NUMBER = 
            "SELECT * FROM transactions WHERE account_number = ? ORDER BY transaction_date DESC";
    
    private static final String FIND_RECENT_BY_ACCOUNT = 
            "SELECT * FROM transactions WHERE account_number = ? ORDER BY transaction_date DESC LIMIT ?";
    
    private static final String FIND_BY_ACCOUNT_AND_DATE_RANGE = 
            "SELECT * FROM transactions WHERE account_number = ? AND transaction_date BETWEEN ? AND ? " +
            "ORDER BY transaction_date DESC";
    
    private static final String FIND_BY_DATE_RANGE = 
            "SELECT * FROM transactions WHERE transaction_date BETWEEN ? AND ? ORDER BY transaction_date DESC";
    
    private static final String FIND_BY_DATE = 
            "SELECT * FROM transactions WHERE DATE(transaction_date) = ? ORDER BY transaction_date DESC";
    
    private static final String FIND_ALL = 
            "SELECT * FROM transactions ORDER BY transaction_date DESC";
    
    private static final String COUNT_BY_ACCOUNT = 
            "SELECT COUNT(*) FROM transactions WHERE account_number = ?";
    
    private static final String FIND_LAST_BY_ACCOUNT = 
            "SELECT * FROM transactions WHERE account_number = ? ORDER BY transaction_date DESC LIMIT 1";
    
    @Override
    public boolean create(Transaction transaction) {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(CREATE_TRANSACTION)) {
            
            stmt.setString(1, transaction.getTransactionId());
            stmt.setString(2, transaction.getAccountNumber());
            stmt.setString(3, transaction.getTransactionType().name());
            stmt.setBigDecimal(4, transaction.getAmount());
            stmt.setBigDecimal(5, transaction.getBalanceAfter());
            stmt.setString(6, transaction.getToAccountNumber());
            stmt.setString(7, transaction.getRemarks());
            stmt.setString(8, transaction.getPerformedBy());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error creating transaction: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    @Override
    public Transaction findById(String transactionId) {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_ID)) {
            
            stmt.setString(1, transactionId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToTransaction(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error finding transaction by ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
    
    @Override
    public List<Transaction> findByAccountNumber(String accountNumber) {
        List<Transaction> transactions = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_ACCOUNT_NUMBER)) {
            
            stmt.setString(1, accountNumber);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                transactions.add(mapResultSetToTransaction(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding transactions by account: " + e.getMessage());
            e.printStackTrace();
        }
        return transactions;
    }
    
    @Override
    public List<Transaction> findRecentByAccountNumber(String accountNumber, int limit) {
        List<Transaction> transactions = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_RECENT_BY_ACCOUNT)) {
            
            stmt.setString(1, accountNumber);
            stmt.setInt(2, limit);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                transactions.add(mapResultSetToTransaction(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding recent transactions: " + e.getMessage());
            e.printStackTrace();
        }
        return transactions;
    }
    
    @Override
    public List<Transaction> findByAccountNumberAndDateRange(String accountNumber, 
                                                           LocalDateTime startDate, 
                                                           LocalDateTime endDate) {
        List<Transaction> transactions = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_ACCOUNT_AND_DATE_RANGE)) {
            
            stmt.setString(1, accountNumber);
            stmt.setTimestamp(2, Timestamp.valueOf(startDate));
            stmt.setTimestamp(3, Timestamp.valueOf(endDate));
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                transactions.add(mapResultSetToTransaction(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding transactions by date range: " + e.getMessage());
            e.printStackTrace();
        }
        return transactions;
    }
    
    @Override
    public List<Transaction> findByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        List<Transaction> transactions = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_DATE_RANGE)) {
            
            stmt.setTimestamp(1, Timestamp.valueOf(startDate));
            stmt.setTimestamp(2, Timestamp.valueOf(endDate));
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                transactions.add(mapResultSetToTransaction(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding transactions by date range: " + e.getMessage());
            e.printStackTrace();
        }
        return transactions;
    }
    
    @Override
    public List<Transaction> findByDate(LocalDate date) {
        List<Transaction> transactions = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_DATE)) {
            
            stmt.setDate(1, Date.valueOf(date));
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                transactions.add(mapResultSetToTransaction(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding transactions by date: " + e.getMessage());
            e.printStackTrace();
        }
        return transactions;
    }
    
    @Override
    public List<Transaction> findAll() {
        List<Transaction> transactions = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_ALL);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                transactions.add(mapResultSetToTransaction(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding all transactions: " + e.getMessage());
            e.printStackTrace();
        }
        return transactions;
    }
    
    @Override
    public String generateTransactionId() {
        // Generate transaction ID based on current date and timestamp
        // Format: TXNYYYYMMDDhhmmssSSS
        LocalDateTime now = LocalDateTime.now();
        return String.format("TXN%04d%02d%02d%02d%02d%02d%03d",
                now.getYear(),
                now.getMonthValue(),
                now.getDayOfMonth(),
                now.getHour(),
                now.getMinute(),
                now.getSecond(),
                now.getNano() / 1000000); // milliseconds
    }
    
    @Override
    public int countByAccountNumber(String accountNumber) {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(COUNT_BY_ACCOUNT)) {
            
            stmt.setString(1, accountNumber);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error counting transactions: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }
    
    @Override
    public Transaction findLastByAccountNumber(String accountNumber) {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_LAST_BY_ACCOUNT)) {
            
            stmt.setString(1, accountNumber);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToTransaction(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error finding last transaction: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
    
    /**
     * Helper method to map ResultSet to Transaction object
     * @param rs ResultSet from database query
     * @return Transaction object
     * @throws SQLException if database error occurs
     */
    private Transaction mapResultSetToTransaction(ResultSet rs) throws SQLException {
        Transaction transaction = new Transaction();
        transaction.setTransactionId(rs.getString("transaction_id"));
        transaction.setAccountNumber(rs.getString("account_number"));
        transaction.setTransactionType(Transaction.TransactionType.valueOf(rs.getString("transaction_type")));
        transaction.setAmount(rs.getBigDecimal("amount"));
        transaction.setBalanceAfter(rs.getBigDecimal("balance_after"));
        transaction.setToAccountNumber(rs.getString("to_account_number"));
        transaction.setRemarks(rs.getString("remarks"));
        transaction.setPerformedBy(rs.getString("performed_by"));
        
        // Handle timestamp conversion
        Timestamp transactionDate = rs.getTimestamp("transaction_date");
        if (transactionDate != null) {
            transaction.setTransactionDate(transactionDate.toLocalDateTime());
        }
        
        return transaction;
    }
}