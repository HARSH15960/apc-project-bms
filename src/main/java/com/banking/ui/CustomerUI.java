package com.banking.ui;

import com.banking.model.Customer;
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
 * Customer UI - handles customer interface and operations
 * Provides menu and functionality for customer users
 */
public class CustomerUI {
    
    private final Scanner scanner;
    private final AuthenticationService authService;
    private final BankingService bankingService;
    private final CustomerService customerService;
    
    private Customer loggedInCustomer;
    
    public CustomerUI() {
        this.scanner = BankingApp.getScanner();
        this.authService = new AuthenticationService();
        this.bankingService = new BankingService();
        this.customerService = new CustomerService();
    }
    
    /**
     * Show customer login screen
     */
    public void showLoginScreen() {
        System.out.print("Enter Account Number: ");
        String accountNumber = scanner.nextLine().trim().toUpperCase();
        
        System.out.print("Enter PIN: ");
        String pin = scanner.nextLine().trim();
        
        // Authenticate customer
        loggedInCustomer = authService.authenticateCustomer(accountNumber, pin);
        
        if (loggedInCustomer != null) {
            System.out.println("\n✅ Login successful!");
            System.out.println("Welcome, " + loggedInCustomer.getFullName() + "!");
            showCustomerMenu();
        } else {
            System.out.println("\n❌ Login failed. Invalid account number or PIN.");
            System.out.print("Would you like to try again? (y/n): ");
            String retry = scanner.nextLine().trim().toLowerCase();
            if (retry.equals("y") || retry.equals("yes")) {
                showLoginScreen();
            }
        }
    }
    
    /**
     * Show customer main menu
     */
    private void showCustomerMenu() {
        while (loggedInCustomer != null) {
            try {
                System.out.println("\n═══════════════════════════════════════");
                System.out.println("         CUSTOMER DASHBOARD");
                System.out.println("═══════════════════════════════════════");
                System.out.println("Account: " + loggedInCustomer.getAccountNumber());
                System.out.println("Name: " + loggedInCustomer.getFullName());
                System.out.println("═══════════════════════════════════════");
                System.out.println("1. View Account Details & Balance");
                System.out.println("2. Deposit Money");
                System.out.println("3. Withdraw Money");
                System.out.println("4. Transfer Money");
                System.out.println("5. View Transaction History");
                System.out.println("6. View Mini Statement (Last 10)");
                System.out.println("7. Change PIN");
                System.out.println("8. Logout");
                System.out.println("═══════════════════════════════════════");
                System.out.print("Please select an option (1-8): ");
                
                String choice = scanner.nextLine().trim();
                
                switch (choice) {
                    case "1":
                        showAccountDetails();
                        break;
                    case "2":
                        handleDeposit();
                        break;
                    case "3":
                        handleWithdrawal();
                        break;
                    case "4":
                        handleTransfer();
                        break;
                    case "5":
                        showTransactionHistory(0); // All transactions
                        break;
                    case "6":
                        showTransactionHistory(10); // Last 10 transactions
                        break;
                    case "7":
                        handleChangePin();
                        break;
                    case "8":
                        System.out.println("\n👋 Logging out...");
                        loggedInCustomer = null;
                        return;
                    default:
                        System.out.println("❌ Invalid option. Please select 1-8.");
                }
                
            } catch (Exception e) {
                System.err.println("An error occurred: " + e.getMessage());
                System.out.println("Returning to customer menu...");
            }
        }
    }
    
    /**
     * Show account details and current balance
     */
    private void showAccountDetails() {
        // Refresh customer data to get latest balance
        Customer current = customerService.getCustomerByAccountNumber(loggedInCustomer.getAccountNumber());
        if (current != null) {
            loggedInCustomer = current;
        }
        
        System.out.println("\n💳 ACCOUNT DETAILS");
        System.out.println("══════════════════════════════════════════");
        System.out.println("Account Number    : " + loggedInCustomer.getAccountNumber());
        System.out.println("Account Holder    : " + loggedInCustomer.getFullName());
        System.out.println("Account Type      : " + loggedInCustomer.getAccountType());
        System.out.println("Current Balance   : ₹" + loggedInCustomer.getBalance());
        System.out.println("Email             : " + loggedInCustomer.getEmail());
        System.out.println("Phone             : " + loggedInCustomer.getPhone());
        System.out.println("Branch Code       : " + loggedInCustomer.getBranchCode());
        System.out.println("Account Status    : " + (loggedInCustomer.isActive() ? "Active" : "Inactive"));
        System.out.println("══════════════════════════════════════════");
        
        BankingApp.pressEnterToContinue();
    }
    
