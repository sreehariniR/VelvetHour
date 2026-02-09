package com.velvethour.model.booking;

import com.velvethour.model.discount.Discount;
import com.velvethour.model.enums.PaymentStatus;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents a payment transaction for a booking.
 */
public class Payment {
    private String paymentId;
    private Booking booking;
    private double originalAmount;
    private double discountAmount;
    private double finalAmount;
    private List<String> appliedDiscounts;
    private PaymentStatus paymentStatus;
    private LocalDateTime paymentDate;
    private LocalDateTime transactionTime;
    private int loyaltyPointsEarned;

    public Payment(Booking booking) {
        this.paymentId = java.util.UUID.randomUUID().toString();
        this.booking = booking;
        this.appliedDiscounts = new java.util.ArrayList<>();
        this.paymentStatus = PaymentStatus.PENDING;
        this.originalAmount = booking.getBaseAmount();
        this.discountAmount = 0.0;
        this.finalAmount = originalAmount;
        this.loyaltyPointsEarned = 0;
    }

    public boolean processPayment(List<Discount> discounts) {
        this.finalAmount = applyDiscounts(discounts);
        this.transactionTime = LocalDateTime.now();
        this.paymentDate = LocalDateTime.now();
        // In a real system, this would interact with a payment gateway
        this.paymentStatus = PaymentStatus.COMPLETED;
        return true;
    }

    private double applyDiscounts(List<Discount> discounts) {
        double currentAmount = booking.getBaseAmount();
        for (Discount discount : discounts) {
            double beforeDiscount = currentAmount;
            currentAmount = discount.applyDiscount(currentAmount, booking);
            double discountAmount = beforeDiscount - currentAmount;
            if (discountAmount > 0) {
                appliedDiscounts.add(discount.getClass().getSimpleName() + ": Rs" + String.format("%.2f", discountAmount));
            }
        }
        this.discountAmount = originalAmount - currentAmount;
        return currentAmount;
    }

    public String generateReceipt() {
        StringBuilder receipt = new StringBuilder();
        receipt.append("=== PAYMENT RECEIPT ===\n");
        receipt.append("Payment ID: ").append(paymentId).append("\n");
        receipt.append("Booking ID: ").append(booking.getBookingId()).append("\n");
        receipt.append("Customer: ").append(booking.getCustomer().getName()).append("\n");
        receipt.append("Service: ").append(booking.getService().getName()).append("\n");
        receipt.append("Salon: ").append(booking.getSalon() != null ? booking.getSalon().getName() : "Unknown Salon").append("\n");
        receipt.append("Stylist: ").append(booking.getStylist().getName()).append("\n");
        receipt.append("Date: ").append(booking.getBookingTime().toString()).append("\n\n");
        
        receipt.append("=== PAYMENT DETAILS ===\n");
        receipt.append("Original Amount: Rs").append(String.format("%.2f", originalAmount)).append("\n");
        
        if (!appliedDiscounts.isEmpty()) {
            receipt.append("Discounts Applied:\n");
            for (String discount : appliedDiscounts) {
                receipt.append("   ").append(discount).append("\n");
            }
            receipt.append("Total Discount: Rs").append(String.format("%.2f", discountAmount)).append("\n");
        }
        
        receipt.append("Final Amount: Rs").append(String.format("%.2f", finalAmount)).append("\n");
        
        if (loyaltyPointsEarned > 0) {
            receipt.append("Loyalty Points Earned: ").append(loyaltyPointsEarned).append("\n");
        }
        
        receipt.append("Payment Status: ").append(paymentStatus).append("\n");
        receipt.append("Payment Date: ").append(paymentDate.toString()).append("\n");
        
        return receipt.toString();
    }
    
    // Getters and Setters
    public String getPaymentId() { return paymentId; }
    public Booking getBooking() { return booking; }
    public double getOriginalAmount() { return originalAmount; }
    public double getDiscountAmount() { return discountAmount; }
    public double getFinalAmount() { return finalAmount; }
    public List<String> getAppliedDiscounts() { return appliedDiscounts; }
    public PaymentStatus getPaymentStatus() { return paymentStatus; }
    public LocalDateTime getPaymentDate() { return paymentDate; }
    public LocalDateTime getTransactionTime() { return transactionTime; }
    public int getLoyaltyPointsEarned() { return loyaltyPointsEarned; }
    
    public void setOriginalAmount(double originalAmount) { this.originalAmount = originalAmount; }
    public void setDiscountAmount(double discountAmount) { this.discountAmount = discountAmount; }
    public void setFinalAmount(double finalAmount) { this.finalAmount = finalAmount; }
    public void setAppliedDiscounts(List<String> appliedDiscounts) { this.appliedDiscounts = appliedDiscounts; }
    public void setPaymentStatus(PaymentStatus paymentStatus) { this.paymentStatus = paymentStatus; }
    public void setPaymentDate(LocalDateTime paymentDate) { this.paymentDate = paymentDate; }
    public void setLoyaltyPointsEarned(int loyaltyPointsEarned) { this.loyaltyPointsEarned = loyaltyPointsEarned; }
}

