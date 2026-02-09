package com.velvethour.service;

import com.velvethour.model.salon.Salon;
import java.util.HashMap;
import java.util.Map;

/**
 * Comprehensive salon statistics class.
 */
public class SalonStatistics {
    private Salon salon;
    private int totalReviews;
    private double averageRating;
    private Map<Integer, Integer> ratingDistribution;
    private Map<String, Double> detailedRatings;
    private int recentReviews;
    private int verifiedReviews;
    private Map<String, Integer> popularTags;
    private double responseRate;
    private double popularityScore;
    private TrendAnalysis trendAnalysis;

    public SalonStatistics(Salon salon) {
        this.salon = salon;
        this.totalReviews = 0;
        this.averageRating = 0.0;
        this.ratingDistribution = new HashMap<>();
        this.detailedRatings = new HashMap<>();
        this.recentReviews = 0;
        this.verifiedReviews = 0;
        this.popularTags = new HashMap<>();
        this.responseRate = 0.0;
        this.popularityScore = 0.0;
        this.trendAnalysis = new TrendAnalysis(new HashMap<>(), TrendDirection.STABLE);
    }

    public SalonStatistics(Salon salon, int totalReviews, double averageRating, 
                          Map<Integer, Integer> ratingDistribution, Map<String, Double> detailedRatings,
                          int recentReviews, int verifiedReviews, Map<String, Integer> popularTags,
                          double responseRate, double popularityScore, TrendAnalysis trendAnalysis) {
        this.salon = salon;
        this.totalReviews = totalReviews;
        this.averageRating = averageRating;
        this.ratingDistribution = ratingDistribution;
        this.detailedRatings = detailedRatings;
        this.recentReviews = recentReviews;
        this.verifiedReviews = verifiedReviews;
        this.popularTags = popularTags;
        this.responseRate = responseRate;
        this.popularityScore = popularityScore;
        this.trendAnalysis = trendAnalysis;
    }

    /**
     * Gets formatted statistics summary.
     */
    public String getStatisticsSummary() {
        StringBuilder summary = new StringBuilder();
        summary.append("=== SALON STATISTICS ===\n");
        summary.append("Salon: ").append(salon.getName()).append("\n");
        summary.append("Total Reviews: ").append(totalReviews).append("\n");
        summary.append("Average Rating: ").append(String.format("%.1f", averageRating)).append("/5\n");
        summary.append("Recent Reviews (30 days): ").append(recentReviews).append("\n");
        summary.append("Verified Reviews: ").append(verifiedReviews).append("\n");
        summary.append("Response Rate: ").append(String.format("%.1f", responseRate)).append("%\n");
        summary.append("Popularity Score: ").append(String.format("%.1f", popularityScore)).append("/100\n");
        summary.append("Trend: ").append(trendAnalysis.getTrend()).append("\n\n");
        
        summary.append("=== DETAILED RATINGS ===\n");
        for (Map.Entry<String, Double> entry : detailedRatings.entrySet()) {
            summary.append(entry.getKey()).append(": ").append(String.format("%.1f", entry.getValue())).append("/5\n");
        }
        
        return summary.toString();
    }

    // Getters
    public Salon getSalon() { return salon; }
    public int getTotalReviews() { return totalReviews; }
    public double getAverageRating() { return averageRating; }
    public Map<Integer, Integer> getRatingDistribution() { return ratingDistribution; }
    public Map<String, Double> getDetailedRatings() { return detailedRatings; }
    public int getRecentReviews() { return recentReviews; }
    public int getVerifiedReviews() { return verifiedReviews; }
    public Map<String, Integer> getPopularTags() { return popularTags; }
    public double getResponseRate() { return responseRate; }
    public double getPopularityScore() { return popularityScore; }
    public TrendAnalysis getTrendAnalysis() { return trendAnalysis; }
}

