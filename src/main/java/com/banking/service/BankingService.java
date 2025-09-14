package com.banking.service;

import com.banking.dao.CustomerDao;
import com.banking.dao.TransactionDao;
import com.banking.dao.impl.CustomerDaoImpl;
import com.banking.dao.impl.TransactionDaoImpl;
import com.banking.model.Customer;
import com.banking.model.Transaction;
import com.banking.util.DatabaseUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;

public class BankingService {

    private final CustomerDao customerDao;
    private final TransactionDao transactionDao;

    private static final BigDecimal MIN_TRANSACTION_AMOUNT = new BigDecimal("1.00");
    private static final BigDecimal MAX_WITHDRAWAL_AMOUNT = new BigDecimal("50000.00");
    private static final BigDecimal MAX_TRANSFER_AMOUNT = new BigDecimal("100000.00");
    private static final BigDecimal MIN_BALANCE_REQUIRED = new BigDecimal("100.00");

    public BankingService() {
        this.customerDao = new CustomerDaoImpl();
        this.transactionDao = new TransactionDaoImpl();
    }

    public boolean deposit(String accountNumber, BigDecimal amount, String performedBy, String remarks) {
        if (accountNumber == null || amount == null || performedBy == null) {
            System.out.println("Invalid input parameters for deposit");
            return false;
        }

        if (amount.compareTo(MIN_TRANSACTION_AMOUNT) < 0) {
            System.out.println("Minimum deposit amount is " + MIN_TRANSACTION_AMOUNT);
            return false;
        }

        try (Connection conn = DatabaseUtil.getConnection()) {
            conn.setAutoCommit(false);

            try {
                Customer customer = customerDao.findByAccountNumber(accountNumber);
                if (customer == null || !customer.isActive()) {
                    System.out.println("Account not found or inactive: " + accountNumber);
                    conn.rollback();
                    return false;
                }

                BigDecimal newBalance = customer.getBalance().add(amount);
                boolean balanceUpdated = customerDao.updateBalance(accountNumber, newBalance);
                if (!balanceUpdated) {
                    System.out.println("Failed to update balance");
                    conn.rollback();
                    return false;
                }

                Transaction transaction = new Transaction();
                transaction.setTransactionId(transactionDao.generateTransactionId());
                transaction.setAccountNumber(accountNumber);
                transaction.setTransactionType(Transaction.TransactionType.DEPOSIT);
                transaction.setAmount(amount);
                transaction.setBalanceAfter(newBalance);
                transaction.setRemarks(remarks != null ? remarks : "Cash deposit");
                transaction.setPerformedBy(performedBy);

                boolean transactionCreated = transactionDao.create(transaction);
                if (!transactionCreated) {
                    System.out.println("Failed to create transaction record");
                    conn.rollback();
                    return false;
                }

                conn.commit();
                System.out.println("Deposit successful: " + amount + " to account " + accountNumber);
                return true;

            } catch (Exception e) {
                conn.rollback();
                System.err.println("Error during deposit: " + e.getMessage());
                e.printStackTrace();
                return false;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.err.println("Database connection error during deposit: " + e.getMessage());
            return false;
        }
    }

    public boolean withdraw(String accountNumber, BigDecimal amount, String performedBy, String remarks) {
        if (accountNumber == null || amount == null || performedBy == null) {
            System.out.println("Invalid input parameters for withdrawal");
            return false;
        }

        if (amount.compareTo(MIN_TRANSACTION_AMOUNT) < 0) {
            System.out.println("Minimum withdrawal amount is " + MIN_TRANSACTION_AMOUNT);
            return false;
        }

        if (amount.compareTo(MAX_WITHDRAWAL_AMOUNT) > 0) {
            System.out.println("Maximum withdrawal amount is " + MAX_WITHDRAWAL_AMOUNT);
            return false;
        }

        try (Connection conn = DatabaseUtil.getConnection()) {
            conn.setAutoCommit(false);

            try {
                Customer customer = customerDao.findByAccountNumber(accountNumber);
                if (customer == null || !customer.isActive()) {
                    System.out.println("Account not found or inactive: " + accountNumber);
                    conn.rollback();
                    return false;
                }

                BigDecimal newBalance = customer.getBalance().subtract(amount);
                if (newBalance.compareTo(MIN_BALANCE_REQUIRED) < 0) {
                    System.out.println("Insufficient balance. Minimum balance required: " + MIN_BALANCE_REQUIRED);
                    System.out.println("Current balance: " + customer.getBalance() + ", Withdrawal amount: " + amount);
                    conn.rollback();
                    return false;
                }

                boolean balanceUpdated = customerDao.updateBalance(accountNumber, newBalance);
                if (!balanceUpdated) {
                    System.out.println("Failed to update balance");
                    conn.rollback();
                    return false;
                }

                Transaction transaction = new Transaction();
                transaction.setTransactionId(transactionDao.generateTransactionId());
                transaction.setAccountNumber(accountNumber);
                transaction.setTransactionType(Transaction.TransactionType.WITHDRAWAL);
                transaction.setAmount(amount);
                transaction.setBalanceAfter(newBalance);
                transaction.setRemarks(remarks != null ? remarks : "Cash withdrawal");
                transaction.setPerformedBy(performedBy);

                boolean transactionCreated = transactionDao.create(transaction);
                if (!transactionCreated) {
                    System.out.println("Failed to create transaction record");
                    conn.rollback();
                    return false;
                }

                conn.commit();
                System.out.println("Withdrawal successful: " + amount + " from account " + accountNumber);
                return true;

            } catch (Exception e) {
                conn.rollback();
                System.err.println("Error during withdrawal: " + e.getMessage());
                e.printStackTrace();
                return false;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.err.println("Database connection error during withdrawal: " + e.getMessage());
            return false;
        }
    }

    public boolean transfer(String fromAccount, String toAccount, BigDecimal amount,
                            String performedBy, String remarks) {
        if (fromAccount == null || toAccount == null || amount == null || performedBy == null) {
            return false;
        }

        if (fromAccount.equals(toAccount)) {
            return false;
        }

        if (amount.compareTo(MIN_TRANSACTION_AMOUNT) < 0 || amount.compareTo(MAX_TRANSFER_AMOUNT) > 0) {
            return false;
        }

        try (Connection conn = DatabaseUtil.getConnection()) {
            conn.setAutoCommit(false);

            try {
                Customer fromCustomer = customerDao.findByAccountNumber(fromAccount);
                if (fromCustomer == null || !fromCustomer.isActive()) {
                    conn.rollback();
                    return false;
                }

                Customer toCustomer = customerDao.findByAccountNumber(toAccount);
                if (toCustomer == null || !toCustomer.isActive()) {
                    conn.rollback();
                    return false;
                }

                BigDecimal fromNewBalance = fromCustomer.getBalance().subtract(amount);
                if (fromNewBalance.compareTo(MIN_BALANCE_REQUIRED) < 0) {
                    conn.rollback();
                    return false;
                }

                BigDecimal toNewBalance = toCustomer.getBalance().add(amount);

                boolean fromBalanceUpdated = customerDao.updateBalance(fromAccount, fromNewBalance);
                if (!fromBalanceUpdated) {
                    conn.rollback();
                    return false;
                }

                boolean toBalanceUpdated = customerDao.updateBalance(toAccount, toNewBalance);
                if (!toBalanceUpdated) {
                    conn.rollback();
                    return false;
                }

                Transaction outTransaction = new Transaction();
                outTransaction.setTransactionId(transactionDao.generateTransactionId());
                outTransaction.setAccountNumber(fromAccount);
                outTransaction.setTransactionType(Transaction.TransactionType.TRANSFER_OUT);
                outTransaction.setAmount(amount);
                outTransaction.setBalanceAfter(fromNewBalance);
                outTransaction.setToAccountNumber(toAccount);
                outTransaction.setRemarks(remarks != null ? remarks : "Transfer to " + toAccount);
                outTransaction.setPerformedBy(performedBy);

                boolean outTransactionCreated = transactionDao.create(outTransaction);
                if (!outTransactionCreated) {
                    conn.rollback();
                    return false;
                }

                Transaction inTransaction = new Transaction();
                inTransaction.setTransactionId(transactionDao.generateTransactionId());
                inTransaction.setAccountNumber(toAccount);
                inTransaction.setTransactionType(Transaction.TransactionType.TRANSFER_IN);
                inTransaction.setAmount(amount);
                inTransaction.setBalanceAfter(toNewBalance);
                inTransaction.setToAccountNumber(fromAccount);
                inTransaction.setRemarks(remarks != null ? remarks : "Transfer from " + fromAccount);
                inTransaction.setPerformedBy(performedBy);

                boolean inTransactionCreated = transactionDao.create(inTransaction);
                if (!inTransactionCreated) {
                    conn.rollback();
                    return false;
                }

                conn.commit();
                return true;

            } catch (Exception e) {
                conn.rollback();
                e.printStackTrace();
                return false;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            return false;
        }
    }

    public BigDecimal getAccountBalance(String accountNumber) {
        try {
            Customer customer = customerDao.findByAccountNumber(accountNumber);
            return customer != null ? customer.getBalance() : null;
        } catch (Exception e) {
            return null;
        }
    }

    public boolean isAccountActive(String accountNumber) {
        try {
            Customer customer = customerDao.findByAccountNumber(accountNumber);
            return customer != null && customer.isActive();
        } catch (Exception e) {
            return false;
        }
    }
}
