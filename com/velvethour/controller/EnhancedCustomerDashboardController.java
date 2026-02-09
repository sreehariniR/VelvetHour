package com.velvethour.controller;

import com.velvethour.model.booking.Booking;
import com.velvethour.model.booking.TimeSlot;
import com.velvethour.model.engagement.LoyaltyPoints;
import com.velvethour.model.engagement.Membership;
import com.velvethour.model.enums.MembershipStatus;
import com.velvethour.model.salon.Salon;
import com.velvethour.model.salon.Service;
import com.velvethour.model.salon.Stylist;
import com.velvethour.model.user.Customer;
import com.velvethour.repository.SalonRepository;
import com.velvethour.service.EnhancedBookingService;
import com.velvethour.data.DataPersistenceService;
import com.velvethour.service.PaymentService;
import com.velvethour.service.SalonAnalyticsService;
import com.velvethour.service.SalonDiscoveryService;
import com.velvethour.service.ProductRecommendationService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Enhanced customer dashboard controller with full booking functionality and CSV persistence.
 */
public class EnhancedCustomerDashboardController {
    
    private Customer customer;
    private Scanner scanner;
    private EnhancedBookingService bookingService;
    private SalonDiscoveryService discoveryService;
    private PaymentService paymentService;
    private SalonAnalyticsService analyticsService;
    private SalonRepository salonRepository;
    private ProductRecommendationService recommendationService;
    
    public EnhancedCustomerDashboardController(Customer customer, Scanner scanner, 
                                             EnhancedBookingService bookingService,
                                             SalonDiscoveryService discoveryService,
                                             PaymentService paymentService,
                                             SalonAnalyticsService analyticsService,
                                             SalonRepository salonRepository,
                                             ProductRecommendationService recommendationService) {
        this.customer = customer;
        this.scanner = scanner;
        this.bookingService = bookingService;
        this.discoveryService = discoveryService;
        this.paymentService = paymentService;
        this.analyticsService = analyticsService;
        this.salonRepository = salonRepository;
        this.recommendationService = recommendationService;
    }

    /**
     * Direct purchase flow for a single product (used from recommendations).
     */
    private void purchaseSingleProduct(com.velvethour.model.salon.Product product, Salon salon) {
        System.out.println("\n PURCHASE PRODUCT");
        System.out.println("=".repeat(40));

        if (product.getStock() <= 0) {
            System.out.println("Product is out of stock.");
            return;
        }

        System.out.print("Enter quantity to purchase: ");
        int quantity;
        try { quantity = Integer.parseInt(scanner.nextLine().trim()); } catch (Exception e) { System.out.println("Invalid quantity."); return; }
        if (quantity <= 0 || quantity > product.getStock()) { System.out.println("Invalid quantity."); return; }

        double totalPrice = product.getPrice() * quantity;
        double discountAmount = 0;
        if (customer.getMembership() != null) {
            switch (customer.getMembership().getStatus()) {
                case DIAMOND: discountAmount = totalPrice * 0.20; break;
                case PLATINUM: discountAmount = totalPrice * 0.15; break;
                case GOLD: discountAmount = totalPrice * 0.10; break;
                case SILVER: discountAmount = totalPrice * 0.05; break;
                default: discountAmount = 0; break;
            }
        }

        double finalPrice = totalPrice - discountAmount;

        System.out.println("\nPURCHASE SUMMARY:");
        System.out.println("Product: " + product.getName());
        System.out.println("Quantity: " + quantity);
        System.out.println("Unit Price: " + String.format("%.2f", product.getPrice()));
        System.out.println("Subtotal: " + String.format("%.2f", totalPrice));
        if (discountAmount > 0) System.out.println("Membership Discount: -" + String.format("%.2f", discountAmount));
        System.out.println("Final Price: " + String.format("%.2f", finalPrice));

        System.out.print("\nConfirm purchase? (y/n): ");
        String confirm = scanner.nextLine().trim();
        if (!confirm.equalsIgnoreCase("y")) { System.out.println("Purchase cancelled."); return; }

        boolean success = processProductPayment(finalPrice, salon, product, quantity);
        if (success) {
            product.updateStock(-quantity);
            int points = customer.getLoyaltyPoints().earnPoints(finalPrice, "product");
            System.out.println("Purchase successful! You earned " + points + " loyalty points.");
            if (customer.getMembership() != null) customer.getMembership().recordSpending(finalPrice);
        } else {
            System.out.println("Payment failed. Purchase cancelled.");
        }
    }
    
