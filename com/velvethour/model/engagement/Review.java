package com.velvethour.model.engagement;

import com.velvethour.model.user.Customer;
import com.velvethour.model.salon.Salon;
import com.velvethour.model.salon.Service;
import com.velvethour.model.salon.Stylist;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Comprehensive customer review system for salons with detailed metrics and verification.
 */
public class Review {
    private String reviewId;
    private Customer customer;
    private Salon salon;
    private Service service;
    private Stylist stylist;
    private int overallRating;
    private int serviceRating;
    private int cleanlinessRating;
    private int staffRating;
    private int atmosphereRating;
    private int valueRating;
    private String comment;
    private LocalDateTime datePosted;
    private boolean isVerified; // Whether the customer actually used the service
    private List<String> photos; // URLs to review photos
    private List<String> tags; // Tags like "great_service", "friendly_staff", etc.
    private int helpfulVotes;
    private boolean isFeatured; // Whether this review is featured by the salon
    private String response; // Salon manager's response to the review
    private LocalDateTime responseDate;

    public Review(String customerName, int rating, String comment) {
        this.reviewId = java.util.UUID.randomUUID().toString();
        this.customer = new Customer(customerName, "temp@email.com", "temp", "temp", "temp");
        this.overallRating = (rating < 1) ? 1 : Math.min(rating, 5);
        this.serviceRating = overallRating;
        this.cleanlinessRating = overallRating;
        this.staffRating = overallRating;
        this.atmosphereRating = overallRating;
        this.valueRating = overallRating;
        this.comment = comment;
        this.datePosted = LocalDateTime.now();
        this.isVerified = false;
        this.photos = new ArrayList<>();
        this.tags = new ArrayList<>();
        this.helpfulVotes = 0;
        this.isFeatured = false;
    }

    public Review(Customer customer, Salon salon, Service service, Stylist stylist, 
                 int overallRating, String comment) {
        this.reviewId = java.util.UUID.randomUUID().toString();
        this.customer = customer;
        this.salon = salon;
        this.service = service;
        this.stylist = stylist;
        this.overallRating = (overallRating < 1) ? 1 : Math.min(overallRating, 5);
        this.serviceRating = overallRating;
        this.cleanlinessRating = overallRating;
        this.staffRating = overallRating;
        this.atmosphereRating = overallRating;
        this.valueRating = overallRating;
        this.comment = comment;
        this.datePosted = LocalDateTime.now();
        this.isVerified = true; // Verified if linked to actual booking
        this.photos = new ArrayList<>();
        this.tags = new ArrayList<>();
        this.helpfulVotes = 0;
        this.isFeatured = false;
    }

    /**
     * Sets detailed ratings for different aspects of the salon experience.
     * @param serviceRating Service quality rating (1-5)
     * @param cleanlinessRating Cleanliness rating (1-5)
     * @param staffRating Staff friendliness rating (1-5)
     * @param atmosphereRating Atmosphere rating (1-5)
     * @param valueRating Value for money rating (1-5)
     */
    public void setDetailedRatings(int serviceRating, int cleanlinessRating, int staffRating, 
                                  int atmosphereRating, int valueRating) {
        this.serviceRating = Math.max(1, Math.min(5, serviceRating));
        this.cleanlinessRating = Math.max(1, Math.min(5, cleanlinessRating));
        this.staffRating = Math.max(1, Math.min(5, staffRating));
        this.atmosphereRating = Math.max(1, Math.min(5, atmosphereRating));
        this.valueRating = Math.max(1, Math.min(5, valueRating));
        
        // Recalculate overall rating as average
        this.overallRating = (int) Math.round((serviceRating + cleanlinessRating + staffRating + 
                                             atmosphereRating + valueRating) / 5.0);
    }

    /**
     * Adds a photo URL to the review.
     * @param photoUrl URL of the photo
     */
    public void addPhoto(String photoUrl) {
        if (!photos.contains(photoUrl)) {
            photos.add(photoUrl);
        }
    }

    /**
     * Adds a tag to the review.
     * @param tag Tag to add
     */
    public void addTag(String tag) {
        if (!tags.contains(tag)) {
            tags.add(tag);
        }
    }

    /**
     * Marks the review as helpful.
     */
    public void markHelpful() {
        this.helpfulVotes++;
    }

    /**
     * Gets the average of all detailed ratings.
     * @return Average rating
     */
    public double getAverageDetailedRating() {
        return (serviceRating + cleanlinessRating + staffRating + atmosphereRating + valueRating) / 5.0;
    }

