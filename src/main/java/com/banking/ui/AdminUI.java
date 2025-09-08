package com.banking.ui;

import com.banking.model.Admin;
import com.banking.model.Customer;
import com.banking.model.Staff;
import com.banking.service.AuthenticationService;
import com.banking.service.CustomerService;
import com.banking.dao.StaffDao;
import com.banking.dao.impl.StaffDaoImpl;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

/**
 * Admin UI - handles admin interface and operations
 * Provides menu and functionality for admin users
 */
public class AdminUI {
    
    private final Scanner scanner;
    private final AuthenticationService authService;
    private final CustomerService customerService;
    private final StaffDao staffDao;
    
    private Admin loggedInAdmin;
    
    public AdminUI() {
        this.scanner = BankingApp.getScanner();
        this.authService = new AuthenticationService();
        this.customerService = new CustomerService();
        this.staffDao = new StaffDaoImpl();
    }
    
    /**
     * Show admin login screen
     */
    public void showLoginScreen() {
        System.out.print("Enter Admin Username: ");
        String username = scanner.nextLine().trim();
        
        System.out.print("Enter Password: ");
        String password = scanner.nextLine().trim();
        
        // Authenticate admin
        loggedInAdmin = authService.authenticateAdmin(username, password);
        
        if (loggedInAdmin != null) {
            System.out.println("\n✅ Admin login successful!");
            System.out.println("Welcome, " + loggedInAdmin.getFullName() + "!");
            showAdminMenu();
        } else {
            System.out.println("\n❌ Login failed. Invalid username or password.");
            System.out.print("Would you like to try again? (y/n): ");
            String retry = scanner.nextLine().trim().toLowerCase();
            if (retry.equals("y") || retry.equals("yes")) {
                showLoginScreen();
            }
        }
    }
    
    /**
     * Show admin main menu
     */
    private void showAdminMenu() {
        while (loggedInAdmin != null) {
            try {
                System.out.println("\n═══════════════════════════════════════");
                System.out.println("         ADMIN DASHBOARD");
                System.out.println("═══════════════════════════════════════");
                System.out.println("Welcome, " + loggedInAdmin.getFullName());
                System.out.println("═══════════════════════════════════════");
                System.out.println("1. View All Staff");
                System.out.println("2. View All Customers");
                System.out.println("3. Search Customer by Account Number");
                System.out.println("4. Search Customer by Name");
                System.out.println("5. Search Customer by Email");
                System.out.println("6. Activate/Deactivate Customer Account");
                System.out.println("7. View System Statistics");
                System.out.println("8. Logout");
                System.out.println("═══════════════════════════════════════");
                System.out.print("Please select an option (1-8): ");
                
                String choice = scanner.nextLine().trim();
                
                switch (choice) {
                    case "1":
                        viewAllStaff();
                        break;
                    case "2":
                        viewAllCustomers();
                        break;
                    case "3":
                        searchCustomerByAccountNumber();
                        break;
                    case "4":
                        searchCustomerByName();
                        break;
                    case "5":
                        searchCustomerByEmail();
                        break;
                    case "6":
                        manageCustomerStatus();
                        break;
                    case "7":
                        showSystemStats();
                        break;
                    case "8":
                        System.out.println("\n👋 Admin logging out...");
                        loggedInAdmin = null;
                        return;
                    default:
                        System.out.println("❌ Invalid option. Please select 1-8.");
                }
                
            } catch (Exception e) {
                System.err.println("An error occurred: " + e.getMessage());
                System.out.println("Returning to admin menu...");
            }
        }
    }
    
    /**
     * View all staff members
     */
    private void viewAllStaff() {
        System.out.println("\n👥 ALL STAFF MEMBERS");
        System.out.println("════════════════════════════════════════════════════════════════");
        
        List<Staff> staffList = staffDao.findAll();
        
        if (staffList.isEmpty()) {
            System.out.println("No staff members found.");
        } else {
            System.out.printf("%-6s %-12s %-25s %-30s %-12s %-8s%n", 
                "ID", "Staff Code", "Name", "Email", "Phone", "Status");
            System.out.println("════════════════════════════════════════════════════════════════");
            
            for (Staff staff : staffList) {
                System.out.printf("%-6d %-12s %-25s %-30s %-12s %-8s%n",
                    staff.getId(),
                    staff.getStaffCode(),
                    staff.getFullName(),
                    staff.getEmail() != null ? staff.getEmail() : "N/A",
                    staff.getPhone() != null ? staff.getPhone() : "N/A",
                    staff.isActive() ? "Active" : "Inactive"
                );
            }
            System.out.println("════════════════════════════════════════════════════════════════");
            System.out.println("Total staff members: " + staffList.size());
        }
        
        BankingApp.pressEnterToContinue();
    }
    
