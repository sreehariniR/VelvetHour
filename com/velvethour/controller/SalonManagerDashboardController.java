package com.velvethour.controller;

import com.velvethour.model.booking.Booking;
import com.velvethour.model.engagement.Review;
import com.velvethour.model.engagement.WaitlistEntry;
import com.velvethour.model.salon.Salon;
import com.velvethour.model.salon.Service;
import com.velvethour.model.salon.Stylist;
import com.velvethour.model.salon.Product;
import com.velvethour.model.user.SalonManager;
import com.velvethour.service.SalonAnalyticsService;
import com.velvethour.service.SalonStatistics;
import com.velvethour.service.BookingService;
import com.velvethour.service.PaymentService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Comprehensive salon manager dashboard with full management capabilities.
 */
public class SalonManagerDashboardController {
    private SalonManager manager;
    private Salon salon;
    private Scanner scanner;
    private SalonAnalyticsService analyticsService;
    private BookingService bookingService;
    private PaymentService paymentService;

    public SalonManagerDashboardController(SalonManager manager, Scanner scanner,
                                         SalonAnalyticsService analyticsService,
                                         BookingService bookingService,
                                         PaymentService paymentService) {
        this.manager = manager;
        this.salon = manager.getSalonManaged();
        this.scanner = scanner;
        this.analyticsService = analyticsService;
        this.bookingService = bookingService;
        this.paymentService = paymentService;
    }

    /**
     * Displays the main salon manager dashboard.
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
                    showSalonAnalytics();
                    break;
                case 3:
                    showStaffManagement();
                    break;
                case 4:
                    showServiceManagement();
                    break;
                case 5:
                    showProductManagement();
                    break;
                case 6:
                    showWaitlistManagement();
                    break;
                case 7:
                    showReviewManagement();
                    break;
                case 8:
                    showDiscountManagement();
                    break;
                case 9:
                    showRevenueReports();
                    break;
                case 10:
                    showCustomerManagement();
                    break;
                case 11:
                    showSalonSettings();
                    break;
                case 12:
                    return; // Exit dashboard
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    /**
     * Displays the dashboard header with salon info and key metrics.
     */
    private void displayDashboardHeader() {
        System.out.println("\n" + "=".repeat(70));
        System.out.println("                SALON MANAGER DASHBOARD");
        System.out.println("=".repeat(70));
        System.out.println("Manager: " + manager.getName());
        System.out.println("Salon: " + salon.getName());
        System.out.println("Address: " + salon.getAddress());
        System.out.println("Online Capacity: " + salon.getAvailableOnlineSlots() + "/" + salon.getOnlineBookingCapacity());
        System.out.println("Total Capacity: " + salon.getTotalCapacity());
        System.out.println("Average Rating: " + String.format("%.1f", salon.getAverageRating()) + "/5");
        System.out.println("Total Reviews: " + salon.getReviews().size());
        System.out.println("=".repeat(70));
    }

    /**
     * Displays the main dashboard menu.
     */
    private void displayMainMenu() {
        System.out.println("\nMANAGEMENT MENU:");
        System.out.println("1. Booking Management");
        System.out.println("2. Salon Analytics");
        System.out.println("3. Staff Management");
        System.out.println("4. Service Management");
        System.out.println("5. Product Management");
        System.out.println("6. Waitlist Management");
        System.out.println("7. Review Management");
        System.out.println("8. Discount Management");
        System.out.println("9. Revenue Reports");
        System.out.println("10. Customer Management");
        System.out.println("11. Salon Settings");
        System.out.println("12. Exit Dashboard");
    }

    /**
     * Shows comprehensive booking management.
     */
    private void showBookingManagement() {
        System.out.println("\n=== BOOKING MANAGEMENT ===");
        System.out.println("1. View Today's Bookings");
        System.out.println("2. View All Bookings");
        System.out.println("3. Search Bookings");
        System.out.println("4. Cancel Booking");
        System.out.println("5. Reschedule Booking");
        System.out.println("6. Booking Statistics");
        System.out.print("Enter your choice: ");
        
        int choice = scanner.nextInt();
        scanner.nextLine();
        
        switch (choice) {
            case 1:
                showTodaysBookings();
                break;
            case 2:
                showAllBookings();
                break;
            case 3:
                searchBookings();
                break;
            case 4:
                cancelBooking();
                break;
            case 5:
                rescheduleBooking();
                break;
            case 6:
                showBookingStatistics();
                break;
            default:
                System.out.println("Invalid choice.");
        }
    }

    /**
     * Shows comprehensive salon analytics and insights.
     */
    private void showSalonAnalytics() {
        System.out.println("\n=== SALON ANALYTICS ===");
        
        // Get salon statistics
        SalonStatistics stats = analyticsService.calculateSalonStatistics(salon);
        
        System.out.println(stats.getStatisticsSummary());
        
        System.out.println("\nRating Distribution:");
        stats.getRatingDistribution().forEach((rating, count) -> {
            System.out.println(rating + " stars: " + count + " reviews");
        });
        
        System.out.println("\nPopular Tags:");
        stats.getPopularTags().forEach((tag, count) -> {
            System.out.println("- " + tag + " (" + count + ")");
        });
        
        System.out.println("\nOptions:");
        System.out.println("1. Detailed Analytics Report");
        System.out.println("2. Competitor Analysis");
        System.out.println("3. Trend Analysis");
        System.out.println("4. Export Analytics");
        System.out.print("Enter your choice: ");
        
        int choice = scanner.nextInt();
        scanner.nextLine();
        
        if (choice == 1) {
            showDetailedAnalytics();
        }
    }

