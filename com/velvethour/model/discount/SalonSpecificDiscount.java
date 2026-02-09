package com.velvethour.model.discount;

import com.velvethour.model.booking.Booking;
import com.velvethour.model.salon.Salon;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Represents a salon-specific discount that can be applied to bookings at a particular salon.
 */
public class SalonSpecificDiscount implements Discount {
    private String discountId;
    private Salon salon;
    private String discountName;
    private double discountAmount;
    private double discountPercentage;
    private double minimumOrderAmount;
    private LocalDate startDate;
    private LocalDate endDate;
    private boolean isActive;
    private int maxUses;
    private int currentUses;
    private List<String> applicableServiceIds;
    private String description;

    public SalonSpecificDiscount(Salon salon, String discountName, double discountAmount, 
                               double minimumOrderAmount, LocalDate startDate, LocalDate endDate) {
        this.discountId = java.util.UUID.randomUUID().toString();
        this.salon = salon;
        this.discountName = discountName;
        this.discountAmount = discountAmount;
        this.discountPercentage = 0; // Fixed amount discount
        this.minimumOrderAmount = minimumOrderAmount;
        this.startDate = startDate;
        this.endDate = endDate;
        this.isActive = true;
        this.maxUses = -1; // Unlimited uses by default
        this.currentUses = 0;
        this.applicableServiceIds = new java.util.ArrayList<>();
    }

    public SalonSpecificDiscount(Salon salon, String discountName, double discountPercentage, 
                               double minimumOrderAmount, LocalDate startDate, LocalDate endDate, boolean isPercentage) {
        this.discountId = java.util.UUID.randomUUID().toString();
        this.salon = salon;
        this.discountName = discountName;
        this.discountAmount = 0;
        this.discountPercentage = discountPercentage;
        this.minimumOrderAmount = minimumOrderAmount;
        this.startDate = startDate;
        this.endDate = endDate;
        this.isActive = true;
        this.maxUses = -1; // Unlimited uses by default
        this.currentUses = 0;
        this.applicableServiceIds = new java.util.ArrayList<>();
    }

    @Override
    public double applyDiscount(double originalAmount, Booking booking) {
        // Check if discount is applicable
        if (!isApplicable(booking)) {
            return originalAmount;
        }

        double discountedAmount = originalAmount;

        if (discountPercentage > 0) {
            // Percentage discount
            double discount = originalAmount * (discountPercentage / 100.0);
            discountedAmount = originalAmount - discount;
        } else if (discountAmount > 0) {
            // Fixed amount discount
            discountedAmount = Math.max(0, originalAmount - discountAmount);
        }

        // Increment usage count
        if (maxUses > 0) {
            currentUses++;
        }

        return discountedAmount;
    }

    /**
     * Checks if this discount is applicable to the given booking.
     * @param booking Booking to check
     * @return true if applicable, false otherwise
     */
    public boolean isApplicable(Booking booking) {
        if (!isActive) {
            return false;
        }

        // Check date range
        LocalDate bookingDate = booking.getBookingTime().toLocalDate();
        if (bookingDate.isBefore(startDate) || bookingDate.isAfter(endDate)) {
            return false;
        }

        // Check salon
        if (!booking.getSalon().getSalonId().equals(salon.getSalonId())) {
            return false;
        }

        // Check minimum order amount
        if (booking.getBaseAmount() < minimumOrderAmount) {
            return false;
        }

        // Check service applicability
        if (!applicableServiceIds.isEmpty()) {
            if (!applicableServiceIds.contains(booking.getService().getServiceId())) {
                return false;
            }
        }

        // Check usage limit
        if (maxUses > 0 && currentUses >= maxUses) {
            return false;
        }

        return true;
    }

    /**
     * Activates the discount.
     */
    public void activate() {
        this.isActive = true;
    }

    /**
     * Deactivates the discount.
     */
    public void deactivate() {
        this.isActive = false;
    }

    /**
     * Adds a service ID to the applicable services list.
     * @param serviceId Service ID to add
     */
    public void addApplicableService(String serviceId) {
        if (!applicableServiceIds.contains(serviceId)) {
            applicableServiceIds.add(serviceId);
        }
    }

    /**
     * Removes a service ID from the applicable services list.
     * @param serviceId Service ID to remove
     */
    public void removeApplicableService(String serviceId) {
        applicableServiceIds.remove(serviceId);
    }

    /**
     * Sets the maximum number of times this discount can be used.
     * @param maxUses Maximum uses (-1 for unlimited)
     */
    public void setMaxUses(int maxUses) {
        this.maxUses = maxUses;
    }

    /**
     * Gets the discount description for display.
     * @return Formatted discount description
     */
    public String getDiscountDescription() {
        StringBuilder desc = new StringBuilder();
        desc.append(discountName).append(" at ").append(salon.getName()).append("\n");
        
        if (discountPercentage > 0) {
            desc.append(String.format("%.1f%% off", discountPercentage));
        } else if (discountAmount > 0) {
            desc.append(String.format("$%.2f off", discountAmount));
        }
        
        if (minimumOrderAmount > 0) {
            desc.append(" on orders over $").append(minimumOrderAmount);
        }
        
        if (maxUses > 0) {
            desc.append(" (").append(maxUses - currentUses).append(" uses remaining)");
        }
        
        desc.append("\nValid: ").append(startDate).append(" to ").append(endDate);
        
        return desc.toString();
    }

    /**
     * Checks if the discount is currently active and within date range.
     * @return true if active, false otherwise
     */
    public boolean isCurrentlyActive() {
        LocalDate today = LocalDate.now();
        return isActive && !today.isBefore(startDate) && !today.isAfter(endDate);
    }

    /**
     * Calculates the discount amount for a given original amount.
     * @param originalAmount Original amount to calculate discount for
     * @return Discount amount
     */
    public double calculateDiscountAmount(double originalAmount) {
        if (discountPercentage > 0) {
            return originalAmount * (discountPercentage / 100.0);
        } else if (discountAmount > 0) {
            return Math.min(discountAmount, originalAmount);
        }
        return 0.0;
    }

    // Getters and Setters
    public String getDiscountId() { return discountId; }
    public Salon getSalon() { return salon; }
    public String getDiscountName() { return discountName; }
    public double getDiscountAmount() { return discountAmount; }
    public double getDiscountPercentage() { return discountPercentage; }
    public double getMinimumOrderAmount() { return minimumOrderAmount; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public boolean isActive() { return isActive; }
    public int getMaxUses() { return maxUses; }
    public int getCurrentUses() { return currentUses; }
    public List<String> getApplicableServiceIds() { return applicableServiceIds; }
    public String getDescription() { return description; }
    public String getName() { return discountName; }
    public double getMinimumAmount() { return minimumOrderAmount; }
    public LocalDate getValidFrom() { return startDate; }
    public LocalDate getValidTo() { return endDate; }
    
    public void setDescription(String description) { this.description = description; }
    public void setDiscountName(String discountName) { this.discountName = discountName; }
    public void setDiscountPercentage(double discountPercentage) { this.discountPercentage = discountPercentage; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
}

