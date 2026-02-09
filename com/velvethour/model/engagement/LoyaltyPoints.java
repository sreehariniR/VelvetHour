package com.velvethour.model.engagement;

import com.velvethour.model.user.Customer;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a customer's loyalty points system with earning and redemption functionality.
 */
public class LoyaltyPoints {
    private String loyaltyId;
    private Customer customer;
    private int currentPoints;
    private int totalEarned;
    private int totalRedeemed;
    private List<LoyaltyTransaction> transactionHistory;
    private LocalDateTime lastUpdated;

    public LoyaltyPoints(Customer customer) {
        this.loyaltyId = java.util.UUID.randomUUID().toString();
        this.customer = customer;
        this.currentPoints = 0;
        this.totalEarned = 0;
        this.totalRedeemed = 0;
        this.transactionHistory = new ArrayList<>();
        this.lastUpdated = LocalDateTime.now();
    }

    /**
     * Earns loyalty points for a purchase.
     * @param amount Amount spent
     * @param transactionType Type of transaction (service, product, etc.)
     * @return Points earned
     */
    public int earnPoints(double amount, String transactionType) {
        int pointsEarned = calculatePoints(amount, transactionType);
        
        // Apply membership multiplier if customer has active membership
        if (customer.getMembership() != null && customer.getMembership().isActive()) {
            int multiplier = customer.getMembership().getStatus().getLoyaltyPointsMultiplier();
            if (multiplier > 0) {
                pointsEarned *= multiplier;
            }
        }
        
        this.currentPoints += pointsEarned;
        this.totalEarned += pointsEarned;
        this.lastUpdated = LocalDateTime.now();
        
        // Record transaction
        LoyaltyTransaction transaction = new LoyaltyTransaction(
            "EARNED", pointsEarned, "Purchase: " + transactionType, LocalDateTime.now()
        );
        transactionHistory.add(transaction);
        
        return pointsEarned;
    }

    /**
     * Redeems loyalty points for a discount.
     * @param pointsToRedeem Points to redeem
     * @param purpose Purpose of redemption
     * @return true if redemption successful, false if insufficient points
     */
    public boolean redeemPoints(int pointsToRedeem, String purpose) {
        if (pointsToRedeem > currentPoints || pointsToRedeem <= 0) {
            return false;
        }
        
        this.currentPoints -= pointsToRedeem;
        this.totalRedeemed += pointsToRedeem;
        this.lastUpdated = LocalDateTime.now();
        
        // Record transaction
        LoyaltyTransaction transaction = new LoyaltyTransaction(
            "REDEEMED", -pointsToRedeem, "Redemption: " + purpose, LocalDateTime.now()
        );
        transactionHistory.add(transaction);
        
        return true;
    }

    /**
     * Calculates points earned based on spending amount and transaction type.
     * @param amount Amount spent
     * @param transactionType Type of transaction
     * @return Points to be earned
     */
    private int calculatePoints(double amount, String transactionType) {
        int basePointsPerDollar = 1;
        
        // Different earning rates for different transaction types
        switch (transactionType.toLowerCase()) {
            case "service":
                basePointsPerDollar = 2; // 2 points per dollar for services
                break;
            case "product":
                basePointsPerDollar = 1; // 1 point per dollar for products
                break;
            case "membership":
                basePointsPerDollar = 5; // 5 points per dollar for membership fees
                break;
            default:
                basePointsPerDollar = 1;
        }
        
        return (int) (amount * basePointsPerDollar);
    }

    /**
     * Gets the monetary value of current points.
     * @return Rupee value of current points (100 points = Rs1)
     */
    public double getPointsValue() {
        return currentPoints / 100.0;
    }

    /**
     * Gets the maximum points that can be redeemed for a given amount.
     * @param maxAmount Maximum amount to redeem for
     * @return Maximum points that can be redeemed
     */
    public int getMaxRedeemablePoints(double maxAmount) {
        int maxPoints = (int) (maxAmount * 100); // 100 points = Rs1
        return Math.min(maxPoints, currentPoints);
    }

    /**
     * Calculates discount amount for points redemption.
     * @param pointsToRedeem Points to redeem
     * @return Discount amount in rupees
     */
    public double calculateDiscountAmount(int pointsToRedeem) {
        return pointsToRedeem / 100.0;
    }

    /**
     * Gets recent transaction history.
     * @param limit Number of recent transactions to return
     * @return List of recent transactions
     */
    public List<LoyaltyTransaction> getRecentTransactions(int limit) {
        return transactionHistory.stream()
                .sorted((t1, t2) -> t2.getTimestamp().compareTo(t1.getTimestamp()))
                .limit(limit)
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * Gets points summary information.
     * @return Formatted points summary
     */
    public String getPointsSummary() {
        return String.format("Loyalty Points Summary:\n" +
                "Current Points: %d (Value: Rs%.2f)\n" +
                "Total Earned: %d\n" +
                "Total Redeemed: %d\n" +
                "Last Updated: %s",
                currentPoints, getPointsValue(), totalEarned, totalRedeemed, lastUpdated);
    }

    // Getters and Setters
    public String getLoyaltyId() { return loyaltyId; }
    public Customer getCustomer() { return customer; }
    public int getCurrentPoints() { return currentPoints; }
    public int getTotalEarned() { return totalEarned; }
    public int getTotalRedeemed() { return totalRedeemed; }
    public List<LoyaltyTransaction> getTransactionHistory() { return transactionHistory; }
    public LocalDateTime getLastUpdated() { return lastUpdated; }
    
    public void setLoyaltyId(String loyaltyId) { this.loyaltyId = loyaltyId; }
    public void setCurrentPoints(int currentPoints) { this.currentPoints = currentPoints; }
    public void setTotalEarned(int totalEarned) { this.totalEarned = totalEarned; }
    public void setTotalRedeemed(int totalRedeemed) { this.totalRedeemed = totalRedeemed; }
    public void setLastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; }
}


