package com.velvethour.model.discount;

import com.velvethour.model.booking.Booking;

/**
 * A discount offered by a salon, often with a minimum spending requirement.
 */
public class SalonDiscount implements Discount {
    private double flatDiscountAmount;
    private double minimumBillAmount;

    public SalonDiscount(double amount, double minBill) {
        this.flatDiscountAmount = amount;
        this.minimumBillAmount = minBill;
    }

    @Override
    public double applyDiscount(double originalAmount, Booking booking) {
        if (originalAmount >= minimumBillAmount) {
            return Math.max(0, originalAmount - flatDiscountAmount);
        }
        return originalAmount;
    }
}

