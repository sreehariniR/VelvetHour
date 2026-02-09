package com.velvethour.model.booking;

import com.velvethour.model.salon.Salon;
import com.velvethour.model.salon.Service;
import com.velvethour.model.salon.Stylist;
import com.velvethour.model.user.Customer;

import java.time.LocalDateTime;

/**
 * Represents a single appointment booking.
 */
public class Booking {
    private String bookingId;
    private Customer customer;
    private Salon salon;
    private Service service;
    private Stylist stylist;
    private LocalDateTime bookingTime;
    private double baseAmount;

    public Booking(Customer customer, Salon salon, Service service, Stylist stylist, LocalDateTime time) {
        this.bookingId = java.util.UUID.randomUUID().toString();
        this.customer = customer;
        this.salon = salon;
        this.service = service;
        this.stylist = stylist;
        this.bookingTime = time;
        this.baseAmount = calculateBaseAmount();
    }

    public String getBookingDetails() {
        return String.format("Booking ID: %s\nCustomer: %s\nSalon: %s\nService: %s\nStylist: %s\nTime: %s",
                bookingId, customer.getName(), salon.getName(), service.getName(), stylist.getName(), bookingTime.toString());
    }

    private double calculateBaseAmount() {
        return this.service.getCost();
    }

    // Getters and Setters
    public String getBookingId() { return bookingId; }
    public Customer getCustomer() { return customer; }
    public Salon getSalon() { return salon; }
    public Service getService() { return service; }
    public Stylist getStylist() { return stylist; }
    public LocalDateTime getBookingTime() { return bookingTime; }
    public double getBaseAmount() { return baseAmount; }
    
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }
    public void setBaseAmount(double baseAmount) { this.baseAmount = baseAmount; }
    public void setStylist(Stylist stylist) { this.stylist = stylist; }
    public void setBookingTime(LocalDateTime bookingTime) { this.bookingTime = bookingTime; }
}

