package com.velvethour.model.discount;

import com.velvethour.model.booking.Booking;

/**
 * Interface defining a contract for applying discounts to a booking.
 */
public interface Discount {
    /**
     * Applies a specific discount logic to an amount.
     * @param originalAmount The original amount of the bill.
     * @param booking The booking to which the discount is being applied.
     * @return The new amount after the discount.
     */
    double applyDiscount(double originalAmount, Booking booking);
}

