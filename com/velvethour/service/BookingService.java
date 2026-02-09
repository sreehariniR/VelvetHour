package com.velvethour.service;

import com.velvethour.model.booking.Booking;
import com.velvethour.model.booking.TimeSlot;
import com.velvethour.model.salon.Salon;
import com.velvethour.model.salon.Service;
import com.velvethour.model.salon.Stylist;
import com.velvethour.model.user.Customer;
import com.velvethour.repository.SalonRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service class for handling booking operations and time slot management.
 */
public class BookingService {
    private SalonRepository salonRepository;
    private Map<String, List<TimeSlot>> stylistSchedules; // stylistId -> List of TimeSlots

    public BookingService(SalonRepository salonRepository) {
        this.salonRepository = salonRepository;
        this.stylistSchedules = new HashMap<>();
        initializeStylistSchedules();
    }

    /**
     * Gets available time slots for a specific service on a given date.
     * @param salonId Salon ID
     * @param serviceId Service ID
     * @param date Date to check availability
     * @return List of available time slots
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

        // Generate time slots for each stylist who can perform this service
        for (Stylist stylist : salon.getStylists()) {
            if (canStylistPerformService(stylist, service)) {
                List<TimeSlot> stylistSlots = generateTimeSlotsForStylist(stylist, service, date);
                availableSlots.addAll(stylistSlots);
            }
        }

        // Filter out overlapping slots and sort by time
        return availableSlots.stream()
                .filter(slot -> !slot.isBooked())
                .sorted(Comparator.comparing(slot -> slot.getStartDateTime()))
                .collect(Collectors.toList());
    }

    /**
     * Gets available time slots for a specific stylist and service.
     * @param salonId Salon ID
     * @param stylistId Stylist ID
     * @param serviceId Service ID
     * @param date Date to check availability
     * @return List of available time slots for the stylist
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

        if (!serviceOpt.isPresent()) {
            return new ArrayList<>();
        }

        Service service = serviceOpt.get();
        
        if (!canStylistPerformService(stylist, service)) {
            return new ArrayList<>();
        }

        return generateTimeSlotsForStylist(stylist, service, date);
    }

    /**
     * Creates a new booking.
     * @param customer Customer making the booking
     * @param salonId Salon ID
     * @param serviceId Service ID
     * @param stylistId Stylist ID (optional, can be null for any stylist)
     * @param dateTime Preferred date and time
     * @return Booking object if successful, null if failed
     */
    public Booking createBooking(Customer customer, String salonId, String serviceId, String stylistId, LocalDateTime dateTime) {
        Optional<Salon> salonOpt = salonRepository.findById(salonId);
        if (!salonOpt.isPresent()) {
            return null;
        }

        Salon salon = salonOpt.get();
        
        // Check if salon has online booking capacity
        if (!salon.hasOnlineBookingCapacity()) {
            return null;
        }

        Optional<Service> serviceOpt = salon.getServices().stream()
                .filter(s -> s.getServiceId().equals(serviceId))
                .findFirst();

        if (!serviceOpt.isPresent()) {
            return null;
        }

        Service service = serviceOpt.get();
        Stylist selectedStylist = null;

        if (stylistId != null) {
            Optional<Stylist> stylistOpt = salon.getStylists().stream()
                    .filter(s -> s.getStylistId().equals(stylistId))
                    .findFirst();
            if (stylistOpt.isPresent()) {
                selectedStylist = stylistOpt.get();
            }
        } else {
            // Find any available stylist for this service
            selectedStylist = findAvailableStylist(salon, service, dateTime);
        }

        if (selectedStylist == null || !canStylistPerformService(selectedStylist, service)) {
            return null;
        }

        // Check if the specific time slot is available
        if (!isTimeSlotAvailable(selectedStylist, dateTime, service.getDuration())) {
            return null;
        }

        // Create the booking
        Booking booking = new Booking(customer, salon, service, selectedStylist, dateTime);
        
        // Reserve the time slot and salon capacity
        reserveTimeSlot(selectedStylist, dateTime, service.getDuration());
        salon.reserveOnlineSlot();
        
        // Add to customer's booking history
        customer.makeBooking(booking);
        
        // Add to salon's bookings
        salon.getBookings().add(booking);

        return booking;
    }

    /**
     * Cancels an existing booking.
     * @param bookingId Booking ID to cancel
     * @param customer Customer canceling the booking
     * @return true if cancellation successful, false otherwise
     */
    public boolean cancelBooking(String bookingId, Customer customer) {
        List<Booking> customerBookings = customer.viewBookingHistory();
        Optional<Booking> bookingOpt = customerBookings.stream()
                .filter(b -> b.getBookingId().equals(bookingId))
                .findFirst();

        if (!bookingOpt.isPresent()) {
            return false;
        }

        Booking booking = bookingOpt.get();
        
        // Release the time slot
        releaseTimeSlot(booking.getStylist(), booking.getBookingTime(), booking.getService().getDuration());
        
        // Release salon capacity
        booking.getSalon().releaseOnlineSlot();
        
        // Remove from customer's history
        customer.cancelBooking(bookingId);
        
        // Remove from salon's bookings
        booking.getSalon().getBookings().remove(booking);

        return true;
    }

    /**
     * Generates time slots for a stylist on a given date.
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
            
            // Check if this time slot is available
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
     * Checks if a stylist can perform a specific service.
     */
    private boolean canStylistPerformService(Stylist stylist, Service service) {
        // In a real system, this would check stylist's certifications and specializations
        // For now, we'll assume all stylists can perform all services
        return true;
    }

    /**
     * Finds an available stylist for a service at a specific time.
     */
    private Stylist findAvailableStylist(Salon salon, Service service, LocalDateTime dateTime) {
        for (Stylist stylist : salon.getStylists()) {
            if (canStylistPerformService(stylist, service) && 
                isTimeSlotAvailable(stylist, dateTime, service.getDuration())) {
                return stylist;
            }
        }
        return null;
    }

    /**
     * Checks if a time slot is available for a stylist.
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
     * Reserves a time slot for a stylist.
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
     * Releases a time slot for a stylist.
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
     * Initializes sample stylist schedules.
     */
    private void initializeStylistSchedules() {
        // This would typically load from a database
        // For now, we'll leave it empty to show all slots as available
    }
}