    /**
     * Shows staff management options.
     */
    private void showStaffManagement() {
        System.out.println("\n=== STAFF MANAGEMENT ===");
        
        List<Stylist> stylists = salon.getStylists();
        System.out.println("Current Staff (" + stylists.size() + "):");
        
        for (int i = 0; i < stylists.size(); i++) {
            Stylist stylist = stylists.get(i);
            System.out.println((i + 1) + ". " + stylist.getName() + " - " + stylist.getSpecialization());
        }
        
        System.out.println("\nOptions:");
        System.out.println("1. Add New Stylist");
        System.out.println("2. Edit Stylist Details");
        System.out.println("3. Remove Stylist");
        System.out.println("4. View Stylist Schedule");
        System.out.println("5. Stylist Performance");
        System.out.print("Enter your choice: ");
        
        int choice = scanner.nextInt();
        scanner.nextLine();
        
        switch (choice) {
            case 1:
                addNewStylist();
                break;
            case 2:
                editStylistDetails();
                break;
            case 3:
                removeStylist();
                break;
            case 4:
                viewStylistSchedule();
                break;
            case 5:
                showStylistPerformance();
                break;
            default:
                System.out.println("Invalid choice.");
        }
    }

    /**
     * Shows service management options.
     */
    private void showServiceManagement() {
        System.out.println("\n=== SERVICE MANAGEMENT ===");
        
        List<Service> services = salon.getServices();
        System.out.println("Current Services (" + services.size() + "):");
        
        for (int i = 0; i < services.size(); i++) {
            Service service = services.get(i);
            System.out.println((i + 1) + ". " + service.getName() + " - Rs" + service.getCost() + 
                             " (" + service.getDuration() + " min)");
        }
        
        System.out.println("\nOptions:");
        System.out.println("1. Add New Service");
        System.out.println("2. Edit Service");
        System.out.println("3. Remove Service");
        System.out.println("4. Service Popularity");
        System.out.println("5. Pricing Analysis");
        System.out.print("Enter your choice: ");
        
        int choice = scanner.nextInt();
        scanner.nextLine();
        
        switch (choice) {
            case 1:
                addNewService();
                break;
            case 2:
                editService();
                break;
            case 3:
                removeService();
                break;
            case 4:
                showServicePopularity();
                break;
            case 5:
                showPricingAnalysis();
                break;
            default:
                System.out.println("Invalid choice.");
        }
    }

    /**
     * Shows product management options.
     */
    private void showProductManagement() {
        System.out.println("\n=== PRODUCT MANAGEMENT ===");
        
        List<Product> products = salon.getProducts();
        System.out.println("Current Products (" + products.size() + "):");
        
        for (int i = 0; i < products.size(); i++) {
            Product product = products.get(i);
            System.out.println((i + 1) + ". " + product.getName() + " - Rs" + product.getPrice() + 
                             " (Stock: " + product.getStock() + ")");
        }
        
        System.out.println("\nOptions:");
        System.out.println("1. Add New Product");
        System.out.println("2. Edit Product");
        System.out.println("3. Remove Product");
        System.out.println("4. Update Stock");
        System.out.println("5. Product Sales Report");
        System.out.println("6. Low Stock Alert");
        System.out.print("Enter your choice: ");
        
        int choice = scanner.nextInt();
        scanner.nextLine();
        
        switch (choice) {
            case 1:
                addNewProduct();
                break;
            case 2:
                editProduct();
                break;
            case 3:
                removeProduct();
                break;
            case 4:
                updateStock();
                break;
            case 5:
                showProductSalesReport();
                break;
            case 6:
                showLowStockAlert();
                break;
            default:
                System.out.println("Invalid choice.");
        }
    }

    /**
     * Shows waitlist management options.
     */
    private void showWaitlistManagement() {
        System.out.println("\n=== WAITLIST MANAGEMENT ===");
        
        List<WaitlistEntry> waitlistEntries = salon.getWaitlist().getEntries();
        System.out.println("Current Waitlist (" + waitlistEntries.size() + " entries):");
        
        if (waitlistEntries.isEmpty()) {
            System.out.println("No customers in waitlist.");
        } else {
            for (int i = 0; i < Math.min(waitlistEntries.size(), 10); i++) {
                WaitlistEntry entry = waitlistEntries.get(i);
                System.out.println((i + 1) + ". " + entry.getFormattedEntry());
            }
            
            if (waitlistEntries.size() > 10) {
                System.out.println("... and " + (waitlistEntries.size() - 10) + " more");
            }
        }
        
        System.out.println("\nWaitlist Statistics:");
        System.out.println(salon.getWaitlist().getWaitlistStats());
        
        System.out.println("\nOptions:");
        System.out.println("1. Notify Next Customer");
        System.out.println("2. Remove Customer from Waitlist");
        System.out.println("3. View All Waitlist Entries");
        System.out.println("4. Clear Expired Entries");
        System.out.println("5. Waitlist Settings");
        System.out.print("Enter your choice: ");
        
        int choice = scanner.nextInt();
        scanner.nextLine();
        
        switch (choice) {
            case 1:
                notifyNextCustomer();
                break;
            case 2:
                removeFromWaitlist();
                break;
            case 3:
                viewAllWaitlistEntries();
                break;
            case 4:
                clearExpiredEntries();
                break;
            case 5:
                waitlistSettings();
                break;
            default:
                System.out.println("Invalid choice.");
        }
    }

