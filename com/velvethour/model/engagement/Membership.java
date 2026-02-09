package com.velvethour.model.engagement;

import com.velvethour.model.enums.MembershipStatus;
import com.velvethour.model.user.Customer;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a customer's membership with comprehensive benefits and features.
 */
public class Membership {
    private String membershipId;
    private Customer customer;
    private MembershipStatus status;
    private LocalDate startDate;
    private LocalDate expiryDate;
    private LocalDate lastPaymentDate;
    private int totalBookings;
    private double totalSpent;
    private List<String> usedBenefits;
    private boolean autoRenewal;

    public Membership(Customer customer, MembershipStatus status) {
        this.membershipId = java.util.UUID.randomUUID().toString();
        this.customer = customer;
        this.status = status;
        this.startDate = LocalDate.now();
        this.expiryDate = LocalDate.now().plusYears(1);
        this.lastPaymentDate = LocalDate.now();
        this.totalBookings = 0;
    this.totalSpent = 0.0;
        this.usedBenefits = new ArrayList<>();
        this.autoRenewal = false;
    }

    /**
     * Upgrades the membership to a new status.
     * @param newStatus New membership status
     */
    public void upgradeMembership(MembershipStatus newStatus) {
        this.status = newStatus;
        // Extend expiry date for upgrades
        this.expiryDate = LocalDate.now().plusYears(1);
    }

    /**
     * Gets comprehensive membership benefits as a formatted string.
     * @return Formatted benefits string
     */
    public String getBenefits() {
        if (status == MembershipStatus.NONE) {
            return "No active membership.";
        }

        StringBuilder benefits = new StringBuilder();
        benefits.append(status.getDisplayName()).append(" Benefits:\n");
        
        if (status.getServiceDiscountPercent() > 0) {
            benefits.append(" ").append(status.getServiceDiscountPercent()).append("% discount on all services\n");
        }
        
        if (status.getProductDiscountPercent() > 0) {
            benefits.append(" ").append(status.getProductDiscountPercent()).append("% discount on products\n");
        }
        
        if (status.hasPriorityBooking()) {
            benefits.append(" Priority booking access\n");
        }
        
        if (status.hasExclusiveServices()) {
            benefits.append(" Access to exclusive services\n");
        }
        
        if (status.hasFreeConsultation()) {
            benefits.append(" Free consultation sessions\n");
        }
        
        if (status.getLoyaltyPointsMultiplier() > 0) {
            benefits.append(" ").append(status.getLoyaltyPointsMultiplier()).append("x loyalty points multiplier\n");
        }

        benefits.append(" Monthly fee: Rs ").append(status.getMonthlyFee());
        
        return benefits.toString();
    }

    /**
     * Checks if the membership is currently active.
     * @return true if active, false if expired
     */
    public boolean isActive() {
        return LocalDate.now().isBefore(expiryDate) && status != MembershipStatus.NONE;
    }

    /**
     * Checks if the membership is expiring soon (within 30 days).
     * @return true if expiring soon, false otherwise
     */
    public boolean isExpiringSoon() {
        return ChronoUnit.DAYS.between(LocalDate.now(), expiryDate) <= 30;
    }

    /**
     * Gets the number of days until membership expires.
     * @return Days until expiry
     */
    public long getDaysUntilExpiry() {
        return ChronoUnit.DAYS.between(LocalDate.now(), expiryDate);
    }

    /**
     * Renews the membership for another year.
     */
    public void renewMembership() {
        this.expiryDate = LocalDate.now().plusYears(1);
        this.lastPaymentDate = LocalDate.now();
    }

    /**
     * Records a booking made by the member.
     */
    public void recordBooking() {
        this.totalBookings++;
    }

    /**
     * Records spending by the member.
     * @param amount Amount spent
     */
    public void recordSpending(double amount) {
        this.totalSpent += amount;
    }

    /**
     * Gets the discount amount for a service based on membership status.
     * @param servicePrice Original service price
     * @return Discount amount
     */
    public double getServiceDiscount(double servicePrice) {
        return servicePrice * (status.getServiceDiscountPercent() / 100.0);
    }

    /**
     * Gets the discount amount for a product based on membership status.
     * @param productPrice Original product price
     * @return Discount amount
     */
    public double getProductDiscount(double productPrice) {
        return productPrice * (status.getProductDiscountPercent() / 100.0);
    }

    /**
     * Checks if a benefit has been used.
     * @param benefit Benefit identifier
     * @return true if used, false otherwise
     */
    public boolean hasUsedBenefit(String benefit) {
        return usedBenefits.contains(benefit);
    }

    /**
     * Marks a benefit as used.
     * @param benefit Benefit identifier
     */
    public void markBenefitUsed(String benefit) {
        if (!usedBenefits.contains(benefit)) {
            usedBenefits.add(benefit);
        }
    }

    /**
     * Gets membership statistics.
     * @return Formatted statistics string
     */
    public String getMembershipStats() {
        StringBuilder sb = new StringBuilder();
        sb.append("Membership Stats:\n");
        sb.append("Status: ").append(status != null ? status.getDisplayName() : "N/A").append("\n");
        sb.append("Start Date: ").append(startDate != null ? startDate.toString() : "N/A").append("\n");
        sb.append("Expiry Date: ").append(expiryDate != null ? expiryDate.toString() : "N/A").append("\n");
        sb.append("Total Bookings: ").append(totalBookings).append("\n");
        sb.append("Total Spent: Rs ").append(String.format("%.2f", Double.valueOf(totalSpent))).append("\n");
        sb.append("Days Until Expiry: ").append((int) getDaysUntilExpiry());
        return sb.toString();
    }

    // Getters and Setters
    public String getMembershipId() { return membershipId; }
    public Customer getCustomer() { return customer; }
    public MembershipStatus getStatus() { return status; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public LocalDate getLastPaymentDate() { return lastPaymentDate; }
    public int getTotalBookings() { return totalBookings; }
    public double getTotalSpent() { return totalSpent; }
    public List<String> getUsedBenefits() { return usedBenefits; }
    public boolean isAutoRenewal() { return autoRenewal; }
    
    public void setMembershipId(String membershipId) { this.membershipId = membershipId; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }
    public void setLastPaymentDate(LocalDate lastPaymentDate) { this.lastPaymentDate = lastPaymentDate; }
    public void setTotalBookings(int totalBookings) { this.totalBookings = totalBookings; }
    public void setTotalSpent(double totalSpent) { this.totalSpent = totalSpent; }
    public void setAutoRenewal(boolean autoRenewal) { this.autoRenewal = autoRenewal; }
}

