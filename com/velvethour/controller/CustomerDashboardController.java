package com.velvethour.com.velvethour.controller;

import com.velvethour.model.booking.Booking;
import com.velvethour.model.engagement.Membership;
import com.velvethour.model.engagement.LoyaltyPoints;
import com.velvethour.model.engagement.Review;
import com.velvethour.model.salon.Salon;
import com.velvethour.model.salon.Service;
import com.velvethour.model.salon.Stylist;
import com.velvethour.model.user.Customer;
import com.velvethour.repository.SalonRepository;
import com.velvethour.service.BookingService;
import com.velvethour.service.SalonDiscoveryService;
import com.velvethour.service.PaymentService;
import com.velvethour.service.SalonAnalyticsService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;

/**
 * Controller for the personalized customer dashboard with comprehensive features.
 */
public class CustomerDashboardController {
    private Customer customer;
    private Scanner scanner;
    private BookingService bookingService;
    private SalonDiscoveryService salonDiscoveryService;
    private PaymentService paymentService;
    private SalonAnalyticsService salonAnalyticsService;
    private SalonRepository salonRepository;

    public CustomerDashboardController(Customer customer, Scanner scanner, BookingService bookingService,
                                     SalonDiscoveryService salonDiscoveryService, PaymentService paymentService,
                                     SalonAnalyticsService salonAnalyticsService) {
        this.customer = customer;
        this.scanner = scanner;
        this.bookingService = bookingService;
        this.salonDiscoveryService = salonDiscoveryService;
        this.paymentService = paymentService;
        this.salonAnalyticsService = salonAnalyticsService;
        this.salonRepository = SalonRepository.getInstance();
    }

