package com.velvethour.model.user;

/**
 * Represents an abstract user in the system.
 * This class provides the base attributes and methods for all user types.
 */
public abstract class User {
    private String userId;
    private String name;
    private String email;
    private String password;
    private String location;
    private String contactNumber;

    public User(String name, String email, String password, String location, String contactNumber) {
        // In a real app, generate a unique ID and hash the password
        this.userId = java.util.UUID.randomUUID().toString();
        this.name = name;
        this.email = email;
        this.password = password; // Hashing should be implemented in a real system
        this.location = location;
        this.contactNumber = contactNumber;
    }

    public void updateProfile(User userDetails) {
        this.name = userDetails.getName();
        this.email = userDetails.getEmail();
        this.location = userDetails.getLocation();
        this.contactNumber = userDetails.getContactNumber();
    }

    // Getters and Setters
    public String getUserId() { return userId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public String getLocation() { return location; }
    public String getContactNumber() { return contactNumber; }
    
    public void setUserId(String userId) { this.userId = userId; }
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPassword(String password) { this.password = password; }
    public void setLocation(String location) { this.location = location; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }
}

