package com.velvethour.repository;

import com.velvethour.model.Location;
import com.velvethour.model.salon.Salon;
import com.velvethour.model.salon.Service;
import com.velvethour.model.salon.Stylist;
import com.velvethour.model.salon.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Repository class for managing salon data persistence.
 * In a real application, this would interface with a database.
 */
public class SalonRepository {
    private List<Salon> salons;
    private static SalonRepository instance;

    private SalonRepository() {
        this.salons = new ArrayList<>();
        // Remove sample initialization; salons are loaded from CSV via DataPersistenceService
    }

    /**
     * Singleton pattern to ensure only one instance of SalonRepository.
     */
    public static synchronized SalonRepository getInstance() {
        if (instance == null) {
            instance = new SalonRepository();
        }
        return instance;
    }

    /**
     * Saves a salon to the repository.
     * @param salon Salon to save
     */
    public void save(Salon salon) {
        // Remove existing salon if updating
        salons.removeIf(s -> s.getSalonId().equals(salon.getSalonId()));
        salons.add(salon);
    }

    /**
     * Finds a salon by its unique ID.
     * @param salonId Salon's unique identifier
     * @return Optional containing the salon if found, empty otherwise
     */
    public Optional<Salon> findById(String salonId) {
        return salons.stream()
                    .filter(salon -> salon.getSalonId().equals(salonId))
                    .findFirst();
    }

    /**
     * Finds a salon by name.
     * @param name Salon name
     * @return Optional containing the salon if found, empty otherwise
     */
    public Optional<Salon> findByName(String name) {
        return salons.stream()
                    .filter(salon -> salon.getName().equals(name))
                    .findFirst();
    }

    /**
     * Gets all salons in the system.
     * @return List of all salons
     */
    public List<Salon> findAll() {
        return new ArrayList<>(salons);
    }

    /**
     * Replaces all salons in the repository (used to sync from CSV).
     */
    public void replaceAll(List<Salon> newSalons) {
        this.salons.clear();
        if (newSalons != null) {
            this.salons.addAll(newSalons);
        }
    }

    /**
     * Deletes a salon from the repository.
     * @param salonId Salon's unique identifier
     * @return true if salon was deleted, false if salon not found
     */
    public boolean deleteById(String salonId) {
        return salons.removeIf(salon -> salon.getSalonId().equals(salonId));
    }

    /**
     * Initializes sample salons for demonstration purposes.
     */
    private void initializeSampleSalons() { /* removed */ }
}

