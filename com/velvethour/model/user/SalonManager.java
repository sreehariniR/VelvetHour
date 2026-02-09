package com.velvethour.model.user;

import com.velvethour.model.booking.Booking;
import com.velvethour.model.booking.TimeSlot;
import com.velvethour.model.engagement.WaitlistEntry;
import com.velvethour.model.salon.Product;
import com.velvethour.model.salon.Salon;
import com.velvethour.model.salon.Service;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Represents a salon manager who administers a specific salon.
 * Inherits from the base User class.
 */
public class SalonManager extends User {
    private Salon salonManaged;

    public SalonManager(String name, String email, String password, String location, String contactNumber, Salon salon) {
        super(name, email, password, location, contactNumber);
        this.salonManaged = salon;
    }
    
    public SalonManager(String name, String email, String password, String location, String contactNumber, String salonId) {
        super(name, email, password, location, contactNumber);
        // This constructor is used when we only have salonId, not the full salon object
        // The salon will be set later when the salon is loaded from repository
    }

    public List<Booking> viewBookings(Date date) {
        // Logic to filter bookings by date for the managed salon
        return salonManaged.getBookings(); // Simplified
    }

    public void updateStylistSchedule(String stylistId, Map<LocalDate, List<TimeSlot>> newSchedule) {
        // Logic to find the stylist in the salon and update their schedule
    }

    public void addService(Service service) {
        salonManaged.addService(service);
    }

    public boolean removeService(String serviceId) {
        // Logic to remove a service from the salon
        return salonManaged.getServices().removeIf(service -> service.getServiceId().equals(serviceId));
    }

    public void manageProducts(Product product, String action) {
        // Logic to add, update, or remove products from salon inventory
    }

    public List<WaitlistEntry> viewWaitlist() {
        return salonManaged.getWaitlist().getEntries();
    }

    // Getters and Setters
    public Salon getSalonManaged() { return salonManaged; }
    public void setSalonManaged(Salon salonManaged) { this.salonManaged = salonManaged; }
    
    public Salon getSalon() { return salonManaged; }
    public String getSalonId() { return salonManaged != null ? salonManaged.getSalonId() : ""; }
}