    /**
     * Handle customer deposit (simulated)
     */
    private void handleDeposit() {
        System.out.println("\n💰 DEPOSIT MONEY");
        System.out.println("═══════════════════════════════════════");
        
        System.out.print("Enter amount to deposit: ₹");
        String amountStr = scanner.nextLine().trim();
        
        BigDecimal amount = ValidationUtil.parseAndValidateAmount(amountStr);
        if (amount == null) {
            System.out.println("❌ Invalid amount. Please enter a valid positive number.");
            return;
        }
        
        System.out.print("Enter remarks (optional): ");
        String remarks = scanner.nextLine().trim();
        if (remarks.isEmpty()) {
            remarks = "Self deposit";
        }
        
        // Confirm transaction
        System.out.println("\n📋 TRANSACTION SUMMARY");
        System.out.println("Account Number: " + loggedInCustomer.getAccountNumber());
        System.out.println("Deposit Amount: ₹" + amount);
        System.out.println("Remarks: " + remarks);
        
        System.out.print("\nConfirm deposit? (y/n): ");
        String confirm = scanner.nextLine().trim().toLowerCase();
        
        if (confirm.equals("y") || confirm.equals("yes")) {
            boolean success = bankingService.deposit(
                loggedInCustomer.getAccountNumber(), 
                amount, 
                loggedInCustomer.getAccountNumber(), // Self deposit
                remarks
            );
            
            if (success) {
                // Update current balance
                BigDecimal newBalance = bankingService.getAccountBalance(loggedInCustomer.getAccountNumber());
                loggedInCustomer.setBalance(newBalance);
                
                System.out.println("\n✅ Deposit successful!");
                System.out.println("Amount Deposited: ₹" + amount);
                System.out.println("New Balance: ₹" + newBalance);
            } else {
                System.out.println("\n❌ Deposit failed. Please try again.");
            }
        } else {
            System.out.println("\n🚫 Deposit cancelled.");
        }
        
        BankingApp.pressEnterToContinue();
    }
    
    /**
     * Handle customer withdrawal
     */
    private void handleWithdrawal() {
        System.out.println("\n💸 WITHDRAW MONEY");
        System.out.println("═══════════════════════════════════════");
        System.out.println("Current Balance: ₹" + loggedInCustomer.getBalance());
        
        System.out.print("Enter amount to withdraw: ₹");
        String amountStr = scanner.nextLine().trim();
        
        BigDecimal amount = ValidationUtil.parseAndValidateAmount(amountStr);
        if (amount == null) {
            System.out.println("❌ Invalid amount. Please enter a valid positive number.");
            return;
        }
        
        System.out.print("Enter remarks (optional): ");
        String remarks = scanner.nextLine().trim();
        if (remarks.isEmpty()) {
            remarks = "Self withdrawal";
        }
        
        // Confirm transaction
        System.out.println("\n📋 TRANSACTION SUMMARY");
        System.out.println("Account Number: " + loggedInCustomer.getAccountNumber());
        System.out.println("Withdrawal Amount: ₹" + amount);
        System.out.println("Current Balance: ₹" + loggedInCustomer.getBalance());
        System.out.println("Remarks: " + remarks);
        
        System.out.print("\nConfirm withdrawal? (y/n): ");
        String confirm = scanner.nextLine().trim().toLowerCase();
        
        if (confirm.equals("y") || confirm.equals("yes")) {
            boolean success = bankingService.withdraw(
                loggedInCustomer.getAccountNumber(), 
                amount, 
                loggedInCustomer.getAccountNumber(), // Self withdrawal
                remarks
            );
            
            if (success) {
                // Update current balance
                BigDecimal newBalance = bankingService.getAccountBalance(loggedInCustomer.getAccountNumber());
                loggedInCustomer.setBalance(newBalance);
                
                System.out.println("\n✅ Withdrawal successful!");
                System.out.println("Amount Withdrawn: ₹" + amount);
                System.out.println("New Balance: ₹" + newBalance);
            } else {
                System.out.println("\n❌ Withdrawal failed. Please check your balance and try again.");
            }
        } else {
            System.out.println("\n🚫 Withdrawal cancelled.");
        }
        
        BankingApp.pressEnterToContinue();
    }
    
