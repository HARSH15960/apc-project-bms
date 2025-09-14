package com.banking.dao;

import com.banking.model.Staff;
import java.util.List;

public interface StaffDao {
    Staff findByStaffCode(String staffCode);
    boolean create(Staff staff);
    boolean update(Staff staff);
    boolean delete(int staffId);
    Staff findById(int staffId);
    List<Staff> findAll();
    List<Staff> findAllActive();
    boolean staffCodeExists(String staffCode);
    boolean updateActiveStatus(int staffId, boolean isActive);
}