    /**
     * View all customers
     */
    private void viewAllCustomers() {
        System.out.println("\n👤 ALL CUSTOMERS");
        System.out.println("══════════════════════════════════════════════════════════════════════════════════");
        
        List<Customer> customers = customerService.getAllCustomers();
        
        if (customers.isEmpty()) {
            System.out.println("No customers found.");
        } else {
            System.out.printf("%-6s %-15s %-25s %-30s %-15s %-8s%n", 
                "ID", "Account Number", "Name", "Email", "Balance", "Status");
            System.out.println("══════════════════════════════════════════════════════════════════════════════════");
            
            for (Customer customer : customers) {
                System.out.printf("%-6d %-15s %-25s %-30s %-15s %-8s%n",
                    customer.getId(),
                    customer.getAccountNumber(),
                    customer.getFullName(),
                    customer.getEmail() != null ? customer.getEmail() : "N/A",
                    "₹" + customer.getBalance(),
                    customer.isActive() ? "Active" : "Inactive"
                );
            }
            System.out.println("══════════════════════════════════════════════════════════════════════════════════");
            System.out.println("Total customers: " + customers.size());
        }
        
        BankingApp.pressEnterToContinue();
    }
    
    /**
     * Search customer by account number
     */
    private void searchCustomerByAccountNumber() {
        System.out.println("\n🔍 SEARCH CUSTOMER BY ACCOUNT NUMBER");
        System.out.println("═══════════════════════════════════════════");
        
        System.out.print("Enter account number: ");
        String accountNumber = scanner.nextLine().trim().toUpperCase();
        
        Customer customer = customerService.getCustomerByAccountNumber(accountNumber);
        
        if (customer != null) {
            displayCustomerDetails(customer);
        } else {
            System.out.println("❌ Customer not found with account number: " + accountNumber);
        }
        
        BankingApp.pressEnterToContinue();
    }
    
    /**
     * Search customer by name
     */
    private void searchCustomerByName() {
        System.out.println("\n🔍 SEARCH CUSTOMER BY NAME");
        System.out.println("═══════════════════════════════════════════");
        
        System.out.print("Enter customer name (partial match allowed): ");
        String name = scanner.nextLine().trim();
        
        List<Customer> customers = customerService.searchCustomersByName(name);
        
        if (customers.isEmpty()) {
            System.out.println("❌ No customers found with name containing: " + name);
        } else {
            System.out.println("\n📋 Search Results:");
            System.out.printf("%-6s %-15s %-25s %-30s %-15s %-8s%n", 
                "ID", "Account Number", "Name", "Email", "Balance", "Status");
            System.out.println("══════════════════════════════════════════════════════════════════════════════════");
            
            for (Customer customer : customers) {
                System.out.printf("%-6d %-15s %-25s %-30s %-15s %-8s%n",
                    customer.getId(),
                    customer.getAccountNumber(),
                    customer.getFullName(),
                    customer.getEmail() != null ? customer.getEmail() : "N/A",
                    "₹" + customer.getBalance(),
                    customer.isActive() ? "Active" : "Inactive"
                );
            }
            System.out.println("══════════════════════════════════════════════════════════════════════════════════");
            System.out.println("Found " + customers.size() + " customer(s)");
        }
        
        BankingApp.pressEnterToContinue();
    }
    
    /**
     * Search customer by email
     */
    private void searchCustomerByEmail() {
        System.out.println("\n🔍 SEARCH CUSTOMER BY EMAIL");
        System.out.println("═══════════════════════════════════════════");
        
        System.out.print("Enter customer email: ");
        String email = scanner.nextLine().trim();
        
        List<Customer> customers = customerService.searchCustomersByEmail(email);
        
        if (customers.isEmpty()) {
            System.out.println("❌ No customers found with email: " + email);
        } else {
            System.out.println("\n📋 Search Results:");
            for (Customer customer : customers) {
                displayCustomerDetails(customer);
            }
        }
        
        BankingApp.pressEnterToContinue();
    }
    