    /**
     * Shows review management options.
     */
    private void showReviewManagement() {
        System.out.println("\n=== REVIEW MANAGEMENT ===");
        
        List<Review> reviews = salon.getReviews();
        System.out.println("Total Reviews: " + reviews.size());
        System.out.println("Average Rating: " + String.format("%.1f", salon.getAverageRating()) + "/5");
        
        System.out.println("\nRecent Reviews:");
        reviews.stream()
                .sorted((r1, r2) -> r2.getDatePosted().compareTo(r1.getDatePosted()))
                .limit(3)
                .forEach(review -> {
                    System.out.println("- " + review.getReviewSummary());
                });
        
        System.out.println("\nOptions:");
        System.out.println("1. View All Reviews");
        System.out.println("2. Respond to Review");
        System.out.println("3. Featured Reviews");
        System.out.println("4. Review Analytics");
        System.out.println("5. Review Moderation");
        System.out.print("Enter your choice: ");
        
        int choice = scanner.nextInt();
        scanner.nextLine();
        
        switch (choice) {
            case 1:
                viewAllReviews();
                break;
            case 2:
                respondToReview();
                break;
            case 3:
                manageFeaturedReviews();
                break;
            case 4:
                showReviewAnalytics();
                break;
            case 5:
                reviewModeration();
                break;
            default:
                System.out.println("Invalid choice.");
        }
    }

    /**
     * Shows discount management options.
     */
    private void showDiscountManagement() {
        System.out.println("\n=== DISCOUNT MANAGEMENT ===");
        System.out.println("1. Create Salon-Specific Discount");
        System.out.println("2. Create Combo Discount");
        System.out.println("3. View Active Discounts");
        System.out.println("4. Edit Discount");
        System.out.println("5. Deactivate Discount");
        System.out.println("6. Discount Performance");
        System.out.print("Enter your choice: ");
        
        int choice = scanner.nextInt();
        scanner.nextLine();
        
        switch (choice) {
            case 1:
                createSalonDiscount();
                break;
            case 2:
                createComboDiscount();
                break;
            case 3:
                viewActiveDiscounts();
                break;
            case 4:
                editDiscount();
                break;
            case 5:
                deactivateDiscount();
                break;
            case 6:
                showDiscountPerformance();
                break;
            default:
                System.out.println("Invalid choice.");
        }
    }

    /**
     * Shows revenue reports and financial analytics.
     */
    private void showRevenueReports() {
        System.out.println("\n=== REVENUE REPORTS ===");
        System.out.println("1. Daily Revenue");
        System.out.println("2. Weekly Revenue");
        System.out.println("3. Monthly Revenue");
        System.out.println("4. Service Revenue Breakdown");
        System.out.println("5. Product Sales Report");
        System.out.println("6. Customer Spending Analysis");
        System.out.println("7. Discount Impact Report");
        System.out.print("Enter your choice: ");
        
        int choice = scanner.nextInt();
        scanner.nextLine();
        
        switch (choice) {
            case 1:
                showDailyRevenue();
                break;
            case 2:
                showWeeklyRevenue();
                break;
            case 3:
                showMonthlyRevenue();
                break;
            case 4:
                showServiceRevenueBreakdown();
                break;
            case 5:
                showProductSalesReport();
                break;
            case 6:
                showCustomerSpendingAnalysis();
                break;
            case 7:
                showDiscountImpactReport();
                break;
            default:
                System.out.println("Invalid choice.");
        }
    }

    /**
     * Shows customer management options.
     */
    private void showCustomerManagement() {
        System.out.println("\n=== CUSTOMER MANAGEMENT ===");
        System.out.println("1. View All Customers");
        System.out.println("2. Search Customer");
        System.out.println("3. Customer Details");
        System.out.println("4. Customer Booking History");
        System.out.println("5. Customer Spending Analysis");
        System.out.println("6. VIP Customer List");
        System.out.print("Enter your choice: ");
        
        int choice = scanner.nextInt();
        scanner.nextLine();
        
        switch (choice) {
            case 1:
                viewAllCustomers();
                break;
            case 2:
                searchCustomer();
                break;
            case 3:
                viewCustomerDetails();
                break;
            case 4:
                viewCustomerBookingHistory();
                break;
            case 5:
                showCustomerSpendingAnalysis();
                break;
            case 6:
                showVIPCustomers();
                break;
            default:
                System.out.println("Invalid choice.");
        }
    }

