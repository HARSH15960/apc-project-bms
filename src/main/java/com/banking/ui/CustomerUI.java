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
    
    public void showLoginScreen() {
        System.out.print("Enter Account Number: ");
        String accountNumber = scanner.nextLine().trim().toUpperCase();
        
        System.out.print("Enter PIN: ");
        String pin = scanner.nextLine().trim();
        
        loggedInCustomer = authService.authenticateCustomer(accountNumber, pin);
        
        if (loggedInCustomer != null) {
            System.out.println("Login successful!");
            System.out.println("Welcome, " + loggedInCustomer.getFullName() + "!");
            showCustomerMenu();
        } else {
            System.out.println("Login failed. Invalid account number or PIN.");
            System.out.print("Would you like to try again? (y/n): ");
            String retry = scanner.nextLine().trim().toLowerCase();
            if (retry.equals("y") || retry.equals("yes")) {
                showLoginScreen();
            }
        }
    }
    
    private void showCustomerMenu() {
        while (loggedInCustomer != null) {
            try {
                System.out.println("\nCUSTOMER DASHBOARD");
                System.out.println("Account: " + loggedInCustomer.getAccountNumber());
                System.out.println("Name: " + loggedInCustomer.getFullName());
                System.out.println("1. View Account Details & Balance");
                System.out.println("2. Deposit Money");
                System.out.println("3. Withdraw Money");
                System.out.println("4. Transfer Money");
                System.out.println("5. View Transaction History");
                System.out.println("6. View Mini Statement (Last 10)");
                System.out.println("7. Change PIN");
                System.out.println("8. Logout");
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
                        showTransactionHistory(0);
                        break;
                    case "6":
                        showTransactionHistory(10);
                        break;
                    case "7":
                        handleChangePin();
                        break;
                    case "8":
                        System.out.println("Logging out...");
                        loggedInCustomer = null;
                        return;
                    default:
                        System.out.println("Invalid option. Please select 1-8.");
                }
                
            } catch (Exception e) {
                System.err.println("An error occurred: " + e.getMessage());
                System.out.println("Returning to customer menu...");
            }
        }
    }
    
    private void showAccountDetails() {
        Customer current = customerService.getCustomerByAccountNumber(loggedInCustomer.getAccountNumber());
        if (current != null) {
            loggedInCustomer = current;
        }
        
        System.out.println("ACCOUNT DETAILS");
        System.out.println("Account Number    : " + loggedInCustomer.getAccountNumber());
        System.out.println("Account Holder    : " + loggedInCustomer.getFullName());
        System.out.println("Account Type      : " + loggedInCustomer.getAccountType());
        System.out.println("Current Balance   : ₹" + loggedInCustomer.getBalance());
        System.out.println("Email             : " + loggedInCustomer.getEmail());
        System.out.println("Phone             : " + loggedInCustomer.getPhone());
        System.out.println("Branch Code       : " + loggedInCustomer.getBranchCode());
        System.out.println("Account Status    : " + (loggedInCustomer.isActive() ? "Active" : "Inactive"));
        
        BankingApp.pressEnterToContinue();
    }
    
    private void handleDeposit() {
        System.out.print("Enter amount to deposit: ₹");
        String amountStr = scanner.nextLine().trim();
        
        BigDecimal amount = ValidationUtil.parseAndValidateAmount(amountStr);
        if (amount == null) {
            System.out.println("Invalid amount. Please enter a valid positive number.");
            return;
        }
        
        System.out.print("Enter remarks (optional): ");
        String remarks = scanner.nextLine().trim();
        if (remarks.isEmpty()) {
            remarks = "Self deposit";
        }
        
        System.out.print("Confirm deposit? (y/n): ");
        String confirm = scanner.nextLine().trim().toLowerCase();
        
        if (confirm.equals("y") || confirm.equals("yes")) {
            boolean success = bankingService.deposit(
                loggedInCustomer.getAccountNumber(), 
                amount, 
                loggedInCustomer.getAccountNumber(),
                remarks
            );
            
            if (success) {
                BigDecimal newBalance = bankingService.getAccountBalance(loggedInCustomer.getAccountNumber());
                loggedInCustomer.setBalance(newBalance);
                System.out.println("Deposit successful! New Balance: ₹" + newBalance);
            } else {
                System.out.println("Deposit failed. Please try again.");
            }
        } else {
            System.out.println("Deposit cancelled.");
        }
        
        BankingApp.pressEnterToContinue();
    }
    
    private void handleWithdrawal() {
        System.out.println("Current Balance: ₹" + loggedInCustomer.getBalance());
        
        System.out.print("Enter amount to withdraw: ₹");
        String amountStr = scanner.nextLine().trim();
        
        BigDecimal amount = ValidationUtil.parseAndValidateAmount(amountStr);
        if (amount == null) {
            System.out.println("Invalid amount. Please enter a valid positive number.");
            return;
        }
        
        System.out.print("Enter remarks (optional): ");
        String remarks = scanner.nextLine().trim();
        if (remarks.isEmpty()) {
            remarks = "Self withdrawal";
        }
        
        System.out.print("Confirm withdrawal? (y/n): ");
        String confirm = scanner.nextLine().trim().toLowerCase();
        
        if (confirm.equals("y") || confirm.equals("yes")) {
            boolean success = bankingService.withdraw(
                loggedInCustomer.getAccountNumber(), 
                amount, 
                loggedInCustomer.getAccountNumber(),
                remarks
            );
            
            if (success) {
                BigDecimal newBalance = bankingService.getAccountBalance(loggedInCustomer.getAccountNumber());
                loggedInCustomer.setBalance(newBalance);
                System.out.println("Withdrawal successful! New Balance: ₹" + newBalance);
            } else {
                System.out.println("Withdrawal failed. Please check your balance and try again.");
            }
        } else {
            System.out.println("Withdrawal cancelled.");
        }
        
        BankingApp.pressEnterToContinue();
    }
    
    private void handleTransfer() {
        System.out.println("Current Balance: ₹" + loggedInCustomer.getBalance());
        
        System.out.print("Enter destination account number: ");
        String toAccount = scanner.nextLine().trim().toUpperCase();
        
        if (!ValidationUtil.isValidAccountNumber(toAccount)) {
            System.out.println("Invalid account number format.");
            return;
        }
        
        if (!bankingService.isAccountActive(toAccount)) {
            System.out.println("Destination account not found or inactive.");
            return;
        }
        
        Customer destinationCustomer = customerService.getCustomerByAccountNumber(toAccount);
        if (destinationCustomer == null) {
            System.out.println("Unable to get destination account details.");
            return;
        }
        
        System.out.print("Enter amount to transfer: ₹");
        String amountStr = scanner.nextLine().trim();
        
        BigDecimal amount = ValidationUtil.parseAndValidateAmount(amountStr);
        if (amount == null) {
            System.out.println("Invalid amount. Please enter a valid positive number.");
            return;
        }
        
        System.out.print("Enter transfer remarks (optional): ");
        String remarks = scanner.nextLine().trim();
        if (remarks.isEmpty()) {
            remarks = "Fund transfer";
        }
        
        System.out.print("Confirm transfer? (y/n): ");
        String confirm = scanner.nextLine().trim().toLowerCase();
        
        if (confirm.equals("y") || confirm.equals("yes")) {
            boolean success = bankingService.transfer(
                loggedInCustomer.getAccountNumber(),
                toAccount,
                amount,
                loggedInCustomer.getAccountNumber(),
                remarks
            );
            
            if (success) {
                BigDecimal newBalance = bankingService.getAccountBalance(loggedInCustomer.getAccountNumber());
                loggedInCustomer.setBalance(newBalance);
                System.out.println("Transfer successful! New Balance: ₹" + newBalance);
            } else {
                System.out.println("Transfer failed. Please check your balance and try again.");
            }
        } else {
            System.out.println("Transfer cancelled.");
        }
        
        BankingApp.pressEnterToContinue();
    }
    
    private void showTransactionHistory(int limit) {
        List<Transaction> transactions = customerService.getCustomerTransactionHistory(
            loggedInCustomer.getAccountNumber(), limit);
        
        if (transactions.isEmpty()) {
            System.out.println("No transactions found.");
        } else {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
            System.out.printf("%-20s %-12s %-15s %-15s %-20s%n", 
                "Date & Time", "Type", "Amount", "Balance", "Remarks");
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
            System.out.println("Total transactions: " + transactions.size());
        }
        
        BankingApp.pressEnterToContinue();
    }
    
    private void handleChangePin() {
        System.out.print("Enter current PIN: ");
        String currentPin = scanner.nextLine().trim();
        
        System.out.print("Enter new PIN (4 digits): ");
        String newPin = scanner.nextLine().trim();
        
        System.out.print("Confirm new PIN: ");
        String confirmPin = scanner.nextLine().trim();
        
        if (!newPin.equals(confirmPin)) {
            System.out.println("New PIN and confirmation PIN do not match.");
            return;
        }
        
        boolean success = authService.changeCustomerPin(
            loggedInCustomer.getAccountNumber(), 
            currentPin, 
            newPin
        );
        
        if (success) {
            System.out.println("PIN changed successfully! Please remember your new PIN.");
        } else {
            System.out.println("PIN change failed. Please check your current PIN and try again.");
        }
        
        BankingApp.pressEnterToContinue();
    }
}