    /**
     * Manage customer account status (activate/deactivate)
     */
    private void manageCustomerStatus() {
        System.out.println("\n⚙️ MANAGE CUSTOMER ACCOUNT STATUS");
        System.out.println("═══════════════════════════════════════════");
        
        System.out.print("Enter customer account number: ");
        String accountNumber = scanner.nextLine().trim().toUpperCase();
        
        Customer customer = customerService.getCustomerByAccountNumber(accountNumber);
        
        if (customer == null) {
            System.out.println("❌ Customer not found with account number: " + accountNumber);
            return;
        }
        
        displayCustomerDetails(customer);
        
        System.out.println("\nCurrent Status: " + (customer.isActive() ? "Active" : "Inactive"));
        
        if (customer.isActive()) {
            System.out.print("Do you want to DEACTIVATE this account? (y/n): ");
        } else {
            System.out.print("Do you want to ACTIVATE this account? (y/n): ");
        }
        
        String confirm = scanner.nextLine().trim().toLowerCase();
        
        if (confirm.equals("y") || confirm.equals("yes")) {
            boolean success = customerService.updateCustomerStatus(customer.getId(), !customer.isActive());
            
            if (success) {
                String newStatus = !customer.isActive() ? "activated" : "deactivated";
                System.out.println("\n✅ Account " + newStatus + " successfully!");
            } else {
                System.out.println("\n❌ Failed to update account status.");
            }
        } else {
            System.out.println("\n🚫 Operation cancelled.");
        }
        
        BankingApp.pressEnterToContinue();
    }
    
    /**
     * Show system statistics
     */
    private void showSystemStats() {
        System.out.println("\n📊 SYSTEM STATISTICS");
        System.out.println("═══════════════════════════════════════");
        
        List<Customer> allCustomers = customerService.getAllCustomers();
        List<Customer> activeCustomers = customerService.getActiveCustomers();
        List<Staff> allStaff = staffDao.findAll();
        List<Staff> activeStaff = staffDao.findAllActive();
        
        // Calculate total balance
        BigDecimal totalBalance = allCustomers.stream()
            .map(Customer::getBalance)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        System.out.println("Total Customers       : " + allCustomers.size());
        System.out.println("Active Customers      : " + activeCustomers.size());
        System.out.println("Inactive Customers    : " + (allCustomers.size() - activeCustomers.size()));
        System.out.println("Total Staff Members   : " + allStaff.size());
        System.out.println("Active Staff Members  : " + activeStaff.size());
        System.out.println("Total Bank Balance    : ₹" + totalBalance);
        System.out.println("═══════════════════════════════════════");
        
        BankingApp.pressEnterToContinue();
    }
    
    /**
     * Display customer details in formatted way
     */
    private void displayCustomerDetails(Customer customer) {
        System.out.println("\n👤 CUSTOMER DETAILS");
        System.out.println("═══════════════════════════════════════════");
        System.out.println("Customer ID       : " + customer.getId());
        System.out.println("Account Number    : " + customer.getAccountNumber());
        System.out.println("Full Name         : " + customer.getFullName());
        System.out.println("Email             : " + (customer.getEmail() != null ? customer.getEmail() : "N/A"));
        System.out.println("Phone             : " + (customer.getPhone() != null ? customer.getPhone() : "N/A"));
        System.out.println("Address           : " + (customer.getAddress() != null ? customer.getAddress() : "N/A"));
        System.out.println("Account Type      : " + customer.getAccountType());
        System.out.println("Current Balance   : ₹" + customer.getBalance());
        System.out.println("Branch Code       : " + customer.getBranchCode());
        System.out.println("Account Status    : " + (customer.isActive() ? "Active" : "Inactive"));
        System.out.println("Created Date      : " + (customer.getCreatedAt() != null ? 
            customer.getCreatedAt().format(java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")) : "N/A"));
        System.out.println("═══════════════════════════════════════════");
    }
}
