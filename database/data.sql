-- Sample data for Banking Management System
-- All passwords and PINs stored as plain text (for demo/testing)

-- Insert sample admin (username: admin, password: admin123)
INSERT INTO admins (username, password_hash, full_name, email) VALUES
('admin', 'admin123', 'System Administrator', 'admin@bank.com');

-- Insert sample staff (staff_code: STAFF001, password: staff123)
INSERT INTO staff (staff_code, password_hash, full_name, email, phone, branch_code) VALUES
('STAFF001', 'staff123', 'John Smith', 'john.smith@bank.com', '9876543210', 'BR001'),
('STAFF002', 'staff456', 'Sarah Johnson', 'sarah.johnson@bank.com', '9876543211', 'BR001');

-- Insert sample customers (account_number format: BR001XXXXXXX, PIN: 1234 for all)
INSERT INTO customers (account_number, pin_hash, full_name, email, phone, address, balance, account_type, branch_code, created_by) VALUES
('BR0010001001', '1234', 'Alice Brown', 'alice.brown@email.com', '9123456789', '123 Main St, City', 25000.00, 'SAVINGS', 'BR001', 1),
('BR0010001002', '1234', 'Bob Wilson', 'bob.wilson@email.com', '9123456790', '456 Oak Ave, City', 15000.00, 'CURRENT', 'BR001', 1),
('BR0010001003', '1234', 'Carol Davis', 'carol.davis@email.com', '9123456791', '789 Pine Rd, City', 50000.00, 'SAVINGS', 'BR001', 2),
('BR0010001004', '1234', 'David Miller', 'david.miller@email.com', '9123456792', '321 Elm St, City', 8000.00, 'SAVINGS', 'BR001', 2);

-- Insert sample transactions
INSERT INTO transactions (transaction_id, account_number, transaction_type, amount, balance_after, remarks, performed_by) VALUES
('TXN20241201001', 'BR0010001001', 'DEPOSIT', 25000.00, 25000.00, 'Initial deposit', 'STAFF001'),
('TXN20241201002', 'BR0010001002', 'DEPOSIT', 15000.00, 15000.00, 'Initial deposit', 'STAFF001'),
('TXN20241201003', 'BR0010001003', 'DEPOSIT', 50000.00, 50000.00, 'Initial deposit', 'STAFF002'),
('TXN20241201004', 'BR0010001004', 'DEPOSIT', 10000.00, 10000.00, 'Initial deposit', 'STAFF002'),
('TXN20241201005', 'BR0010001004', 'WITHDRAWAL', 2000.00, 8000.00, 'ATM withdrawal', 'BR0010001004'),
('TXN20241201006', 'BR0010001001', 'TRANSFER_OUT', 5000.00, 20000.00, 'Transfer to BR0010001002', 'BR0010001001'),
('TXN20241201007', 'BR0010001002', 'TRANSFER_IN', 5000.00, 20000.00, 'Transfer from BR0010001001', 'BR0010001001');
