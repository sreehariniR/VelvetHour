package com.velvethour.model.salon;

import com.velvethour.model.Location;
import com.velvethour.model.booking.Booking;
import com.velvethour.model.booking.TimeSlot;
import com.velvethour.model.engagement.Review;
import com.velvethour.model.engagement.Waitlist;
import com.velvethour.model.discount.SalonSpecificDiscount;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Represents a single salon location with its services, stylists, and products.
 */
public class Salon {
    private String salonId;
    private String name;
    private String address;
    private Location location;
    private int totalCapacity;
    private int onlineBookingCapacity; // 20% of total capacity
    private int currentOnlineBookings;
    private List<Service> services;
    private List<Stylist> stylists;
    private List<Review> reviews;
    private List<Product> products;
    private List<Booking> bookings; // Added for manager to view
    private List<SalonSpecificDiscount> discounts; // Added for discount management
    private Waitlist waitlist;

    public Salon(String name, String address, Location location, int totalCapacity) {
        this.salonId = java.util.UUID.randomUUID().toString();
        this.name = name;
        this.address = address;
        this.location = location;
        this.totalCapacity = totalCapacity;
        this.onlineBookingCapacity = (int) Math.ceil(totalCapacity * 0.2); // 20% for online booking
        this.currentOnlineBookings = 0;
        this.services = new ArrayList<>();
        this.stylists = new ArrayList<>();
        this.reviews = new ArrayList<>();
        this.products = new ArrayList<>();
        this.bookings = new ArrayList<>();
        this.discounts = new ArrayList<>();
        this.waitlist = new Waitlist(this);
    }

    public List<TimeSlot> getAvailableSlots(String serviceId, Date date) {
        // Complex logic to find available slots based on service duration and stylist schedules
        return new ArrayList<>();
    }

    /**
     * Checks if the salon has available capacity for online booking.
     * @return true if online booking is available, false otherwise
     */
    public boolean hasOnlineBookingCapacity() {
        return currentOnlineBookings < onlineBookingCapacity;
    }

    /**
     * Reserves a slot for online booking.
     * @return true if reservation successful, false if no capacity
     */
    public boolean reserveOnlineSlot() {
        if (hasOnlineBookingCapacity()) {
            currentOnlineBookings++;
            return true;
        }
        return false;
    }

    /**
     * Releases an online booking slot.
     */
    public void releaseOnlineSlot() {
        if (currentOnlineBookings > 0) {
            currentOnlineBookings--;
        }
    }

    /**
     * Gets the number of available online booking slots.
     * @return Number of available slots
     */
    public int getAvailableOnlineSlots() {
        return onlineBookingCapacity - currentOnlineBookings;
    }

    public void addService(Service service) {
        service.setSalon(this);
        this.services.add(service);
    }

    public void addStylist(Stylist stylist) {
        stylist.setSalon(this); // Set the salon reference
        this.stylists.add(stylist);
    }

    public List<Review> getReviews() {
        return this.reviews;
    }
    
    public void addReview(Review review) {
        this.reviews.add(review);
    }
    
    /**
     * Adds a discount to the salon
     */
    public void addDiscount(SalonSpecificDiscount discount) {
        this.discounts.add(discount);
    }
    
    /**
     * Gets all discounts for this salon
     */
    public List<SalonSpecificDiscount> getDiscounts() {
        return this.discounts;
    }

    public double getAverageRating() {
        if (reviews.isEmpty()) {
            return 0.0;
        }
        return reviews.stream().mapToDouble(Review::getOverallRating).average().orElse(0.0);
    }

    // Getters and Setters
    public String getSalonId() { return salonId; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public Location getLocation() { return location; }
    public int getTotalCapacity() { return totalCapacity; }
    public int getOnlineBookingCapacity() { return onlineBookingCapacity; }
    public int getCurrentOnlineBookings() { return currentOnlineBookings; }
    public List<Service> getServices() { return services; }
    public List<Stylist> getStylists() { return stylists; }
    public List<Product> getProducts() { return products; }
    public Waitlist getWaitlist() { return waitlist; }
    public List<Booking> getBookings() { return bookings; }
    
    public void setSalonId(String salonId) { this.salonId = salonId; }
    public void setOnlineBookingCapacity(int onlineBookingCapacity) { this.onlineBookingCapacity = onlineBookingCapacity; }
    public void setCurrentOnlineBookings(int currentOnlineBookings) { this.currentOnlineBookings = currentOnlineBookings; }
}