    /**
     * Shows salon settings and configuration.
     */
    private void showSalonSettings() {
        System.out.println("\n=== SALON SETTINGS ===");

        // Refresh linked salon from manager in case it was changed
        this.salon = manager.getSalonManaged();

        if (this.salon == null) {
            System.out.println("Your account is not linked to a salon yet.");
            System.out.println("1. Link to existing salon");
            System.out.println("2. Create a new salon and link");
            System.out.println("3. Back");
            System.out.print("Enter your choice: ");
            int opt = scanner.nextInt(); scanner.nextLine();
            switch (opt) {
                case 1:
                    // List salons and allow selection
                    java.util.List<com.velvethour.model.salon.Salon> salons = com.velvethour.repository.SalonRepository.getInstance().findAll();
                    if (salons.isEmpty()) {
                        System.out.println("No salons available to link.");
                        return;
                    }
                    System.out.println("Available salons:");
                    for (int i = 0; i < salons.size(); i++) {
                        com.velvethour.model.salon.Salon s = salons.get(i);
                        System.out.println((i + 1) + ") " + s.getName() + " - " + s.getAddress());
                    }
                    System.out.print("Select salon number to link (or 0 to cancel): ");
                    int sel = scanner.nextInt(); scanner.nextLine();
                    if (sel <= 0 || sel > salons.size()) {
                        System.out.println("Cancelled linking.");
                        return;
                    }
                    com.velvethour.model.salon.Salon chosen = salons.get(sel - 1);
                    manager.setSalonManaged(chosen);
                    this.salon = chosen;
                    // Persist the updated user->salon link
                    com.velvethour.repository.UserRepository.getInstance().save(manager);
                    com.velvethour.data.DataPersistenceService.getInstance().saveUsers(com.velvethour.repository.UserRepository.getInstance().findAll());
                    com.velvethour.data.DataPersistenceService.getInstance().saveSalons(com.velvethour.repository.SalonRepository.getInstance().findAll());
                    System.out.println("Linked to salon: " + chosen.getName());
                    return;
                case 2:
                    // Create new salon and link
                    System.out.print("Enter salon name: ");
                    String name = scanner.nextLine();
                    System.out.print("Enter address: ");
                    String address = scanner.nextLine();
                    System.out.print("Enter latitude (e.g. 19.07): ");
                    double lat = 0.0; try { lat = Double.parseDouble(scanner.nextLine().trim()); } catch (Exception ignored) {}
                    System.out.print("Enter longitude (e.g. 72.87): ");
                    double lon = 0.0; try { lon = Double.parseDouble(scanner.nextLine().trim()); } catch (Exception ignored) {}
                    System.out.print("Enter total capacity (integer): ");
                    int cap = 0; try { cap = Integer.parseInt(scanner.nextLine().trim()); } catch (Exception ignored) {}

                    com.velvethour.model.Location loc = new com.velvethour.model.Location(lat, lon);
                    com.velvethour.model.salon.Salon newSalon = new com.velvethour.model.salon.Salon(name, address, loc, cap);
                    // generate simple id
                    newSalon.setSalonId(java.util.UUID.randomUUID().toString());
                    com.velvethour.repository.SalonRepository.getInstance().save(newSalon);
                    manager.setSalonManaged(newSalon);
                    this.salon = newSalon;
                    // Persist users and salons
                    com.velvethour.repository.UserRepository.getInstance().save(manager);
                    com.velvethour.data.DataPersistenceService.getInstance().saveUsers(com.velvethour.repository.UserRepository.getInstance().findAll());
                    com.velvethour.data.DataPersistenceService.getInstance().saveSalons(com.velvethour.repository.SalonRepository.getInstance().findAll());
                    System.out.println("Created and linked salon: " + newSalon.getName());
                    return;
                default:
                    return;
            }
        }

        System.out.println("1. Salon Information");
        System.out.println("2. Operating Hours");
        System.out.println("3. Capacity Settings");
        System.out.println("4. Online Booking Settings");
        System.out.println("5. Notification Settings");
        System.out.println("6. Payment Settings");
        System.out.println("7. Privacy Settings");
        System.out.print("Enter your choice: ");

        int choice = scanner.nextInt();
        scanner.nextLine();

        switch (choice) {
            case 1:
                editSalonInformation();
                break;
            case 2:
                setOperatingHours();
                break;
            case 3:
                setCapacitySettings();
                break;
            case 4:
                setOnlineBookingSettings();
                break;
            case 5:
                setNotificationSettings();
                break;
            case 6:
                setPaymentSettings();
                break;
            case 7:
                setPrivacySettings();
                break;
            default:
                System.out.println("Invalid choice.");
        }
    }

    // Helper methods for various management functions
    private void showTodaysBookings() {
        System.out.println("\n=== TODAY'S BOOKINGS ===");
        
        LocalDate today = LocalDate.now();
        List<Booking> todaysBookings = salon.getBookings().stream()
            .filter(booking -> booking.getBookingTime().toLocalDate().equals(today))
            .sorted((b1, b2) -> b1.getBookingTime().compareTo(b2.getBookingTime()))
            .collect(java.util.stream.Collectors.toList());
        
        if (todaysBookings.isEmpty()) {
            System.out.println("No bookings scheduled for today.");
            return;
        }
        
        System.out.println("[CLIPBOARD] Today's Schedule (" + todaysBookings.size() + " bookings):");
        System.out.println("=".repeat(80));
        
        for (Booking booking : todaysBookings) {
            System.out.println("TIME " + booking.getBookingTime().toLocalTime() + 
                             " - " + booking.getService().getName());
            System.out.println("   Customer: " + booking.getCustomer().getName());
            System.out.println("   Stylist: " + booking.getStylist().getName());
            System.out.println("   [MONEY] Cost: Rs" + booking.getBaseAmount());
            System.out.println("   Contact: " + booking.getCustomer().getContactNumber());
            System.out.println();
        }
        
        // Show summary statistics
        double totalRevenue = todaysBookings.stream()
            .mapToDouble(Booking::getBaseAmount)
            .sum();
        
        System.out.println("[CHART] Today's Summary:");
        System.out.println("   [MONEY] Total Revenue: Rs" + String.format("%.2f", totalRevenue));
        System.out.println("   [PEOPLE] Total Customers: " + todaysBookings.size());
        System.out.println("   [TREND] Average Booking Value: Rs" + 
                         String.format("%.2f", totalRevenue / todaysBookings.size()));
    }

