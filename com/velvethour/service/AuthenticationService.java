package com.velvethour.service;

import com.velvethour.model.user.User;
import com.velvethour.model.user.Customer;
import com.velvethour.model.user.SalonManager;
import com.velvethour.repository.UserRepository;
import com.velvethour.repository.SalonRepository;
import com.velvethour.model.salon.Salon;

import java.util.List;
import java.util.Optional;

/**
 * Service class for handling user authentication and authorization.
 */
public class AuthenticationService {
    private UserRepository userRepository;
    private User currentUser;

    public AuthenticationService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Authenticates a user with username/email and password.
     * @param username Email or username
     * @param password User's password
     * @return true if authentication successful, false otherwise
     */
    public boolean login(String username, String password) {
        Optional<User> userOpt = userRepository.findByUsernameOrEmail(username);
        
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (validatePassword(user, password)) {
                this.currentUser = user;
                return true;
            }
        }
        return false;
    }

    /**
     * Logs out the current user.
     */
    public void logout() {
        this.currentUser = null;
    }

    /**
     * Registers a new customer.
     * @param name Customer's full name
     * @param email Customer's email
     * @param password Customer's password
     * @param location Customer's location
     * @param contactNumber Customer's contact number
     * @return true if registration successful, false if user already exists
     */
    public boolean registerCustomer(String name, String email, String password, String location, String contactNumber) {
        // Check if user already exists
        if (userRepository.findByUsernameOrEmail(email).isPresent()) {
            return false;
        }

        Customer newCustomer = new Customer(name, email, password, location, contactNumber);
        userRepository.save(newCustomer);
        // Auto-login newly registered customer
        this.currentUser = newCustomer;
        return true;
    }

    /**
     * Registers a new salon manager.
     * @param name Manager's full name
     * @param email Manager's email
     * @param password Manager's password
     * @param location Manager's location
     * @param contactNumber Manager's contact number
     * @param salonId ID of the salon to be managed
     * @return true if registration successful, false if user already exists
     */
    public boolean registerSalonManager(String name, String email, String password, String location, 
                                      String contactNumber, String salonId) {
        // Check if user already exists
        if (userRepository.findByUsernameOrEmail(email).isPresent()) {
            return false;
        }

        // Resolve salon and save manager
        SalonRepository salonRepository = SalonRepository.getInstance();
        java.util.Optional<Salon> salonOpt = salonRepository.findById(salonId);
        if (!salonOpt.isPresent()) {
            return false;
        }
        SalonManager newManager = new SalonManager(name, email, password, location, contactNumber, salonOpt.get());
        userRepository.save(newManager);
        // Auto-login newly registered manager
        this.currentUser = newManager;
        return true;
    }

    /**
     * Gets the currently logged-in user.
     * @return Current user or null if no one is logged in
     */
    public User getCurrentUser() {
        return currentUser;
    }

    /**
     * Checks if a user is currently logged in.
     * @return true if user is logged in, false otherwise
     */
    public boolean isLoggedIn() {
        return currentUser != null;
    }

    /**
     * Checks if the current user is a customer.
     * @return true if current user is a customer, false otherwise
     */
    public boolean isCustomer() {
        return currentUser instanceof Customer;
    }

    /**
     * Checks if the current user is a salon manager.
     * @return true if current user is a salon manager, false otherwise
     */
    public boolean isSalonManager() {
        return currentUser instanceof SalonManager;
    }

    /**
     * Validates user password (in a real system, this would use proper password hashing).
     * @param user User to validate
     * @param password Password to validate
     * @return true if password is correct, false otherwise
     */
    private boolean validatePassword(User user, String password) {
        // In a real system, this would use proper password hashing (BCrypt, etc.)
        // For now, simple string comparison
        return user.getPassword().equals(password);
    }

    /**
     * Changes the current user's password.
     * @param oldPassword Current password
     * @param newPassword New password
     * @return true if password change successful, false if old password is incorrect
     */
    public boolean changePassword(String oldPassword, String newPassword) {
        if (currentUser == null) {
            return false;
        }

        if (validatePassword(currentUser, oldPassword)) {
            currentUser.setPassword(newPassword);
            userRepository.save(currentUser);
            return true;
        }
        return false;
    }
}