    /**
     * Gets formatted review details with comprehensive information.
     * @return Formatted review string
     */
    public String getReviewDetails() {
        StringBuilder details = new StringBuilder();
        details.append("=== REVIEW DETAILS ===\n");
        details.append("Review ID: ").append(reviewId).append("\n");
        details.append("Customer: ").append(customer.getName()).append("\n");
        details.append("Salon: ").append(salon != null ? salon.getName() : "N/A").append("\n");
        details.append("Service: ").append(service != null ? service.getName() : "N/A").append("\n");
        details.append("Stylist: ").append(stylist != null ? stylist.getName() : "N/A").append("\n");
        details.append("Date: ").append(datePosted.toString()).append("\n");
        details.append("Verified: ").append(isVerified ? "Yes" : "No").append("\n\n");
        
        details.append("=== RATINGS ===\n");
        details.append("Overall Rating: ").append(overallRating).append("/5\n");
        details.append("Service Quality: ").append(serviceRating).append("/5\n");
        details.append("Cleanliness: ").append(cleanlinessRating).append("/5\n");
        details.append("Staff Friendliness: ").append(staffRating).append("/5\n");
        details.append("Atmosphere: ").append(atmosphereRating).append("/5\n");
        details.append("Value for Money: ").append(valueRating).append("/5\n\n");
        
        details.append("=== REVIEW ===\n");
        details.append("\"").append(comment).append("\"\n\n");
        
        if (!tags.isEmpty()) {
            details.append("Tags: ").append(String.join(", ", tags)).append("\n");
        }
        
        details.append("Helpful Votes: ").append(helpfulVotes).append("\n");
        
        if (isFeatured) {
            details.append("FEATURED REVIEW\n");
        }
        
        if (response != null && !response.isEmpty()) {
            details.append("\n=== SALON RESPONSE ===\n");
            details.append("\"").append(response).append("\"\n");
            details.append("Response Date: ").append(responseDate.toString()).append("\n");
        }
        
        return details.toString();
    }

    /**
     * Gets a summary of the review for display in lists.
     * @return Summary string
     */
    public String getReviewSummary() {
        return String.format("%d/5 by %s - \"%s\"", 
                overallRating, customer.getName(), 
                comment.length() > 100 ? comment.substring(0, 100) + "..." : comment);
    }

    /**
     * Adds a salon manager response to the review.
     * @param response Response text
     */
    public void addSalonResponse(String response) {
        this.response = response;
        this.responseDate = LocalDateTime.now();
    }

    // Getters and Setters
    public String getReviewId() { return reviewId; }
    public Customer getCustomer() { return customer; }
    public Salon getSalon() { return salon; }
    public Service getService() { return service; }
    public Stylist getStylist() { return stylist; }
    public int getOverallRating() { return overallRating; }
    public int getServiceRating() { return serviceRating; }
    public int getCleanlinessRating() { return cleanlinessRating; }
    public int getStaffRating() { return staffRating; }
    public int getAtmosphereRating() { return atmosphereRating; }
    public int getValueRating() { return valueRating; }
    public String getComment() { return comment; }
    public LocalDateTime getDatePosted() { return datePosted; }
    public boolean isVerified() { return isVerified; }
    public List<String> getPhotos() { return photos; }
    public List<String> getTags() { return tags; }
    public int getHelpfulVotes() { return helpfulVotes; }
    public boolean isFeatured() { return isFeatured; }
    public String getResponse() { return response; }
    public LocalDateTime getResponseDate() { return responseDate; }
    public String getCustomerName() { return customer != null ? customer.getName() : "Anonymous"; }
    public LocalDateTime getDate() { return datePosted; }
    public int getRating() { return overallRating; }
    public int getStylistRating() { return staffRating; }
    public int getAmbienceRating() { return atmosphereRating; }
    public LocalDateTime getReviewDate() { return datePosted; }
    
    public void setReviewId(String reviewId) { this.reviewId = reviewId; }
    public void setReviewDate(LocalDateTime reviewDate) { this.datePosted = reviewDate; }
    public void setSalon(Salon salon) { this.salon = salon; }
    public void setService(Service service) { this.service = service; }
    public void setStylist(Stylist stylist) { this.stylist = stylist; }
    public void setOverallRating(int overallRating) { this.overallRating = overallRating; }
    public void setComment(String comment) { this.comment = comment; }
    public void setVerified(boolean verified) { this.isVerified = verified; }
    public void setFeatured(boolean featured) { this.isFeatured = featured; }
}

