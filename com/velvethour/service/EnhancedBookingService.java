package com.velvethour.service;

import com.velvethour.data.DataPersistenceService;
import com.velvethour.model.booking.Booking;
import com.velvethour.model.booking.Payment;
import com.velvethour.model.booking.TimeSlot;
import com.velvethour.model.discount.Discount;
import com.velvethour.model.discount.MembershipDiscount;
import com.velvethour.model.engagement.LoyaltyPoints;
import com.velvethour.model.engagement.Membership;
import com.velvethour.model.enums.PaymentStatus;
import com.velvethour.model.salon.Salon;
import com.velvethour.model.salon.Service;
import com.velvethour.model.salon.Stylist;
import com.velvethour.model.user.Customer;
import com.velvethour.model.user.User;
import com.velvethour.repository.SalonRepository;
import com.velvethour.repository.UserRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Enhanced booking service with full CRUD operations and CSV persistence.
 * Integrates loyalty points, membership benefits, and preferred stylists.
 */
public class EnhancedBookingService {
    
    private SalonRepository salonRepository;
    private UserRepository userRepository;
    private DataPersistenceService dataPersistenceService;
    private Map<String, List<TimeSlot>> stylistSchedules;
    private List<Booking> allBookings;
    
    public EnhancedBookingService(SalonRepository salonRepository, UserRepository userRepository) {
        this.salonRepository = salonRepository;
        this.userRepository = userRepository;
        this.dataPersistenceService = DataPersistenceService.getInstance();
        this.stylistSchedules = new HashMap<>();
        this.allBookings = new ArrayList<>();
        
        // Load existing data from CSV files
        loadDataFromCSV();
    }
    
    /**
     * Loads all data from CSV files
     */
    private void loadDataFromCSV() {
        DataPersistenceService.DataContainer data = dataPersistenceService.loadAllData();
        
        // Load users into repository
        for (User user : data.users) {
            userRepository.save(user);
        }
        
        // Load salons into repository
        for (Salon salon : data.salons) {
            salonRepository.save(salon);
        }
        
        // Load bookings
        this.allBookings = data.bookings;
        
        // Initialize stylist schedules from bookings
        initializeStylistSchedules();
    }
    
    /**
     * Saves all data to CSV files
     */
    public void saveDataToCSV() {
        List<User> users = userRepository.findAll();
        List<Salon> salons = salonRepository.findAll();
        
        dataPersistenceService.saveAllData(users, salons, allBookings);
    }
    
    /**
     * Creates a new booking with full validation and loyalty point integration
     */
    public Booking createBooking(Customer customer, String salonId, String serviceId, String stylistId, LocalDateTime dateTime) {
        // Validate salon exists and has capacity
        Optional<Salon> salonOpt = salonRepository.findById(salonId);
        if (!salonOpt.isPresent() || !salonOpt.get().hasOnlineBookingCapacity()) {
            return null;
        }
        
        Salon salon = salonOpt.get();
        
        // Validate service exists
        Optional<Service> serviceOpt = salon.getServices().stream()
                .filter(s -> s.getServiceId().equals(serviceId))
                .findFirst();
        if (!serviceOpt.isPresent()) {
            return null;
        }
        
        Service service = serviceOpt.get();
        
        // Find stylist (preferred or any available)
        Stylist selectedStylist = findStylistForBooking(salon, service, stylistId, customer, dateTime);
        if (selectedStylist == null) {
            return null;
        }
        
        // Check time slot availability
        if (!isTimeSlotAvailable(selectedStylist, dateTime, service.getDuration())) {
            return null;
        }
        
        // Create booking
        Booking booking = new Booking(customer, salon, service, selectedStylist, dateTime);
        
        // Apply membership discounts
        double finalAmount = applyMembershipDiscounts(booking, customer);
        booking.setBaseAmount(finalAmount);
        
        // Reserve time slot and salon capacity
        reserveTimeSlot(selectedStylist, dateTime, service.getDuration());
        salon.reserveOnlineSlot();
        
        // Add to collections
        allBookings.add(booking);
        customer.makeBooking(booking);
        salon.getBookings().add(booking);
        
        // Earn loyalty points
        int pointsEarned = customer.earnLoyaltyPoints(finalAmount, "service");
        
        // Record membership activity
        if (customer.getMembership() != null && customer.getMembership().isActive()) {
            customer.getMembership().recordBooking();
            customer.getMembership().recordSpending(finalAmount);
        }
        
    // Save to CSV and rebuild stylist schedules to reflect the new booking
    saveDataToCSV();
    rebuildStylistSchedulesFromBookings();
        
        return booking;
    }
    