    private void showAllBookings() {
        System.out.println("\n=== ALL BOOKINGS ===");
        List<Booking> bookings = salon.getBookings();
        if (bookings.isEmpty()) {
            System.out.println("No bookings found.");
            return;
        }

        bookings.stream()
            .sorted((b1, b2) -> b1.getBookingTime().compareTo(b2.getBookingTime()))
            .forEach(booking -> {
                System.out.println("- " + booking.getBookingTime() + " | " + booking.getCustomer().getName()
                        + " | " + booking.getService().getName() + " | Stylist: " + booking.getStylist().getName()
                        + " | Rs" + String.format("%.2f", booking.getBaseAmount()));
            });
    }

    private void searchBookings() {
        System.out.println("\n=== SEARCH BOOKINGS ===");
        System.out.println("Search by: 1) Customer Name  2) Date (YYYY-MM-DD)  3) Service Name");
        System.out.print("Enter choice: ");
        int ch = scanner.nextInt();
        scanner.nextLine();
        List<Booking> list = salon.getBookings();
        List<Booking> result = new java.util.ArrayList<>();
        switch (ch) {
            case 1:
                System.out.print("Enter customer name (partial ok): ");
                String name = scanner.nextLine().trim().toLowerCase();
                result = list.stream().filter(b -> b.getCustomer().getName().toLowerCase().contains(name))
                        .collect(java.util.stream.Collectors.toList());
                break;
            case 2:
                System.out.print("Enter date (YYYY-MM-DD): ");
                String date = scanner.nextLine().trim();
                result = list.stream().filter(b -> b.getBookingTime().toLocalDate().toString().equals(date))
                        .collect(java.util.stream.Collectors.toList());
                break;
            case 3:
                System.out.print("Enter service name (partial ok): ");
                String svc = scanner.nextLine().trim().toLowerCase();
                result = list.stream().filter(b -> b.getService().getName().toLowerCase().contains(svc))
                        .collect(java.util.stream.Collectors.toList());
                break;
            default:
                System.out.println("Invalid choice.");
                return;
        }
        if (result.isEmpty()) {
            System.out.println("No bookings match your criteria.");
        } else {
            result.stream().sorted((b1, b2) -> b1.getBookingTime().compareTo(b2.getBookingTime()))
                    .forEach(b -> System.out.println("- " + b.getBookingTime() + " | " + b.getCustomer().getName()
                            + " | " + b.getService().getName() + " | Stylist: " + b.getStylist().getName()));
        }
    }

    private void cancelBooking() {
        System.out.println("\n=== CANCEL BOOKING ===");
        List<Booking> list = salon.getBookings();
        if (list.isEmpty()) { System.out.println("No bookings to cancel."); return; }
        for (int i = 0; i < list.size(); i++) {
            Booking b = list.get(i);
            System.out.println((i + 1) + ") " + b.getBookingTime() + " | " + b.getCustomer().getName()
                    + " | " + b.getService().getName());
        }
        System.out.print("Select booking to cancel (number): ");
        int idx = scanner.nextInt() - 1; scanner.nextLine();
        if (idx < 0 || idx >= list.size()) { System.out.println("Invalid selection."); return; }
        Booking toCancel = list.get(idx);
        // Release capacity
        salon.releaseOnlineSlot();
        // Remove from salon list
        salon.getBookings().remove(toCancel);
        // Remove from customer history
        toCancel.getCustomer().viewBookingHistory().remove(toCancel);
        System.out.println("Booking cancelled.");
    }

    private void rescheduleBooking() {
        System.out.println("\n=== RESCHEDULE BOOKING ===");
        List<Booking> list = salon.getBookings();
        if (list.isEmpty()) { System.out.println("No bookings to reschedule."); return; }
        for (int i = 0; i < list.size(); i++) {
            Booking b = list.get(i);
            System.out.println((i + 1) + ") " + b.getBookingTime() + " | " + b.getCustomer().getName()
                    + " | " + b.getService().getName());
        }
        System.out.print("Select booking (number): ");
        int idx = scanner.nextInt() - 1; scanner.nextLine();
        if (idx < 0 || idx >= list.size()) { System.out.println("Invalid selection."); return; }
        Booking b = list.get(idx);
        System.out.print("Enter new date (YYYY-MM-DD): ");
        String d = scanner.nextLine().trim();
        System.out.print("Enter new time (HH:MM): ");
        String t = scanner.nextLine().trim();
        try {
            java.time.LocalDateTime newTime = java.time.LocalDateTime.parse(d + "T" + t);
            // Update booking time in both lists
            b.setBaseAmount(b.getBaseAmount()); // no-op to touch object
            // Replace by creating a new booking would be heavy; update via reflection avoided
            // So we recreate booking and swap references in both collections
            Booking updated = new Booking(b.getCustomer(), b.getSalon(), b.getService(), b.getStylist(), newTime);
            // Replace in customer history
            java.util.List<com.velvethour.model.booking.Booking> hist = b.getCustomer().viewBookingHistory();
            int ci = hist.indexOf(b);
            if (ci >= 0) hist.set(ci, updated);
            // Replace in salon list
            int si = list.indexOf(b);
            if (si >= 0) list.set(si, updated);
            System.out.println("Booking rescheduled.");
        } catch (Exception e) {
            System.out.println("Invalid date/time.");
        }
    }

