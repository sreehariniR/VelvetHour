package com.velvethour.model.salon;

/**
 * Represents a single service offered by a salon.
 */
public class Service {
    private String serviceId;
    private String name;
    private String description;
    private double cost;
    private int durationInMinutes;
    private Salon salon;

    public Service(String name, String description, double cost, int duration) {
        this.serviceId = java.util.UUID.randomUUID().toString();
        this.name = name;
        this.description = description;
        this.cost = cost;
        this.durationInMinutes = duration;
    }
    
    public Service(String name, double cost, int duration, String description) {
        this.serviceId = java.util.UUID.randomUUID().toString();
        this.name = name;
        this.cost = cost;
        this.durationInMinutes = duration;
        this.description = description;
    }

    public String getServiceDetails() {
        return String.format("%s (%d mins) - %.2f\n%s", name, durationInMinutes, cost, description);
    }

    // Getters and Setters
    public String getServiceId() { return serviceId; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public double getCost() { return cost; }
    public double getPrice() { return cost; } // Alias for compatibility
    public int getDurationInMinutes() { return durationInMinutes; }
    public int getDuration() { return durationInMinutes; } // Alias for compatibility
    public Salon getSalon() { return salon; }
    public void setSalon(Salon salon) { this.salon = salon; }
    public void setCost(double cost) { this.cost = cost; }
    public void setServiceId(String serviceId) { this.serviceId = serviceId; }
}

