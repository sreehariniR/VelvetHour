package com.velvethour.model.engagement;

import com.velvethour.model.salon.Service;
import com.velvethour.model.user.Customer;

import java.time.LocalDateTime;

/**
 * Represents a single entry in a salon's waitlist with comprehensive tracking.
 */
public class WaitlistEntry {
    private String entryId;
    private Customer customer;
    private Service requestedService;
    private LocalDateTime requestedTime;
    private int position;
    private int priority;
    private WaitlistStatus status;
    private LocalDateTime addedAt;
    private LocalDateTime notifiedAt;
    private LocalDateTime confirmedAt;
    private String notes;
    private boolean isFlexible; // Whether customer is flexible with timing
    private LocalDateTime preferredStartTime;
    private LocalDateTime preferredEndTime;

    public WaitlistEntry(Customer customer, Service service, LocalDateTime time) {
        this.entryId = java.util.UUID.randomUUID().toString();
        this.customer = customer;
        this.requestedService = service;
        this.requestedTime = time;
        this.position = 0;
        this.priority = 0;
        this.status = WaitlistStatus.WAITING;
        this.isFlexible = false;
        this.preferredStartTime = time;
        this.preferredEndTime = time.plusMinutes(service.getDuration());
    }

    public WaitlistEntry(Customer customer, Service service, LocalDateTime time, boolean isFlexible) {
        this.entryId = java.util.UUID.randomUUID().toString();
        this.customer = customer;
        this.requestedService = service;
        this.requestedTime = time;
        this.position = 0;
        this.priority = 0;
        this.status = WaitlistStatus.WAITING;
        this.isFlexible = isFlexible;
        this.preferredStartTime = time;
        this.preferredEndTime = time.plusMinutes(service.getDuration());
    }

    /**
     * Marks the entry as notified.
     */
    public void markAsNotified() {
        this.status = WaitlistStatus.NOTIFIED;
        this.notifiedAt = LocalDateTime.now();
    }

    /**
     * Marks the entry as confirmed.
     */
    public void markAsConfirmed() {
        this.status = WaitlistStatus.CONFIRMED;
        this.confirmedAt = LocalDateTime.now();
    }

    /**
     * Marks the entry as cancelled.
     */
    public void markAsCancelled() {
        this.status = WaitlistStatus.CANCELLED;
    }

    /**
     * Marks the entry as expired.
     */
    public void markAsExpired() {
        this.status = WaitlistStatus.EXPIRED;
    }

    /**
     * Gets the estimated wait time for this entry.
     * @return Estimated wait time in minutes
     */
    public int getEstimatedWaitTime() {
        return position * 30; // 30 minutes per position
    }

    /**
     * Checks if the entry is still valid (not expired or cancelled).
     * @return true if valid, false otherwise
     */
    public boolean isValid() {
        return status != WaitlistStatus.CANCELLED && status != WaitlistStatus.EXPIRED;
    }

    /**
     * Gets a formatted string representation of the waitlist entry.
     * @return Formatted entry details
     */
    public String getFormattedEntry() {
        return String.format("Position %d: %s - %s at %s (Priority: %d, Status: %s)", 
                position, customer.getName(), requestedService.getName(), 
                requestedTime.toString(), priority, status);
    }

    /**
     * Gets detailed entry information.
     * @return Detailed entry information
     */
    public String getDetailedInfo() {
        StringBuilder info = new StringBuilder();
        info.append("Waitlist Entry ID: ").append(entryId).append("\n");
        info.append("Customer: ").append(customer.getName()).append("\n");
        info.append("Service: ").append(requestedService.getName()).append("\n");
        info.append("Requested Time: ").append(requestedTime.toString()).append("\n");
        info.append("Position: ").append(position).append("\n");
        info.append("Priority: ").append(priority).append("\n");
        info.append("Status: ").append(status).append("\n");
        info.append("Added At: ").append(addedAt.toString()).append("\n");
        
        if (notifiedAt != null) {
            info.append("Notified At: ").append(notifiedAt.toString()).append("\n");
        }
        
        if (confirmedAt != null) {
            info.append("Confirmed At: ").append(confirmedAt.toString()).append("\n");
        }
        
        if (notes != null && !notes.isEmpty()) {
            info.append("Notes: ").append(notes).append("\n");
        }
        
        info.append("Flexible: ").append(isFlexible ? "Yes" : "No").append("\n");
        info.append("Estimated Wait: ").append(getEstimatedWaitTime()).append(" minutes");
        
        return info.toString();
    }

    // Getters and Setters
    public String getEntryId() { return entryId; }
    public Customer getCustomer() { return customer; }
    public Service getRequestedService() { return requestedService; }
    public LocalDateTime getRequestedTime() { return requestedTime; }
    public int getPosition() { return position; }
    public int getPriority() { return priority; }
    public WaitlistStatus getStatus() { return status; }
    public LocalDateTime getAddedAt() { return addedAt; }
    public LocalDateTime getNotifiedAt() { return notifiedAt; }
    public LocalDateTime getConfirmedAt() { return confirmedAt; }
    public String getNotes() { return notes; }
    public boolean isFlexible() { return isFlexible; }
    public LocalDateTime getPreferredStartTime() { return preferredStartTime; }
    public LocalDateTime getPreferredEndTime() { return preferredEndTime; }
    
    public void setPosition(int position) { this.position = position; }
    public void setPriority(int priority) { this.priority = priority; }
    public void setStatus(WaitlistStatus status) { this.status = status; }
    public void setAddedAt(LocalDateTime addedAt) { this.addedAt = addedAt; }
    public void setNotifiedAt(LocalDateTime notifiedAt) { this.notifiedAt = notifiedAt; }
    public void setConfirmedAt(LocalDateTime confirmedAt) { this.confirmedAt = confirmedAt; }
    public void setNotes(String notes) { this.notes = notes; }
    public void setFlexible(boolean flexible) { this.isFlexible = flexible; }
    public void setPreferredStartTime(LocalDateTime preferredStartTime) { this.preferredStartTime = preferredStartTime; }
    public void setPreferredEndTime(LocalDateTime preferredEndTime) { this.preferredEndTime = preferredEndTime; }
}