    /**
     * Updates an existing booking
     */
    public boolean updateBooking(String bookingId, Customer customer, LocalDateTime newDateTime, String newStylistId) {
    Optional<Booking> bookingOpt = allBookings.stream()
        .filter(b -> b.getBookingId().equals(bookingId) && b.getCustomer() != null && b.getCustomer().getUserId().equals(customer.getUserId()))
        .findFirst();
        
        if (!bookingOpt.isPresent()) {
            return false;
        }
        
        Booking booking = bookingOpt.get();
        Salon salon = booking.getSalon();
        Service service = booking.getService();
        
        // Release old time slot
        releaseTimeSlot(booking.getStylist(), booking.getBookingTime(), service.getDuration());
        
        // Find new stylist
        Stylist newStylist = findStylistForBooking(salon, service, newStylistId, customer, newDateTime);
        if (newStylist == null) {
            // Restore old slot if new one not available
            reserveTimeSlot(booking.getStylist(), booking.getBookingTime(), service.getDuration());
            return false;
        }
        
        // Check new time slot availability
        if (!isTimeSlotAvailable(newStylist, newDateTime, service.getDuration())) {
            // Restore old slot
            reserveTimeSlot(booking.getStylist(), booking.getBookingTime(), service.getDuration());
            return false;
        }
        
        // Update booking
        booking.setStylist(newStylist);
        booking.setBookingTime(newDateTime);
        
        // Reserve new time slot
        reserveTimeSlot(newStylist, newDateTime, service.getDuration());
        
    // Save to CSV and rebuild schedules
    saveDataToCSV();
    rebuildStylistSchedulesFromBookings();
        
        return true;
    }
    
    /**
     * Cancels a booking with full cleanup
     */
    public boolean cancelBooking(String bookingId, Customer customer) {
    Optional<Booking> bookingOpt = allBookings.stream()
        .filter(b -> b.getBookingId().equals(bookingId) && b.getCustomer() != null && b.getCustomer().getUserId().equals(customer.getUserId()))
        .findFirst();
        
        if (!bookingOpt.isPresent()) {
            return false;
        }
        
        Booking booking = bookingOpt.get();
        
        // Release time slot and salon capacity
        releaseTimeSlot(booking.getStylist(), booking.getBookingTime(), booking.getService().getDuration());
        booking.getSalon().releaseOnlineSlot();
        
        // Remove from collections
        allBookings.remove(booking);
        customer.cancelBooking(bookingId);
        booking.getSalon().getBookings().remove(booking);
        
    // Save to CSV and rebuild schedules
    saveDataToCSV();
    rebuildStylistSchedulesFromBookings();
        
        return true;
    }
    
    /**
     * Gets all bookings for a customer
     */
    public List<Booking> getCustomerBookings(Customer customer) {
        return allBookings.stream()
                .filter(b -> b.getCustomer() != null && b.getCustomer().getUserId().equals(customer.getUserId()))
                .sorted((b1, b2) -> b2.getBookingTime().compareTo(b1.getBookingTime()))
                .collect(Collectors.toList());
    }
    
    /**
     * Gets all bookings for a salon
     */
    public List<Booking> getSalonBookings(String salonId) {
        return allBookings.stream()
                .filter(b -> b.getSalon() != null && b.getSalon().getSalonId().equals(salonId))
                .sorted((b1, b2) -> b1.getBookingTime().compareTo(b2.getBookingTime()))
                .collect(Collectors.toList());
    }
    
