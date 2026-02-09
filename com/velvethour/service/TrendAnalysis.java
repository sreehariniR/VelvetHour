package com.velvethour.service;

/**
 * Represents trend analysis data for salon statistics.
 */
public class TrendAnalysis {
    private String trendDirection; // "UP", "DOWN", "STABLE"
    private double changePercentage;
    private String period;
    private String description;

    public TrendAnalysis(String trendDirection, double changePercentage, String period, String description) {
        this.trendDirection = trendDirection;
        this.changePercentage = changePercentage;
        this.period = period;
        this.description = description;
    }

    // Getters
    public String getTrendDirection() { return trendDirection; }
    public double getChangePercentage() { return changePercentage; }
    public String getPeriod() { return period; }
    public String getDescription() { return description; }

    // Setters
    public void setTrendDirection(String trendDirection) { this.trendDirection = trendDirection; }
    public void setChangePercentage(double changePercentage) { this.changePercentage = changePercentage; }
    public void setPeriod(String period) { this.period = period; }
    public void setDescription(String description) { this.description = description; }
}