    /**
     * Handle money transfer to another account
     */
    private void handleTransfer() {
        System.out.println("\n💳 TRANSFER MONEY");
        System.out.println("═══════════════════════════════════════");
        System.out.println("Current Balance: ₹" + loggedInCustomer.getBalance());
        
        System.out.print("Enter destination account number: ");
        String toAccount = scanner.nextLine().trim().toUpperCase();
        
        // Validate destination account format
        if (!ValidationUtil.isValidAccountNumber(toAccount)) {
            System.out.println("❌ Invalid account number format. Must be in format: BR + 10 digits");
            return;
        }
        
        // Check if destination account exists and is active
        if (!bankingService.isAccountActive(toAccount)) {
            System.out.println("❌ Destination account not found or inactive.");
            return;
        }
        
        // Get destination account details for confirmation
        Customer destinationCustomer = customerService.getCustomerByAccountNumber(toAccount);
        if (destinationCustomer == null) {
            System.out.println("❌ Unable to get destination account details.");
            return;
        }
        
        System.out.println("Destination Account Holder: " + destinationCustomer.getFullName());
        
        System.out.print("Enter amount to transfer: ₹");
        String amountStr = scanner.nextLine().trim();
        
        BigDecimal amount = ValidationUtil.parseAndValidateAmount(amountStr);
        if (amount == null) {
            System.out.println("❌ Invalid amount. Please enter a valid positive number.");
            return;
        }
        
        System.out.print("Enter transfer remarks (optional): ");
        String remarks = scanner.nextLine().trim();
        if (remarks.isEmpty()) {
            remarks = "Fund transfer";
        }
        
        // Confirm transaction
        System.out.println("\n📋 TRANSFER SUMMARY");
        System.out.println("From Account: " + loggedInCustomer.getAccountNumber() + " (" + loggedInCustomer.getFullName() + ")");
        System.out.println("To Account: " + toAccount + " (" + destinationCustomer.getFullName() + ")");
        System.out.println("Transfer Amount: ₹" + amount);
        System.out.println("Current Balance: ₹" + loggedInCustomer.getBalance());
        System.out.println("Remarks: " + remarks);
        
        System.out.print("\nConfirm transfer? (y/n): ");
        String confirm = scanner.nextLine().trim().toLowerCase();
        
        if (confirm.equals("y") || confirm.equals("yes")) {
            boolean success = bankingService.transfer(
                loggedInCustomer.getAccountNumber(),
                toAccount,
                amount,
                loggedInCustomer.getAccountNumber(), // Performed by customer
                remarks
            );
            
            if (success) {
                // Update current balance
                BigDecimal newBalance = bankingService.getAccountBalance(loggedInCustomer.getAccountNumber());
                loggedInCustomer.setBalance(newBalance);
                
                System.out.println("\n✅ Transfer successful!");
                System.out.println("Amount Transferred: ₹" + amount);
                System.out.println("To: " + destinationCustomer.getFullName() + " (" + toAccount + ")");
                System.out.println("New Balance: ₹" + newBalance);
            } else {
                System.out.println("\n❌ Transfer failed. Please check your balance and try again.");
            }
        } else {
            System.out.println("\n🚫 Transfer cancelled.");
        }
        
        BankingApp.pressEnterToContinue();
    }
    
    /**
     * Show transaction history
     * @param limit Number of transactions to show (0 for all)
     */
    private void showTransactionHistory(int limit) {
        String title = limit > 0 ? "MINI STATEMENT (Last " + limit + " transactions)" : "TRANSACTION HISTORY";
        System.out.println("\n📊 " + title);
        System.out.println("═══════════════════════════════════════════════════════════════════");
        
        List<Transaction> transactions = customerService.getCustomerTransactionHistory(
            loggedInCustomer.getAccountNumber(), limit);
        
        if (transactions.isEmpty()) {
            System.out.println("No transactions found.");
        } else {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
            
            System.out.printf("%-20s %-12s %-15s %-15s %-20s%n", 
                "Date & Time", "Type", "Amount", "Balance", "Remarks");
            System.out.println("═══════════════════════════════════════════════════════════════════");
            
            for (Transaction txn : transactions) {
                String type = txn.getTransactionType().name().replace("_", " ");
                String amountStr = (txn.getTransactionType() == Transaction.TransactionType.WITHDRAWAL ||
                                 txn.getTransactionType() == Transaction.TransactionType.TRANSFER_OUT) 
                                 ? "-₹" + txn.getAmount() : "+₹" + txn.getAmount();
                
                System.out.printf("%-20s %-12s %-15s %-15s %-20s%n",
                    txn.getTransactionDate().format(formatter),
                    type,
                    amountStr,
                    "₹" + txn.getBalanceAfter(),
                    txn.getRemarks() != null ? txn.getRemarks() : ""
                );
            }
            
            System.out.println("═══════════════════════════════════════════════════════════════════");
            System.out.println("Total transactions: " + transactions.size());
        }
        
        BankingApp.pressEnterToContinue();
    }
    
    /**
     * Handle PIN change
     */
    private void handleChangePin() {
        System.out.println("\n🔐 CHANGE PIN");
        System.out.println("═══════════════════════════════════════");
        
        System.out.print("Enter current PIN: ");
        String currentPin = scanner.nextLine().trim();
        
        System.out.print("Enter new PIN (4 digits): ");
        String newPin = scanner.nextLine().trim();
        
        System.out.print("Confirm new PIN: ");
        String confirmPin = scanner.nextLine().trim();
        
        if (!newPin.equals(confirmPin)) {
            System.out.println("❌ New PIN and confirmation PIN do not match.");
            return;
        }
        
        boolean success = authService.changeCustomerPin(
            loggedInCustomer.getAccountNumber(), 
            currentPin, 
            newPin
        );
        
        if (success) {
            System.out.println("\n✅ PIN changed successfully!");
            System.out.println("Please remember your new PIN for future logins.");
        } else {
            System.out.println("\n❌ PIN change failed. Please check your current PIN and try again.");
        }
        
        BankingApp.pressEnterToContinue();
    }
}