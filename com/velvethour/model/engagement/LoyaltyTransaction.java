package com.velvethour.model.engagement;

import java.time.LocalDateTime;

/**
 * Represents a single loyalty points transaction.
 */
public class LoyaltyTransaction {
    private String transactionId;
    private String type; // EARNED or REDEEMED
    private int points;
    private String description;
    private LocalDateTime timestamp;

    public LoyaltyTransaction(String type, int points, String description, LocalDateTime timestamp) {
        this.transactionId = java.util.UUID.randomUUID().toString();
        this.type = type;
        this.points = points;
        this.description = description;
        this.timestamp = timestamp;
    }

    // Getters
    public String getTransactionId() { return transactionId; }
    public String getType() { return type; }
    public int getPoints() { return points; }
    public String getDescription() { return description; }
    public LocalDateTime getTimestamp() { return timestamp; }
}

