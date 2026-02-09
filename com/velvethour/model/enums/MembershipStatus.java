package com.velvethour.model.enums;

/**
 * Enumeration for customer membership levels with comprehensive benefits.
 */
public enum MembershipStatus {
    NONE(0, 0, 0, false, false, false, 0, "No Membership"),
    SILVER(5, 3, 0, false, false, false, 100, "Silver Membership"),
    GOLD(10, 5, 0, true, false, false, 200, "Gold Membership"),
    PLATINUM(15, 8, 2, true, true, true, 300, "Platinum Membership"),
    DIAMOND(20, 10, 5, true, true, true, 500, "Diamond Membership");

    private final int serviceDiscountPercent;
    private final int productDiscountPercent;
    private final int loyaltyPointsMultiplier;
    private final boolean priorityBooking;
    private final boolean exclusiveServices;
    private final boolean freeConsultation;
    private final double monthlyFee;
    private final String displayName;

    MembershipStatus(int serviceDiscountPercent, int productDiscountPercent, int loyaltyPointsMultiplier,
                    boolean priorityBooking, boolean exclusiveServices, boolean freeConsultation,
                    double monthlyFee, String displayName) {
        this.serviceDiscountPercent = serviceDiscountPercent;
        this.productDiscountPercent = productDiscountPercent;
        this.loyaltyPointsMultiplier = loyaltyPointsMultiplier;
        this.priorityBooking = priorityBooking;
        this.exclusiveServices = exclusiveServices;
        this.freeConsultation = freeConsultation;
        this.monthlyFee = monthlyFee;
        this.displayName = displayName;
    }

    // Getters
    public int getServiceDiscountPercent() { return serviceDiscountPercent; }
    public int getProductDiscountPercent() { return productDiscountPercent; }
    public int getLoyaltyPointsMultiplier() { return loyaltyPointsMultiplier; }
    public boolean hasPriorityBooking() { return priorityBooking; }
    public boolean hasExclusiveServices() { return exclusiveServices; }
    public boolean hasFreeConsultation() { return freeConsultation; }
    public double getMonthlyFee() { return monthlyFee; }
    public String getDisplayName() { return displayName; }
}

