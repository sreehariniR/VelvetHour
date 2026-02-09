package com.velvethour.model.discount;

import com.velvethour.model.booking.Booking;
import com.velvethour.model.salon.Service;

import java.time.LocalDate;
import java.util.List;

/**
 * A comprehensive combo discount system that applies when multiple services are booked together.
 */
public class ComboDiscount implements Discount {
    private String comboId;
    private String comboName;
    private List<Service> requiredServices;
    private List<Service> optionalServices;
    private double discountPercentage;
    private double discountAmount;
    private int minimumServicesRequired;
    private double minimumTotalAmount;
    private LocalDate startDate;
    private LocalDate endDate;
    private boolean isActive;
    private String description;
    private int maxUses;
    private int currentUses;

    public ComboDiscount(String comboName, List<Service> requiredServices, double discountPercentage) {
        this.comboId = java.util.UUID.randomUUID().toString();
        this.comboName = comboName;
        this.requiredServices = requiredServices;
        this.optionalServices = new java.util.ArrayList<>();
        this.discountPercentage = discountPercentage;
        this.discountAmount = 0;
        this.minimumServicesRequired = requiredServices.size();
        this.minimumTotalAmount = 0;
        this.startDate = LocalDate.now();
        this.endDate = LocalDate.now().plusYears(1);
        this.isActive = true;
        this.maxUses = -1; // Unlimited by default
        this.currentUses = 0;
    }

    public ComboDiscount(String comboName, List<Service> requiredServices, List<Service> optionalServices, 
                        double discountPercentage, int minimumServicesRequired) {
        this.comboId = java.util.UUID.randomUUID().toString();
        this.comboName = comboName;
        this.requiredServices = requiredServices;
        this.optionalServices = optionalServices;
        this.discountPercentage = discountPercentage;
        this.discountAmount = 0;
        this.minimumServicesRequired = minimumServicesRequired;
        this.minimumTotalAmount = 0;
        this.startDate = LocalDate.now();
        this.endDate = LocalDate.now().plusYears(1);
        this.isActive = true;
        this.maxUses = -1; // Unlimited by default
        this.currentUses = 0;
    }

    @Override
    public double applyDiscount(double originalAmount, Booking booking) {
        // Check if combo discount is applicable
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
     * Checks if this combo discount is applicable to the given booking.
     * Note: This is a simplified check for single service booking.
     * In a real system, you would check against a cart with multiple services.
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

        // Check minimum total amount
        if (booking.getBaseAmount() < minimumTotalAmount) {
            return false;
        }

        // Check if the service is in the combo
        if (requiredServices.contains(booking.getService()) || optionalServices.contains(booking.getService())) {
            return true;
        }

        // Check usage limit
        if (maxUses > 0 && currentUses >= maxUses) {
            return false;
        }

        return false;
    }

    /**
     * Checks if a list of services qualifies for this combo discount.
     * @param selectedServices List of services in the cart
     * @param totalAmount Total amount of all services
     * @return true if combo discount applies, false otherwise
     */
    public boolean isApplicableForServices(List<Service> selectedServices, double totalAmount) {
        if (!isActive) {
            return false;
        }

        // Check date range
        LocalDate today = LocalDate.now();
        if (today.isBefore(startDate) || today.isAfter(endDate)) {
            return false;
        }

        // Check minimum total amount
        if (totalAmount < minimumTotalAmount) {
            return false;
        }

        // Check if minimum required services are selected
        int matchingServices = 0;
        for (Service service : selectedServices) {
            if (requiredServices.contains(service) || optionalServices.contains(service)) {
                matchingServices++;
            }
        }

        if (matchingServices < minimumServicesRequired) {
            return false;
        }

        // Check usage limit
        if (maxUses > 0 && currentUses >= maxUses) {
            return false;
        }

        return true;
    }

    /**
     * Calculates the discount amount for a given total.
     * @param totalAmount Total amount to apply discount to
     * @return Discount amount
     */
    public double calculateDiscountAmount(double totalAmount) {
        if (discountPercentage > 0) {
            return totalAmount * (discountPercentage / 100.0);
        } else if (discountAmount > 0) {
            return Math.min(discountAmount, totalAmount);
        }
        return 0;
    }

    /**
     * Adds a service to the optional services list.
     * @param service Service to add
     */
    public void addOptionalService(Service service) {
        if (!optionalServices.contains(service)) {
            optionalServices.add(service);
        }
    }

    /**
     * Removes a service from the optional services list.
     * @param service Service to remove
     */
    public void removeOptionalService(Service service) {
        optionalServices.remove(service);
    }

    /**
     * Gets the combo discount description for display.
     * @return Formatted combo discount description
     */
    public String getComboDescription() {
        StringBuilder desc = new StringBuilder();
        desc.append("Combo Deal: ").append(comboName).append("\n");
        
        if (discountPercentage > 0) {
            desc.append(String.format("%.1f%% off", discountPercentage));
        } else if (discountAmount > 0) {
            desc.append(String.format("$%.2f off", discountAmount));
        }
        
        desc.append(" when you book ");
        
        if (minimumServicesRequired > 1) {
            desc.append("at least ").append(minimumServicesRequired).append(" services");
        } else {
            desc.append("any of these services");
        }
        
        desc.append(":\n");
        
        // List required services
        for (Service service : requiredServices) {
            desc.append(" ").append(service.getName()).append("\n");
        }
        
        // List optional services
        if (!optionalServices.isEmpty()) {
            desc.append("Optional services:\n");
            for (Service service : optionalServices) {
                desc.append(" ").append(service.getName()).append("\n");
            }
        }
        
        if (minimumTotalAmount > 0) {
            desc.append("Minimum order: $").append(minimumTotalAmount);
        }
        
        return desc.toString();
    }

    /**
     * Activates the combo discount.
     */
    public void activate() {
        this.isActive = true;
    }

    /**
     * Deactivates the combo discount.
     */
    public void deactivate() {
        this.isActive = false;
    }

    // Getters and Setters
    public String getComboId() { return comboId; }
    public String getComboName() { return comboName; }
    public List<Service> getRequiredServices() { return requiredServices; }
    public List<Service> getOptionalServices() { return optionalServices; }
    public double getDiscountPercentage() { return discountPercentage; }
    public double getDiscountAmount() { return discountAmount; }
    public int getMinimumServicesRequired() { return minimumServicesRequired; }
    public double getMinimumTotalAmount() { return minimumTotalAmount; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public boolean isActive() { return isActive; }
    public String getDescription() { return description; }
    public int getMaxUses() { return maxUses; }
    public int getCurrentUses() { return currentUses; }
    
    public void setDiscountAmount(double discountAmount) { this.discountAmount = discountAmount; }
    public void setMinimumTotalAmount(double minimumTotalAmount) { this.minimumTotalAmount = minimumTotalAmount; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public void setDescription(String description) { this.description = description; }
    public void setMaxUses(int maxUses) { this.maxUses = maxUses; }
}

