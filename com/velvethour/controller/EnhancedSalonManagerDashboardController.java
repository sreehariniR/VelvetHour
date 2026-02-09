package com.velvethour.controller;

import com.velvethour.model.booking.Booking;
import com.velvethour.model.salon.Salon;
import com.velvethour.model.salon.Service;
import com.velvethour.model.salon.Stylist;
import com.velvethour.model.user.SalonManager;
import com.velvethour.service.EnhancedBookingService;
import com.velvethour.service.PaymentService;
import com.velvethour.service.SalonAnalyticsService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

/**
 * Enhanced salon manager dashboard controller with CSV persistence.
 */
public class EnhancedSalonManagerDashboardController {
    
    private SalonManager manager;
    private Scanner scanner;
    private SalonAnalyticsService analyticsService;
    private EnhancedBookingService bookingService;
    private PaymentService paymentService;
    
    public EnhancedSalonManagerDashboardController(SalonManager manager, Scanner scanner,
                                                  SalonAnalyticsService analyticsService,
                                                  EnhancedBookingService bookingService,
                                                  PaymentService paymentService) {
        this.manager = manager;
        this.scanner = scanner;
        this.analyticsService = analyticsService;
        this.bookingService = bookingService;
        this.paymentService = paymentService;
    }
    
    /**
     * Shows the main salon manager dashboard menu
     * @return true if user wants to logout, false otherwise
     */
    public boolean showDashboard() {
        while (true) {
            displayMainMenu();
            System.out.print("Enter your choice: ");
            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline
            
            switch (choice) {
                case 0:
                    return true; // Logout
                case 1:
                    viewSalonAnalytics();
                    break;
                case 2:
                    manageBookings();
                    break;
                case 3:
                    manageStaff();
                    break;
                case 4:
                    manageServicesAndProducts();
                    break;
                case 5:
                    viewRevenueReports();
                    break;
                case 6:
                    manageReviews();
                    break;
                case 7:
                    viewPerformanceMetrics();
                    break;
                case 8:
                    manageDiscounts();
                    break;
                case 9:
                    viewReports();
                    break;
                case 10:
                    return false; // Back to main menu
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }
    
    /**
     * Displays the main salon manager menu
     */
    private void displayMainMenu() {
        System.out.println("\n" + "=".repeat(60));
    System.out.println("SALON MANAGER DASHBOARD - " + manager.getName());
        System.out.println("=".repeat(60));
        
        Salon salon = manager.getSalon();
        if (salon == null) {
            System.out.println("Your account is not linked to a salon.");
            System.out.println("1. Link to existing salon");
            System.out.println("2. Create a new salon and link");
            System.out.println("3. Continue (limited view)");
            System.out.print("Enter your choice: ");
            int opt = -1;
            try { opt = Integer.parseInt(scanner.nextLine().trim()); } catch (Exception ignored) {}
            if (opt == 1) {
                java.util.List<com.velvethour.model.salon.Salon> salons = com.velvethour.repository.SalonRepository.getInstance().findAll();
                if (salons.isEmpty()) {
                    System.out.println("No salons available to link.");
                } else {
                    System.out.println("Available salons:");
                    for (int i = 0; i < salons.size(); i++) {
                        com.velvethour.model.salon.Salon s = salons.get(i);
                        System.out.println((i + 1) + ") " + s.getName() + " - " + s.getAddress());
                    }
                    System.out.print("Select salon number to link (or 0 to cancel): ");
                    int sel = -1; try { sel = Integer.parseInt(scanner.nextLine().trim()); } catch (Exception ignored) {}
                    if (sel > 0 && sel <= salons.size()) {
                        com.velvethour.model.salon.Salon chosen = salons.get(sel - 1);
                        manager.setSalonManaged(chosen);
                        com.velvethour.repository.UserRepository.getInstance().save(manager);
                        // Persist updated mapping
                        com.velvethour.data.DataPersistenceService.getInstance().saveUsers(com.velvethour.repository.UserRepository.getInstance().findAll());
                        com.velvethour.data.DataPersistenceService.getInstance().saveSalons(com.velvethour.repository.SalonRepository.getInstance().findAll());
                        salon = chosen;
                        System.out.println("Linked to salon: " + chosen.getName());
                    } else {
                        System.out.println("Linking cancelled.");
                    }
                }
            } else if (opt == 2) {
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
                newSalon.setSalonId(java.util.UUID.randomUUID().toString());
                com.velvethour.repository.SalonRepository.getInstance().save(newSalon);
                manager.setSalonManaged(newSalon);
                com.velvethour.repository.UserRepository.getInstance().save(manager);
                com.velvethour.data.DataPersistenceService.getInstance().saveUsers(com.velvethour.repository.UserRepository.getInstance().findAll());
                com.velvethour.data.DataPersistenceService.getInstance().saveSalons(com.velvethour.repository.SalonRepository.getInstance().findAll());
                salon = newSalon;
                System.out.println("Created and linked salon: " + newSalon.getName());
            } else {
                System.out.println("Continuing without a linked salon (some features hidden).");
            }
        }

        if (salon != null) {
            System.out.println("Salon: " + salon.getName());
            System.out.println("Address: " + salon.getAddress());
            System.out.println("Rating: " + String.format("%.1f/5.0", salon.getAverageRating()));
            System.out.println("Available Online Slots: " + salon.getAvailableOnlineSlots());
        }
        
        System.out.println("\nMANAGEMENT OPTIONS:");
        System.out.println("0.  Logout");
        System.out.println("1. View Salon Analytics");
        System.out.println("2. Manage Bookings");
        System.out.println("3. Manage Staff");
        System.out.println("4. Manage Services & Products");
        System.out.println("5. View Revenue Reports");
        System.out.println("6. Manage Reviews");
        System.out.println("7. View Performance Metrics");
        System.out.println("8. Manage Discounts");
        System.out.println("9. View Reports");
        System.out.println("10. Back to Main Menu");
    }
    
    /**
     * Views salon analytics
     */
    private void viewSalonAnalytics() {
        System.out.println("\nSALON ANALYTICS");
        System.out.println("=".repeat(40));
        
        Salon salon = manager.getSalon();
        
        System.out.println("Salon Overview:");
        System.out.println("Name: " + salon.getName());
        System.out.println("Total Capacity: " + salon.getTotalCapacity());
        System.out.println("Online Booking Capacity: " + salon.getOnlineBookingCapacity());
        System.out.println("Current Online Bookings: " + salon.getCurrentOnlineBookings());
        System.out.println("Average Rating: " + String.format("%.1f/5.0", salon.getAverageRating()));
        
        // Booking statistics
        List<Booking> salonBookings = bookingService.getSalonBookings(salon.getSalonId());
        System.out.println("\nBooking Statistics:");
        System.out.println("Total Bookings: " + salonBookings.size());
        
        if (!salonBookings.isEmpty()) {
            double totalRevenue = salonBookings.stream()
                .mapToDouble(Booking::getBaseAmount)
                .sum();
            System.out.println("Total Revenue: " + String.format("%.2f", totalRevenue));
            System.out.println("Average Booking Value: " + String.format("%.2f", totalRevenue / salonBookings.size()));
        }
        
        // Recent bookings
        System.out.println("\nRecent Bookings:");
        salonBookings.stream()
            .sorted((b1, b2) -> b2.getBookingTime().compareTo(b1.getBookingTime()))
            .limit(5)
            .forEach(booking -> {
                System.out.printf(" %s - %s (%s) - %.2f\n",
                    booking.getCustomer().getName(),
                    booking.getService().getName(),
                    booking.getBookingTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                    booking.getBaseAmount());
            });
    }
    
    /**
     * Manages salon bookings
     */
    private void manageBookings() {
        System.out.println("\n MANAGE BOOKINGS");
        System.out.println("=".repeat(40));
        
        Salon salon = manager.getSalon();
        List<Booking> salonBookings = bookingService.getSalonBookings(salon.getSalonId());
        
        if (salonBookings.isEmpty()) {
            System.out.println("No bookings found.");
            return;
        }
        
        System.out.println("All Bookings:");
        for (int i = 0; i < salonBookings.size(); i++) {
            Booking booking = salonBookings.get(i);
            System.out.printf("%d. %s - %s (%s) - %.2f\n",
                i + 1,
                booking.getCustomer().getName(),
                booking.getService().getName(),
                booking.getBookingTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                booking.getBaseAmount());
        }
        
        System.out.println("\nOptions:");
        System.out.println("1. View booking details");
        System.out.println("2. Cancel booking");
        System.out.println("3. Back to main menu");
        
        System.out.print("Enter choice: ");
        int choice = scanner.nextInt();
        scanner.nextLine();
        
        switch (choice) {
            case 1:
                viewBookingDetails(salonBookings);
                break;
            case 2:
                cancelBooking(salonBookings);
                break;
        }
    }
    
    /**
     * Views detailed booking information
     */
    private void viewBookingDetails(List<Booking> bookings) {
        System.out.print("Enter booking number: ");
        int bookingNum = scanner.nextInt() - 1;
        scanner.nextLine();
        
        if (bookingNum >= 0 && bookingNum < bookings.size()) {
            Booking booking = bookings.get(bookingNum);
            System.out.println("\nBOOKING DETAILS");
            System.out.println("=".repeat(40));
            System.out.println("Booking ID: " + booking.getBookingId());
            System.out.println("Customer: " + booking.getCustomer().getName());
            System.out.println("Email: " + booking.getCustomer().getEmail());
            System.out.println("Contact: " + booking.getCustomer().getContactNumber());
            System.out.println("Service: " + booking.getService().getName());
            System.out.println("Stylist: " + booking.getStylist().getName());
            System.out.println("Date & Time: " + booking.getBookingTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
            System.out.println("Amount: " + String.format("%.2f", booking.getBaseAmount()));
        } else {
            System.out.println("Invalid booking number.");
        }
    }
    
    /**
     * Cancels a booking
     */
    private void cancelBooking(List<Booking> bookings) {
        System.out.print("Enter booking number to cancel: ");
        int bookingNum = scanner.nextInt() - 1;
        scanner.nextLine();
        
        if (bookingNum >= 0 && bookingNum < bookings.size()) {
            Booking booking = bookings.get(bookingNum);
            
            System.out.print("Are you sure you want to cancel this booking? (y/n): ");
            String confirm = scanner.nextLine();
            
            if (confirm.equalsIgnoreCase("y")) {
                if (bookingService.cancelBooking(booking.getBookingId(), booking.getCustomer())) {
                    System.out.println("Booking cancelled successfully!");
                } else {
                    System.out.println("Failed to cancel booking.");
                }
            }
        } else {
            System.out.println("Invalid booking number.");
        }
    }
    
    /**
     * Manages salon staff
     */
    private void manageStaff() {
        System.out.println("\nMANAGE STAFF");
        System.out.println("=".repeat(40));
        
        Salon salon = manager.getSalon();
        List<Stylist> stylists = salon.getStylists();
        
        System.out.println("Current Staff:");
        for (int i = 0; i < stylists.size(); i++) {
            Stylist stylist = stylists.get(i);
            System.out.printf("%d. %s - %s (Experience: %d years)\n",
                i + 1,
                stylist.getName(),
                stylist.getSpecialization(),
                stylist.getExperienceYears());
        }
        
        System.out.println("\nOptions:");
        System.out.println("1. Add new stylist");
        System.out.println("2. View stylist details");
        System.out.println("3. Back to main menu");
        
        System.out.print("Enter choice: ");
        int choice = scanner.nextInt();
        scanner.nextLine();
        
        switch (choice) {
            case 1:
                addNewStylist();
                break;
            case 2:
                viewStylistDetails(stylists);
                break;
        }
    }
    
    /**
     * Adds a new stylist
     */
    private void addNewStylist() {
        System.out.println("\nADD NEW STYLIST");
        System.out.println("=".repeat(40));
        
        System.out.print("Enter stylist name: ");
        String name = scanner.nextLine();
        
        System.out.print("Enter specialization: ");
        String specialization = scanner.nextLine();
        
        System.out.print("Enter experience years: ");
        int experience = scanner.nextInt();
        scanner.nextLine();
        
        System.out.print("Enter hourly rate: ");
        double hourlyRate = scanner.nextDouble();
        scanner.nextLine();
        
        Stylist newStylist = new Stylist(name, specialization, experience, hourlyRate, manager.getSalon().getSalonId());
        manager.getSalon().addStylist(newStylist);
        
        System.out.println("Stylist added successfully!");
    }
    
    /**
     * Views stylist details
     */
    private void viewStylistDetails(List<Stylist> stylists) {
        System.out.print("Enter stylist number: ");
        int stylistNum = scanner.nextInt() - 1;
        scanner.nextLine();
        
        if (stylistNum >= 0 && stylistNum < stylists.size()) {
            Stylist stylist = stylists.get(stylistNum);
            System.out.println("\n STYLIST DETAILS");
            System.out.println("=".repeat(40));
            System.out.println("Name: " + stylist.getName());
            System.out.println("Specialization: " + stylist.getSpecialization());
            System.out.println("Experience: " + stylist.getExperienceYears() + " years");
            System.out.println("Hourly Rate: " + String.format("%.2f", stylist.getHourlyRate()));
            System.out.println("Stylist ID: " + stylist.getStylistId());
        } else {
            System.out.println("Invalid stylist number.");
        }
    }
    
    /**
     * Manages services and products
     */
    private void manageServicesAndProducts() {
        System.out.println("\n MANAGE SERVICES & PRODUCTS");
        System.out.println("=".repeat(40));
        
        Salon salon = manager.getSalon();
        
        System.out.println("Current Services:");
        for (int i = 0; i < salon.getServices().size(); i++) {
            Service service = salon.getServices().get(i);
            System.out.printf("%d. %s - %.2f (%d minutes)\n",
                i + 1,
                service.getName(),
                service.getCost(),
                service.getDuration());
        }
        
        System.out.println("\nCurrent Products:");
        for (int i = 0; i < salon.getProducts().size(); i++) {
            com.velvethour.model.salon.Product product = salon.getProducts().get(i);
            System.out.printf("%d. %s - %.2f\n",
                i + 1,
                product.getName(),
                product.getPrice());
        }
        
        System.out.println("\nOptions:");
        System.out.println("1. Add new service");
        System.out.println("2. Add new product");
        System.out.println("3. Update service price");
        System.out.println("4. Back to main menu");
        
        System.out.print("Enter choice: ");
        int choice = scanner.nextInt();
        scanner.nextLine();
        
        switch (choice) {
            case 1:
                addNewService();
                break;
            case 2:
                addNewProduct();
                break;
            case 3:
                updateServicePrice();
                break;
        }
    }
    
    /**
     * Adds a new service
     */
    private void addNewService() {
        System.out.println("\n ADD NEW SERVICE");
        System.out.println("=".repeat(40));
        
        System.out.print("Enter service name: ");
        String name = scanner.nextLine();
        
        System.out.print("Enter service cost: ");
        double cost = scanner.nextDouble();
        scanner.nextLine();
        
        System.out.print("Enter duration (minutes): ");
        int duration = scanner.nextInt();
        scanner.nextLine();
        
        System.out.print("Enter description: ");
        String description = scanner.nextLine();
        
        Service newService = new Service(name, cost, duration, description);
        manager.getSalon().addService(newService);
        
        System.out.println("Service added successfully!");
    }
    
    /**
     * Adds a new product
     */
    private void addNewProduct() {
        System.out.println("\n ADD NEW PRODUCT");
        System.out.println("=".repeat(40));
        
        System.out.print("Enter product name: ");
        String name = scanner.nextLine();
        
        System.out.print("Enter product price: ");
        double price = scanner.nextDouble();
        scanner.nextLine();
        
        System.out.print("Enter product description: ");
        String description = scanner.nextLine();
        
        com.velvethour.model.salon.Product newProduct = new com.velvethour.model.salon.Product(name, price, description);
        manager.getSalon().getProducts().add(newProduct);
        
        System.out.println("Product added successfully!");
    }
    
    /**
     * Updates service price
     */
    private void updateServicePrice() {
        System.out.println("\nUPDATE SERVICE PRICE");
        System.out.println("=".repeat(40));
        
        Salon salon = manager.getSalon();
        List<Service> services = salon.getServices();
        
        System.out.println("Select service to update:");
        for (int i = 0; i < services.size(); i++) {
            Service service = services.get(i);
            System.out.printf("%d. %s - %.2f\n", i + 1, service.getName(), service.getCost());
        }
        
        System.out.print("Enter service number: ");
        int serviceNum = scanner.nextInt() - 1;
        scanner.nextLine();
        
        if (serviceNum >= 0 && serviceNum < services.size()) {
            Service service = services.get(serviceNum);
            System.out.print("Enter new price: ");
            double newPrice = scanner.nextDouble();
            scanner.nextLine();
            
            service.setCost(newPrice);
            System.out.println("Service price updated successfully!");
        } else {
            System.out.println("Invalid service number.");
        }
    }
    
    /**
     * Views revenue reports
     */
    private void viewRevenueReports() {
        System.out.println("\nREVENUE REPORTS");
        System.out.println("=".repeat(40));
        
        Salon salon = manager.getSalon();
        List<Booking> salonBookings = bookingService.getSalonBookings(salon.getSalonId());
        
        if (salonBookings.isEmpty()) {
            System.out.println("No bookings found for revenue calculation.");
            return;
        }
        
        double totalRevenue = salonBookings.stream()
            .mapToDouble(Booking::getBaseAmount)
            .sum();
        
        double averageBookingValue = totalRevenue / salonBookings.size();
        
        System.out.println("Revenue Summary:");
        System.out.println("Total Revenue: " + String.format("%.2f", totalRevenue));
        System.out.println("Total Bookings: " + salonBookings.size());
        System.out.println("Average Booking Value: " + String.format("%.2f", averageBookingValue));
        
        // Monthly revenue (simplified)
        System.out.println("\nRecent Revenue (Last 5 Bookings):");
        salonBookings.stream()
            .sorted((b1, b2) -> b2.getBookingTime().compareTo(b1.getBookingTime()))
            .limit(5)
            .forEach(booking -> {
                System.out.printf(" %s - %.2f (%s)\n",
                    booking.getCustomer().getName(),
                    booking.getBaseAmount(),
                    booking.getBookingTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            });
    }
    
    /**
     * Manages reviews
     */
    private void manageReviews() {
        System.out.println("\nMANAGE REVIEWS");
        System.out.println("=".repeat(40));
        
        Salon salon = manager.getSalon();
        List<com.velvethour.model.engagement.Review> reviews = salon.getReviews();
        
        if (reviews.isEmpty()) {
            System.out.println("No reviews found.");
            return;
        }
        
        System.out.println("Recent Reviews:");
        for (int i = 0; i < Math.min(5, reviews.size()); i++) {
            com.velvethour.model.engagement.Review review = reviews.get(i);
            System.out.printf("%d. %s - %d/5 stars\n",
                i + 1,
                review.getCustomerName(),
                review.getOverallRating());
            System.out.println("   Comment: " + review.getComment());
            System.out.println("   Date: " + review.getDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            System.out.println();
        }
        
        System.out.println("Average Rating: " + String.format("%.1f/5.0", salon.getAverageRating()));
    }
    
    /**
     * Views performance metrics
     */
    private void viewPerformanceMetrics() {
        System.out.println("\nPERFORMANCE METRICS");
        System.out.println("=".repeat(40));
        
        Salon salon = manager.getSalon();
        List<Booking> salonBookings = bookingService.getSalonBookings(salon.getSalonId());
        
        System.out.println("Salon Performance:");
        System.out.println("Total Bookings: " + salonBookings.size());
        System.out.println("Average Rating: " + String.format("%.1f/5.0", salon.getAverageRating()));
        System.out.println("Online Booking Utilization: " + 
            String.format("%.1f%%", (double) salon.getCurrentOnlineBookings() / salon.getOnlineBookingCapacity() * 100));
        
        if (!salonBookings.isEmpty()) {
            double totalRevenue = salonBookings.stream()
                .mapToDouble(Booking::getBaseAmount)
                .sum();
            System.out.println("Total Revenue: " + String.format("%.2f", totalRevenue));
        }
    }
    
    /**
     * Manages discounts
     */
    private void manageDiscounts() {
        System.out.println("\nMANAGE DISCOUNTS");
        System.out.println("=".repeat(40));
        
        Salon salon = manager.getSalon();
        List<com.velvethour.model.discount.SalonSpecificDiscount> discounts = salon.getDiscounts();
        
        System.out.println("Current Discounts:");
        if (discounts.isEmpty()) {
            System.out.println("No discounts available.");
        } else {
            for (int i = 0; i < discounts.size(); i++) {
                com.velvethour.model.discount.SalonSpecificDiscount discount = discounts.get(i);
                System.out.printf("%d. %s - %.1f%% off (Min: %.2f) - %s\n",
                    i + 1,
                    discount.getDiscountName(),
                    discount.getDiscountPercentage(),
                    discount.getMinimumOrderAmount(),
                    discount.isActive() ? "Active" : "Inactive");
            }
        }
        
        System.out.println("\nOptions:");
        System.out.println("1. Add new discount");
        System.out.println("2. Activate/Deactivate discount");
        System.out.println("3. View discount details");
        System.out.println("4. Back to main menu");
        
        System.out.print("Enter choice: ");
        int choice = scanner.nextInt();
        scanner.nextLine();
        
        switch (choice) {
            case 1:
                addNewDiscount();
                break;
            case 2:
                toggleDiscountStatus(discounts);
                break;
            case 3:
                viewDiscountDetails(discounts);
                break;
        }
    }
    
    /**
     * Adds a new discount
     */
    private void addNewDiscount() {
        System.out.println("\nADD NEW DISCOUNT");
        System.out.println("=".repeat(40));
        
        System.out.print("Enter discount name: ");
        String name = scanner.nextLine();
        
        System.out.print("Enter discount description: ");
        String description = scanner.nextLine();
        
        System.out.print("Enter discount percentage (0-100): ");
        double percentage = scanner.nextDouble();
        scanner.nextLine();
        
        System.out.print("Enter minimum amount required: ");
        double minimumAmount = scanner.nextDouble();
        scanner.nextLine();
        
        System.out.print("Enter valid from date (yyyy-mm-dd): ");
        String fromDateStr = scanner.nextLine();
        java.time.LocalDate fromDate = java.time.LocalDate.parse(fromDateStr);
        
        System.out.print("Enter valid to date (yyyy-mm-dd): ");
        String toDateStr = scanner.nextLine();
        java.time.LocalDate toDate = java.time.LocalDate.parse(toDateStr);
        
        // Create salon-specific discount
        com.velvethour.model.discount.SalonSpecificDiscount discount = 
            new com.velvethour.model.discount.SalonSpecificDiscount(
                manager.getSalon(), name, percentage, minimumAmount, fromDate, toDate, true);
        discount.setDescription(description);
        
        manager.getSalon().addDiscount(discount);
        
        System.out.println("Discount added successfully!");
    }
    
    /**
     * Toggles discount status
     */
    private void toggleDiscountStatus(List<com.velvethour.model.discount.SalonSpecificDiscount> discounts) {
        if (discounts.isEmpty()) {
            System.out.println("No discounts available to modify.");
            return;
        }
        
        System.out.print("Enter discount number: ");
        int discountNum = scanner.nextInt() - 1;
        scanner.nextLine();
        
        if (discountNum >= 0 && discountNum < discounts.size()) {
            com.velvethour.model.discount.SalonSpecificDiscount discount = discounts.get(discountNum);
            
            if (discount.isActive()) {
                discount.deactivate();
                System.out.println("Discount deactivated!");
            } else {
                discount.activate();
                System.out.println("Discount activated!");
            }
        } else {
            System.out.println("Invalid discount number.");
        }
    }
    
    /**
     * Views discount details
     */
    private void viewDiscountDetails(List<com.velvethour.model.discount.SalonSpecificDiscount> discounts) {
        if (discounts.isEmpty()) {
            System.out.println("No discounts available to view.");
            return;
        }
        
        System.out.print("Enter discount number: ");
        int discountNum = scanner.nextInt() - 1;
        scanner.nextLine();
        
        if (discountNum >= 0 && discountNum < discounts.size()) {
            com.velvethour.model.discount.SalonSpecificDiscount discount = discounts.get(discountNum);
            System.out.println("\nDISCOUNT DETAILS");
            System.out.println("=".repeat(40));
            System.out.println("Name: " + discount.getDiscountName());
            System.out.println("Description: " + discount.getDescription());
            System.out.println("Discount Percentage: " + discount.getDiscountPercentage() + "%");
            System.out.println("Minimum Amount: " + String.format("%.2f", discount.getMinimumOrderAmount()));
            System.out.println("Valid From: " + discount.getStartDate());
            System.out.println("Valid To: " + discount.getEndDate());
            System.out.println("Status: " + (discount.isActive() ? "Active" : "Inactive"));
        } else {
            System.out.println("Invalid discount number.");
        }
    }
    
    /**
     * Views reports
     */
    private void viewReports() {
        System.out.println("\nREPORTS");
        System.out.println("=".repeat(40));
        
        System.out.println("Available Reports:");
        System.out.println("1. Booking Summary Report");
        System.out.println("2. Revenue Report");
        System.out.println("3. Customer Analytics Report");
        System.out.println("4. Staff Performance Report");
        
        System.out.print("Select report: ");
        int choice = scanner.nextInt();
        scanner.nextLine();
        
        switch (choice) {
            case 1:
                generateBookingSummaryReport();
                break;
            case 2:
                generateRevenueReport();
                break;
            case 3:
                generateCustomerAnalyticsReport();
                break;
            case 4:
                generateStaffPerformanceReport();
                break;
            default:
                System.out.println("Invalid choice.");
        }
    }
    
    /**
     * Generates booking summary report
     */
    private void generateBookingSummaryReport() {
        System.out.println("\nBOOKING SUMMARY REPORT");
        System.out.println("=".repeat(40));
        
        Salon salon = manager.getSalon();
        List<Booking> salonBookings = bookingService.getSalonBookings(salon.getSalonId());
        
        System.out.println("Booking Summary for " + salon.getName());
        System.out.println("Total Bookings: " + salonBookings.size());
        
        if (!salonBookings.isEmpty()) {
            System.out.println("Date Range: " + 
                salonBookings.stream().min((b1, b2) -> b1.getBookingTime().compareTo(b2.getBookingTime())).get().getBookingTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) +
                " to " +
                salonBookings.stream().max((b1, b2) -> b1.getBookingTime().compareTo(b2.getBookingTime())).get().getBookingTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        }
    }
    
    /**
     * Generates revenue report
     */
    private void generateRevenueReport() {
        System.out.println("\nREVENUE REPORT");
        System.out.println("=".repeat(40));
        
        Salon salon = manager.getSalon();
        List<Booking> salonBookings = bookingService.getSalonBookings(salon.getSalonId());
        
        if (salonBookings.isEmpty()) {
            System.out.println("No revenue data available.");
            return;
        }
        
        double totalRevenue = salonBookings.stream()
            .mapToDouble(Booking::getBaseAmount)
            .sum();
        
        System.out.println("Revenue Report for " + salon.getName());
        System.out.println("Total Revenue: " + String.format("%.2f", totalRevenue));
        System.out.println("Average Booking Value: " + String.format("%.2f", totalRevenue / salonBookings.size()));
    }
    
    /**
     * Generates customer analytics report
     */
    private void generateCustomerAnalyticsReport() {
        System.out.println("\nCUSTOMER ANALYTICS REPORT");
        System.out.println("=".repeat(40));
        System.out.println("Customer analytics report coming soon!");
    }
    
    /**
     * Generates staff performance report
     */
    private void generateStaffPerformanceReport() {
        System.out.println("\n STAFF PERFORMANCE REPORT");
        System.out.println("=".repeat(40));
        System.out.println("Staff performance report coming soon!");
    }
}

