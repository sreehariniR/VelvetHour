package com.velvethour.model.engagement;

import com.velvethour.model.salon.Salon;
import com.velvethour.model.salon.Service;
import com.velvethour.model.user.Customer;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Comprehensive waitlist management system for a specific salon.
 */
public class Waitlist {
    private String waitlistId;
    private Salon salon;
    private List<WaitlistEntry> entries;
    private int maxWaitlistSize;
    private LocalDateTime lastUpdated;

    public Waitlist(Salon salon) {
        this.waitlistId = java.util.UUID.randomUUID().toString();
        this.salon = salon;
        this.entries = new ArrayList<>();
        this.maxWaitlistSize = 50; // Maximum 50 customers in waitlist
        this.lastUpdated = LocalDateTime.now();
    }

    public Waitlist(Salon salon, int maxSize) {
        this.waitlistId = java.util.UUID.randomUUID().toString();
        this.salon = salon;
        this.entries = new ArrayList<>();
        this.maxWaitlistSize = maxSize;
        this.lastUpdated = LocalDateTime.now();
    }

    /**
     * Adds a customer to the waitlist with priority handling.
     * @param entry Waitlist entry to add
     * @return true if added successfully, false if waitlist is full or customer already exists
     */
    public boolean addCustomer(WaitlistEntry entry) {
        // Check if waitlist is full
        if (entries.size() >= maxWaitlistSize) {
            return false;
        }

        // Check if customer is already in waitlist
        if (isCustomerInWaitlist(entry.getCustomer().getUserId())) {
            return false;
        }

        // Set position and add to waitlist
        entry.setPosition(entries.size() + 1);
        entry.setAddedAt(LocalDateTime.now());
        entries.add(entry);
        lastUpdated = LocalDateTime.now();
        
        return true;
    }

    /**
     * Adds a customer to the waitlist with priority based on membership status.
     * @param customer Customer to add
     * @param service Requested service
     * @param preferredTime Preferred time slot
     * @return true if added successfully, false otherwise
     */
    public boolean addCustomerWithPriority(Customer customer, Service service, LocalDateTime preferredTime) {
        WaitlistEntry entry = new WaitlistEntry(customer, service, preferredTime);
        
        // Determine priority based on membership status
        int priority = calculatePriority(customer);
        entry.setPriority(priority);
        
        return addCustomer(entry);
    }

    /**
     * Removes a customer from the waitlist.
     * @param customerId Customer ID to remove
     * @return true if removed successfully, false if not found
     */
    public boolean removeCustomer(String customerId) {
        boolean removed = entries.removeIf(entry -> entry.getCustomer().getUserId().equals(customerId));
        if (removed) {
            updatePositions();
            lastUpdated = LocalDateTime.now();
        }
        return removed;
    }

    /**
     * Gets the next customer from the waitlist (highest priority first).
     * @return Next customer in line, or null if waitlist is empty
     */
    public WaitlistEntry getNextCustomer() {
        if (entries.isEmpty()) {
            return null;
        }

        // Sort by priority (higher priority first) and then by position
        entries.sort((e1, e2) -> {
            int priorityCompare = Integer.compare(e2.getPriority(), e1.getPriority());
            if (priorityCompare != 0) {
                return priorityCompare;
            }
            return Integer.compare(e1.getPosition(), e2.getPosition());
        });

        WaitlistEntry next = entries.remove(0);
        updatePositions();
        lastUpdated = LocalDateTime.now();
        
        return next;
    }

    /**
     * Notifies the next customer and removes them from waitlist.
     * @return Next customer to notify, or null if waitlist is empty
     */
    public WaitlistEntry notifyNextCustomer() {
        WaitlistEntry next = getNextCustomer();
        if (next != null) {
            next.setNotifiedAt(LocalDateTime.now());
            next.setStatus(WaitlistStatus.NOTIFIED);
        }
        return next;
    }

    /**
     * Gets the current position of a customer in the waitlist.
     * @param customerId Customer ID to check
     * @return Position in waitlist (1-based), or -1 if not found
     */
    public int getCustomerPosition(String customerId) {
        for (WaitlistEntry entry : entries) {
            if (entry.getCustomer().getUserId().equals(customerId)) {
                return entry.getPosition();
            }
        }
        return -1;
    }

    /**
     * Gets estimated wait time for a customer.
     * @param customerId Customer ID to check
     * @return Estimated wait time in minutes, or -1 if not found
     */
    public int getEstimatedWaitTime(String customerId) {
        int position = getCustomerPosition(customerId);
        if (position == -1) {
            return -1;
        }

        // Estimate 30 minutes per customer (average service time)
        return position * 30;
    }

