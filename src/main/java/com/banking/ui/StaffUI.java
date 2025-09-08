package com.banking.ui;

import com.banking.model.Customer;
import com.banking.model.Staff;
import com.banking.model.Transaction;
import com.banking.service.AuthenticationService;
import com.banking.service.BankingService;
import com.banking.service.CustomerService;
import com.banking.util.ValidationUtil;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

/**
 * Staff UI - handles staff interface and operations
 * Provides menu and functionality for staff users
 */
public class StaffUI {

    private final Scanner scanner;
    private final AuthenticationService authService;
    private final BankingService bankingService;
    private final CustomerService customerService;

    private Staff loggedInStaff;

    public StaffUI() {
        this.scanner = BankingApp.getScanner();
        this.authService = new AuthenticationService();
        this.bankingService = new BankingService();
        this.customerService = new CustomerService();
    }

    /**
     * Show staff login screen
     */
    public void showLoginScreen() {
        System.out.print("Enter Staff Code: ");
        String staffCode = scanner.nextLine().trim();

        System.out.print("Enter Password: ");
        String password = scanner.nextLine().trim();

        // Authenticate staff
        loggedInStaff = authService.authenticateStaff(staffCode, password);

        if (loggedInStaff != null) {
            System.out.println("\n✅ Staff login successful!");
            System.out.println("Welcome, " + loggedInStaff.getFullName() + "!");
            showStaffMenu();
        } else {
            System.out.println("\n❌ Login failed. Invalid staff code or password.");
            System.out.print("Would you like to try again? (y/n): ");
            String retry = scanner.nextLine().trim().toLowerCase();
            if (retry.equals("y") || retry.equals("yes")) {
                showLoginScreen();
            }
        }
    }

    /**
     * Show staff main menu
     */
    private void showStaffMenu() {
        while (loggedInStaff != null) {
            try {
                System.out.println("\n═══════════════════════════════════════");
                System.out.println("         STAFF DASHBOARD");
                System.out.println("═══════════════════════════════════════");
                System.out.println("Staff: " + loggedInStaff.getFullName() + " (" + loggedInStaff.getStaffCode() + ")");
                System.out.println("═══════════════════════════════════════");
                System.out.println("1. Create New Customer Account");
                System.out.println("2. Search Customer");
                System.out.println("3. Deposit to Customer Account");
                System.out.println("4. Withdraw from Customer Account");
                System.out.println("5. View Customer Transaction History");
                System.out.println("6. Update Customer Details");
                System.out.println("7. View All Active Customers");
                System.out.println("8. Logout");
                System.out.println("═══════════════════════════════════════");
                System.out.print("Please select an option (1-8): ");

                String choice = scanner.nextLine().trim();

                switch (choice) {
                    case "1":
                        createNewCustomerAccount();
                        break;
                    case "2":
                        searchCustomerMenu();
                        break;
                    case "3":
                        handleCustomerDeposit();
                        break;
                    case "4":
                        handleCustomerWithdrawal();
                        break;
                    case "5":
                        viewCustomerTransactionHistory();
                        break;
                    case "6":
                        updateCustomerDetails();
                        break;
                    case "7":
                        viewActiveCustomers();
                        break;
                    case "8":
                        System.out.println("\n👋 Staff logging out...");
                        loggedInStaff = null;
                        return;
                    default:
                        System.out.println("❌ Invalid option. Please select 1-8.");
                }

            } catch (Exception e) {
                System.err.println("An error occurred: " + e.getMessage());
                System.out.println("Returning to staff menu...");
            }
        }
    }

