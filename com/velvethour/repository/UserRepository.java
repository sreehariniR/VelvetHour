package com.velvethour.repository;

import com.velvethour.model.user.User;
import com.velvethour.model.user.Customer;
import com.velvethour.model.user.SalonManager;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Repository class for managing user data persistence.
 * In a real application, this would interface with a database.
 */
public class UserRepository {
    private List<User> users;
    private static UserRepository instance;

    private UserRepository() {
        this.users = new ArrayList<>();
        // Users are loaded from CSV centrally via DataPersistenceService in Main.initializeApplication()
        // This repository only holds in-memory state and does not perform its own CSV I/O.
    }

    /**
     * Singleton pattern to ensure only one instance of UserRepository.
     */
    public static synchronized UserRepository getInstance() {
        if (instance == null) {
            instance = new UserRepository();
        }
        return instance;
    }

    /**
     * Saves a user to the repository.
     * @param user User to save
     */
    public void save(User user) {
        // Remove existing user if updating
        users.removeIf(u -> u.getUserId().equals(user.getUserId()));
        users.add(user);
    }

    /**
     * Finds a user by their unique ID.
     * @param userId User's unique identifier
     * @return Optional containing the user if found, empty otherwise
     */
    public Optional<User> findById(String userId) {
        return users.stream()
                   .filter(user -> user.getUserId().equals(userId))
                   .findFirst();
    }

    /**
     * Finds a user by username or email.
     * @param usernameOrEmail Username or email address
     * @return Optional containing the user if found, empty otherwise
     */
    public Optional<User> findByUsernameOrEmail(String usernameOrEmail) {
        return users.stream()
                   .filter(user -> user.getEmail().equals(usernameOrEmail) || 
                                  user.getName().equals(usernameOrEmail))
                   .findFirst();
    }

    /**
     * Finds all customers in the system.
     * @return List of all customers
     */
    public List<Customer> findAllCustomers() {
        return users.stream()
                   .filter(user -> user instanceof Customer)
                   .map(user -> (Customer) user)
                   .collect(java.util.stream.Collectors.toList());
    }

    /**
     * Finds all salon managers in the system.
     * @return List of all salon managers
     */
    public List<SalonManager> findAllSalonManagers() {
        return users.stream()
                   .filter(user -> user instanceof SalonManager)
                   .map(user -> (SalonManager) user)
                   .collect(java.util.stream.Collectors.toList());
    }

    /**
     * Deletes a user from the repository.
     * @param userId User's unique identifier
     * @return true if user was deleted, false if user not found
     */
    public boolean deleteById(String userId) {
        return users.removeIf(user -> user.getUserId().equals(userId));
    }

    /**
     * Gets all users in the system.
     * @return List of all users
     */
    public List<User> findAll() {
        return new ArrayList<>(users);
    }

    /**
     * Initializes sample users for demonstration purposes.
     */
    private void initializeSampleUsers() { /* deprecated: sample data managed in Main if needed */ }

    // CSV persistence is centralized elsewhere; keeping helpers deprecated
    private static String safe(String s) { return s == null ? "" : s.replace("\n", " ").replace(",", " "); }
    private static int parseIntSafe(String s) { try { return Integer.parseInt(s.trim()); } catch (Exception e) { return 0; } }
}

