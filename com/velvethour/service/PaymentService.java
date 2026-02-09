package com.velvethour.service;

import com.velvethour.model.booking.Booking;
import com.velvethour.model.booking.Payment;
import com.velvethour.model.discount.Discount;
import com.velvethour.model.discount.MembershipDiscount;
import com.velvethour.model.discount.SalonDiscount;
import com.velvethour.model.discount.SalonSpecificDiscount;
import com.velvethour.model.discount.ComboDiscount;
import com.velvethour.model.engagement.LoyaltyPoints;
import com.velvethour.model.order.ProductOrder;
import com.velvethour.model.user.Customer;
import com.velvethour.repository.SalonRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Comprehensive payment service that handles all types of payments and discount applications.
 */
public class PaymentService {
    private SalonRepository salonRepository;
    private List<Discount> activeDiscounts;

    public PaymentService(SalonRepository salonRepository) {
        this.salonRepository = salonRepository;
        this.activeDiscounts = new ArrayList<>();
        initializeDefaultDiscounts();
    }

    /**
     * Processes payment for a service booking with all applicable discounts.
     * @param booking Booking to process payment for
     * @param loyaltyPointsToRedeem Loyalty points to redeem (optional)
     * @return Payment object with final details
     */
    public Payment processServicePayment(Booking booking, int loyaltyPointsToRedeem) {
        double originalAmount = booking.getBaseAmount();
        double discountedAmount = originalAmount;
        List<String> appliedDiscounts = new ArrayList<>();
        
        // Apply membership discount
        if (booking.getCustomer().getMembership() != null && booking.getCustomer().getMembership().isActive()) {
            double membershipDiscount = booking.getCustomer().getMembership().getServiceDiscount(originalAmount);
            discountedAmount -= membershipDiscount;
            appliedDiscounts.add(String.format("Membership Discount: %.2f", membershipDiscount));
        }
        
        // Apply salon-specific discounts
        List<SalonSpecificDiscount> salonDiscounts = getSalonSpecificDiscounts(booking.getSalon().getSalonId());
        for (SalonSpecificDiscount discount : salonDiscounts) {
            if (discount.isApplicable(booking)) {
                double beforeDiscount = discountedAmount;
                discountedAmount = discount.applyDiscount(discountedAmount, booking);
                double discountAmount = beforeDiscount - discountedAmount;
                appliedDiscounts.add(String.format("%s: %.2f", discount.getDiscountName(), discountAmount));
            }
        }
        
        // Apply combo discounts
        List<ComboDiscount> comboDiscounts = getComboDiscounts();
        for (ComboDiscount discount : comboDiscounts) {
            if (discount.isApplicable(booking)) {
                double beforeDiscount = discountedAmount;
                discountedAmount = discount.applyDiscount(discountedAmount, booking);
                double discountAmount = beforeDiscount - discountedAmount;
                appliedDiscounts.add(String.format("%s: %.2f", discount.getComboName(), discountAmount));
            }
        }
        
        // Apply loyalty points redemption
        double loyaltyDiscount = 0;
        if (loyaltyPointsToRedeem > 0) {
            Customer customer = booking.getCustomer();
            if (customer.getLoyaltyPoints().getCurrentPoints() >= loyaltyPointsToRedeem) {
                loyaltyDiscount = customer.getLoyaltyPoints().calculateDiscountAmount(loyaltyPointsToRedeem);
                discountedAmount -= loyaltyDiscount;
                customer.redeemLoyaltyPoints(loyaltyPointsToRedeem, "service_payment");
                appliedDiscounts.add(String.format("Loyalty Points (%d points): %.2f", loyaltyPointsToRedeem, loyaltyDiscount));
            }
        }
        
        // Ensure amount doesn't go below zero
        discountedAmount = Math.max(0, discountedAmount);
        
        // Create payment record
        Payment payment = new Payment(booking);
        payment.setOriginalAmount(originalAmount);
        payment.setDiscountAmount(originalAmount - discountedAmount);
        payment.setFinalAmount(discountedAmount);
        payment.setAppliedDiscounts(appliedDiscounts);
        payment.setPaymentDate(LocalDateTime.now());
        payment.setPaymentStatus(com.velvethour.model.enums.PaymentStatus.COMPLETED);
        
        // Earn loyalty points for the payment
        int pointsEarned = booking.getCustomer().earnLoyaltyPoints(discountedAmount, "service");
        payment.setLoyaltyPointsEarned(pointsEarned);
        
        return payment;
    }

