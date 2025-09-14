package com.banking.dao;

import com.banking.model.Admin;
import java.util.List;

public interface AdminDao {
    Admin findByUsername(String username);
    boolean create(Admin admin);
    boolean update(Admin admin);
    boolean delete(int adminId);
    Admin findById(int adminId);
    List<Admin> findAll();
    boolean usernameExists(String username);
}