    /**
     * Gets waitlist statistics.
     * @return WaitlistStats object with statistics
     */
    public WaitlistStats getWaitlistStats() {
        int totalEntries = entries.size();
        int platinumMembers = (int) entries.stream()
                .filter(e -> e.getCustomer().getMembership() != null && 
                           e.getCustomer().getMembership().getStatus().name().equals("PLATINUM"))
                .count();
        int goldMembers = (int) entries.stream()
                .filter(e -> e.getCustomer().getMembership() != null && 
                           e.getCustomer().getMembership().getStatus().name().equals("GOLD"))
                .count();
        
        return new WaitlistStats(totalEntries, platinumMembers, goldMembers, maxWaitlistSize);
    }

    /**
     * Returns a human-readable summary of waitlist statistics.
     * This avoids exposing the package-private WaitlistStats type to callers.
     */
    public String getWaitlistStatsSummary() {
        WaitlistStats stats = getWaitlistStats();
        return stats.toString();
    }

    /**
     * Gets filtered waitlist entries by service.
     * @param serviceId Service ID to filter by
     * @return List of waitlist entries for the specified service
     */
    public List<WaitlistEntry> getEntriesByService(String serviceId) {
        return entries.stream()
                .filter(entry -> entry.getRequestedService().getServiceId().equals(serviceId))
                .collect(Collectors.toList());
    }

    /**
     * Gets filtered waitlist entries by time range.
     * @param startTime Start time
     * @param endTime End time
     * @return List of waitlist entries within the time range
     */
    public List<WaitlistEntry> getEntriesByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        return entries.stream()
                .filter(entry -> entry.getRequestedTime().isAfter(startTime) && 
                               entry.getRequestedTime().isBefore(endTime))
                .collect(Collectors.toList());
    }

    /**
     * Checks if a customer is already in the waitlist.
     * @param customerId Customer ID to check
     * @return true if customer is in waitlist, false otherwise
     */
    public boolean isCustomerInWaitlist(String customerId) {
        return entries.stream()
                .anyMatch(entry -> entry.getCustomer().getUserId().equals(customerId));
    }

    /**
     * Calculates priority based on customer membership status.
     * @param customer Customer to calculate priority for
     * @return Priority level (higher number = higher priority)
     */
    private int calculatePriority(Customer customer) {
        if (customer.getMembership() == null || !customer.getMembership().isActive()) {
            return 0;
        }

        switch (customer.getMembership().getStatus()) {
            case PLATINUM:
                return 3;
            case GOLD:
                return 2;
            case SILVER:
                return 1;
            default:
                return 0;
        }
    }

    /**
     * Updates positions of all entries in the waitlist.
     */
    private void updatePositions() {
        // Sort by priority and then by added time
        entries.sort((e1, e2) -> {
            int priorityCompare = Integer.compare(e2.getPriority(), e1.getPriority());
            if (priorityCompare != 0) {
                return priorityCompare;
            }
            return e1.getAddedAt().compareTo(e2.getAddedAt());
        });

        // Update positions
        for (int i = 0; i < entries.size(); i++) {
            entries.get(i).setPosition(i + 1);
        }
    }

    /**
     * Clears expired entries (older than 24 hours).
     */
    public void clearExpiredEntries() {
        LocalDateTime cutoffTime = LocalDateTime.now().minusHours(24);
        entries.removeIf(entry -> entry.getAddedAt().isBefore(cutoffTime));
        updatePositions();
        lastUpdated = LocalDateTime.now();
    }

    // Getters and Setters
    public String getWaitlistId() { return waitlistId; }
    public Salon getSalon() { return salon; }
    public List<WaitlistEntry> getEntries() { return entries; }
    public int getMaxWaitlistSize() { return maxWaitlistSize; }
    public LocalDateTime getLastUpdated() { return lastUpdated; }
    public int getCurrentSize() { return entries.size(); }
    
    public void setMaxWaitlistSize(int maxWaitlistSize) { this.maxWaitlistSize = maxWaitlistSize; }
}

/**
 * Waitlist statistics class.
 */
class WaitlistStats {
    private int totalEntries;
    private int platinumMembers;
    private int goldMembers;
    private int maxCapacity;

    public WaitlistStats(int totalEntries, int platinumMembers, int goldMembers, int maxCapacity) {
        this.totalEntries = totalEntries;
        this.platinumMembers = platinumMembers;
        this.goldMembers = goldMembers;
        this.maxCapacity = maxCapacity;
    }

    // Getters
    public int getTotalEntries() { return totalEntries; }
    public int getPlatinumMembers() { return platinumMembers; }
    public int getGoldMembers() { return goldMembers; }
    public int getMaxCapacity() { return maxCapacity; }
    public int getAvailableSpots() { return maxCapacity - totalEntries; }

    @Override
    public String toString() {
        return String.format("Waitlist Stats: %d/%d entries (Platinum: %d, Gold: %d)", 
                totalEntries, maxCapacity, platinumMembers, goldMembers);
    }
}

/**
 * Waitlist status enumeration.
 */
enum WaitlistStatus {
    WAITING,
    NOTIFIED,
    CONFIRMED,
    CANCELLED,
    EXPIRED
}

