package com.banking.ui;

import com.banking.util.DatabaseUtil;
import java.util.Scanner;

public class BankingApp {

    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=======================================================");
        System.out.println("    WELCOME TO BANKING MANAGEMENT SYSTEM");
        System.out.println("=======================================================");
        System.out.println();

        if (!testDatabaseConnection()) {
            System.out.println("Database connection failed. Please check your MySQL setup.");
            System.out.println("Make sure MySQL is running and database 'banking_system' exists.");
            return;
        }

        System.out.println("Database connection successful!");
        System.out.println();

        showMainMenu();
    }

    private static boolean testDatabaseConnection() {
        try {
            return DatabaseUtil.testConnection();
        } catch (Exception e) {
            System.err.println("Database connection error: " + e.getMessage());
            return false;
        }
    }

    private static void showMainMenu() {
        while (true) {
            try {
                System.out.println("\n═══════════════════════════════════════");
                System.out.println("           MAIN MENU");
                System.out.println("═══════════════════════════════════════");
                System.out.println("1. Admin Login");
                System.out.println("2. Staff Login");
                System.out.println("3. Customer Login");
                System.out.println("4. Exit");
                System.out.println("═══════════════════════════════════════");
                System.out.print("Please select an option (1-4): ");

                String choice = scanner.nextLine().trim();

                switch (choice) {
                    case "1":
                        handleAdminLogin();
                        break;
                    case "2":
                        handleStaffLogin();
                        break;
                    case "3":
                        handleCustomerLogin();
                        break;
                    case "4":
                        System.out.println("\nThank you for using Banking Management System!");
                        System.out.println("Goodbye!");
                        return;
                    default:
                        System.out.println("Invalid option. Please select 1-4.");
                }

            } catch (Exception e) {
                System.err.println("An error occurred: " + e.getMessage());
                System.out.println("Returning to main menu...");
            }
        }
    }

    private static void handleAdminLogin() {
        System.out.println("\nADMIN LOGIN");
        System.out.println("════════════════");

        AdminUI adminUI = new AdminUI();
        adminUI.showLoginScreen();
    }

    private static void handleStaffLogin() {
        System.out.println("\nSTAFF LOGIN");
        System.out.println("═════════════════");

        StaffUI staffUI = new StaffUI();
        staffUI.showLoginScreen();
    }

    private static void handleCustomerLogin() {
        System.out.println("\nCUSTOMER LOGIN");
        System.out.println("═══════════════════");

        CustomerUI customerUI = new CustomerUI();
        customerUI.showLoginScreen();
    }

    public static void pressEnterToContinue() {
        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }

    public static Scanner getScanner() {
        return scanner;
    }

    private static void showAppInfo() {
        System.out.println("\nBanking Management System v1.0.0");
        System.out.println("Console-based banking application");
        System.out.println("Secure password hashing with jBCrypt");
        System.out.println("MySQL database backend");
        System.out.println("Spring Boot ready architecture");
    }
}