    private void showBookingStatistics() {
        System.out.println("\n=== BOOKING STATISTICS ===");
        List<Booking> list = salon.getBookings();
        long today = list.stream().filter(b -> b.getBookingTime().toLocalDate().equals(java.time.LocalDate.now())).count();
        double revenue = list.stream().mapToDouble(Booking::getBaseAmount).sum();
        System.out.println("Total bookings: " + list.size());
        System.out.println("Today's bookings: " + today);
        System.out.println("Total revenue (base): Rs" + String.format("%.2f", revenue));
    }

    private void showDetailedAnalytics() {
        System.out.println("Detailed analytics functionality would be implemented here.");
    }

    private void addNewStylist() {
        System.out.println("\n=== ADD NEW STYLIST ===");
        
        System.out.print("Enter stylist name: ");
        String name = scanner.nextLine();
        
        System.out.print("Enter specialization: ");
        String specialization = scanner.nextLine();
        
        System.out.print("Enter contact number: ");
        String contactNumber = scanner.nextLine();
        
        if (name.trim().isEmpty() || specialization.trim().isEmpty()) {
            System.out.println("[X] Name and specialization are required.");
            return;
        }
        
        // Create new stylist
        Stylist newStylist = new Stylist(name, specialization, salon.getSalonId());
        newStylist.setContactNumber(contactNumber);
        
        // Add to salon
        salon.addStylist(newStylist);
        
        System.out.println("\n[CHECK] Stylist added successfully!");
        System.out.println("[CLIPBOARD] Stylist Details:");
        System.out.println("    Name: " + newStylist.getName());
        System.out.println("    Specialization: " + newStylist.getSpecialization());
        System.out.println("    Contact: " + newStylist.getContactNumber());
        System.out.println("    ID: " + newStylist.getStylistId());
        
        System.out.println("\n[PARTY] " + name + " is now part of your team!");
    }

    private void editStylistDetails() {
        System.out.println("Edit stylist details functionality would be implemented here.");
    }

    private void removeStylist() {
        System.out.println("Remove stylist functionality would be implemented here.");
    }

    private void viewStylistSchedule() {
        System.out.println("View stylist schedule functionality would be implemented here.");
    }

    private void showStylistPerformance() {
        System.out.println("Stylist performance functionality would be implemented here.");
    }

    private void addNewService() {
        System.out.println("\n=== ADD NEW SERVICE ===");
        
        System.out.print("Enter service name: ");
        String name = scanner.nextLine();
        
        System.out.print("Enter service description: ");
        String description = scanner.nextLine();
        
        System.out.print("Enter service cost (Rs): ");
        double cost = scanner.nextDouble();
        scanner.nextLine();
        
        System.out.print("Enter duration in minutes: ");
        int duration = scanner.nextInt();
        scanner.nextLine();
        
        if (name.trim().isEmpty() || description.trim().isEmpty() || cost <= 0 || duration <= 0) {
            System.out.println("[X] All fields are required and must be positive values.");
            return;
        }
        
        // Create new service
        Service newService = new Service(name, description, cost, duration);
        newService.setSalon(salon);
        
        // Add to salon
        salon.addService(newService);
        
        System.out.println("\n[CHECK] Service added successfully!");
        System.out.println("[CLIPBOARD] Service Details:");
        System.out.println("    Name: " + newService.getName());
        System.out.println("   [NOTE] Description: " + newService.getDescription());
        System.out.println("   [MONEY] Cost: Rs" + String.format("%.2f", newService.getCost()));
        System.out.println("     Duration: " + newService.getDuration() + " minutes");
        System.out.println("    ID: " + newService.getServiceId());
        
        System.out.println("\n[PARTY] " + name + " is now available for booking!");
    }

    private void editService() {
        System.out.println("Edit service functionality would be implemented here.");
    }

    private void removeService() {
        System.out.println("Remove service functionality would be implemented here.");
    }

    private void showServicePopularity() {
        System.out.println("Service popularity functionality would be implemented here.");
    }

    private void showPricingAnalysis() {
        System.out.println("Pricing analysis functionality would be implemented here.");
    }

    private void addNewProduct() {
        System.out.println("Add new product functionality would be implemented here.");
    }

    private void editProduct() {
        System.out.println("Edit product functionality would be implemented here.");
    }

    private void removeProduct() {
        System.out.println("Remove product functionality would be implemented here.");
    }

    private void updateStock() {
        System.out.println("Update stock functionality would be implemented here.");
    }

    private void showProductSalesReport() {
        System.out.println("Product sales report functionality would be implemented here.");
    }

    private void showLowStockAlert() {
        System.out.println("Low stock alert functionality would be implemented here.");
    }

    private void notifyNextCustomer() {
        System.out.println("\n=== NOTIFY NEXT CUSTOMER ===");
        
        com.velvethour.model.engagement.WaitlistEntry nextEntry = salon.getWaitlist().getNextCustomer();
        
        if (nextEntry == null) {
            System.out.println("[CLIPBOARD] No customers in waitlist.");
            return;
        }
        
        System.out.println("[PHONE] Notifying next customer in waitlist:");
        System.out.println("   Customer: " + nextEntry.getCustomer().getName());
        System.out.println("   Contact: " + nextEntry.getCustomer().getContactNumber());
        System.out.println("   Service: " + nextEntry.getRequestedService().getName());
        System.out.println("   Preferred Time: " + nextEntry.getRequestedTime());
        System.out.println("   Position: " + nextEntry.getPosition());
        
        System.out.print("\nProceed with notification (y/n): ");
        String confirm = scanner.nextLine();
        
        if (confirm.equalsIgnoreCase("y")) {
            nextEntry.markAsNotified();
            System.out.println("[CHECK] Customer notified successfully!");
            System.out.println("[PHONE] Notification sent to: " + nextEntry.getCustomer().getContactNumber());
            System.out.println("[CLOCK] Customer has 15 minutes to confirm their appointment.");
        } else {
            System.out.println("[X] Notification cancelled.");
        }
    }