    /**
     * Processes payment for a product order with all applicable discounts.
     * @param order Product order to process payment for
     * @param loyaltyPointsToRedeem Loyalty points to redeem (optional)
     * @return Payment object with final details
     */
    public Payment processProductPayment(ProductOrder order, int loyaltyPointsToRedeem) {
        double originalAmount = order.getSubtotal();
        double discountedAmount = originalAmount;
        List<String> appliedDiscounts = new ArrayList<>();
        
        // Apply membership discount on products
        if (order.getCustomer().getMembership() != null && order.getCustomer().getMembership().isActive()) {
            double membershipDiscount = order.getCustomer().getMembership().getProductDiscount(originalAmount);
            discountedAmount -= membershipDiscount;
            appliedDiscounts.add(String.format("Membership Product Discount: %.2f", membershipDiscount));
        }
        
        // Apply salon-specific discounts for products
        List<SalonSpecificDiscount> salonDiscounts = getSalonSpecificDiscounts(order.getSalon().getSalonId());
        for (SalonSpecificDiscount discount : salonDiscounts) {
            // Check if discount applies to products (you might need to modify SalonSpecificDiscount to support products)
            if (discount.isCurrentlyActive() && discount.getMinimumOrderAmount() <= originalAmount) {
                double beforeDiscount = discountedAmount;
                // For products, we'll use a simplified discount calculation
                double discountAmount = originalAmount * (discount.getDiscountPercentage() / 100.0);
                discountedAmount -= discountAmount;
                appliedDiscounts.add(String.format("%s (Products): %.2f", discount.getDiscountName(), discountAmount));
            }
        }
        
        // Apply loyalty points redemption
        double loyaltyDiscount = 0;
        if (loyaltyPointsToRedeem > 0) {
            Customer customer = order.getCustomer();
            if (customer.getLoyaltyPoints().getCurrentPoints() >= loyaltyPointsToRedeem) {
                loyaltyDiscount = customer.getLoyaltyPoints().calculateDiscountAmount(loyaltyPointsToRedeem);
                discountedAmount -= loyaltyDiscount;
                customer.redeemLoyaltyPoints(loyaltyPointsToRedeem, "product_purchase");
                appliedDiscounts.add(String.format("Loyalty Points (%d points): %.2f", loyaltyPointsToRedeem, loyaltyDiscount));
            }
        }
        
        // Ensure amount doesn't go below zero
        discountedAmount = Math.max(0, discountedAmount);
        
        // Create a dummy booking for payment processing (you might want to create a separate Payment class for products)
        Booking dummyBooking = new Booking(order.getCustomer(), order.getSalon(), 
                                         order.getSalon().getServices().get(0), 
                                         order.getSalon().getStylists().get(0), 
                                         LocalDateTime.now());
        dummyBooking.setBaseAmount(originalAmount);
        
        Payment payment = new Payment(dummyBooking);
        payment.setOriginalAmount(originalAmount);
        payment.setDiscountAmount(originalAmount - discountedAmount);
        payment.setFinalAmount(discountedAmount);
        payment.setAppliedDiscounts(appliedDiscounts);
        payment.setPaymentDate(LocalDateTime.now());
        payment.setPaymentStatus(com.velvethour.model.enums.PaymentStatus.COMPLETED);
        
        // Earn loyalty points for the payment
        int pointsEarned = order.getCustomer().earnLoyaltyPoints(discountedAmount, "product");
        payment.setLoyaltyPointsEarned(pointsEarned);
        
        return payment;
    }

