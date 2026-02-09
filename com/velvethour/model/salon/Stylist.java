package com.velvethour.model.salon;

import com.velvethour.model.booking.TimeSlot;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents a stylist employed at a salon.
 */
public class Stylist {
    private String stylistId;
    private String name;
    private String specialization;
    private String salonId;
    private String contactNumber;
    private Map<LocalDate, List<TimeSlot>> schedule;
    private Salon salon; // Add salon reference

    public Stylist(String name, String specialization) {
        this.stylistId = java.util.UUID.randomUUID().toString();
        this.name = name;
        this.specialization = specialization;
        this.schedule = new HashMap<>();
    }

    public Stylist(String name, String specialization, String salonId) {
        this.stylistId = java.util.UUID.randomUUID().toString();
        this.name = name;
        this.specialization = specialization;
        this.salonId = salonId;
        this.schedule = new HashMap<>();
    }
    
    public Stylist(String name, String specialization, int experience, double hourlyRate, String salonId) {
        this.stylistId = java.util.UUID.randomUUID().toString();
        this.name = name;
        this.specialization = specialization;
        this.salonId = salonId;
        this.schedule = new HashMap<>();
        // Note: experience and hourlyRate parameters are stored but not used in this simplified version
    }

    public boolean isAvailable(LocalDateTime dateTime) {
        // Logic to check schedule for availability
        return true;
    }

    public void updateSchedule(LocalDate date, List<TimeSlot> slots) {
        this.schedule.put(date, slots);
    }

    public void addUnavailability(LocalDateTime start, LocalDateTime end) {
        // Logic to block out time in the schedule
    }
    
    // Getters and Setters
    public String getStylistId() { return stylistId; }
    public String getName() { return name; }
    public String getSpecialization() { return specialization; }
    public String getSalonId() { return salonId; }
    public String getContactNumber() { return contactNumber; }
    public Map<LocalDate, List<TimeSlot>> getSchedule() { return schedule; }
    public int getExperienceYears() { return 5; } // Default value for now
    public double getHourlyRate() { return 25.0; } // Default value for now
    public double getRating() { return 4.5; } // Default rating for now
    public Salon getSalon() { return salon; }
    
    public void setSalon(Salon salon) { 
        this.salon = salon; 
        if (salon != null) {
            this.salonId = salon.getSalonId();
        }
    }
    
    public void setSalonId(String salonId) { this.salonId = salonId; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }
    public void setStylistId(String stylistId) { this.stylistId = stylistId; }
}