    /**
     * Create new customer account
     */
    private void createNewCustomerAccount() {
        System.out.println("\n➕ CREATE NEW CUSTOMER ACCOUNT");
        System.out.println("════════════════════════════════════════════");

        System.out.print("Enter full name: ");
        String fullName = scanner.nextLine().trim();

        System.out.print("Enter email: ");
        String email = scanner.nextLine().trim();

        System.out.print("Enter phone number (10 digits): ");
        String phone = scanner.nextLine().trim();

        System.out.print("Enter address: ");
        String address = scanner.nextLine().trim();

        System.out.print("Enter account type (SAVINGS/CURRENT) [default: SAVINGS]: ");
        String accountType = scanner.nextLine().trim().toUpperCase();
        if (accountType.isEmpty()) {
            accountType = "SAVINGS";
        }

        System.out.print("Enter 4-digit PIN for the account: ");
        String pin = scanner.nextLine().trim();

        System.out.print("Confirm PIN: ");
        String confirmPin = scanner.nextLine().trim();

        if (!pin.equals(confirmPin)) {
            System.out.println("❌ PIN and confirmation PIN do not match.");
            return;
        }

        // Display summary for confirmation
        System.out.println("\n📋 ACCOUNT CREATION SUMMARY");
        System.out.println("════════════════════════════════════════════");
        System.out.println("Full Name: " + fullName);
        System.out.println("Email: " + email);
        System.out.println("Phone: " + phone);
        System.out.println("Address: " + address);
        System.out.println("Account Type: " + accountType);
        System.out.println("Branch: " + loggedInStaff.getBranchCode());
        System.out.println("════════════════════════════════════════════");

        System.out.print("Confirm account creation? (y/n): ");
        String confirm = scanner.nextLine().trim().toLowerCase();

        if (confirm.equals("y") || confirm.equals("yes")) {
            Customer newCustomer = customerService.createCustomerAccount(
                    fullName, email, phone, address, accountType,
                    loggedInStaff.getBranchCode(), pin, loggedInStaff.getId());

            if (newCustomer != null) {
                System.out.println("\n✅ Customer account created successfully!");
                System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
                System.out.println("🎉 ACCOUNT DETAILS");
                System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
                System.out.println("Account Number: " + newCustomer.getAccountNumber());
                System.out.println("Account Holder: " + newCustomer.getFullName());
                System.out.println("Account Type: " + newCustomer.getAccountType());
                System.out.println("Initial Balance: ₹" + newCustomer.getBalance());
                System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
                System.out.println("⚠️  Please note down the account number and PIN!");
            } else {
                System.out.println("\n❌ Failed to create customer account. Please check the details and try again.");
            }
        } else {
            System.out.println("\n🚫 Account creation cancelled.");
        }

        BankingApp.pressEnterToContinue();
    }

    /**
     * Search customer menu (account number / name / email)
     */
    private void searchCustomerMenu() {
        System.out.println("\n🔍 SEARCH CUSTOMER");
        System.out.println("═══════════════════════════════════════════");
        System.out.println("1. Search by Account Number");
        System.out.println("2. Search by Name");
        System.out.println("3. Search by Email");
        System.out.println("═══════════════════════════════════════════");
        System.out.print("Select search type (1-3): ");

        String choice = scanner.nextLine().trim();

        switch (choice) {
            case "1":
                searchByAccountNumber();
                break;
            case "2":
                searchByName();
                break;
            case "3":
                searchByEmail();
                break;
            default:
                System.out.println("❌ Invalid option.");
        }
        BankingApp.pressEnterToContinue();
    }

    /**
     * Handle deposit to customer account by staff
     */
    private void handleCustomerDeposit() {
        System.out.println("\n💰 DEPOSIT TO CUSTOMER ACCOUNT");
        System.out.println("════════════════════════════════════════════");

        System.out.print("Enter customer account number: ");
        String accountNumber = scanner.nextLine().trim().toUpperCase();

        Customer customer = customerService.getCustomerByAccountNumber(accountNumber);
        if (customer == null || !customer.isActive()) {
            System.out.println("❌ Customer account not found or inactive.");
            return;
        }

        System.out.println("Account Holder: " + customer.getFullName());
        System.out.println("Current Balance: ₹" + customer.getBalance());

        System.out.print("Enter amount to deposit: ₹");
        String amountStr = scanner.nextLine().trim();

        BigDecimal amount = ValidationUtil.parseAndValidateAmount(amountStr);
        if (amount == null) {
            System.out.println("❌ Invalid amount.");
            return;
        }

        System.out.print("Enter remarks: ");
        String remarks = scanner.nextLine().trim();
        if (remarks.isEmpty()) {
            remarks = "Cash deposit by staff";
        }

        System.out.print("Confirm deposit of ₹" + amount + "? (y/n): ");
        String confirm = scanner.nextLine().trim().toLowerCase();

        if (confirm.equals("y") || confirm.equals("yes")) {
            boolean success = bankingService.deposit(accountNumber, amount, loggedInStaff.getStaffCode(), remarks);

            if (success) {
                System.out.println("\n✅ Deposit successful!");
                BigDecimal newBalance = bankingService.getAccountBalance(accountNumber);
                System.out.println("New Balance: ₹" + newBalance);
            } else {
                System.out.println("\n❌ Deposit failed.");
            }
        }

        BankingApp.pressEnterToContinue();
    }