    /**
     * Calculates potential savings for a booking without processing payment.
     * @param booking Booking to calculate savings for
     * @param loyaltyPointsToRedeem Loyalty points to redeem
     * @return PaymentPreview object with savings breakdown
     */
    public PaymentPreview calculateSavings(Booking booking, int loyaltyPointsToRedeem) {
        double originalAmount = booking.getBaseAmount();
        double totalSavings = 0;
        List<String> availableDiscounts = new ArrayList<>();
        
        // Calculate membership savings
        if (booking.getCustomer().getMembership() != null && booking.getCustomer().getMembership().isActive()) {
            double membershipDiscount = booking.getCustomer().getMembership().getServiceDiscount(originalAmount);
            totalSavings += membershipDiscount;
            availableDiscounts.add(String.format("Membership Discount: %.2f", membershipDiscount));
        }
        
        // Calculate salon-specific discount savings
        List<SalonSpecificDiscount> salonDiscounts = getSalonSpecificDiscounts(booking.getSalon().getSalonId());
        for (SalonSpecificDiscount discount : salonDiscounts) {
            if (discount.isApplicable(booking)) {
                double discountAmount = discount.calculateDiscountAmount(originalAmount);
                totalSavings += discountAmount;
                availableDiscounts.add(String.format("%s: %.2f", discount.getDiscountName(), discountAmount));
            }
        }
        
        // Calculate combo discount savings
        List<ComboDiscount> comboDiscounts = getComboDiscounts();
        for (ComboDiscount discount : comboDiscounts) {
            if (discount.isApplicable(booking)) {
                double discountAmount = discount.calculateDiscountAmount(originalAmount);
                totalSavings += discountAmount;
                availableDiscounts.add(String.format("%s: %.2f", discount.getComboName(), discountAmount));
            }
        }
        
        // Calculate loyalty points savings
        if (loyaltyPointsToRedeem > 0) {
            Customer customer = booking.getCustomer();
            if (customer.getLoyaltyPoints().getCurrentPoints() >= loyaltyPointsToRedeem) {
                double loyaltyDiscount = customer.getLoyaltyPoints().calculateDiscountAmount(loyaltyPointsToRedeem);
                totalSavings += loyaltyDiscount;
                availableDiscounts.add(String.format("Loyalty Points (%d points): %.2f", loyaltyPointsToRedeem, loyaltyDiscount));
            }
        }
        
        double finalAmount = Math.max(0, originalAmount - totalSavings);
        
        return new PaymentPreview(originalAmount, totalSavings, finalAmount, availableDiscounts);
    }

    /**
     * Gets salon-specific discounts for a salon.
     * @param salonId Salon ID
     * @return List of salon-specific discounts
     */
    private List<SalonSpecificDiscount> getSalonSpecificDiscounts(String salonId) {
        // In a real system, this would query a database
        // For now, return empty list
        return new ArrayList<>();
    }

    /**
     * Gets available combo discounts.
     * @return List of combo discounts
     */
    private List<ComboDiscount> getComboDiscounts() {
        // In a real system, this would query a database
        // For now, return empty list
        return new ArrayList<>();
    }

    /**
     * Initializes default discounts.
     */
    private void initializeDefaultDiscounts() {
        activeDiscounts.add(new MembershipDiscount());
        activeDiscounts.add(new SalonDiscount(10.00, 100.00));
    }

    /**
     * Adds a new active discount.
     * @param discount Discount to add
     */
    public void addActiveDiscount(Discount discount) {
        activeDiscounts.add(discount);
    }

    /**
     * Removes a discount from active discounts.
     * @param discount Discount to remove
     */
    public void removeActiveDiscount(Discount discount) {
        activeDiscounts.remove(discount);
    }

    /**
     * Gets all active discounts.
     * @return List of active discounts
     */
    public List<Discount> getActiveDiscounts() {
        return new ArrayList<>(activeDiscounts);
    }

    /**
     * Class representing a payment preview with savings breakdown.
     */
    public static class PaymentPreview {
        private double originalAmount;
        private double totalSavings;
        private double finalAmount;
        private List<String> availableDiscounts;

        public PaymentPreview(double originalAmount, double totalSavings, double finalAmount, List<String> availableDiscounts) {
            this.originalAmount = originalAmount;
            this.totalSavings = totalSavings;
            this.finalAmount = finalAmount;
            this.availableDiscounts = availableDiscounts;
        }

        // Getters
        public double getOriginalAmount() { return originalAmount; }
        public double getTotalSavings() { return totalSavings; }
        public double getFinalAmount() { return finalAmount; }
        public List<String> getAvailableDiscounts() { return availableDiscounts; }

        /**
         * Gets formatted preview string.
         * @return Formatted preview
         */
        public String getFormattedPreview() {
            StringBuilder preview = new StringBuilder();
            preview.append("Payment Preview:\n");
            preview.append("Original Amount: ").append(String.format("%.2f", originalAmount)).append("\n");
            preview.append("Total Savings: ").append(String.format("%.2f", totalSavings)).append("\n");
            preview.append("Final Amount: ").append(String.format("%.2f", finalAmount)).append("\n");
            preview.append("\nAvailable Discounts:\n");
            
            for (String discount : availableDiscounts) {
                preview.append(" ").append(discount).append("\n");
            }
            
            return preview.toString();
        }
    }
}

