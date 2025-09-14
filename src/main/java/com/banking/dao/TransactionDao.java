package com.banking.dao;

import com.banking.model.Transaction;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface TransactionDao {
    boolean create(Transaction transaction);
    Transaction findById(String transactionId);
    List<Transaction> findByAccountNumber(String accountNumber);
    List<Transaction> findRecentByAccountNumber(String accountNumber, int limit);
    List<Transaction> findByAccountNumberAndDateRange(String accountNumber, LocalDateTime startDate, LocalDateTime endDate);
    List<Transaction> findByDateRange(LocalDateTime startDate, LocalDateTime endDate);
    List<Transaction> findByDate(LocalDate date);
    List<Transaction> findAll();
    String generateTransactionId();
    int countByAccountNumber(String accountNumber);
    Transaction findLastByAccountNumber(String accountNumber);
}
