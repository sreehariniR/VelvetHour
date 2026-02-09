package com.velvethour.controller;

import com.velvethour.model.user.User;
import com.velvethour.service.AuthenticationService;

import java.util.Scanner;

/**
 * Controller class for handling authentication-related user interactions.
 */
public class AuthenticationController {
    private AuthenticationService authService;
    private Scanner scanner;

    public AuthenticationController(AuthenticationService authService, Scanner scanner) {
        this.authService = authService;
        this.scanner = scanner;
    }

    /**
     * Displays the main authentication menu and handles user choices.
     * @return true if user successfully logs in, false if user chooses to exit
     */
    public boolean showAuthenticationMenu() {
        while (true) {
            displayAuthMenu();
            System.out.print("Enter your choice: ");
            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (choice) {
                case 1:
                    if (handleLogin()) {
                        return true;
                    }
                    break;
                case 2:
                    handleCustomerRegistration();
                    break;
                case 3:
                    handleManagerRegistration();
                    break;
                case 4:
                    System.out.println("Thank you for using Velvet Hour. Goodbye!");
                    return false;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    /**
     * Displays the authentication menu options.
     */
    private void displayAuthMenu() {
        System.out.println("\n=== Velvet Hour Salon Booking System ===");
        System.out.println("1. Login");
        System.out.println("2. Register as Customer");
        System.out.println("3. Register as Salon Manager");
        System.out.println("4. Exit");
    }

    /**
     * Handles user login process.
     * @return true if login successful, false otherwise
     */
    private boolean handleLogin() {
        System.out.println("\n--- Login ---");
        System.out.print("Enter email/username: ");
        String username = scanner.nextLine();
        
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        if (authService.login(username, password)) {
            User currentUser = authService.getCurrentUser();
            System.out.println("\nWelcome, " + currentUser.getName() + "!");
            
            if (authService.isCustomer()) {
                System.out.println("Logged in as Customer");
            } else if (authService.isSalonManager()) {
                System.out.println("Logged in as Salon Manager");
            }
            
            return true;
        } else {
            System.out.println("Invalid credentials. Please try again.");
            return false;
        }
    }

    /**
     * Handles customer registration process.
     */
    private void handleCustomerRegistration() {
        System.out.println("\n--- Customer Registration ---");
        
        System.out.print("Enter full name: ");
        String name = scanner.nextLine();
        
        System.out.print("Enter email: ");
        String email = scanner.nextLine();
        
        System.out.print("Enter password: ");
        String password = scanner.nextLine();
        
        System.out.print("Enter location: ");
        String location = scanner.nextLine();
        
        System.out.print("Enter contact number: ");
        String contactNumber = scanner.nextLine();

        if (authService.registerCustomer(name, email, password, location, contactNumber)) {
            System.out.println("Registration successful! You can now login.");
        } else {
            System.out.println("Registration failed. User with this email already exists.");
        }
    }

    /**
     * Handles salon manager registration process.
     */
    private void handleManagerRegistration() {
        System.out.println("\n--- Salon Manager Registration ---");
        System.out.println("Note: Salon manager registration requires salon ID.");
        
        System.out.print("Enter full name: ");
        String name = scanner.nextLine();
        
        System.out.print("Enter email: ");
        String email = scanner.nextLine();
        
        System.out.print("Enter password: ");
        String password = scanner.nextLine();
        
        System.out.print("Enter location: ");
        String location = scanner.nextLine();
        
        System.out.print("Enter contact number: ");
        String contactNumber = scanner.nextLine();
        
        System.out.print("Enter salon ID to manage: ");
        String salonId = scanner.nextLine();

        if (authService.registerSalonManager(name, email, password, location, contactNumber, salonId)) {
            System.out.println("Registration successful! You can now login.");
        } else {
            System.out.println("Registration failed. User with this email already exists.");
        }
    }

    /**
     * Handles password change for logged-in users.
     */
    public void handlePasswordChange() {
        if (!authService.isLoggedIn()) {
            System.out.println("You must be logged in to change your password.");
            return;
        }

        System.out.println("\n--- Change Password ---");
        System.out.print("Enter current password: ");
        String currentPassword = scanner.nextLine();
        
        System.out.print("Enter new password: ");
        String newPassword = scanner.nextLine();
        
        System.out.print("Confirm new password: ");
        String confirmPassword = scanner.nextLine();

        if (!newPassword.equals(confirmPassword)) {
            System.out.println("Passwords do not match. Password change cancelled.");
            return;
        }

        if (authService.changePassword(currentPassword, newPassword)) {
            System.out.println("Password changed successfully!");
        } else {
            System.out.println("Current password is incorrect. Password change failed.");
        }
    }

    /**
     * Handles user logout.
     */
    public void handleLogout() {
        if (authService.isLoggedIn()) {
            User user = authService.getCurrentUser();
            authService.logout();
            System.out.println("Goodbye, " + user.getName() + "!");
        } else {
            System.out.println("No user is currently logged in.");
        }
    }
}

