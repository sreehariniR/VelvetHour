package com.velvethour.service;

import com.velvethour.model.Location;
import com.velvethour.model.salon.Salon;
import com.velvethour.repository.SalonRepository;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service class for discovering and searching salons based on location and criteria.
 */
public class SalonDiscoveryService {
    private SalonRepository salonRepository;

    public SalonDiscoveryService(SalonRepository salonRepository) {
        this.salonRepository = salonRepository;
    }

    /**
     * Finds salons near a given location within a specified radius.
     * @param userLocation User's current location
     * @param radiusInKm Search radius in kilometers
     * @return List of nearby salons sorted by distance
     */
    public List<Salon> findNearbySalons(Location userLocation, double radiusInKm) {
        List<Salon> allSalons = salonRepository.findAll();
        
        return allSalons.stream()
                .filter(salon -> {
                    Location salonLocation = salon.getLocation();
                    double distance = userLocation.calculateDistance(salonLocation);
                    return distance <= radiusInKm;
                })
                .sorted((s1, s2) -> {
                    double dist1 = userLocation.calculateDistance(s1.getLocation());
                    double dist2 = userLocation.calculateDistance(s2.getLocation());
                    return Double.compare(dist1, dist2);
                })
                .collect(Collectors.toList());
    }

    /**
     * Searches for salons by name.
     * @param searchTerm Name or partial name to search for
     * @return List of salons matching the search term
     */
    public List<Salon> searchSalonsByName(String searchTerm) {
        return salonRepository.findAll().stream()
                .filter(salon -> salon.getName().toLowerCase().contains(searchTerm.toLowerCase()))
                .collect(Collectors.toList());
    }

    /**
     * Finds salons that offer a specific service.
     * @param serviceName Name of the service to search for
     * @return List of salons offering the specified service
     */
    public List<Salon> findSalonsByService(String serviceName) {
        return salonRepository.findAll().stream()
                .filter(salon -> salon.getServices().stream()
                        .anyMatch(service -> service.getName().toLowerCase().contains(serviceName.toLowerCase())))
                .collect(Collectors.toList());
    }

    /**
     * Finds salons by city.
     * @param city City name to search in
     * @return List of salons in the specified city
     */
    public List<Salon> findSalonsByCity(String city) {
        return salonRepository.findAll().stream()
                .filter(salon -> salon.getLocation().getCity().toLowerCase().equals(city.toLowerCase()))
                .collect(Collectors.toList());
    }

    /**
     * Gets salons sorted by rating (highest first).
     * @return List of salons sorted by average rating
     */
    public List<Salon> getSalonsByRating() {
        return salonRepository.findAll().stream()
                .filter(salon -> salon.getAverageRating() > 0)
                .sorted((s1, s2) -> Double.compare(s2.getAverageRating(), s1.getAverageRating()))
                .collect(Collectors.toList());
    }

    /**
     * Gets salons with a minimum rating.
     * @param minRating Minimum rating threshold
     * @return List of salons with rating >= minRating
     */
    public List<Salon> getSalonsByMinRating(double minRating) {
        return salonRepository.findAll().stream()
                .filter(salon -> salon.getAverageRating() >= minRating)
                .sorted((s1, s2) -> Double.compare(s2.getAverageRating(), s1.getAverageRating()))
                .collect(Collectors.toList());
    }

    /**
     * Finds salons with available time slots for a specific date.
     * @param date Date to check availability for
     * @return List of salons with available slots
     */
    public List<Salon> findSalonsWithAvailability(Date date) {
        return salonRepository.findAll().stream()
                .filter(salon -> !salon.getAvailableSlots("", date).isEmpty())
                .collect(Collectors.toList());
    }

    /**
     * Advanced search combining multiple criteria.
     * @param userLocation User's location (optional)
     * @param radiusInKm Search radius (optional)
     * @param serviceName Service name (optional)
     * @param city City name (optional)
     * @param minRating Minimum rating (optional)
     * @return List of salons matching all criteria
     */
    public List<Salon> advancedSearch(Location userLocation, Double radiusInKm, String serviceName, 
                                    String city, Double minRating) {
        List<Salon> results = salonRepository.findAll();

        // Filter by location and radius
        if (userLocation != null && radiusInKm != null) {
            results = results.stream()
                    .filter(salon -> userLocation.calculateDistance(salon.getLocation()) <= radiusInKm)
                    .collect(Collectors.toList());
        }

        // Filter by service
        if (serviceName != null && !serviceName.trim().isEmpty()) {
            results = results.stream()
                    .filter(salon -> salon.getServices().stream()
                            .anyMatch(service -> service.getName().toLowerCase().contains(serviceName.toLowerCase())))
                    .collect(Collectors.toList());
        }

        // Filter by city
        if (city != null && !city.trim().isEmpty()) {
            results = results.stream()
                    .filter(salon -> salon.getLocation().getCity().toLowerCase().equals(city.toLowerCase()))
                    .collect(Collectors.toList());
        }

        // Filter by minimum rating
        if (minRating != null) {
            results = results.stream()
                    .filter(salon -> salon.getAverageRating() >= minRating)
                    .collect(Collectors.toList());
        }

        // Sort by rating if no location-based sorting
        if (userLocation == null) {
            results = results.stream()
                    .sorted((s1, s2) -> Double.compare(s2.getAverageRating(), s1.getAverageRating()))
                    .collect(Collectors.toList());
        } else {
            // Sort by distance if location is provided
            results = results.stream()
                    .sorted((s1, s2) -> {
                        double dist1 = userLocation.calculateDistance(s1.getLocation());
                        double dist2 = userLocation.calculateDistance(s2.getLocation());
                        return Double.compare(dist1, dist2);
                    })
                    .collect(Collectors.toList());
        }

        return results;
    }

    /**
     * Gets salon statistics for display.
     * @param salon Salon to get statistics for
     * @return Map containing various salon statistics
     */
    public Map<String, Object> getSalonStatistics(Salon salon) {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("totalReviews", salon.getReviews().size());
        stats.put("averageRating", salon.getAverageRating());
        stats.put("totalServices", salon.getServices().size());
        stats.put("totalStylists", salon.getStylists().size());
        stats.put("totalProducts", salon.getProducts().size());
        
        // Calculate popularity score (based on reviews and rating)
        double popularityScore = salon.getReviews().size() * 0.3 + salon.getAverageRating() * 0.7;
        stats.put("popularityScore", popularityScore);
        
        return stats;
    }
}