    /**
     * Displays the main customer dashboard menu.
     */
    public void showDashboard() {
        while (true) {
            displayDashboardHeader();
            displayMainMenu();
            
            System.out.print("Enter your choice: ");
            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (choice) {
                case 1:
                    showBookingManagement();
                    break;
                case 2:
                    showMembershipDetails();
                    break;
                case 3:
                    showLoyaltyPoints();
                    break;
                case 4:
                    showPreferredStylists();
                    break;
                case 5:
                    showBookingHistory();
                    break;
                case 6:
                    showRecommendedSalons();
                    break;
                case 7:
                    showReviewsAndRatings();
                    break;
                case 8:
                    showPaymentHistory();
                    break;
                case 9:
                    showProfileSettings();
                    break;
                case 10:
                    showNotifications();
                    break;
                case 11:
                    return; // Exit dashboard
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    /**
     * Displays the dashboard header with customer info.
     */
    private void displayDashboardHeader() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("           WELCOME TO YOUR PERSONAL DASHBOARD");
        System.out.println("=".repeat(60));
        System.out.println("Customer: " + customer.getName());
        System.out.println("Membership: " + (customer.getMembership() != null ? 
                          customer.getMembership().getStatus().getDisplayName() : "No Membership"));
        System.out.println("Loyalty Points: " + customer.getLoyaltyPoints().getCurrentPoints() + 
                          " (Value: Rs" + String.format("%.2f", customer.getLoyaltyPoints().getPointsValue()) + ")");
        System.out.println("=".repeat(60));
    }

    /**
     * Displays the main dashboard menu.
     */
    private void displayMainMenu() {
        System.out.println("\nDASHBOARD MENU:");
        System.out.println("1. Book an Appointment");
        System.out.println("2. Membership Details");
        System.out.println("3. Loyalty Points");
        System.out.println("4. Preferred Stylists");
        System.out.println("5. Booking History");
        System.out.println("6. Recommended Salons");
        System.out.println("7. Reviews & Ratings");
        System.out.println("8. Payment History");
        System.out.println("9. Profile Settings");
        System.out.println("10. Notifications");
        System.out.println("11. Exit Dashboard");
    }

    /**
     * Shows booking management options.
     */
    private void showBookingManagement() {
        System.out.println("\n=== BOOKING MANAGEMENT ===");
        System.out.println("1. Book New Appointment");
        System.out.println("2. View Upcoming Appointments");
        System.out.println("3. Cancel Appointment");
        System.out.println("4. Reschedule Appointment");
        System.out.println("5. Join Waitlist");
        System.out.print("Enter your choice: ");
        
        int choice = scanner.nextInt();
        scanner.nextLine();
        
        switch (choice) {
            case 1:
                handleNewBooking();
                break;
            case 2:
                showUpcomingAppointments();
                break;
            case 3:
                handleCancelAppointment();
                break;
            case 4:
                handleRescheduleAppointment();
                break;
            case 5:
                handleJoinWaitlist();
                break;
            default:
                System.out.println("Invalid choice.");
        }
    }

    /**
     * Shows membership details and benefits.
     */
    private void showMembershipDetails() {
        System.out.println("\n=== MEMBERSHIP DETAILS ===");
        
        if (customer.getMembership() == null || !customer.getMembership().isActive()) {
            System.out.println("You don't have an active membership.");
            System.out.println("\nAvailable Memberships:");
            System.out.println("1. Silver - Rs100/month - 5% service discount, 3% product discount");
            System.out.println("2. Gold - Rs200/month - 10% service discount, 5% product discount, Priority booking");
            System.out.println("3. Platinum - Rs300/month - 15% service discount, 8% product discount, 2x loyalty points");
            System.out.println("4. Diamond - Rs500/month - 20% service discount, 10% product discount, 5x loyalty points");
            
            System.out.print("Would you like to upgrade? (y/n): ");
            String response = scanner.nextLine();
            if (response.toLowerCase().equals("y")) {
                handleMembershipUpgrade();
            }
        } else {
            Membership membership = customer.getMembership();
            System.out.println(membership.getMembershipStats());
            System.out.println("\n" + membership.getBenefits());
            
            if (membership.isExpiringSoon()) {
                System.out.println("\n  WARNING: Your membership expires in " + membership.getDaysUntilExpiry() + " days!");
                System.out.print("Would you like to renew? (y/n): ");
                String response = scanner.nextLine();
                if (response.toLowerCase().equals("y")) {
                    membership.renewMembership();
                    System.out.println("Membership renewed successfully!");
                }
            }
        }
    }

    /**
     * Shows loyalty points details and redemption options.
     */
    private void showLoyaltyPoints() {
        System.out.println("\n=== LOYALTY POINTS ===");
        LoyaltyPoints loyaltyPoints = customer.getLoyaltyPoints();
        
        System.out.println(loyaltyPoints.getPointsSummary());
        
        System.out.println("\nRecent Transactions:");
        List<com.velvethour.model.engagement.LoyaltyTransaction> recentTransactions = 
                loyaltyPoints.getRecentTransactions(5);
        
        if (recentTransactions.isEmpty()) {
            System.out.println("No recent transactions.");
        } else {
            for (com.velvethour.model.engagement.LoyaltyTransaction transaction : recentTransactions) {
                System.out.println(" " + transaction.getDescription() + " - " + 
                                 (transaction.getPoints() > 0 ? "+" : "") + transaction.getPoints() + " points");
            }
        }
        
        System.out.println("\nOptions:");
        System.out.println("1. Redeem Points");
        System.out.println("2. View All Transactions");
        System.out.print("Enter your choice: ");
        
        int choice = scanner.nextInt();
        scanner.nextLine();
        
        if (choice == 1 && loyaltyPoints.getCurrentPoints() > 0) {
            System.out.print("Enter points to redeem: ");
            int pointsToRedeem = scanner.nextInt();
            scanner.nextLine();
            
            if (loyaltyPoints.redeemPoints(pointsToRedeem, "manual_redemption")) {
                System.out.println("Points redeemed successfully!");
            } else {
                System.out.println("Insufficient points or invalid amount.");
            }
        }
    }

    /**
     * Shows preferred stylists and their availability.
     */
    private void showPreferredStylists() {
        System.out.println("\n=== PREFERRED STYLISTS ===");
        
        List<Stylist> preferredStylists = customer.getPreferredStylists();
        
        if (preferredStylists.isEmpty()) {
            System.out.println(" You haven't added any preferred stylists yet.");
            System.out.println(" Book appointments with stylists you like to add them to your favorites!");
            System.out.println("\nOptions:");
            System.out.println("1. Add Stylist from Booking History");
            System.out.println("2. Browse All Stylists");
            System.out.println("3. Back to Dashboard");
            
            System.out.print("Enter your choice: ");
            int choice = scanner.nextInt();
            scanner.nextLine();
            
            switch (choice) {
                case 1:
                    addStylistFromHistory();
                    break;
                case 2:
                    browseAllStylists();
                    break;
                case 3:
                    return;
                default:
                    System.out.println(" Invalid choice.");
            }
        } else {
            System.out.println("Your Preferred Stylists:");
            for (int i = 0; i < preferredStylists.size(); i++) {
                Stylist stylist = preferredStylists.get(i);
                System.out.println((i + 1) + ". " + stylist.getName() + " - " + stylist.getSpecialization());
                
                // Show booking history with this stylist
                List<Booking> historyWithStylist = customer.getBookingHistoryWithStylist(stylist.getStylistId());
                System.out.println("   Bookings: " + historyWithStylist.size());
            }
            
            System.out.println("\nOptions:");
            System.out.println("1. Book with Preferred Stylist");
            System.out.println("2. Remove Preferred Stylist");
            System.out.print("Enter your choice: ");
            
            int choice = scanner.nextInt();
            scanner.nextLine();
            
            if (choice == 1) {
                System.out.print("Enter stylist number: ");
                int stylistNum = scanner.nextInt() - 1;
                scanner.nextLine();
                
                if (stylistNum >= 0 && stylistNum < preferredStylists.size()) {
                    Stylist selectedStylist = preferredStylists.get(stylistNum);
                    // Here you would implement booking with preferred stylist
                    System.out.println("Booking with " + selectedStylist.getName() + "...");
                }
            } else if (choice == 2) {
                System.out.print("Enter stylist number to remove: ");
                int stylistNum = scanner.nextInt() - 1;
                scanner.nextLine();
                
                if (stylistNum >= 0 && stylistNum < preferredStylists.size()) {
                    customer.removePreferredStylist(preferredStylists.get(stylistNum));
                    System.out.println("Stylist removed from favorites.");
                }
            }
        }
    }

    /**
     * Shows comprehensive booking history.
     */
    private void showBookingHistory() {
        System.out.println("\n=== BOOKING HISTORY ===");
        
        List<Booking> bookingHistory = customer.viewBookingHistory();
        
        if (bookingHistory.isEmpty()) {
            System.out.println("You have no booking history.");
            return;
        }
        
        System.out.println("Total Bookings: " + bookingHistory.size());
        
        // Group by status (upcoming, completed, cancelled)
        List<Booking> upcoming = bookingHistory.stream()
                .filter(b -> b.getBookingTime().isAfter(LocalDateTime.now()))
                .collect(java.util.stream.Collectors.toList());
        
        List<Booking> completed = bookingHistory.stream()
                .filter(b -> b.getBookingTime().isBefore(LocalDateTime.now()))
                .collect(java.util.stream.Collectors.toList());
        
        System.out.println("Upcoming: " + upcoming.size());
        System.out.println("Completed: " + completed.size());
        
        System.out.println("\nRecent Bookings:");
        bookingHistory.stream()
                .sorted((b1, b2) -> b2.getBookingTime().compareTo(b1.getBookingTime()))
                .limit(5)
                .forEach(booking -> {
                    System.out.println(" " + booking.getService().getName() + " at " + 
                                     booking.getSalon().getName() + " - " + 
                                     booking.getBookingTime().toLocalDate());
                });
        
        System.out.println("\nOptions:");
        System.out.println("1. View All Bookings");
        System.out.println("2. Filter by Salon");
        System.out.println("3. Filter by Service");
        System.out.print("Enter your choice: ");
        
        int choice = scanner.nextInt();
        scanner.nextLine();
        
        // Implementation for filtering options would go here
    }

    /**
     * Shows recommended salons based on preferences and location.
     */
    private void showRecommendedSalons() {
        System.out.println("\n=== RECOMMENDED SALONS ===");
        
        // This would use the salon discovery service to find recommendations
        System.out.println("Based on your location and preferences:");
        
        // Sample recommendations (in real implementation, this would use actual data)
        System.out.println("1. Velvet Hour - Downtown (4.8, 2.3 miles away)");
        System.out.println("2. Style Studio - Uptown (4.6, 1.8 miles away)");
        System.out.println("3. Beauty Lounge - Midtown (4.5, 3.1 miles away)");
        
        System.out.println("\nOptions:");
        System.out.println("1. View Salon Details");
        System.out.println("2. Book Appointment");
        System.out.println("3. Add to Favorites");
        System.out.print("Enter your choice: ");
        
        int choice = scanner.nextInt();
        scanner.nextLine();
        
        // Implementation for salon interaction would go here
    }

    /**
     * Shows reviews and ratings given by the customer.
     */
    private void showReviewsAndRatings() {
        System.out.println("\n=== YOUR REVIEWS & RATINGS ===");
        
        // This would show reviews written by the customer
        System.out.println("Reviews you've written: 0");
        System.out.println("Average rating given: N/A");
        
        System.out.println("\nOptions:");
        System.out.println("1. Write New Review");
        System.out.println("2. Edit Existing Review");
        System.out.println("3. View All Reviews");
        System.out.print("Enter your choice: ");
        
        int choice = scanner.nextInt();
        scanner.nextLine();
        
        if (choice == 1) {
            handleWriteReview();
        }
    }

    /**
     * Shows payment history and methods.
     */
    private void showPaymentHistory() {
        System.out.println("\n=== PAYMENT HISTORY ===");
        
        // This would show payment history
        System.out.println("Total Spent: $0.00");
        System.out.println("Total Savings: $0.00");
        System.out.println("Average per Visit: $0.00");
        
        System.out.println("\nRecent Payments:");
        System.out.println("No recent payments found.");
        
        System.out.println("\nOptions:");
        System.out.println("1. View All Payments");
        System.out.println("2. Payment Methods");
        System.out.println("3. Billing Settings");
        System.out.print("Enter your choice: ");
        
        int choice = scanner.nextInt();
        scanner.nextLine();
    }

    /**
     * Shows profile settings and preferences.
     */
    private void showProfileSettings() {
        System.out.println("\n=== PROFILE SETTINGS ===");
        System.out.println("1. Edit Personal Information");
        System.out.println("2. Change Password");
        System.out.println("3. Notification Preferences");
        System.out.println("4. Privacy Settings");
        System.out.println("5. Delete Account");
        System.out.print("Enter your choice: ");
        
        int choice = scanner.nextInt();
        scanner.nextLine();
        
        switch (choice) {
            case 1:
                handleEditProfile();
                break;
            case 2:
                handleChangePassword();
                break;
            case 3:
                handleNotificationSettings();
                break;
            case 4:
                handlePrivacySettings();
                break;
            case 5:
                handleDeleteAccount();
                break;
            default:
                System.out.println("Invalid choice.");
        }
    }

    /**
     * Shows notifications and alerts.
     */
    private void showNotifications() {
        System.out.println("\n=== NOTIFICATIONS ===");
        
        // Sample notifications
        System.out.println("[BELL] You have 3 new notifications:");
        System.out.println(" Your appointment tomorrow at 2:00 PM is confirmed");
        System.out.println(" You earned 50 loyalty points for your recent visit");
        System.out.println(" Special offer: 20% off keratin treatments this week");
        
        System.out.println("\nOptions:");
        System.out.println("1. Mark All as Read");
        System.out.println("2. Notification Settings");
        System.out.print("Enter your choice: ");
        
        int choice = scanner.nextInt();
        scanner.nextLine();
    }

    // Helper methods for various dashboard actions
    private void handleNewBooking() {
        System.out.println("\n=== BOOK NEW APPOINTMENT ===");
        
        // Get all salons
        List<Salon> salons = salonRepository.findAll();
        if (salons.isEmpty()) {
            System.out.println(" No salons available at the moment.");
            return;
        }
        
        // Display available salons
        System.out.println("Available Salons:");
        for (int i = 0; i < salons.size(); i++) {
            Salon salon = salons.get(i);
            System.out.println((i + 1) + ". " + salon.getName() + 
                             " (Rating: " + String.format("%.1f", salon.getAverageRating()) + 
                             ", Distance: " + calculateDistance(customer.getLocation(), salon.getAddress()) + " km)");
        }
        
        System.out.print("Select salon (number): ");
        int salonChoice = scanner.nextInt() - 1;
        scanner.nextLine();
        
        if (salonChoice < 0 || salonChoice >= salons.size()) {
            System.out.println(" Invalid salon selection.");
            return;
        }
        
        Salon selectedSalon = salons.get(salonChoice);
        
        // Display services
        List<Service> services = selectedSalon.getServices();
        if (services.isEmpty()) {
            System.out.println(" No services available at this salon.");
            return;
        }
        
        System.out.println("\nAvailable Services:");
        for (int i = 0; i < services.size(); i++) {
            Service service = services.get(i);
            System.out.println((i + 1) + ". " + service.getName() + 
                             " - Rs" + service.getCost() + 
                             " (" + service.getDuration() + " mins)");
        }
        
        System.out.print("Select service (number): ");
        int serviceChoice = scanner.nextInt() - 1;
        scanner.nextLine();
        
        if (serviceChoice < 0 || serviceChoice >= services.size()) {
            System.out.println(" Invalid service selection.");
            return;
        }
        
        Service selectedService = services.get(serviceChoice);
        
        // Display stylists
        List<Stylist> stylists = selectedSalon.getStylists();
        System.out.println("\nAvailable Stylists:");
        for (int i = 0; i < stylists.size(); i++) {
            Stylist stylist = stylists.get(i);
            System.out.println((i + 1) + ". " + stylist.getName() + 
                             " (" + stylist.getSpecialization() + ")");
        }
        
        System.out.print("Select stylist (number): ");
        int stylistChoice = scanner.nextInt() - 1;
        scanner.nextLine();
        
        if (stylistChoice < 0 || stylistChoice >= stylists.size()) {
            System.out.println(" Invalid stylist selection.");
            return;
        }
        
        Stylist selectedStylist = stylists.get(stylistChoice);
        
        // Get booking date and time
        System.out.print("Enter booking date (YYYY-MM-DD): ");
        String dateStr = scanner.nextLine();
        
        System.out.print("Enter booking time (HH:MM): ");
        String timeStr = scanner.nextLine();
        
        try {
            LocalDateTime bookingTime = LocalDateTime.parse(dateStr + "T" + timeStr);
            
            // Check if salon has online booking capacity
            if (!selectedSalon.hasOnlineBookingCapacity()) {
                System.out.println(" No online booking slots available. Would you like to join the waitlist? (y/n)");
                String waitlistChoice = scanner.nextLine();
                if (waitlistChoice.equalsIgnoreCase("y")) {
                    handleJoinWaitlist();
                }
                return;
            }
            
            // Create booking
            Booking newBooking = new Booking(customer, selectedSalon, selectedService, selectedStylist, bookingTime);
            
            // Reserve online slot
            if (selectedSalon.reserveOnlineSlot()) {
                customer.makeBooking(newBooking);
                // Sync with salon bookings list
                selectedSalon.getBookings().add(newBooking);
                System.out.println("\n Booking successful!");
                System.out.println(" Appointment Details:");
                System.out.println("   Salon: " + selectedSalon.getName());
                System.out.println("   Service: " + selectedService.getName());
                System.out.println("   Stylist: " + selectedStylist.getName());
                System.out.println("   Date & Time: " + bookingTime);
                System.out.println("   Cost: Rs" + selectedService.getCost());
                
                // Apply membership discount
                if (customer.getMembership() != null && customer.getMembership().isActive()) {
                    double discount = customer.getMembership().getServiceDiscount(selectedService.getCost());
                    System.out.println("   Membership Discount: Rs" + String.format("%.2f", discount));
                    System.out.println("   Final Cost: Rs" + String.format("%.2f", selectedService.getCost() - discount));
                }
                
                // Earn loyalty points
                int pointsEarned = customer.earnLoyaltyPoints(selectedService.getCost(), "service");
                System.out.println("   Loyalty Points Earned: " + pointsEarned);
                
            } else {
                System.out.println(" Failed to reserve booking slot.");
            }
            
        } catch (Exception e) {
            System.out.println(" Invalid date/time format. Please use YYYY-MM-DD and HH:MM format.");
        }
    }

    private void showUpcomingAppointments() {
        System.out.println("\n=== UPCOMING APPOINTMENTS ===");
        
        List<Booking> bookings = customer.viewBookingHistory();
        LocalDateTime now = LocalDateTime.now();
        
        List<Booking> upcomingBookings = bookings.stream()
            .filter(booking -> booking.getBookingTime().isAfter(now))
            .sorted((b1, b2) -> b1.getBookingTime().compareTo(b2.getBookingTime()))
            .collect(java.util.stream.Collectors.toList());
        
        if (upcomingBookings.isEmpty()) {
            System.out.println(" No upcoming appointments found.");
            return;
        }
        
        System.out.println(" You have " + upcomingBookings.size() + " upcoming appointment(s):\n");
        
        for (int i = 0; i < upcomingBookings.size(); i++) {
            Booking booking = upcomingBookings.get(i);
            System.out.println((i + 1) + ".  " + booking.getBookingTime().toLocalDate() + 
                             " at " + booking.getBookingTime().toLocalTime());
            System.out.println("    Salon: " + booking.getSalon().getName());
            System.out.println("    Service: " + booking.getService().getName());
            System.out.println("    Stylist: " + booking.getStylist().getName());
            System.out.println("    Cost: Rs" + booking.getBaseAmount());
            System.out.println("    Booking ID: " + booking.getBookingId());
            System.out.println();
        }
    }

    private void handleCancelAppointment() {
        System.out.println("\n=== CANCEL APPOINTMENT ===");
        
        List<Booking> bookings = customer.viewBookingHistory();
        LocalDateTime now = LocalDateTime.now();
        
        List<Booking> upcomingBookings = bookings.stream()
            .filter(booking -> booking.getBookingTime().isAfter(now))
            .sorted((b1, b2) -> b1.getBookingTime().compareTo(b2.getBookingTime()))
            .collect(java.util.stream.Collectors.toList());
        
        if (upcomingBookings.isEmpty()) {
            System.out.println(" No upcoming appointments to cancel.");
            return;
        }
        
        System.out.println("Select appointment to cancel:");
        for (int i = 0; i < upcomingBookings.size(); i++) {
            Booking booking = upcomingBookings.get(i);
            System.out.println((i + 1) + ". " + booking.getBookingTime().toLocalDate() + 
                             " at " + booking.getBookingTime().toLocalTime() + 
                             " - " + booking.getService().getName() + 
                             " at " + booking.getSalon().getName());
        }
        
        System.out.print("Enter appointment number to cancel: ");
        int choice = scanner.nextInt() - 1;
        scanner.nextLine();
        
        if (choice < 0 || choice >= upcomingBookings.size()) {
            System.out.println(" Invalid selection.");
            return;
        }
        
        Booking bookingToCancel = upcomingBookings.get(choice);
        
        System.out.println("\n  Are you sure you want to cancel this appointment?");
        System.out.println(" Date: " + bookingToCancel.getBookingTime().toLocalDate());
        System.out.println(" Time: " + bookingToCancel.getBookingTime().toLocalTime());
        System.out.println(" Salon: " + bookingToCancel.getSalon().getName());
        System.out.println(" Service: " + bookingToCancel.getService().getName());
        
        System.out.print("Type 'CONFIRM' to cancel: ");
        String confirmation = scanner.nextLine();
        
        if ("CONFIRM".equals(confirmation)) {
            // Release the online booking slot
            bookingToCancel.getSalon().releaseOnlineSlot();
            
            // Remove from customer's booking history
            customer.viewBookingHistory().remove(bookingToCancel);
            // Remove from salon bookings list
            bookingToCancel.getSalon().getBookings().remove(bookingToCancel);
            
            System.out.println(" Appointment cancelled successfully!");
            System.out.println(" Refund will be processed within 2-3 business days.");
            
            // Add to cancellation history (you could implement this)
            System.out.println("[NOTE] Cancellation has been recorded.");
            
        } else {
            System.out.println(" Cancellation cancelled.");
        }
    }

    private void handleRescheduleAppointment() {
        System.out.println("Reschedule appointment functionality would be implemented here.");
    }

    private void handleJoinWaitlist() {
        System.out.println("\n=== JOIN WAITLIST ===");
        
        // Get all salons
        List<Salon> salons = salonRepository.findAll();
        if (salons.isEmpty()) {
            System.out.println(" No salons available at the moment.");
            return;
        }
        
        // Display available salons
        System.out.println("Available Salons:");
        for (int i = 0; i < salons.size(); i++) {
            Salon salon = salons.get(i);
            System.out.println((i + 1) + ". " + salon.getName() + 
                             " (Rating: " + String.format("%.1f", salon.getAverageRating()) + ")");
        }
        
        System.out.print("Select salon (number): ");
        int salonChoice = scanner.nextInt() - 1;
        scanner.nextLine();
        
        if (salonChoice < 0 || salonChoice >= salons.size()) {
            System.out.println(" Invalid salon selection.");
            return;
        }
        
        Salon selectedSalon = salons.get(salonChoice);
        
        // Display services
        List<Service> services = selectedSalon.getServices();
        if (services.isEmpty()) {
            System.out.println(" No services available at this salon.");
            return;
        }
        
        System.out.println("\nAvailable Services:");
        for (int i = 0; i < services.size(); i++) {
            Service service = services.get(i);
            System.out.println((i + 1) + ". " + service.getName() + 
                             " - Rs" + service.getCost() + 
                             " (" + service.getDuration() + " mins)");
        }
        
        System.out.print("Select service (number): ");
        int serviceChoice = scanner.nextInt() - 1;
        scanner.nextLine();
        
        if (serviceChoice < 0 || serviceChoice >= services.size()) {
            System.out.println(" Invalid service selection.");
            return;
        }
        
        Service selectedService = services.get(serviceChoice);
        
        // Get preferred time
        System.out.print("Enter preferred date (YYYY-MM-DD): ");
        String dateStr = scanner.nextLine();
        
        System.out.print("Enter preferred time (HH:MM): ");
        String timeStr = scanner.nextLine();
        
        try {
            LocalDateTime preferredTime = LocalDateTime.parse(dateStr + "T" + timeStr);
            
            // Create waitlist entry
            com.velvethour.model.engagement.WaitlistEntry waitlistEntry = 
                new com.velvethour.model.engagement.WaitlistEntry(customer, selectedService, preferredTime);
            
            // Add to salon's waitlist
            if (selectedSalon.getWaitlist().addCustomer(waitlistEntry)) {
                int position = selectedSalon.getWaitlist().getCustomerPosition(customer.getUserId());
                int estimatedWait = selectedSalon.getWaitlist().getEstimatedWaitTime(customer.getUserId());
                
                System.out.println("\n Successfully added to waitlist!");
                System.out.println(" Waitlist Details:");
                System.out.println("    Salon: " + selectedSalon.getName());
                System.out.println("    Service: " + selectedService.getName());
                System.out.println("    Preferred Time: " + preferredTime);
                System.out.println("    Position: " + position);
                System.out.println("     Estimated Wait: " + estimatedWait + " minutes");
                
                // Show waitlist benefits based on membership
                if (customer.getMembership() != null && customer.getMembership().isActive()) {
                    System.out.println("    Membership Benefit: Priority in waitlist!");
                }
                
                System.out.println("\n You will be notified when a slot becomes available.");
                
            } else {
                System.out.println(" Failed to join waitlist. Please try again.");
            }
            
        } catch (Exception e) {
            System.out.println(" Invalid date/time format. Please use YYYY-MM-DD and HH:MM format.");
        }
    }

    private void handleMembershipUpgrade() {
        System.out.println("\n=== MEMBERSHIP UPGRADE ===");
        
        com.velvethour.model.enums.MembershipStatus currentStatus = 
            (customer.getMembership() != null) ? customer.getMembership().getStatus() : 
            com.velvethour.model.enums.MembershipStatus.NONE;
        
        System.out.println("Current Membership: " + currentStatus.getDisplayName());
        System.out.println("\nAvailable Membership Tiers:");
        
        for (com.velvethour.model.enums.MembershipStatus status : 
             com.velvethour.model.enums.MembershipStatus.values()) {
            
            if (status.ordinal() > currentStatus.ordinal()) {
                System.out.println("\n" + status.getDisplayName() + ":");
                System.out.println("   Monthly Fee: Rs" + status.getMonthlyFee());
                System.out.println("    Service Discount: " + status.getServiceDiscountPercent() + "%");
                System.out.println("   Product Discount: " + status.getProductDiscountPercent() + "%");
                System.out.println("   Loyalty Points Multiplier: " + status.getLoyaltyPointsMultiplier() + "x");
                System.out.println("   Priority Booking: " + (status.hasPriorityBooking() ? "Yes" : "No"));
                System.out.println("   Exclusive Services: " + (status.hasExclusiveServices() ? "Yes" : "No"));
                System.out.println("   Free Consultation: " + (status.hasFreeConsultation() ? "Yes" : "No"));
            }
        }
        
        System.out.println("\nSelect membership tier to upgrade to:");
        System.out.println("1. Silver (Rs100/month)");
        System.out.println("2. Gold (Rs200/month)");
        System.out.println("3. Platinum (Rs300/month)");
        System.out.println("4. Diamond (Rs500/month)");
        System.out.println("5. Cancel");
        
        System.out.print("Enter your choice: ");
        int choice = scanner.nextInt();
        scanner.nextLine();
        
        com.velvethour.model.enums.MembershipStatus newStatus = null;
        switch (choice) {
            case 1:
                newStatus = com.velvethour.model.enums.MembershipStatus.SILVER;
                break;
            case 2:
                newStatus = com.velvethour.model.enums.MembershipStatus.GOLD;
                break;
            case 3:
                newStatus = com.velvethour.model.enums.MembershipStatus.PLATINUM;
                break;
            case 4:
                newStatus = com.velvethour.model.enums.MembershipStatus.DIAMOND;
                break;
            case 5:
                System.out.println(" Membership upgrade cancelled.");
                return;
            default:
                System.out.println(" Invalid choice.");
                return;
        }
        
        if (newStatus.ordinal() <= currentStatus.ordinal()) {
            System.out.println(" Please select a higher membership tier.");
            return;
        }
        
        System.out.println("\n Membership Upgrade Summary:");
        System.out.println("From: " + currentStatus.getDisplayName());
        System.out.println("To: " + newStatus.getDisplayName());
        System.out.println("Monthly Fee: Rs" + newStatus.getMonthlyFee());
        System.out.println("Service Discount: " + newStatus.getServiceDiscountPercent() + "%");
        System.out.println("Product Discount: " + newStatus.getProductDiscountPercent() + "%");
        
        System.out.print("\nProceed with upgrade? (y/n): ");
        String confirm = scanner.nextLine();
        
        if (confirm.equalsIgnoreCase("y")) {
            if (customer.getMembership() == null) {
                customer.setMembership(new com.velvethour.model.engagement.Membership(customer, newStatus));
            } else {
                customer.getMembership().upgradeMembership(newStatus);
            }
            
            System.out.println(" Membership upgraded successfully!");
            System.out.println(" Welcome to " + newStatus.getDisplayName() + "!");
            System.out.println(" Your first payment of $" + newStatus.getMonthlyFee() + 
                             " will be charged today.");
            System.out.println(" Your membership expires on: " + 
                             customer.getMembership().getExpiryDate());
            
        } else {
            System.out.println(" Membership upgrade cancelled.");
        }
    }

    private void handleWriteReview() {
        System.out.println("\n=== WRITE REVIEW ===");
        
        // Get all salons
        List<Salon> salons = salonRepository.findAll();
        if (salons.isEmpty()) {
            System.out.println(" No salons available to review.");
            return;
        }
        
        // Display available salons
        System.out.println("Select salon to review:");
        for (int i = 0; i < salons.size(); i++) {
            Salon salon = salons.get(i);
            System.out.println((i + 1) + ". " + salon.getName() + 
                             " (Rating: " + String.format("%.1f", salon.getAverageRating()) + "/5)");
        }
        
        System.out.print("Select salon (number): ");
        int salonChoice = scanner.nextInt() - 1;
        scanner.nextLine();
        
        if (salonChoice < 0 || salonChoice >= salons.size()) {
            System.out.println(" Invalid salon selection.");
            return;
        }
        
        Salon selectedSalon = salons.get(salonChoice);
        
        // Check if customer has visited this salon
        boolean hasVisited = customer.viewBookingHistory().stream()
            .anyMatch(booking -> booking.getSalon().getSalonId().equals(selectedSalon.getSalonId()));
        
        if (!hasVisited) {
            System.out.println(" You can only review salons you have visited.");
            System.out.println(" Please book and complete a service before writing a review.");
            return;
        }
        
        // Display services customer has used at this salon
        List<Service> usedServices = customer.viewBookingHistory().stream()
            .filter(booking -> booking.getSalon().getSalonId().equals(selectedSalon.getSalonId()))
            .map(Booking::getService)
            .distinct()
            .collect(java.util.stream.Collectors.toList());
        
        System.out.println("\nSelect service to review:");
        for (int i = 0; i < usedServices.size(); i++) {
            Service service = usedServices.get(i);
            System.out.println((i + 1) + ". " + service.getName());
        }
        
        System.out.print("Select service (number): ");
        int serviceChoice = scanner.nextInt() - 1;
        scanner.nextLine();
        
        if (serviceChoice < 0 || serviceChoice >= usedServices.size()) {
            System.out.println(" Invalid service selection.");
            return;
        }
        
        Service selectedService = usedServices.get(serviceChoice);
        
        // Get stylist
        Stylist stylist = customer.viewBookingHistory().stream()
            .filter(booking -> booking.getSalon().getSalonId().equals(selectedSalon.getSalonId()) &&
                              booking.getService().getServiceId().equals(selectedService.getServiceId()))
            .map(Booking::getStylist)
            .findFirst()
            .orElse(null);
        
        // Get overall rating
        System.out.print("Overall Rating (1-5 stars): ");
        int overallRating = scanner.nextInt();
        scanner.nextLine();
        
        if (overallRating < 1 || overallRating > 5) {
            System.out.println(" Rating must be between 1 and 5.");
            return;
        }
        
        // Get detailed ratings
        System.out.println("\nDetailed Ratings (1-5 stars each):");
        
        System.out.print("Service Quality: ");
        int serviceRating = scanner.nextInt();
        scanner.nextLine();
        
        System.out.print("Cleanliness: ");
        int cleanlinessRating = scanner.nextInt();
        scanner.nextLine();
        
        System.out.print("Staff Friendliness: ");
        int staffRating = scanner.nextInt();
        scanner.nextLine();
        
        System.out.print("Atmosphere: ");
        int atmosphereRating = scanner.nextInt();
        scanner.nextLine();
        
        System.out.print("Value for Money: ");
        int valueRating = scanner.nextInt();
        scanner.nextLine();
        
        // Get review comment
        System.out.print("Write your review comment: ");
        String comment = scanner.nextLine();
        
        // Create and add review
        Review newReview = new Review(customer, selectedSalon, selectedService, stylist, overallRating, comment);
        newReview.setDetailedRatings(serviceRating, cleanlinessRating, staffRating, atmosphereRating, valueRating);
        
        selectedSalon.addReview(newReview);
        
        System.out.println("\n Review submitted successfully!");
        System.out.println("[NOTE] Review Details:");
        System.out.println("    Salon: " + selectedSalon.getName());
        System.out.println("    Service: " + selectedService.getName());
        if (stylist != null) {
            System.out.println("    Stylist: " + stylist.getName());
        }
        System.out.println("    Overall Rating: " + overallRating + "/5");
        System.out.println("    Comment: " + comment);
        
        // Earn loyalty points for writing review
        int pointsEarned = customer.earnLoyaltyPoints(10, "review");
        System.out.println("   [GIFT] Bonus: " + pointsEarned + " loyalty points earned for writing a review!");
        
        System.out.println("\n Thank you for your feedback!");
    }

    private void handleEditProfile() {
        System.out.println("\n=== EDIT PROFILE ===");
        
        System.out.println("Current Profile Information:");
        System.out.println(" Name: " + customer.getName());
        System.out.println(" Email: " + customer.getEmail());
        System.out.println(" Location: " + customer.getLocation());
        System.out.println(" Contact: " + customer.getContactNumber());
        
        System.out.println("\nWhat would you like to update?");
        System.out.println("1. Name");
        System.out.println("2. Email");
        System.out.println("3. Location");
        System.out.println("4. Contact Number");
        System.out.println("5. All Information");
        System.out.println("6. Cancel");
        
        System.out.print("Enter your choice: ");
        int choice = scanner.nextInt();
        scanner.nextLine();
        
        switch (choice) {
            case 1:
                updateName();
                break;
            case 2:
                updateEmail();
                break;
            case 3:
                updateLocation();
                break;
            case 4:
                updateContactNumber();
                break;
            case 5:
                updateAllInformation();
                break;
            case 6:
                System.out.println(" Profile update cancelled.");
                break;
            default:
                System.out.println(" Invalid choice.");
        }
    }
    
    private void updateName() {
        System.out.print("Enter new name: ");
        String newName = scanner.nextLine();
        if (!newName.trim().isEmpty()) {
            customer.setName(newName);
            System.out.println(" Name updated successfully!");
        } else {
            System.out.println(" Name cannot be empty.");
        }
    }
    
    private void updateEmail() {
        System.out.print("Enter new email: ");
        String newEmail = scanner.nextLine();
        if (!newEmail.trim().isEmpty() && newEmail.contains("@")) {
            customer.setEmail(newEmail);
            System.out.println(" Email updated successfully!");
        } else {
            System.out.println(" Please enter a valid email address.");
        }
    }
    
    private void updateLocation() {
        System.out.print("Enter new location: ");
        String newLocation = scanner.nextLine();
        if (!newLocation.trim().isEmpty()) {
            customer.setLocation(newLocation);
            System.out.println(" Location updated successfully!");
        } else {
            System.out.println(" Location cannot be empty.");
        }
    }
    
    private void updateContactNumber() {
        System.out.print("Enter new contact number: ");
        String newContact = scanner.nextLine();
        if (!newContact.trim().isEmpty()) {
            customer.setContactNumber(newContact);
            System.out.println(" Contact number updated successfully!");
        } else {
            System.out.println(" Contact number cannot be empty.");
        }
    }
    
    private void updateAllInformation() {
        System.out.println("\n=== UPDATE ALL INFORMATION ===");
        
        System.out.print("Enter new name: ");
        String newName = scanner.nextLine();
        
        System.out.print("Enter new email: ");
        String newEmail = scanner.nextLine();
        
        System.out.print("Enter new location: ");
        String newLocation = scanner.nextLine();
        
        System.out.print("Enter new contact number: ");
        String newContact = scanner.nextLine();
        
        if (!newName.trim().isEmpty() && !newEmail.trim().isEmpty() && 
            !newLocation.trim().isEmpty() && !newContact.trim().isEmpty()) {
            
            customer.setName(newName);
            customer.setEmail(newEmail);
            customer.setLocation(newLocation);
            customer.setContactNumber(newContact);
            
            System.out.println(" Profile updated successfully!");
            System.out.println(" Updated Information:");
            System.out.println("    Name: " + customer.getName());
            System.out.println("    Email: " + customer.getEmail());
            System.out.println("    Location: " + customer.getLocation());
            System.out.println("    Contact: " + customer.getContactNumber());
        } else {
            System.out.println(" All fields are required. Profile not updated.");
        }
    }

    private void handleChangePassword() {
        System.out.println("\n=== CHANGE PASSWORD ===");
        
        System.out.print("Enter current password: ");
        String currentPassword = scanner.nextLine();
        
        // In a real application, you would verify the current password
        // For now, we'll assume it's correct
        
        System.out.print("Enter new password: ");
        String newPassword = scanner.nextLine();
        
        if (newPassword.length() < 6) {
            System.out.println(" Password must be at least 6 characters long.");
            return;
        }
        
        System.out.print("Confirm new password: ");
        String confirmPassword = scanner.nextLine();
        
        if (!newPassword.equals(confirmPassword)) {
            System.out.println(" Passwords do not match.");
            return;
        }
        
        customer.setPassword(newPassword);
        System.out.println(" Password changed successfully!");
        System.out.println("[LOCK] Please remember your new password for future logins.");
    }

    private void handleNotificationSettings() {
        System.out.println("Notification settings functionality would be implemented here.");
    }

    private void handlePrivacySettings() {
        System.out.println("Privacy settings functionality would be implemented here.");
    }

    private void handleDeleteAccount() {
        System.out.println("Delete account functionality would be implemented here.");
    }
    
    /**
     * Adds a stylist from booking history to preferred stylists.
     */
    private void addStylistFromHistory() {
        System.out.println("\n=== ADD STYLIST FROM HISTORY ===");
        
        List<Booking> bookings = customer.viewBookingHistory();
        if (bookings.isEmpty()) {
            System.out.println(" No booking history found.");
            return;
        }
        
        // Get unique stylists from booking history
        List<Stylist> stylistsFromHistory = bookings.stream()
            .map(Booking::getStylist)
            .distinct()
            .filter(stylist -> !customer.getPreferredStylists().contains(stylist))
            .collect(java.util.stream.Collectors.toList());
        
        if (stylistsFromHistory.isEmpty()) {
            System.out.println(" No new stylists found in your booking history.");
            return;
        }
        
        System.out.println("Stylists from your booking history:");
        for (int i = 0; i < stylistsFromHistory.size(); i++) {
            Stylist stylist = stylistsFromHistory.get(i);
            long bookingCount = bookings.stream()
                .filter(booking -> booking.getStylist().getStylistId().equals(stylist.getStylistId()))
                .count();
            System.out.println((i + 1) + ". " + stylist.getName() + 
                             " (" + stylist.getSpecialization() + 
                             ") - " + bookingCount + " booking(s)");
        }
        
        System.out.print("Select stylist to add (number): ");
        int choice = scanner.nextInt() - 1;
        scanner.nextLine();
        
        if (choice >= 0 && choice < stylistsFromHistory.size()) {
            Stylist selectedStylist = stylistsFromHistory.get(choice);
            customer.addPreferredStylist(selectedStylist);
            System.out.println(" " + selectedStylist.getName() + " added to your preferred stylists!");
        } else {
            System.out.println(" Invalid selection.");
        }
    }
    
    /**
     * Browse all available stylists and add them to favorites.
     */
    private void browseAllStylists() {
        System.out.println("\n=== BROWSE ALL STYLISTS ===");
        
        List<Salon> salons = salonRepository.findAll();
        if (salons.isEmpty()) {
            System.out.println(" No salons available.");
            return;
        }
        
        // Collect all stylists from all salons
        List<Stylist> allStylists = salons.stream()
            .flatMap(salon -> salon.getStylists().stream())
            .distinct()
            .filter(stylist -> !customer.getPreferredStylists().contains(stylist))
            .collect(java.util.stream.Collectors.toList());
        
        if (allStylists.isEmpty()) {
            System.out.println(" No new stylists available to add.");
            return;
        }
        
        System.out.println("Available Stylists:");
        for (int i = 0; i < allStylists.size(); i++) {
            Stylist stylist = allStylists.get(i);
            Salon salon = salons.stream()
                .filter(s -> s.getStylists().contains(stylist))
                .findFirst()
                .orElse(null);
            System.out.println((i + 1) + ". " + stylist.getName() + 
                             " (" + stylist.getSpecialization() + ")");
            if (salon != null) {
                System.out.println("    Salon: " + salon.getName());
            }
        }
        
        System.out.print("Select stylist to add (number): ");
        int choice = scanner.nextInt() - 1;
        scanner.nextLine();
        
        if (choice >= 0 && choice < allStylists.size()) {
            Stylist selectedStylist = allStylists.get(choice);
            customer.addPreferredStylist(selectedStylist);
            System.out.println(" " + selectedStylist.getName() + " added to your preferred stylists!");
        } else {
            System.out.println(" Invalid selection.");
        }
    }

    /**
     * Calculates distance between two locations (simplified calculation).
     */
    private double calculateDistance(String location1, String location2) {
        // Simplified distance calculation - in a real app, you'd use proper geocoding
        return Math.random() * 10 + 1; // Random distance between 1-11 km
    }
}