    /**
     * Handle withdrawal from customer account by staff
     */
    private void handleCustomerWithdrawal() {
        System.out.println("\n💸 WITHDRAW FROM CUSTOMER ACCOUNT");
        System.out.println("════════════════════════════════════════════");

        System.out.print("Enter customer account number: ");
        String accountNumber = scanner.nextLine().trim().toUpperCase();

        Customer customer = customerService.getCustomerByAccountNumber(accountNumber);
        if (customer == null || !customer.isActive()) {
            System.out.println("❌ Customer account not found or inactive.");
            return;
        }

        System.out.println("Account Holder: " + customer.getFullName());
        System.out.println("Current Balance: ₹" + customer.getBalance());

        System.out.print("Enter amount to withdraw: ₹");
        String amountStr = scanner.nextLine().trim();

        BigDecimal amount = ValidationUtil.parseAndValidateAmount(amountStr);
        if (amount == null) {
            System.out.println("❌ Invalid amount.");
            return;
        }

        System.out.print("Enter remarks: ");
        String remarks = scanner.nextLine().trim();
        if (remarks.isEmpty()) {
            remarks = "Cash withdrawal by staff";
        }

        System.out.print("Confirm withdrawal of ₹" + amount + "? (y/n): ");
        String confirm = scanner.nextLine().trim().toLowerCase();

        if (confirm.equals("y") || confirm.equals("yes")) {
            boolean success = bankingService.withdraw(accountNumber, amount, loggedInStaff.getStaffCode(), remarks);

            if (success) {
                System.out.println("\n✅ Withdrawal successful!");
                BigDecimal newBalance = bankingService.getAccountBalance(accountNumber);
                System.out.println("New Balance: ₹" + newBalance);
            } else {
                System.out.println("\n❌ Withdrawal failed.");
            }
        }

        BankingApp.pressEnterToContinue();
    }