    private void removeFromWaitlist() {
        System.out.println("Remove from waitlist functionality would be implemented here.");
    }

    private void viewAllWaitlistEntries() {
        System.out.println("\n=== WAITLIST ENTRIES ===");
        
        List<com.velvethour.model.engagement.WaitlistEntry> entries = salon.getWaitlist().getEntries();
        
        if (entries.isEmpty()) {
            System.out.println("[CLIPBOARD] No customers in waitlist.");
            return;
        }
        
        System.out.println("[CLIPBOARD] Current Waitlist (" + entries.size() + " entries):");
        System.out.println("=".repeat(80));
        
        for (int i = 0; i < entries.size(); i++) {
            com.velvethour.model.engagement.WaitlistEntry entry = entries.get(i);
            System.out.println((i + 1) + ". Customer: " + entry.getCustomer().getName());
            System.out.println("   Contact: " + entry.getCustomer().getContactNumber());
            System.out.println("   Service: " + entry.getRequestedService().getName());
            System.out.println("   Preferred Time: " + entry.getRequestedTime());
            System.out.println("   Position: " + entry.getPosition());
            System.out.println("   Estimated Wait: " + entry.getEstimatedWaitTime() + " minutes");
            System.out.println("   [CHART] Status: " + entry.getStatus());
            System.out.println("   Added: " + entry.getAddedAt());
            System.out.println();
        }
        
        // Show waitlist statistics (use summary string to avoid accessing package-private class)
        System.out.println("[CHART] Waitlist Statistics:");
        System.out.println(salon.getWaitlist().getWaitlistStatsSummary());
    }

    private void clearExpiredEntries() {
        System.out.println("Clear expired entries functionality would be implemented here.");
    }

    private void waitlistSettings() {
        System.out.println("Waitlist settings functionality would be implemented here.");
    }

    private void viewAllReviews() {
        System.out.println("\n=== ALL REVIEWS ===");
        
        List<Review> reviews = salon.getReviews();
        
        if (reviews.isEmpty()) {
            System.out.println("[STAR] No reviews available yet.");
            return;
        }
        
        System.out.println("[STAR] Salon Reviews (" + reviews.size() + " total):");
        System.out.println("=".repeat(80));
        
        // Sort reviews by date (newest first)
        reviews.sort((r1, r2) -> r2.getDatePosted().compareTo(r1.getDatePosted()));
        
        for (int i = 0; i < reviews.size(); i++) {
            Review review = reviews.get(i);
            System.out.println((i + 1) + ". " + review.getCustomer().getName());
            System.out.println("   [STAR] Overall Rating: " + review.getOverallRating() + "/5");
            System.out.println("   Service: " + review.getService().getName());
            if (review.getStylist() != null) {
                System.out.println("   Stylist: " + review.getStylist().getName());
            }
            System.out.println("   Date: " + review.getDatePosted().toLocalDate());
            System.out.println("   Comment: " + review.getComment());
            
            // Show detailed ratings if available
            if (review.getServiceRating() > 0) {
                System.out.println("   [CHART] Detailed Ratings:");
                System.out.println("      Service Quality: " + review.getServiceRating() + "/5");
                System.out.println("      Cleanliness: " + review.getCleanlinessRating() + "/5");
                System.out.println("      Staff: " + review.getStaffRating() + "/5");
                System.out.println("      Atmosphere: " + review.getAtmosphereRating() + "/5");
                System.out.println("      Value: " + review.getValueRating() + "/5");
            }
            
            // Show tags if available
            if (!review.getTags().isEmpty()) {
                System.out.println("   [TAG] Tags: " + String.join(", ", review.getTags()));
            }
            
            // Show salon response if available
            if (review.getResponse() != null) {
                System.out.println("   Salon Response: " + review.getResponse());
                System.out.println("   Response Date: " + review.getResponseDate());
            }
            
            System.out.println("   Helpful Votes: " + review.getHelpfulVotes());
            System.out.println("   [CHECK] Verified: " + (review.isVerified() ? "Yes" : "No"));
            if (review.isFeatured()) {
                System.out.println("   [STAR] Featured Review");
            }
            System.out.println();
        }
        
        // Show review summary
        double averageRating = salon.getAverageRating();
        System.out.println("[CHART] Review Summary:");
        System.out.println("   [STAR] Average Rating: " + String.format("%.1f", averageRating) + "/5");
        System.out.println("   [TREND] Total Reviews: " + reviews.size());
        
        // Rating distribution
        Map<Integer, Long> ratingDistribution = reviews.stream()
            .collect(java.util.stream.Collectors.groupingBy(
                Review::getOverallRating,
                java.util.stream.Collectors.counting()
            ));
        
        System.out.println("   [CHART] Rating Distribution:");
        for (int i = 5; i >= 1; i--) {
            long count = ratingDistribution.getOrDefault(i, 0L);
            double percentage = (count * 100.0) / reviews.size();
            System.out.println("      " + i + " stars: " + count + " (" + 
                             String.format("%.1f", percentage) + "%)");
        }
    }

