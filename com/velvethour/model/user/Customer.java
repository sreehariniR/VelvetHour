package com.velvethour.model.user;

import com.velvethour.model.booking.Booking;
import com.velvethour.model.engagement.Membership;
import com.velvethour.model.engagement.Review;
import com.velvethour.model.engagement.LoyaltyPoints;
import com.velvethour.model.salon.Salon;
import com.velvethour.model.salon.Stylist;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a customer who books services at salons.
 * Inherits from the base User class.
 */
public class Customer extends User {
    private List<Booking> bookingHistory;
    private LoyaltyPoints loyaltyPoints;
    private Membership membership;
    private List<Stylist> preferredStylists;

    public Customer(String name, String email, String password, String location, String contactNumber) {
        super(name, email, password, location, contactNumber);
        this.bookingHistory = new ArrayList<>();
        this.loyaltyPoints = new LoyaltyPoints(this);
        this.membership = null; // Can be assigned later
        this.preferredStylists = new ArrayList<>();
    }

    public Booking makeBooking(Booking bookingDetails) {
        this.bookingHistory.add(bookingDetails);
        // Additional logic for booking
        return bookingDetails;
    }

    public boolean cancelBooking(String bookingId) {
        return bookingHistory.removeIf(booking -> booking.getBookingId().equals(bookingId));
    }

    public List<Booking> viewBookingHistory() {
        return this.bookingHistory;
    }

    public Review addReview(Salon salon, int rating, String comment) {
        Review review = new Review(this.getName(), rating, comment);
        // Logic to associate review with salon
        salon.addReview(review);
        return review;
    }

    /**
     * Redeems loyalty points for a discount.
     * @param points Points to redeem
     * @param purpose Purpose of redemption
     * @return true if redemption successful, false if insufficient points
     */
    public boolean redeemLoyaltyPoints(int points, String purpose) {
        return loyaltyPoints.redeemPoints(points, purpose);
    }

    /**
     * Earns loyalty points for a purchase.
     * @param amount Amount spent
     * @param transactionType Type of transaction
     * @return Points earned
     */
    public int earnLoyaltyPoints(double amount, String transactionType) {
        return loyaltyPoints.earnPoints(amount, transactionType);
    }

    /**
     * Adds a stylist to preferred stylists list.
     * @param stylist Stylist to add
     */
    public void addPreferredStylist(Stylist stylist) {
        if (!preferredStylists.contains(stylist)) {
            preferredStylists.add(stylist);
        }
    }

    /**
     * Removes a stylist from preferred stylists list.
     * @param stylist Stylist to remove
     */
    public void removePreferredStylist(Stylist stylist) {
        preferredStylists.remove(stylist);
    }

    /**
     * Gets booking history with a specific stylist.
     * @param stylistId Stylist ID to filter by
     * @return List of bookings with the specified stylist
     */
    public List<Booking> getBookingHistoryWithStylist(String stylistId) {
        return bookingHistory.stream()
                .filter(booking -> booking.getStylist().getStylistId().equals(stylistId))
                .collect(java.util.stream.Collectors.toList());
    }

    public String viewMembershipDetails() {
        return (this.membership != null) ? this.membership.getBenefits() : "No active membership.";
    }

    // Getters and Setters
    public LoyaltyPoints getLoyaltyPoints() { return loyaltyPoints; }
    public Membership getMembership() { return membership; }
    public void setMembership(Membership membership) { this.membership = membership; }
    public List<Stylist> getPreferredStylists() { return preferredStylists; }
}