    /**
     * Gets available time slots for a service and date
     */
    public List<TimeSlot> getAvailableTimeSlots(String salonId, String serviceId, LocalDate date) {
        Optional<Salon> salonOpt = salonRepository.findById(salonId);
        if (!salonOpt.isPresent()) {
            return new ArrayList<>();
        }
        
        Salon salon = salonOpt.get();
        Optional<Service> serviceOpt = salon.getServices().stream()
                .filter(s -> s.getServiceId().equals(serviceId))
                .findFirst();
        
        if (!serviceOpt.isPresent()) {
            return new ArrayList<>();
        }
        
        Service service = serviceOpt.get();
        List<TimeSlot> availableSlots = new ArrayList<>();
        
        // Generate time slots for each stylist
        for (Stylist stylist : salon.getStylists()) {
            if (canStylistPerformService(stylist, service)) {
                List<TimeSlot> stylistSlots = generateTimeSlotsForStylist(stylist, service, date);
                availableSlots.addAll(stylistSlots);
            }
        }
        
        return availableSlots.stream()
                .filter(slot -> !slot.isBooked())
                .sorted(Comparator.comparing(TimeSlot::getStartDateTime))
                .collect(Collectors.toList());
    }
    
    /**
     * Gets available time slots for a specific stylist
     */
    public List<TimeSlot> getAvailableTimeSlotsForStylist(String salonId, String stylistId, String serviceId, LocalDate date) {
        Optional<Salon> salonOpt = salonRepository.findById(salonId);
        if (!salonOpt.isPresent()) {
            return new ArrayList<>();
        }
        
        Salon salon = salonOpt.get();
        Optional<Stylist> stylistOpt = salon.getStylists().stream()
                .filter(s -> s.getStylistId().equals(stylistId))
                .findFirst();
        
        if (!stylistOpt.isPresent()) {
            return new ArrayList<>();
        }
        
        Stylist stylist = stylistOpt.get();
        Optional<Service> serviceOpt = salon.getServices().stream()
                .filter(s -> s.getServiceId().equals(serviceId))
                .findFirst();
        
        if (!serviceOpt.isPresent() || !canStylistPerformService(stylist, serviceOpt.get())) {
            return new ArrayList<>();
        }
        
        return generateTimeSlotsForStylist(stylist, serviceOpt.get(), date);
    }
    
    /**
     * Finds stylist for booking (preferred or any available)
     */
    private Stylist findStylistForBooking(Salon salon, Service service, String preferredStylistId, Customer customer, LocalDateTime dateTime) {
        // If specific stylist requested, try that first
        if (preferredStylistId != null && !preferredStylistId.isEmpty()) {
            Optional<Stylist> stylistOpt = salon.getStylists().stream()
                    .filter(s -> s.getStylistId().equals(preferredStylistId))
                    .findFirst();
            
            if (stylistOpt.isPresent() && canStylistPerformService(stylistOpt.get(), service) &&
                isTimeSlotAvailable(stylistOpt.get(), dateTime, service.getDuration())) {
                return stylistOpt.get();
            }
        }
        
        // Try customer's preferred stylists
        for (Stylist preferredStylist : customer.getPreferredStylists()) {
            if (salon.getStylists().contains(preferredStylist) &&
                canStylistPerformService(preferredStylist, service) &&
                isTimeSlotAvailable(preferredStylist, dateTime, service.getDuration())) {
                return preferredStylist;
            }
        }
        
        // Find any available stylist
        for (Stylist stylist : salon.getStylists()) {
            if (canStylistPerformService(stylist, service) &&
                isTimeSlotAvailable(stylist, dateTime, service.getDuration())) {
                return stylist;
            }
        }
        
        return null;
    }
    
    /**
     * Applies membership discounts to booking
     */
    private double applyMembershipDiscounts(Booking booking, Customer customer) {
        double baseAmount = booking.getBaseAmount();
        
        if (customer.getMembership() != null && customer.getMembership().isActive()) {
            Membership membership = customer.getMembership();
            double discount = membership.getServiceDiscount(baseAmount);
            return baseAmount - discount;
        }
        
        return baseAmount;
    }
    
