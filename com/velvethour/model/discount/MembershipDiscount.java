package com.velvethour.model.discount;

import com.velvethour.model.booking.Booking;
import com.velvethour.model.enums.MembershipStatus;
import com.velvethour.model.user.Customer;

import java.util.HashMap;
import java.util.Map;

/**
 * A discount based on the customer's membership level.
 */
public class MembershipDiscount implements Discount {
    private Map<MembershipStatus, Double> discountRates;

    public MembershipDiscount() {
        this.discountRates = new HashMap<>();
        // Example rates
        discountRates.put(MembershipStatus.SILVER, 5.0);
        discountRates.put(MembershipStatus.GOLD, 10.0);
        discountRates.put(MembershipStatus.PLATINUM, 15.0);
    }

    @Override
    public double applyDiscount(double originalAmount, Booking booking) {
        Customer customer = booking.getCustomer();
        if (customer.getMembership() != null) {
            MembershipStatus status = customer.getMembership().getStatus();
            double percentage = discountRates.getOrDefault(status, 0.0);
            return originalAmount * (1 - (percentage / 100.0));
        }
        return originalAmount;
    }
}