    /**
     * View customer transaction history
     */
    private void viewCustomerTransactionHistory() {
        System.out.print("Enter customer account number: ");
        String accountNumber = scanner.nextLine().trim().toUpperCase();

        Customer customer = customerService.getCustomerByAccountNumber(accountNumber);
        if (customer == null) {
            System.out.println("❌ Customer not found.");
            return;
        }

        System.out.print("Enter number of recent transactions to show (0 for all): ");
        String limitStr = scanner.nextLine().trim();
        int limit = 0;

        try {
            if (!limitStr.isEmpty()) {
                limit = Integer.parseInt(limitStr);
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid number. Showing all transactions.");
        }

        List<Transaction> transactions = customerService.getCustomerTransactionHistory(accountNumber, limit);
        displayTransactionHistory(transactions, customer.getFullName());
    }

    /**
     * Display transaction history in formatted table
     */
    private void displayTransactionHistory(List<Transaction> transactions, String customerName) {
        System.out.println("\n📊 TRANSACTION HISTORY - " + customerName);
        System.out.println("═══════════════════════════════════════════════════════════════════════════════════");

        if (transactions.isEmpty()) {
            System.out.println("No transactions found.");
        } else {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

            System.out.printf("%-20s %-15s %-12s %-15s %-15s %-25s%n",
                    "Transaction ID", "Date & Time", "Type", "Amount", "Balance", "Remarks");
            System.out.println("═══════════════════════════════════════════════════════════════════════════════════");

            for (Transaction txn : transactions) {
                String type = txn.getTransactionType().name().replace("_", " ");
                String amountStr = (txn.getTransactionType() == Transaction.TransactionType.WITHDRAWAL ||
                        txn.getTransactionType() == Transaction.TransactionType.TRANSFER_OUT)
                        ? "-₹" + txn.getAmount() : "+₹" + txn.getAmount();

                System.out.printf("%-20s %-15s %-12s %-15s %-15s %-25s%n",
                        txn.getTransactionId(),
                        txn.getTransactionDate().format(formatter),
                        type,
                        amountStr,
                        "₹" + txn.getBalanceAfter(),
                        txn.getRemarks() != null ? txn.getRemarks() : ""
                );
            }

            System.out.println("═══════════════════════════════════════════════════════════════════════════════════");
            System.out.println("Total transactions: " + transactions.size());
        }

        BankingApp.pressEnterToContinue();
    }

    /**
     * Update customer details
     */
    private void updateCustomerDetails() {
        System.out.print("Enter customer account number: ");
        String accountNumber = scanner.nextLine().trim().toUpperCase();

        Customer customer = customerService.getCustomerByAccountNumber(accountNumber);
        if (customer == null) {
            System.out.println("❌ Customer not found.");
            return;
        }

        System.out.println("\nCurrent Details:");
        displayCustomerSummary(customer);

        System.out.println("\nEnter new details (press Enter to keep current value):");

        System.out.print("Full Name [" + customer.getFullName() + "]: ");
        String newName = scanner.nextLine().trim();
        if (!newName.isEmpty()) {
            customer.setFullName(newName);
        }

        System.out.print("Email [" + customer.getEmail() + "]: ");
        String newEmail = scanner.nextLine().trim();
        if (!newEmail.isEmpty()) {
            customer.setEmail(newEmail);
        }

        System.out.print("Phone [" + customer.getPhone() + "]: ");
        String newPhone = scanner.nextLine().trim();
        if (!newPhone.isEmpty()) {
            customer.setPhone(newPhone);
        }

        System.out.print("Address [" + customer.getAddress() + "]: ");
        String newAddress = scanner.nextLine().trim();
        if (!newAddress.isEmpty()) {
            customer.setAddress(newAddress);
        }

        System.out.print("Update customer details? (y/n): ");
        String confirm = scanner.nextLine().trim().toLowerCase();

        if (confirm.equals("y") || confirm.equals("yes")) {
            boolean success = customerService.updateCustomer(customer);

            if (success) {
                System.out.println("\n✅ Customer details updated successfully!");
            } else {
                System.out.println("\n❌ Failed to update customer details.");
            }
        }

        BankingApp.pressEnterToContinue();
    }

    /**
     * Search by account number
     */
    private void searchByAccountNumber() {
        System.out.print("Enter account number: ");
        String accountNumber = scanner.nextLine().trim().toUpperCase();

        Customer customer = customerService.getCustomerByAccountNumber(accountNumber);
        if (customer != null) {
            displayCustomerSummary(customer);
        } else {
            System.out.println("❌ Customer not found.");
        }
    }

    /**
     * Search by name
     */
    private void searchByName() {
        System.out.print("Enter customer name: ");
        String name = scanner.nextLine().trim();

        List<Customer> customers = customerService.searchCustomersByName(name);
        if (customers.isEmpty()) {
            System.out.println("❌ No customers found.");
        } else {
            customers.forEach(this::displayCustomerSummary);
        }
    }

    /**
     * Search by email
     */
    private void searchByEmail() {
        System.out.print("Enter customer email: ");
        String email = scanner.nextLine().trim();

        List<Customer> customers = customerService.searchCustomersByEmail(email);
        if (customers.isEmpty()) {
            System.out.println("❌ No customers found.");
        } else {
            customers.forEach(this::displayCustomerSummary);
        }
    }

    /**
     * View all active customers
     */
    private void viewActiveCustomers() {
        System.out.println("\n👥 ACTIVE CUSTOMERS");
        System.out.println("══════════════════════════════════════════════════════════════════");

        List<Customer> customers = customerService.getActiveCustomers();

        if (customers.isEmpty()) {
            System.out.println("No active customers found.");
        } else {
            System.out.printf("%-15s %-25s %-30s %-15s%n",
                    "Account Number", "Name", "Email", "Balance");
            System.out.println("══════════════════════════════════════════════════════════════════");

            for (Customer customer : customers) {
                System.out.printf("%-15s %-25s %-30s %-15s%n",
                        customer.getAccountNumber(),
                        customer.getFullName(),
                        customer.getEmail() != null ? customer.getEmail() : "N/A",
                        "₹" + customer.getBalance()
                );
            }
            System.out.println("══════════════════════════════════════════════════════════════════");
            System.out.println("Total active customers: " + customers.size());
        }

        BankingApp.pressEnterToContinue();
    }

    /**
     * Display customer summary information
     */
    private void displayCustomerSummary(Customer customer) {
        System.out.println("\n👤 CUSTOMER SUMMARY");
        System.out.println("════════════════════════════════════════");
        System.out.println("Account Number: " + customer.getAccountNumber());
        System.out.println("Name: " + customer.getFullName());
        System.out.println("Email: " + (customer.getEmail() != null ? customer.getEmail() : "N/A"));
        System.out.println("Phone: " + (customer.getPhone() != null ? customer.getPhone() : "N/A"));
        System.out.println("Balance: ₹" + customer.getBalance());
        System.out.println("Account Type: " + customer.getAccountType());
        System.out.println("Status: " + (customer.isActive() ? "Active" : "Inactive"));
        System.out.println("════════════════════════════════════════");
    }
}