    private void respondToReview() {
        System.out.println("\n=== RESPOND TO REVIEW ===");
        
        List<Review> reviews = salon.getReviews();
        if (reviews.isEmpty()) {
            System.out.println("[STAR] No reviews available to respond to.");
            return;
        }
        
        // Show reviews without responses
        List<Review> reviewsWithoutResponse = reviews.stream()
            .filter(review -> review.getResponse() == null)
            .collect(java.util.stream.Collectors.toList());
        
        if (reviewsWithoutResponse.isEmpty()) {
            System.out.println("[CHECK] All reviews have been responded to!");
            return;
        }
        
        System.out.println("[NOTE] Reviews awaiting response:");
        for (int i = 0; i < reviewsWithoutResponse.size(); i++) {
            Review review = reviewsWithoutResponse.get(i);
            System.out.println((i + 1) + ". " + review.getCustomer().getName() + 
                             " - " + review.getOverallRating() + "/5 stars");
            System.out.println("   " + review.getComment());
            System.out.println("   " + review.getDatePosted().toLocalDate());
            System.out.println();
        }
        
        System.out.print("Select review to respond to (number): ");
        int choice = scanner.nextInt() - 1;
        scanner.nextLine();
        
        if (choice < 0 || choice >= reviewsWithoutResponse.size()) {
            System.out.println("[X] Invalid selection.");
            return;
        }
        
        Review selectedReview = reviewsWithoutResponse.get(choice);
        
        System.out.println("\n[NOTE] Selected Review:");
        System.out.println("Customer: " + selectedReview.getCustomer().getName());
        System.out.println("[STAR] Rating: " + selectedReview.getOverallRating() + "/5");
        System.out.println("Comment: " + selectedReview.getComment());
        System.out.println("Date: " + selectedReview.getDatePosted().toLocalDate());
        
        System.out.println("\nWrite your response:");
        String response = scanner.nextLine();
        
        if (response.trim().isEmpty()) {
            System.out.println("[X] Response cannot be empty.");
            return;
        }
        
        // Add response to review
        selectedReview.addSalonResponse(response);
        
        System.out.println("\n[CHECK] Response added successfully!");
        System.out.println("[NOTE] Your Response: " + response);
        System.out.println("Response Date: " + selectedReview.getResponseDate());
        
        System.out.println("\nThank you for responding to customer feedback!");
    }

    private void manageFeaturedReviews() {
        System.out.println("Manage featured reviews functionality would be implemented here.");
    }

    private void showReviewAnalytics() {
        System.out.println("Review analytics functionality would be implemented here.");
    }

    private void reviewModeration() {
        System.out.println("Review moderation functionality would be implemented here.");
    }

    private void createSalonDiscount() {
        System.out.println("Create salon discount functionality would be implemented here.");
    }

    private void createComboDiscount() {
        System.out.println("Create combo discount functionality would be implemented here.");
    }

    private void viewActiveDiscounts() {
        System.out.println("View active discounts functionality would be implemented here.");
    }

    private void editDiscount() {
        System.out.println("Edit discount functionality would be implemented here.");
    }

    private void deactivateDiscount() {
        System.out.println("Deactivate discount functionality would be implemented here.");
    }

    private void showDiscountPerformance() {
        System.out.println("Discount performance functionality would be implemented here.");
    }

    private void showDailyRevenue() {
        System.out.println("Daily revenue functionality would be implemented here.");
    }

    private void showWeeklyRevenue() {
        System.out.println("Weekly revenue functionality would be implemented here.");
    }

    private void showMonthlyRevenue() {
        System.out.println("Monthly revenue functionality would be implemented here.");
    }

    private void showServiceRevenueBreakdown() {
        System.out.println("Service revenue breakdown functionality would be implemented here.");
    }

    private void showCustomerSpendingAnalysis() {
        System.out.println("Customer spending analysis functionality would be implemented here.");
    }

    private void showDiscountImpactReport() {
        System.out.println("Discount impact report functionality would be implemented here.");
    }

    private void viewAllCustomers() {
        System.out.println("View all customers functionality would be implemented here.");
    }

    private void searchCustomer() {
        System.out.println("Search customer functionality would be implemented here.");
    }

    private void viewCustomerDetails() {
        System.out.println("View customer details functionality would be implemented here.");
    }

    private void viewCustomerBookingHistory() {
        System.out.println("View customer booking history functionality would be implemented here.");
    }

    private void showVIPCustomers() {
        System.out.println("VIP customers functionality would be implemented here.");
    }

    private void editSalonInformation() {
        System.out.println("Edit salon information functionality would be implemented here.");
    }

    private void setOperatingHours() {
        System.out.println("Set operating hours functionality would be implemented here.");
    }

    private void setCapacitySettings() {
        System.out.println("Set capacity settings functionality would be implemented here.");
    }

    private void setOnlineBookingSettings() {
        System.out.println("Set online booking settings functionality would be implemented here.");
    }

    private void setNotificationSettings() {
        System.out.println("Set notification settings functionality would be implemented here.");
    }

    private void setPaymentSettings() {
        System.out.println("Set payment settings functionality would be implemented here.");
    }

    private void setPrivacySettings() {
        System.out.println("Set privacy settings functionality would be implemented here.");
    }
}