    /**
     * Shows the main customer dashboard menu
     * @return true if user wants to logout, false otherwise
     */
    public boolean showDashboard() {
        while (true) {
            clearScreen();
            displayMainMenu();
            System.out.print("Enter your choice: ");
            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline
            
            switch (choice) {
                case 0:
                    return true; // Logout
                case 1:
                    discoverNearbySalons();
                    break;
                case 2:
                    bookAppointment();
                    break;
                case 3:
                    viewBookingHistory();
                    break;
                case 4:
                    managePayments();
                    break;
                case 5:
                    manageMembershipAndLoyalty();
                    break;
                case 6:
                    getProductRecommendations();
                    break;
                case 7:
                    writeReview();
                    break;
                case 8:
                    managePreferredStylists();
                    break;
                case 9:
                    viewDashboardAnalytics();
                    break;
                case 10:
                    updateBooking();
                    break;
                case 11:
                    cancelBooking();
                    break;
                case 12:
                    return false; // Back to main menu
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private void clearScreen() {
        System.out.println();
    }

    private void pauseForUser() {
        System.out.print("\nPress Enter to continue...");
        try { scanner.nextLine(); } catch (Exception ignored) {}
    }
    
    /**
     * Displays the main customer menu
     */
    private void displayMainMenu() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("CUSTOMER DASHBOARD - " + customer.getName());
        System.out.println("=".repeat(60));
        
        // Display customer info
        System.out.println(" Membership: " + (customer.getMembership() != null ? 
            customer.getMembership().getStatus().getDisplayName() : "None"));
        System.out.println("Loyalty Points: " + customer.getLoyaltyPoints().getCurrentPoints());
        System.out.println("Points Value: Rs " + String.format("%.2f", customer.getLoyaltyPoints().getPointsValue()));
        
    System.out.println("\nAVAILABLE OPTIONS:");
    System.out.println("0. Logout");
    System.out.println("1. Discover Nearby Salons");
    System.out.println("2. Book New Appointment");
    System.out.println("3. View Booking History");
    System.out.println("4. Manage Payments");
    System.out.println("5. Membership & Loyalty Points");
    System.out.println("6. Product Recommendations");
    System.out.println("7. Write Review");
    System.out.println("8. Manage Preferred Stylists");
    System.out.println("9. View Dashboard Analytics");
    System.out.println("10. Update Existing Booking");
    System.out.println("11. Cancel Booking");
    System.out.println("12. Back to Main Menu");
    }
    
    /**
     * Discovers nearby salons
     */
    private void discoverNearbySalons() {
        System.out.println("\nDISCOVER NEARBY SALONS");
        System.out.println("=".repeat(40));
        
        List<Salon> salons = salonRepository.findAll();
        if (salons.isEmpty()) {
            System.out.println("No salons available.");
            return;
        }
        
        System.out.println("Available Salons:");
        for (int i = 0; i < salons.size(); i++) {
            Salon salon = salons.get(i);
            System.out.printf("%d. %s - %s (Rating: %.1f/5.0)\n", 
                i + 1, salon.getName(), salon.getAddress(), salon.getAverageRating());
        }
        
        System.out.print("\nSelect salon to view details (0 to go back): ");
        int choice = scanner.nextInt();
        scanner.nextLine();
        
        if (choice > 0 && choice <= salons.size()) {
            viewSalonDetails(salons.get(choice - 1));
        }
    }
    
    /**
     * Views detailed salon information
     */
    private void viewSalonDetails(Salon salon) {
        System.out.println("\nSALON DETAILS");
        System.out.println("=".repeat(40));
        System.out.println("Name: " + salon.getName());
        System.out.println("Address: " + salon.getAddress());
        System.out.println("Rating: " + String.format("%.1f/5.0", salon.getAverageRating()));
        System.out.println("Available Online Slots: " + salon.getAvailableOnlineSlots());
        
        System.out.println("\nServices Available:");
        for (Service service : salon.getServices()) {
            System.out.printf(" %s - Rs %.2f (%d minutes)\n", 
                service.getName(), service.getCost(), service.getDuration());
        }
        
        System.out.println("\nStylists:");
        for (Stylist stylist : salon.getStylists()) {
            System.out.printf(" %s - %s\n", stylist.getName(), stylist.getSpecialization());
        }
        pauseForUser();
    }
    
    /**
     * Books a new appointment
     */
    private void bookAppointment() {
    System.out.println("\nBOOK NEW APPOINTMENT");
        System.out.println("=".repeat(40));
        
        // Select salon
        List<Salon> salons = salonRepository.findAll();
        if (salons.isEmpty()) {
            System.out.println("No salons available.");
            return;
        }
        
        System.out.println("Available Salons:");
        for (int i = 0; i < salons.size(); i++) {
            Salon salon = salons.get(i);
            System.out.printf("%d. %s - %s\n", i + 1, salon.getName(), salon.getAddress());
        }
        
        System.out.print("Select salon: ");
        int salonChoice = scanner.nextInt() - 1;
        scanner.nextLine();
        
        if (salonChoice < 0 || salonChoice >= salons.size()) {
            System.out.println("Invalid salon selection.");
            return;
        }
        
        Salon selectedSalon = salons.get(salonChoice);
        
        // Select service
        System.out.println("\nAvailable Services:");
        for (int i = 0; i < selectedSalon.getServices().size(); i++) {
            Service service = selectedSalon.getServices().get(i);
            System.out.printf("%d. %s - Rs %.2f (%d minutes)\n", 
                i + 1, service.getName(), service.getCost(), service.getDuration());
        }
        
        System.out.print("Select service: ");
        int serviceChoice = scanner.nextInt() - 1;
        scanner.nextLine();
        
        if (serviceChoice < 0 || serviceChoice >= selectedSalon.getServices().size()) {
            System.out.println("Invalid service selection.");
            return;
        }
        
        Service selectedService = selectedSalon.getServices().get(serviceChoice);
        
        // Select date
        System.out.print("Enter date (YYYY-MM-DD): ");
        String dateInput = scanner.nextLine();
        LocalDate date;
        try {
            date = LocalDate.parse(dateInput);
        } catch (Exception e) {
            System.out.println("Invalid date format. Please use YYYY-MM-DD and a real calendar date.");
            return;
        }

        // Disallow past dates
        if (date.isBefore(LocalDate.now())) {
            System.out.println("Date cannot be in the past. Please choose a future date.");
            return;
        }
        
        // Get available time slots
        List<TimeSlot> availableSlots = bookingService.getAvailableTimeSlots(
            selectedSalon.getSalonId(), selectedService.getServiceId(), date);

        if (availableSlots.isEmpty()) {
            System.out.println("No available time slots for the selected date.");
            return;
        }

        System.out.println("\nAvailable Time Slots:");
        DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("HH:mm");
        for (int i = 0; i < availableSlots.size(); i++) {
            TimeSlot slot = availableSlots.get(i);
            String stylistName = slot.getStylist() != null ? slot.getStylist().getName() : "Any Stylist";
            System.out.printf("%d. %s - %s (Stylist: %s)\n",
                i + 1,
                slot.getStartDateTime().format(timeFmt),
                slot.getEndDateTime().format(timeFmt),
                stylistName);
        }

        System.out.print("Select time slot: ");
        int slotChoice = scanner.nextInt() - 1;
        scanner.nextLine();

        if (slotChoice < 0 || slotChoice >= availableSlots.size()) {
            System.out.println("Invalid time slot selection.");
            return;
        }

        TimeSlot selectedSlot = availableSlots.get(slotChoice);
        
        // Create booking
        Booking booking = bookingService.createBooking(
            customer, 
            selectedSalon.getSalonId(), 
            selectedService.getServiceId(), 
            selectedSlot.getStylist().getStylistId(), 
            selectedSlot.getStartDateTime()
        );
        
        if (booking != null) {
            System.out.println("\nBooking created successfully!");
            System.out.println("Booking ID: " + booking.getBookingId());
            System.out.println("Date & Time: " + booking.getBookingTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
            System.out.println("Stylist: " + booking.getStylist().getName());
            System.out.println("Amount: Rs " + String.format("%.2f", booking.getBaseAmount()));
            
            // Show loyalty points earned
            int pointsEarned = customer.earnLoyaltyPoints(booking.getBaseAmount(), "service");
            System.out.println("Loyalty Points Earned: " + pointsEarned);
        } else {
            System.out.println("Failed to create booking. Please try again.");
        }
    }
    
    /**
     * Views booking history
     */
    private void viewBookingHistory() {
        System.out.println("\nBOOKING HISTORY");
        System.out.println("=".repeat(40));
        
        List<Booking> bookings = bookingService.getCustomerBookings(customer);
        
        if (bookings.isEmpty()) {
            System.out.println("No bookings found.");
            return;
        }
        
        for (Booking booking : bookings) {
            System.out.println("Booking ID: " + booking.getBookingId());
            System.out.println("Salon: " + (booking.getSalon() != null ? booking.getSalon().getName() : "Unknown Salon"));
            System.out.println("Service: " + booking.getService().getName());
            System.out.println("Stylist: " + booking.getStylist().getName());
            System.out.println("Date & Time: " + booking.getBookingTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
            System.out.println("Amount: Rs " + String.format("%.2f", booking.getBaseAmount()));
            System.out.println("-".repeat(30));
        }
        
        // Show booking statistics
        System.out.println(bookingService.getCustomerBookingStats(customer));
    }
    
    /**
     * Manages payments for bookings
     */
    private void managePayments() {
        while (true) {
            System.out.println("\nPAYMENT MANAGEMENT");
            System.out.println("=".repeat(40));
            System.out.println("1. View Payment History");
            System.out.println("2. Payment Preview");
            System.out.println("3. Make Payment");
            System.out.println("4. Back");
            System.out.print("Enter your choice: ");

            String input = scanner.nextLine().trim();
            int choice;
            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid choice. Please enter a number.");
                continue;
            }

            switch (choice) {
                case 1:
                    viewPaymentHistory();
                    pauseForUser();
                    break;
                case 2:
                    calculatePaymentPreview();
                    pauseForUser();
                    break;
                case 3:
                    makePayment();
                    pauseForUser();
                    break;
                case 4:
                    return; // back to dashboard
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }
    
    /**
     * Views payment history
     */
    private void viewPaymentHistory() {
    System.out.println("\nPAYMENT HISTORY");
        System.out.println("=".repeat(40));
        
        List<Booking> bookings = bookingService.getCustomerBookings(customer);
        if (bookings.isEmpty()) {
            System.out.println("No payment history found.");
            return;
        }
        
        System.out.println("Payment History:");
        for (Booking booking : bookings) {
            System.out.println("Booking ID: " + booking.getBookingId());
            System.out.println("Service: " + booking.getService().getName());
            System.out.println("Amount: " + String.format("%.2f", booking.getBaseAmount()));
            System.out.println("Date: " + booking.getBookingTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
            System.out.println("-".repeat(30));
        }
    }
    
    /**
     * Makes payment for a booking
     */
    private void makePayment() {
        System.out.println("\n MAKE PAYMENT");
        System.out.println("=".repeat(40));
        
        List<Booking> bookings = bookingService.getCustomerBookings(customer);
        if (bookings.isEmpty()) {
            System.out.println("No bookings found.");
            return;
        }
        
        System.out.println("Select booking to pay:");
        for (int i = 0; i < bookings.size(); i++) {
            Booking booking = bookings.get(i);
            System.out.printf("%d. %s - %.2f (%s)\n", 
                i + 1, 
                booking.getService().getName(),
                booking.getBaseAmount(),
                booking.getBookingTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        }
        
        System.out.print("Select booking: ");
        int choice = scanner.nextInt() - 1;
        scanner.nextLine();
        
        if (choice >= 0 && choice < bookings.size()) {
            Booking selectedBooking = bookings.get(choice);
            
            // Ask for loyalty points to redeem
            System.out.print("Enter loyalty points to redeem (0 for none): ");
            int loyaltyPoints = scanner.nextInt();
            scanner.nextLine();
            
            // Process payment
            com.velvethour.model.booking.Payment payment = paymentService.processServicePayment(selectedBooking, loyaltyPoints);
            
            System.out.println("\nPayment processed successfully!");
            System.out.println("Payment ID: " + payment.getPaymentId());
            System.out.println("Original Amount: " + String.format("%.2f", payment.getOriginalAmount()));
            System.out.println("Discount Amount: " + String.format("%.2f", payment.getDiscountAmount()));
            System.out.println("Final Amount: " + String.format("%.2f", payment.getFinalAmount()));
            System.out.println("Loyalty Points Earned: " + payment.getLoyaltyPointsEarned());
            
            if (!payment.getAppliedDiscounts().isEmpty()) {
                System.out.println("\nApplied Discounts:");
                for (String discount : payment.getAppliedDiscounts()) {
                    System.out.println(" " + discount);
                }
            }
            
            System.out.println("\n" + payment.generateReceipt());
        } else {
            System.out.println("Invalid selection.");
        }
    }
    
    /**
     * Calculates payment preview
     */
    private void calculatePaymentPreview() {
        System.out.println("\nPAYMENT PREVIEW");
        System.out.println("=".repeat(40));
        
        List<Booking> bookings = bookingService.getCustomerBookings(customer);
        if (bookings.isEmpty()) {
            System.out.println("No bookings found.");
            return;
        }
        
        System.out.println("Select booking for preview:");
        for (int i = 0; i < bookings.size(); i++) {
            Booking booking = bookings.get(i);
            System.out.printf("%d. %s - Rs %.2f (%s)\n", 
                i + 1, 
                booking.getService().getName(),
                booking.getBaseAmount(),
                booking.getBookingTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        }
        
        System.out.print("Select booking: ");
        int choice = scanner.nextInt() - 1;
        scanner.nextLine();
        
        if (choice >= 0 && choice < bookings.size()) {
            Booking selectedBooking = bookings.get(choice);
            
            // Ask for loyalty points to redeem
            System.out.print("Enter loyalty points to redeem (0 for none): ");
            int loyaltyPoints = scanner.nextInt();
            scanner.nextLine();
            
            // Calculate preview
            PaymentService.PaymentPreview preview = paymentService.calculateSavings(selectedBooking, loyaltyPoints);
            
        System.out.println("\n" + preview.getFormattedPreview().replace("$", "Rs "));
        } else {
            System.out.println("Invalid selection.");
        }
    }
    
    /**
     * Manages membership and loyalty points
     */
    private void manageMembershipAndLoyalty() {
        System.out.println("\n MEMBERSHIP & LOYALTY POINTS");
        System.out.println("=".repeat(40));
        
        // Display current membership
        if (customer.getMembership() != null) {
            System.out.println(customer.getMembership().getBenefits());
            System.out.println(customer.getMembership().getMembershipStats());
        } else {
            System.out.println("No active membership.");
        }
        
        // Display loyalty points
        System.out.println("\n" + customer.getLoyaltyPoints().getPointsSummary());
        
        System.out.println("\nOptions:");
        System.out.println("1. Upgrade membership");
        System.out.println("2. Redeem loyalty points");
        System.out.println("3. View loyalty transaction history");
        System.out.println("4. Back to main menu");
        
        System.out.print("Enter choice: ");
        int choice = scanner.nextInt();
        scanner.nextLine();
        
        switch (choice) {
            case 1:
                upgradeMembership();
                break;
            case 2:
                redeemLoyaltyPoints();
                break;
            case 3:
                viewLoyaltyHistory();
                break;
        }
    }
    
    /**
     * Upgrades membership
     */
    private void upgradeMembership() {
        System.out.println("\n UPGRADE MEMBERSHIP");
        System.out.println("=".repeat(40));
        
        System.out.println("Available membership levels:");
        System.out.println("1. Silver - Rs 29/month");
        System.out.println("2. Gold - Rs 49/month");
        System.out.println("3. Platinum - Rs 79/month");
        
        System.out.print("Select membership level: ");
        int choice = scanner.nextInt();
        scanner.nextLine();
        
        MembershipStatus newStatus;
        switch (choice) {
            case 1:
                newStatus = MembershipStatus.SILVER;
                break;
            case 2:
                newStatus = MembershipStatus.GOLD;
                break;
            case 3:
                newStatus = MembershipStatus.PLATINUM;
                break;
            default:
                System.out.println("Invalid choice.");
                return;
        }
        
        if (customer.getMembership() != null) {
            customer.getMembership().upgradeMembership(newStatus);
        } else {
            customer.setMembership(new Membership(customer, newStatus));
        }
        // Persist membership immediately
        try {
            DataPersistenceService.getInstance().saveMemberships(java.util.Collections.singletonList(customer));
            System.out.println("Membership upgraded and saved!");
        } catch (Exception e) {
            System.out.println("Membership saved later due to an error.");
        }
        System.out.println(customer.getMembership().getBenefits());
        pauseForUser();
    }
    
    /**
     * Redeems loyalty points
     */
    private void redeemLoyaltyPoints() {
        System.out.println("\nREDEEM LOYALTY POINTS");
        System.out.println("=".repeat(40));
        
        LoyaltyPoints loyaltyPoints = customer.getLoyaltyPoints();
        System.out.println("Current Points: " + loyaltyPoints.getCurrentPoints());
        System.out.println("Points Value: Rs " + String.format("%.2f", loyaltyPoints.getPointsValue()));
        
        System.out.print("Enter points to redeem: ");
        int pointsToRedeem = scanner.nextInt();
        scanner.nextLine();
        
        System.out.print("Enter purpose: ");
        String purpose = scanner.nextLine();
        
        if (loyaltyPoints.redeemPoints(pointsToRedeem, purpose)) {
            System.out.println("Points redeemed successfully!");
            System.out.println("Remaining points: " + loyaltyPoints.getCurrentPoints());
        } else {
            System.out.println("Insufficient points or invalid amount.");
        }
    }
    
    /**
     * Views loyalty transaction history
     */
    private void viewLoyaltyHistory() {
        System.out.println("\nLOYALTY TRANSACTION HISTORY");
        System.out.println("=".repeat(40));
        
        List<com.velvethour.model.engagement.LoyaltyTransaction> transactions = 
            customer.getLoyaltyPoints().getRecentTransactions(10);
        
        if (transactions.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }
        
        for (com.velvethour.model.engagement.LoyaltyTransaction transaction : transactions) {
            System.out.printf("%s: %d points - %s (%s)\n",
                transaction.getType(),
                transaction.getPoints(),
                transaction.getDescription(),
                transaction.getTimestamp().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        }
    }
    
    /**
     * Gets product recommendations based on services
     */
    private void getProductRecommendations() {
        System.out.println("\nPRODUCT RECOMMENDATIONS");
        System.out.println("=".repeat(40));

        List<Booking> bookings = bookingService.getCustomerBookings(customer);

        // Ask user how to seed recommendations
        System.out.println("Choose how to get recommendations:");
        int opt = 0;
        if (!bookings.isEmpty()) {
            System.out.println("1. Use most recent booking (service + salon)");
            System.out.println("2. Choose salon and service manually");
            System.out.println("3. Back");
            System.out.print("Enter choice: ");
            String sopt = scanner.nextLine().trim();
            if (!sopt.matches("\\d+")) return;
            opt = Integer.parseInt(sopt);
        } else {
            System.out.println("1. Choose salon and service manually");
            System.out.println("2. Back");
            System.out.print("Enter choice: ");
            String sopt = scanner.nextLine().trim();
            if (!sopt.matches("\\d+")) return;
            int tmp = Integer.parseInt(sopt);
            opt = (tmp == 1) ? 2 : 3; // map manual choice to same flow as above
        }

        Salon chosenSalon = null;
        Service chosenService = null;

        if (opt == 1 && !bookings.isEmpty()) {
            Booking recent = bookings.get(bookings.size() - 1);
            chosenService = recent.getService();
            chosenSalon = recent.getSalon();
            if (chosenService == null || chosenSalon == null) {
                System.out.println("Recent booking does not have complete salon/service info.");
                return;
            }
        } else if (opt == 2) {
            // list salons
            List<Salon> salons = salonRepository.findAll();
            if (salons.isEmpty()) { System.out.println("No salons available."); return; }
            System.out.println("Select salon:");
            for (int i = 0; i < salons.size(); i++) {
                System.out.printf("%d. %s - %s\n", i + 1, salons.get(i).getName(), salons.get(i).getAddress());
            }
            System.out.print("Enter salon number: ");
            int sChoice;
            try { sChoice = Integer.parseInt(scanner.nextLine().trim()) - 1; } catch (Exception e) { System.out.println("Invalid selection."); return; }
            if (sChoice < 0 || sChoice >= salons.size()) { System.out.println("Invalid salon selection."); return; }
            chosenSalon = salons.get(sChoice);

            // list services for chosen salon
            if (chosenSalon.getServices().isEmpty()) { System.out.println("No services available at this salon."); return; }
            System.out.println("Select service:");
            for (int i = 0; i < chosenSalon.getServices().size(); i++) {
                Service svc = chosenSalon.getServices().get(i);
                System.out.printf("%d. %s - Rs %.2f\n", i + 1, svc.getName(), svc.getCost());
            }
            System.out.print("Enter service number: ");
            int svcChoice;
            try { svcChoice = Integer.parseInt(scanner.nextLine().trim()) - 1; } catch (Exception e) { System.out.println("Invalid selection."); return; }
            if (svcChoice < 0 || svcChoice >= chosenSalon.getServices().size()) { System.out.println("Invalid service selection."); return; }
            chosenService = chosenSalon.getServices().get(svcChoice);
        } else {
            return; // back
        }

        // Get recommendations specific to chosen salon + service
        List<com.velvethour.model.salon.Product> recommended = new ArrayList<>();
        if (recommendationService != null && chosenService != null && chosenSalon != null) {
            recommended = recommendationService.getRecommendedProducts(chosenService, chosenSalon);
        }

        // Display results (or a helpful message)
        if (recommended == null || recommended.isEmpty()) {
            System.out.println("No specific product recommendations available for '" + chosenService.getName() + "' at " + chosenSalon.getName() + ".");
            System.out.println("You can view all products at this salon or try another service.");
        } else {
            System.out.println("Recommended Products for " + chosenService.getName() + " at " + chosenSalon.getName() + ":");
            for (int i = 0; i < recommended.size(); i++) {
                com.velvethour.model.salon.Product p = recommended.get(i);
                System.out.printf("%d. %s - Rs %.2f\n", i + 1, p.getName(), p.getPrice());
                System.out.println("   " + p.getDescription());
            }
        }

        // Options: purchase recommended, view all salon products, back
        System.out.println("\nRECOMMENDATION OPTIONS:");
        System.out.println("1. Purchase a recommended product");
        System.out.println("2. View all products at this salon");
        System.out.println("3. Back");
        System.out.print("Enter choice: ");
        String choiceStr = scanner.nextLine().trim();
        if (!choiceStr.matches("\\d+")) return;
        int choice = Integer.parseInt(choiceStr);

        if (choice == 1) {
            if (recommended == null || recommended.isEmpty()) { System.out.println("No recommended products to purchase."); return; }
            System.out.print("Enter recommended product number: ");
            int sel;
            try { sel = Integer.parseInt(scanner.nextLine().trim()) - 1; } catch (Exception e) { System.out.println("Invalid selection."); return; }
            if (sel < 0 || sel >= recommended.size()) { System.out.println("Invalid selection."); return; }
            com.velvethour.model.salon.Product prod = recommended.get(sel);
            purchaseSingleProduct(prod, chosenSalon);
        } else if (choice == 2) {
            viewAllSalonProducts(chosenSalon);
        } else {
            return;
        }
    }
    
    /**
     * Views all products available at a salon
     */
    private void viewAllSalonProducts(Salon salon) {
        System.out.println("\n ALL PRODUCTS AT " + salon.getName().toUpperCase());
        System.out.println("-".repeat(50));
        
        List<com.velvethour.model.salon.Product> products = salon.getProducts();
        if (products.isEmpty()) {
            System.out.println("No products available at this salon.");
            return;
        }
        
        System.out.println("Available Products:");
        for (int i = 0; i < products.size(); i++) {
            com.velvethour.model.salon.Product product = products.get(i);
            System.out.printf("%d. %s - Rs %.2f\n", 
                i + 1, 
                product.getName(), 
                product.getPrice());
            System.out.println("   " + product.getDescription());
            System.out.println("   Stock: " + product.getStock() + " units");
            System.out.println();
        }
        
        System.out.println(" PURCHASE OPTIONS:");
        System.out.println("1. Purchase product");
        System.out.println("2. Back to main menu");
        
        System.out.print("Enter choice: ");
        int choice = scanner.nextInt();
        scanner.nextLine();
        
        if (choice == 1) {
            purchaseProduct(products, salon);
        }
    }

    /**
     * Shows details for a single product at a salon and allows direct purchase.
     */
    

    /**
     * Purchases a single product (direct flow from recommendations) without asking for product index.
     */
    

    /**
     * Completes payment and post-purchase updates. Returns true on success.
     */
    
    
    /**
     * Handles product purchase
     */
    private void purchaseProduct(List<com.velvethour.model.salon.Product> products, Salon salon) {
        System.out.println("\n PURCHASE PRODUCT");
        System.out.println("=".repeat(40));
        
        System.out.print("Enter product number to purchase: ");
        int productNum = scanner.nextInt() - 1;
        scanner.nextLine();
        
        if (productNum < 0 || productNum >= products.size()) {
            System.out.println("Invalid product number.");
            return;
        }
        
        com.velvethour.model.salon.Product product = products.get(productNum);
        
        if (product.getStock() <= 0) {
            System.out.println("Product is out of stock.");
            return;
        }
        
        System.out.print("Enter quantity to purchase: ");
        int quantity = scanner.nextInt();
        scanner.nextLine();
        
        if (quantity <= 0 || quantity > product.getStock()) {
            System.out.println("Invalid quantity.");
            return;
        }
        
        double totalPrice = product.getPrice() * quantity;
        
        // Apply membership discount if applicable
        double discountAmount = 0;
        if (customer.getMembership() != null) {
            switch (customer.getMembership().getStatus()) {
                case DIAMOND:
                    discountAmount = totalPrice * 0.20; // 20% discount for diamond
                    break;
                case PLATINUM:
                    discountAmount = totalPrice * 0.15; // 15% discount
                    break;
                case GOLD:
                    discountAmount = totalPrice * 0.10; // 10% discount
                    break;
                case SILVER:
                    discountAmount = totalPrice * 0.05; // 5% discount
                    break;
                default:
                    // NONE or unknown: no discount
                    discountAmount = 0;
                    break;
            }
        }
        
        double finalPrice = totalPrice - discountAmount;
        
    System.out.println("\nPURCHASE SUMMARY:");
        System.out.println("Product: " + product.getName());
        System.out.println("Quantity: " + quantity);
        System.out.println("Unit Price: " + String.format("%.2f", product.getPrice()));
        System.out.println("Subtotal: " + String.format("%.2f", totalPrice));
        
        if (discountAmount > 0) {
            System.out.println("Membership Discount: -" + String.format("%.2f", discountAmount));
        }
        
        System.out.println("Final Price: " + String.format("%.2f", finalPrice));
        
        System.out.print("\nConfirm purchase? (y/n): ");
        String confirm = scanner.nextLine();
        
        if (confirm.equalsIgnoreCase("y")) {
            // Process payment
            boolean paymentSuccess = processProductPayment(finalPrice, salon, product, quantity);
            
            if (paymentSuccess) {
                // Update stock
                product.updateStock(-quantity);
                
                // Add loyalty points (1 point per 10 spent)
                int pointsEarned = customer.getLoyaltyPoints().earnPoints(finalPrice, "product");
                
                System.out.println("Purchase successful!");
                System.out.println("You earned " + pointsEarned + " loyalty points!");
                
                // Update membership spending
                if (customer.getMembership() != null) {
                    customer.getMembership().recordSpending(finalPrice);
                }
            } else {
                System.out.println("Payment failed. Purchase cancelled.");
            }
        } else {
            System.out.println("Purchase cancelled.");
        }
    }
    
    /**
     * Processes payment for product purchase
     */
    private boolean processProductPayment(double amount, Salon salon, com.velvethour.model.salon.Product product, int quantity) {
        System.out.println("\n PAYMENT PROCESSING");
        System.out.println("=".repeat(40));
        
        System.out.println("Payment Method Options:");
        System.out.println("1. Credit Card");
        System.out.println("2. Debit Card");
        System.out.println("3. UPI");
        System.out.println("4. Cash on Delivery");
        
        System.out.print("Select payment method: ");
        int paymentMethod = scanner.nextInt();
        scanner.nextLine();
        
        String method = "";
        switch (paymentMethod) {
            case 1:
                method = "Credit Card";
                break;
            case 2:
                method = "Debit Card";
                break;
            case 3:
                method = "UPI";
                break;
            case 4:
                method = "Cash on Delivery";
                break;
            default:
                System.out.println("Invalid payment method.");
                return false;
        }
        
        // Simulate payment processing
        System.out.println("Processing payment via " + method + "...");
        
        // For demo purposes, always succeed
        System.out.println("Payment processed successfully!");
        
        // Create a payment record (simplified)
        System.out.println(" Receipt sent to " + customer.getEmail());
    System.out.println("Product will be delivered to: " + customer.getLocation());
        
        return true;
    }
    
    /**
     * Writes a review
     */
    private void writeReview() {
    System.out.println("\nWRITE REVIEW");
        System.out.println("=".repeat(40));
        
        List<Booking> bookings = bookingService.getCustomerBookings(customer);
        if (bookings.isEmpty()) {
            System.out.println("No bookings found to review.");
            return;
        }
        
        System.out.println("Select booking to review:");
        for (int i = 0; i < bookings.size(); i++) {
            Booking booking = bookings.get(i);
            System.out.printf("%d. %s - %s (%s)\n",
                i + 1,
                booking.getSalon() != null ? booking.getSalon().getName() : "Unknown Salon",
                booking.getService().getName(),
                booking.getBookingTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        }
        
        System.out.print("Select booking: ");
        int choice = scanner.nextInt() - 1;
        scanner.nextLine();
        
        if (choice < 0 || choice >= bookings.size()) {
            System.out.println("Invalid selection.");
            return;
        }
        
        Booking selectedBooking = bookings.get(choice);
        
        System.out.print("Enter rating (1-5): ");
        int rating = scanner.nextInt();
        scanner.nextLine();
        
        System.out.print("Enter review comment: ");
        String comment = scanner.nextLine();
        
        customer.addReview(selectedBooking.getSalon(), rating, comment);
        
        System.out.println("Review submitted successfully!");
    }
    
    /**
     * Manages preferred stylists
     */
    private void managePreferredStylists() {
    System.out.println("\nMANAGE PREFERRED STYLISTS");
        System.out.println("=".repeat(40));
        
        System.out.println("Current preferred stylists:");
        if (customer.getPreferredStylists().isEmpty()) {
            System.out.println("No preferred stylists set.");
        } else {
            for (Stylist stylist : customer.getPreferredStylists()) {
                System.out.println(" " + stylist.getName() + " - " + stylist.getSpecialization());
            }
        }
        
        System.out.println("\nOptions:");
        System.out.println("1. Add preferred stylist");
        System.out.println("2. Remove preferred stylist");
        System.out.println("3. Back to main menu");
        
        System.out.print("Enter choice: ");
        int choice = scanner.nextInt();
        scanner.nextLine();
        
        switch (choice) {
            case 1:
                addPreferredStylist();
                break;
            case 2:
                removePreferredStylist();
                break;
        }
    }
    
    /**
     * Adds a preferred stylist
     */
    private void addPreferredStylist() {
    System.out.println("\nADD PREFERRED STYLIST");
        System.out.println("=".repeat(40));
        
        List<Salon> salons = salonRepository.findAll();
        List<Stylist> allStylists = salons.stream()
            .flatMap(salon -> salon.getStylists().stream())
            .collect(java.util.stream.Collectors.toList());
        
        System.out.println("Available stylists:");
        for (int i = 0; i < allStylists.size(); i++) {
            Stylist stylist = allStylists.get(i);
            System.out.printf("%d. %s - %s (%s)\n",
                i + 1,
                stylist.getName(),
                stylist.getSpecialization(),
                stylist.getSalon() != null ? stylist.getSalon().getName() : "Unknown Salon");
        }
        
        System.out.print("Select stylist: ");
        int choice = scanner.nextInt() - 1;
        scanner.nextLine();
        
        if (choice >= 0 && choice < allStylists.size()) {
            Stylist selectedStylist = allStylists.get(choice);
            customer.addPreferredStylist(selectedStylist);
            System.out.println("Stylist added to preferred list!");
        } else {
            System.out.println("Invalid selection.");
        }
    }
    
    /**
     * Removes a preferred stylist
     */
    private void removePreferredStylist() {
    System.out.println("\nREMOVE PREFERRED STYLIST");
        System.out.println("=".repeat(40));
        
        if (customer.getPreferredStylists().isEmpty()) {
            System.out.println("No preferred stylists to remove.");
            return;
        }
        
        System.out.println("Current preferred stylists:");
        for (int i = 0; i < customer.getPreferredStylists().size(); i++) {
            Stylist stylist = customer.getPreferredStylists().get(i);
            System.out.printf("%d. %s - %s\n", i + 1, stylist.getName(), stylist.getSpecialization());
        }
        
        System.out.print("Select stylist to remove: ");
        int choice = scanner.nextInt() - 1;
        scanner.nextLine();
        
        if (choice >= 0 && choice < customer.getPreferredStylists().size()) {
            Stylist selectedStylist = customer.getPreferredStylists().get(choice);
            customer.removePreferredStylist(selectedStylist);
            System.out.println("Stylist removed from preferred list!");
        } else {
            System.out.println("Invalid selection.");
        }
    }
    
    /**
     * Views comprehensive dashboard analytics
     */
    private void viewDashboardAnalytics() {
        System.out.println("\nDASHBOARD ANALYTICS");
        System.out.println("=".repeat(40));
        
        // Basic booking statistics
        System.out.println(bookingService.getCustomerBookingStats(customer));
        
        // Membership analytics
        if (customer.getMembership() != null) {
            System.out.println("\nMEMBERSHIP ANALYTICS:");
            System.out.println("Status: " + customer.getMembership().getStatus().getDisplayName());
            System.out.println("Total Bookings: " + customer.getMembership().getTotalBookings());
            // totalSpent is stored as int in Membership; cast to double for formatting
            System.out.println("Total Spent: " + String.format("%.2f", customer.getMembership().getTotalSpent()));
            System.out.println("Auto Renewal: " + (customer.getMembership().isAutoRenewal() ? "Enabled" : "Disabled"));
        }
        
        // Loyalty points analytics
        System.out.println("\nLOYALTY POINTS ANALYTICS:");
        System.out.println("Current Points: " + customer.getLoyaltyPoints().getCurrentPoints());
        System.out.println("Total Earned: " + customer.getLoyaltyPoints().getTotalEarned());
        System.out.println("Total Redeemed: " + customer.getLoyaltyPoints().getTotalRedeemed());
        System.out.println("Points Value: " + String.format("%.2f", customer.getLoyaltyPoints().getPointsValue()));
        
        // Preferred stylists analytics
    System.out.println("\nPREFERRED STYLISTS:");
        if (customer.getPreferredStylists().isEmpty()) {
            System.out.println("No preferred stylists set.");
        } else {
            System.out.println("Number of preferred stylists: " + customer.getPreferredStylists().size());
            for (Stylist stylist : customer.getPreferredStylists()) {
                System.out.println(" " + stylist.getName() + " - " + stylist.getSpecialization());
            }
        }
        
        // Service preferences analytics
        List<Booking> bookings = bookingService.getCustomerBookings(customer);
        if (!bookings.isEmpty()) {
            System.out.println("\nSERVICE PREFERENCES:");
            
            // Count service frequency
            Map<String, Long> serviceFrequency = bookings.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                    b -> b.getService().getName(),
                    java.util.stream.Collectors.counting()
                ));
            
            System.out.println("Most booked services:");
            serviceFrequency.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(3)
                .forEach(entry -> 
                    System.out.println(" " + entry.getKey() + " (" + entry.getValue() + " times)")
                );
            
            // Salon preferences
            Map<String, Long> salonFrequency = bookings.stream()
                .filter(b -> b.getSalon() != null)
                .collect(java.util.stream.Collectors.groupingBy(
                    b -> b.getSalon().getName(),
                    java.util.stream.Collectors.counting()
                ));
            
            if (!salonFrequency.isEmpty()) {
                System.out.println("\nMost visited salons:");
                salonFrequency.entrySet().stream()
                    .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                    .limit(3)
                    .forEach(entry -> 
                        System.out.println(" " + entry.getKey() + " (" + entry.getValue() + " visits)")
                    );
            }
        }
        
        // Spending analytics
        if (!bookings.isEmpty()) {
        System.out.println("\nSPENDING ANALYTICS:");
            double totalSpent = bookings.stream().mapToDouble(Booking::getBaseAmount).sum();
            double averageSpending = totalSpent / bookings.size();
            
            System.out.println("Total Spent: " + String.format("%.2f", totalSpent));
            System.out.println("Average per Booking: " + String.format("%.2f", averageSpending));
            
            // Monthly spending trend (simplified)
            Map<String, Double> monthlySpending = bookings.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                    b -> b.getBookingTime().format(DateTimeFormatter.ofPattern("yyyy-MM")),
                    java.util.stream.Collectors.summingDouble(Booking::getBaseAmount)
                ));
            
            if (!monthlySpending.isEmpty()) {
                System.out.println("\nMonthly Spending Trend:");
                monthlySpending.entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .forEach(entry -> 
                        System.out.println(" " + entry.getKey() + ": " + String.format("%.2f", entry.getValue()))
                    );
            }
        }
        
        System.out.println("\nAnalytics dashboard completed!");
    }
    
    /**
     * Updates an existing booking
     */
    private void updateBooking() {
        System.out.println("\n UPDATE BOOKING");
        System.out.println("=".repeat(40));
        
        List<Booking> bookings = bookingService.getCustomerBookings(customer);
        if (bookings.isEmpty()) {
            System.out.println("No bookings found.");
            return;
        }
        
        System.out.println("Your bookings:");
        for (int i = 0; i < bookings.size(); i++) {
            Booking booking = bookings.get(i);
            System.out.printf("%d. %s - %s (%s)\n",
                i + 1,
                booking.getSalon() != null ? booking.getSalon().getName() : "Unknown Salon",
                booking.getService().getName(),
                booking.getBookingTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        }
        
        System.out.print("Select booking to update: ");
        int choice = scanner.nextInt() - 1;
        scanner.nextLine();
        
        if (choice < 0 || choice >= bookings.size()) {
            System.out.println("Invalid selection.");
            return;
        }
        
        Booking selectedBooking = bookings.get(choice);
        
        System.out.print("Enter new date (YYYY-MM-DD): ");
        String dateInput = scanner.nextLine();
        LocalDate date;
        try {
            date = LocalDate.parse(dateInput);
        } catch (Exception e) {
            System.out.println("Invalid date format.");
            return;
        }
        
        System.out.print("Enter new time (HH:mm): ");
        String timeInput = scanner.nextLine();
        LocalDateTime newDateTime;
        try {
            newDateTime = date.atTime(java.time.LocalTime.parse(timeInput));
        } catch (Exception e) {
            System.out.println("Invalid time format.");
            return;
        }
        
        if (bookingService.updateBooking(selectedBooking.getBookingId(), customer, newDateTime, null)) {
            System.out.println("Booking updated successfully!");
        } else {
            System.out.println("Failed to update booking. Time slot may not be available.");
        }
    }
    
    /**
     * Cancels a booking
     */
    private void cancelBooking() {
        System.out.println("\nCANCEL BOOKING");
        System.out.println("=".repeat(40));
        
        List<Booking> bookings = bookingService.getCustomerBookings(customer);
        if (bookings.isEmpty()) {
            System.out.println("No bookings found.");
            return;
        }
        
        System.out.println("Your bookings:");
        for (int i = 0; i < bookings.size(); i++) {
            Booking booking = bookings.get(i);
            System.out.printf("%d. %s - %s (%s)\n",
                i + 1,
                booking.getSalon() != null ? booking.getSalon().getName() : "Unknown Salon",
                booking.getService().getName(),
                booking.getBookingTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        }
        
        System.out.print("Select booking to cancel: ");
        int choice = scanner.nextInt() - 1;
        scanner.nextLine();
        
        if (choice < 0 || choice >= bookings.size()) {
            System.out.println("Invalid selection.");
            return;
        }
        
        Booking selectedBooking = bookings.get(choice);
        
        System.out.print("Are you sure you want to cancel this booking? (y/n): ");
        String confirm = scanner.nextLine();
        
        if (confirm.equalsIgnoreCase("y")) {
            if (bookingService.cancelBooking(selectedBooking.getBookingId(), customer)) {
                System.out.println("Booking cancelled successfully!");
            } else {
                System.out.println("Failed to cancel booking.");
            }
        }
    }
}

