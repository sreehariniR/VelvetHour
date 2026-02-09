package com.velvethour.service;

import com.velvethour.model.engagement.Review;
import com.velvethour.model.salon.Salon;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Comprehensive analytics service for salon statistics and popularity metrics.
 */
public class SalonAnalyticsService {

    /**
     * Calculates comprehensive salon statistics.
     * @param salon Salon to analyze
     * @return SalonStatistics object with all metrics
     */
    public SalonStatistics calculateSalonStatistics(Salon salon) {
        List<Review> reviews = salon.getReviews();
        
        if (reviews.isEmpty()) {
            return new SalonStatistics(salon);
        }

        // Basic metrics
        int totalReviews = reviews.size();
        double averageRating = salon.getAverageRating();
        
        // Rating distribution
        Map<Integer, Integer> ratingDistribution = calculateRatingDistribution(reviews);
        
        // Detailed rating averages
        Map<String, Double> detailedRatings = calculateDetailedRatings(reviews);
        
        // Recent activity (last 30 days)
        int recentReviews = (int) reviews.stream()
                .filter(r -> ChronoUnit.DAYS.between(r.getDatePosted(), LocalDateTime.now()) <= 30)
                .count();
        
        // Verified vs unverified reviews
        int verifiedReviews = (int) reviews.stream().filter(Review::isVerified).count();
        
        // Popular tags
        Map<String, Integer> popularTags = calculatePopularTags(reviews);
        
        // Response rate (reviews with salon responses)
        int reviewsWithResponse = (int) reviews.stream()
                .filter(r -> r.getResponse() != null && !r.getResponse().isEmpty())
                .count();
        double responseRate = (double) reviewsWithResponse / totalReviews * 100;
        
        // Popularity score calculation
        double popularityScore = calculatePopularityScore(salon, reviews);
        
        // Trend analysis
        TrendAnalysis trendAnalysis = analyzeTrends(reviews);
        
        return new SalonStatistics(salon, totalReviews, averageRating, ratingDistribution, 
                                 detailedRatings, recentReviews, verifiedReviews, popularTags, 
                                 responseRate, popularityScore, trendAnalysis);
    }

    /**
     * Calculates rating distribution (how many reviews for each star rating).
     */
    private Map<Integer, Integer> calculateRatingDistribution(List<Review> reviews) {
        Map<Integer, Integer> distribution = new HashMap<>();
        for (int i = 1; i <= 5; i++) {
            distribution.put(i, 0);
        }
        
        for (Review review : reviews) {
            distribution.put(review.getOverallRating(), distribution.get(review.getOverallRating()) + 1);
        }
        
        return distribution;
    }

    /**
     * Calculates detailed rating averages.
     */
    private Map<String, Double> calculateDetailedRatings(List<Review> reviews) {
        Map<String, Double> detailedRatings = new HashMap<>();
        
        double serviceAvg = reviews.stream().mapToInt(Review::getServiceRating).average().orElse(0.0);
        double cleanlinessAvg = reviews.stream().mapToInt(Review::getCleanlinessRating).average().orElse(0.0);
        double staffAvg = reviews.stream().mapToInt(Review::getStaffRating).average().orElse(0.0);
        double atmosphereAvg = reviews.stream().mapToInt(Review::getAtmosphereRating).average().orElse(0.0);
        double valueAvg = reviews.stream().mapToInt(Review::getValueRating).average().orElse(0.0);
        
        detailedRatings.put("Service Quality", serviceAvg);
        detailedRatings.put("Cleanliness", cleanlinessAvg);
        detailedRatings.put("Staff Friendliness", staffAvg);
        detailedRatings.put("Atmosphere", atmosphereAvg);
        detailedRatings.put("Value for Money", valueAvg);
        
        return detailedRatings;
    }

