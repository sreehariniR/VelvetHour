package com.velvethour.model.booking;

import com.velvethour.model.salon.Stylist;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

/**
 * Represents a bookable time slot in a stylist's schedule.
 */
public class TimeSlot {
    private String slotId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalTime startTimeOnly; // For backward compatibility
    private LocalTime endTimeOnly;   // For backward compatibility
    private boolean isBooked;
    private Stylist assignedStylist;
    private String serviceId;
    private String salonId;

    public TimeSlot(LocalTime start, LocalTime end) {
        this.slotId = java.util.UUID.randomUUID().toString();
        this.startTimeOnly = start;
        this.endTimeOnly = end;
        this.isBooked = false;
        this.startTime = LocalDateTime.now().with(start);
        this.endTime = LocalDateTime.now().with(end);
    }

    public TimeSlot(LocalDateTime startTime, LocalDateTime endTime, Stylist stylist, String serviceId, String salonId) {
        this.slotId = java.util.UUID.randomUUID().toString();
        this.startTime = startTime;
        this.endTime = endTime;
        this.startTimeOnly = startTime.toLocalTime();
        this.endTimeOnly = endTime.toLocalTime();
        this.isBooked = false;
        this.assignedStylist = stylist;
        this.serviceId = serviceId;
        this.salonId = salonId;
    }

    public long getDurationInMinutes() {
        if (startTime != null && endTime != null) {
            return ChronoUnit.MINUTES.between(startTime, endTime);
        }
        return ChronoUnit.MINUTES.between(startTimeOnly, endTimeOnly);
    }

    public void markAsBooked() {
        this.isBooked = true;
    }
    
    public void markAsAvailable() {
        this.isBooked = false;
    }

    /**
     * Checks if this time slot overlaps with another time slot.
     * @param other Other time slot to check against
     * @return true if they overlap, false otherwise
     */
    public boolean overlapsWith(TimeSlot other) {
        if (startTime != null && endTime != null && other.startTime != null && other.endTime != null) {
            return this.startTime.isBefore(other.endTime) && other.startTime.isBefore(this.endTime);
        }
        // Fallback to time-only comparison
        return this.startTimeOnly.isBefore(other.endTimeOnly) && other.startTimeOnly.isBefore(this.endTimeOnly);
    }

    /**
     * Gets a formatted string representation of the time slot.
     * @return Formatted time slot string
     */
    public String getFormattedTimeSlot() {
        String stylistName = (assignedStylist != null) ? assignedStylist.getName() : "Any Stylist";
        if (startTime != null && endTime != null) {
            return String.format("%s - %s (%s)", 
                startTime.toLocalTime().toString(), 
                endTime.toLocalTime().toString(),
                stylistName);
        }
        return String.format("%s - %s (%s)", 
            startTimeOnly.toString(), 
            endTimeOnly.toString(),
            stylistName);
    }

    // Getters and Setters
    public String getSlotId() { return slotId; }
    public LocalDateTime getStartDateTime() { return startTime; }
    public LocalDateTime getEndDateTime() { return endTime; }
    public LocalTime getStartTime() { return startTimeOnly; }
    public LocalTime getEndTime() { return endTimeOnly; }
    public boolean isBooked() { return isBooked; }
    public Stylist getAssignedStylist() { return assignedStylist; }
    public String getServiceId() { return serviceId; }
    public String getSalonId() { return salonId; }
    public Stylist getStylist() { return assignedStylist; }
    
    public void setAssignedStylist(Stylist assignedStylist) { this.assignedStylist = assignedStylist; }
    public void setServiceId(String serviceId) { this.serviceId = serviceId; }
    public void setSalonId(String salonId) { this.salonId = salonId; }
}