    /**
     * Generates time slots for a stylist on a given date
     */
    private List<TimeSlot> generateTimeSlotsForStylist(Stylist stylist, Service service, LocalDate date) {
        List<TimeSlot> slots = new ArrayList<>();
        LocalTime startTime = LocalTime.of(9, 0); // Salon opens at 9 AM
        LocalTime endTime = LocalTime.of(18, 0);  // Salon closes at 6 PM
        int serviceDuration = service.getDuration();
        
        LocalDateTime currentDateTime = date.atTime(startTime);
        LocalDateTime dayEnd = date.atTime(endTime);
        
        while (currentDateTime.plusMinutes(serviceDuration).isBefore(dayEnd)) {
            LocalDateTime slotEnd = currentDateTime.plusMinutes(serviceDuration);
            
            if (isTimeSlotAvailable(stylist, currentDateTime, serviceDuration)) {
                TimeSlot slot = new TimeSlot(currentDateTime, slotEnd, stylist, service.getServiceId(), stylist.getSalonId());
                slots.add(slot);
            }
            
            // Move to next 30-minute interval
            currentDateTime = currentDateTime.plusMinutes(30);
        }
        
        return slots;
    }
    
    /**
     * Checks if a stylist can perform a service
     */
    private boolean canStylistPerformService(Stylist stylist, Service service) {
        // In a real system, this would check stylist's certifications
        return true;
    }
    
    /**
     * Checks if a time slot is available
     */
    private boolean isTimeSlotAvailable(Stylist stylist, LocalDateTime dateTime, int duration) {
        List<TimeSlot> stylistSchedule = stylistSchedules.getOrDefault(stylist.getStylistId(), new ArrayList<>());
        
        LocalDateTime slotEnd = dateTime.plusMinutes(duration);
        
        for (TimeSlot existingSlot : stylistSchedule) {
            if (existingSlot.overlapsWith(new TimeSlot(dateTime, slotEnd, stylist, "", ""))) {
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * Reserves a time slot
     */
    private void reserveTimeSlot(Stylist stylist, LocalDateTime dateTime, int duration) {
        String stylistId = stylist.getStylistId();
        stylistSchedules.computeIfAbsent(stylistId, k -> new ArrayList<>());
        
        LocalDateTime slotEnd = dateTime.plusMinutes(duration);
        TimeSlot reservedSlot = new TimeSlot(dateTime, slotEnd, stylist, "", "");
        reservedSlot.markAsBooked();
        
        stylistSchedules.get(stylistId).add(reservedSlot);
    }
    
    /**
     * Releases a time slot
     */
    private void releaseTimeSlot(Stylist stylist, LocalDateTime dateTime, int duration) {
        String stylistId = stylist.getStylistId();
        List<TimeSlot> stylistSchedule = stylistSchedules.get(stylistId);
        
        if (stylistSchedule != null) {
            LocalDateTime slotEnd = dateTime.plusMinutes(duration);
            stylistSchedule.removeIf(slot -> 
                slot.getStartDateTime().equals(dateTime) && slot.getEndDateTime().equals(slotEnd));
        }
    }
    
    /**
     * Initializes stylist schedules from existing bookings
     */
    private void initializeStylistSchedules() {
        for (Booking booking : allBookings) {
            Stylist stylist = booking.getStylist();
            LocalDateTime startTime = booking.getBookingTime();
            int duration = booking.getService().getDuration();
            
            reserveTimeSlot(stylist, startTime, duration);
        }
    }

    /**
     * Rebuilds stylist schedules from the current allBookings list.
     * This clears existing schedules and reserves slots for every booking so
     * availability queries reflect persisted bookings consistently.
     */
    private void rebuildStylistSchedulesFromBookings() {
        stylistSchedules.clear();
        initializeStylistSchedules();
    }
    
    /**
     * Gets booking statistics for a customer
     */
    public String getCustomerBookingStats(Customer customer) {
        List<Booking> customerBookings = getCustomerBookings(customer);
        
        if (customerBookings.isEmpty()) {
            return "No bookings found.";
        }
        
        double totalSpent = customerBookings.stream()
                .mapToDouble(Booking::getBaseAmount)
                .sum();
        
        long upcomingBookings = customerBookings.stream()
                .filter(b -> b.getBookingTime().isAfter(LocalDateTime.now()))
                .count();
        
        return String.format("Booking Statistics:\n" +
                "Total Bookings: %d\n" +
                "Total Spent: %.2f\n" +
                "Upcoming Bookings: %d\n" +
                "Average Booking Value: %.2f",
                customerBookings.size(),
                totalSpent,
                upcomingBookings,
                totalSpent / customerBookings.size());
    }
    
    /**
     * Gets all bookings
     */
    public List<Booking> getAllBookings() {
        return new ArrayList<>(allBookings);
    }
}