    /**
     * Calculates popular tags from reviews.
     */
    private Map<String, Integer> calculatePopularTags(List<Review> reviews) {
        Map<String, Integer> tagCounts = new HashMap<>();
        
        for (Review review : reviews) {
            for (String tag : review.getTags()) {
                tagCounts.put(tag, tagCounts.getOrDefault(tag, 0) + 1);
            }
        }
        
        // Return top 10 most popular tags
        return tagCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(10)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, 
                        (e1, e2) -> e1, LinkedHashMap::new));
    }

    /**
     * Calculates overall popularity score for the salon.
     */
    private double calculatePopularityScore(Salon salon, List<Review> reviews) {
        double ratingScore = salon.getAverageRating() * 20; 
        double volumeScore = Math.min(reviews.size() * 2, 50); // Max 50 points for volume
        double recencyScore = calculateRecencyScore(reviews); // 0-20 points
        double responseScore = calculateResponseScore(reviews); // 0-10 points
        
        return ratingScore + volumeScore + recencyScore + responseScore;
    }

    /**
     * Calculates recency score based on how recent the reviews are.
     */
    private double calculateRecencyScore(List<Review> reviews) {
        long daysSinceLastReview = reviews.stream()
                .mapToLong(r -> ChronoUnit.DAYS.between(r.getDatePosted(), LocalDateTime.now()))
                .min()
                .orElse(365); // Default to 1 year if no reviews
        
        // Higher score for more recent reviews
        if (daysSinceLastReview <= 7) return 20;
        if (daysSinceLastReview <= 30) return 15;
        if (daysSinceLastReview <= 90) return 10;
        if (daysSinceLastReview <= 180) return 5;
        return 0;
    }

    /**
     * Calculates response score based on salon manager responsiveness.
     */
    private double calculateResponseScore(List<Review> reviews) {
        if (reviews.isEmpty()) return 0;
        
        long reviewsWithResponse = reviews.stream()
                .filter(r -> r.getResponse() != null && !r.getResponse().isEmpty())
                .count();
        
        double responseRate = (double) reviewsWithResponse / reviews.size();
        return responseRate * 10; // 0-10 points
    }

    /**
     * Analyzes trends in reviews over time.
     */
    private TrendAnalysis analyzeTrends(List<Review> reviews) {
        // Group reviews by month
        Map<String, List<Review>> monthlyReviews = reviews.stream()
                .collect(Collectors.groupingBy(r -> r.getDatePosted().toLocalDate().toString().substring(0, 7)));
        
        // Calculate monthly averages
        Map<String, Double> monthlyAverages = new HashMap<>();
        for (Map.Entry<String, List<Review>> entry : monthlyReviews.entrySet()) {
            double avg = entry.getValue().stream()
                    .mapToInt(Review::getOverallRating)
                    .average()
                    .orElse(0.0);
            monthlyAverages.put(entry.getKey(), avg);
        }
        
        // Determine trend direction
        TrendDirection trend = calculateTrendDirection(monthlyAverages);
        
        return new TrendAnalysis(monthlyAverages, trend);
    }

    /**
     * Determines if ratings are trending up, down, or stable.
     */
    private TrendDirection calculateTrendDirection(Map<String, Double> monthlyAverages) {
        if (monthlyAverages.size() < 2) {
            return TrendDirection.STABLE;
        }
        
        List<Double> averages = new ArrayList<>(monthlyAverages.values());
        Collections.sort(averages);
        
        double firstHalf = averages.subList(0, averages.size() / 2).stream()
                .mapToDouble(Double::doubleValue).average().orElse(0.0);
        double secondHalf = averages.subList(averages.size() / 2, averages.size()).stream()
                .mapToDouble(Double::doubleValue).average().orElse(0.0);
        
        double difference = secondHalf - firstHalf;
        
        if (difference > 0.2) return TrendDirection.IMPROVING;
        if (difference < -0.2) return TrendDirection.DECLINING;
        return TrendDirection.STABLE;
    }

    /**
     * Gets salon ranking compared to other salons.
     * @param salons List of all salons
     * @param targetSalon Salon to rank
     * @return Ranking position (1-based)
     */
    public int getSalonRanking(List<Salon> salons, Salon targetSalon) {
        List<Salon> sortedSalons = salons.stream()
                .sorted((s1, s2) -> {
                    SalonStatistics stats1 = calculateSalonStatistics(s1);
                    SalonStatistics stats2 = calculateSalonStatistics(s2);
                    return Double.compare(stats2.getPopularityScore(), stats1.getPopularityScore());
                })
                .collect(Collectors.toList());
        
        return sortedSalons.indexOf(targetSalon) + 1;
    }

    /**
     * Gets competitor analysis for a salon.
     * @param salons List of all salons
     * @param targetSalon Target salon
     * @return CompetitorAnalysis object
     */
    public CompetitorAnalysis getCompetitorAnalysis(List<Salon> salons, Salon targetSalon) {
        List<Salon> competitors = salons.stream()
                .filter(s -> !s.getSalonId().equals(targetSalon.getSalonId()))
                .collect(Collectors.toList());
        
        SalonStatistics targetStats = calculateSalonStatistics(targetSalon);
        
        double avgCompetitorRating = competitors.stream()
                .mapToDouble(Salon::getAverageRating)
                .average()
                .orElse(0.0);
        
        double avgCompetitorReviews = competitors.stream()
                .mapToInt(s -> s.getReviews().size())
                .average()
                .orElse(0.0);
        
        double avgCompetitorPopularity = competitors.stream()
                .mapToDouble(s -> calculatePopularityScore(s, s.getReviews()))
                .average()
                .orElse(0.0);
        
        return new CompetitorAnalysis(targetStats, avgCompetitorRating, avgCompetitorReviews, avgCompetitorPopularity);
    }
}


/**
 * Trend analysis class.
 */
class TrendAnalysis {
    private Map<String, Double> monthlyAverages;
    private TrendDirection trend;

    public TrendAnalysis(Map<String, Double> monthlyAverages, TrendDirection trend) {
        this.monthlyAverages = monthlyAverages;
        this.trend = trend;
    }

    // Getters
    public Map<String, Double> getMonthlyAverages() { return monthlyAverages; }
    public TrendDirection getTrend() { return trend; }
}

/**
 * Competitor analysis class.
 */
class CompetitorAnalysis {
    private SalonStatistics targetStats;
    private double avgCompetitorRating;
    private double avgCompetitorReviews;
    private double avgCompetitorPopularity;

    public CompetitorAnalysis(SalonStatistics targetStats, double avgCompetitorRating, 
                            double avgCompetitorReviews, double avgCompetitorPopularity) {
        this.targetStats = targetStats;
        this.avgCompetitorRating = avgCompetitorRating;
        this.avgCompetitorReviews = avgCompetitorReviews;
        this.avgCompetitorPopularity = avgCompetitorPopularity;
    }

    // Getters
    public SalonStatistics getTargetStats() { return targetStats; }
    public double getAvgCompetitorRating() { return avgCompetitorRating; }
    public double getAvgCompetitorReviews() { return avgCompetitorReviews; }
    public double getAvgCompetitorPopularity() { return avgCompetitorPopularity; }
}

/**
 * Trend direction enumeration.
 */
enum TrendDirection {
    IMPROVING,
    DECLINING,
    STABLE
}

