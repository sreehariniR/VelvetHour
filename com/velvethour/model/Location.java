package com.velvethour.model;

/**
 * Represents a geographical location with latitude and longitude coordinates.
 */
public class Location {
    private double latitude;
    private double longitude;
    private String address;
    private String city;
    private String state;
    private String zipCode;

    public Location(double latitude, double longitude, String address, String city, String state, String zipCode) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.address = address;
        this.city = city;
        this.state = state;
        this.zipCode = zipCode;
    }
    
    public Location(double latitude, double longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.address = "";
        this.city = "";
        this.state = "";
        this.zipCode = "";
    }

    /**
     * Calculates the distance between this location and another location using the Haversine formula.
     * @param other The other location to calculate distance to
     * @return Distance in kilometers
     */
    public double calculateDistance(Location other) {
        final int R = 6371; // Radius of the earth in km
        double latDistance = Math.toRadians(other.latitude - this.latitude);
        double lonDistance = Math.toRadians(other.longitude - this.longitude);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(this.latitude)) * Math.cos(Math.toRadians(other.latitude))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c; // Distance in km
    }

    /**
     * Gets a formatted address string.
     * @return Formatted address
     */
    public String getFormattedAddress() {
        return String.format("%s, %s, %s %s", address, city, state, zipCode);
    }

    // Getters and Setters
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public String getAddress() { return address; }
    public String getCity() { return city; }
    public String getState() { return state; }
    public String getZipCode() { return zipCode; }
    
    public void setLatitude(double latitude) { this.latitude = latitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
    public void setAddress(String address) { this.address = address; }
    public void setCity(String city) { this.city = city; }
    public void setState(String state) { this.state = state; }
    public void setZipCode(String zipCode) { this.zipCode = zipCode; }
}

