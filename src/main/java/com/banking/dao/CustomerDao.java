package com.banking.dao;

import com.banking.model.Customer;
import java.math.BigDecimal;
import java.util.List;

public interface CustomerDao {
    Customer findByAccountNumber(String accountNumber);
    boolean create(Customer customer);
    boolean update(Customer customer);
    boolean delete(int customerId);
    Customer findById(int customerId);
    List<Customer> findAll();
    List<Customer> findAllActive();
    List<Customer> findByNameContaining(String name);
    List<Customer> findByEmail(String email);
    boolean updateBalance(String accountNumber, BigDecimal newBalance);
    boolean accountNumberExists(String accountNumber);
    boolean updateActiveStatus(int customerId, boolean isActive);
    String generateAccountNumber(String branchCode);
}
