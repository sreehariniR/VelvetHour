
import com.velvethour.controller.AuthenticationController;
import com.velvethour.controller.SalonManagerDashboardController;
import com.velvethour.model.salon.Salon;
import com.velvethour.model.user.Customer;
import com.velvethour.model.user.SalonManager;
import com.velvethour.model.user.User;
import com.velvethour.repository.SalonRepository;
import com.velvethour.repository.UserRepository;
import com.velvethour.service.AuthenticationService;
import com.velvethour.service.BookingService;
import com.velvethour.service.EnhancedBookingService;
import com.velvethour.service.PaymentService;
import com.velvethour.service.SalonAnalyticsService;
import com.velvethour.service.SalonDiscoveryService;
import com.velvethour.service.ProductRecommendationService;
import com.velvethour.data.DataPersistenceService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Main class to run the Velvet Hour Salon Booking application.
 * This class provides a comprehensive interface showcasing all the advanced functionalities.
 */
public class Main {

    // Core repositories and services
    private static UserRepository userRepository;
    private static SalonRepository salonRepository;
    private static AuthenticationService authService;
    private static BookingService bookingService;
    private static EnhancedBookingService enhancedBookingService;
    private static PaymentService paymentService;
    private static SalonAnalyticsService analyticsService;
    private static SalonDiscoveryService discoveryService;
    private static ProductRecommendationService recommendationService;
    private static DataPersistenceService dataPersistenceService;
    
    // Controllers
    private static AuthenticationController authController;
    private static SalonManagerDashboardController managerDashboard;
    
    // Current session data
    private static User currentUser;
    private static Scanner scanner;

    public static void main(String[] args) {
        // Use default System.out (removed AsciiPrintStream wrapper per project requirement)
        
        // Add shutdown hook to save data
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            if (dataPersistenceService != null) {
                System.out.println("\nSaving data to CSV files...");
                dataPersistenceService.saveAllData(userRepository.findAll(), salonRepository.findAll(), enhancedBookingService.getAllBookings());
                System.out.println("Data saved successfully!");
            }
        }));
        
        // Initialize the application
        initializeApplication();

        // Start the application interface
        runApplication();
    }

    
    /**
     * Initializes the application with all repositories, services, and sample data.
     */
    private static void initializeApplication() {
    System.out.println("Initializing Velvet Hour Salon Booking System...");
        
        // Initialize repositories
        userRepository = UserRepository.getInstance();
        salonRepository = SalonRepository.getInstance();
        
        // Initialize services
        authService = new AuthenticationService(userRepository);
        bookingService = new BookingService(salonRepository);
        enhancedBookingService = new EnhancedBookingService(salonRepository, userRepository);
        paymentService = new PaymentService(salonRepository);
        analyticsService = new SalonAnalyticsService();
        discoveryService = new SalonDiscoveryService(salonRepository);
        recommendationService = new ProductRecommendationService();
        dataPersistenceService = DataPersistenceService.getInstance();
        
        // Initialize scanner
        scanner = new Scanner(System.in);
        
        // Ensure data dir created by touching repository persistence
        try { java.nio.file.Files.createDirectories(java.nio.file.Paths.get("data")); } catch (Exception ignored) {}

        // Initialize controllers
        authController = new AuthenticationController(authService, scanner);
        
        // Load data from CSV files first
        loadDataFromCSV();
        
        // Rely on CSV data only; do not create hardcoded sample data
        
    System.out.println("Application initialized successfully!");
    System.out.println("=".repeat(60));
    }

    /**
     * Loads data from CSV files
     */
    private static void loadDataFromCSV() {
    System.out.println("Loading data from CSV files...");
        
        DataPersistenceService.DataContainer data = dataPersistenceService.loadAllData();
        
        // Load users
        for (User user : data.users) {
            userRepository.save(user);
        }
        
        // Load salons by replacing repository contents (avoid duplicates)
        salonRepository.replaceAll(data.salons);
        
    System.out.println("Data loaded from CSV files!");
    }

    /**
     * Runs the main application loop with comprehensive menu system.
     */
    private static void runApplication() {
    System.out.println("\nWelcome to Velvet Hour Salon Booking System!");
    System.out.println("Your premium salon experience starts here!");
        
        while (true) {
            if (currentUser == null) {
                // Not logged in - show authentication menu
                showAuthenticationMenu();
            } else {
                // Logged in - show user-specific menu
                showUserMenu();
            }
        }
    }

    /**
     * Shows the authentication menu for login/register.
     */
    private static void showAuthenticationMenu() {
        while (true) {
            System.out.println("\n" + "=".repeat(50));
            System.out.println(" AUTHENTICATION");
            System.out.println("=".repeat(50));
            System.out.println("1.  Login");
            System.out.println("2. Register as Customer");
            System.out.println("3. Register as Salon Manager");
            System.out.println("4. Exit");
            System.out.print("Enter your choice: ");

            try {
                String choiceInput = scanner.nextLine().trim();
                int choice = Integer.parseInt(choiceInput);
                
                switch (choice) {
                    case 1:
                        loginUser();
                        return; // Exit after successful login
                    case 2:
                        registerCustomer();
                        return; // Exit after successful registration
                    case 3:
                        registerSalonManager();
                        return; // Exit after successful registration
                    case 4:
                        System.out.println("\n Thank you for using Velvet Hour!");
                        scanner.close();
                        System.exit(0);
                        break;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid choice. Please enter a number.");
            } catch (Exception e) {
                System.out.println("An error occurred. Please try again.");
            }
        }
    }

    /**
     * Shows the main user menu based on user type.
     */
    private static void showUserMenu() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println(" Welcome back, " + currentUser.getName() + "!");
        System.out.println("=".repeat(50));
        
        // Add logout option
        System.out.println("0.  Logout");
        
        if (currentUser instanceof Customer) {
            showCustomerMenu();
        } else if (currentUser instanceof SalonManager) {
            showManagerMenu();
        }
    }

    /**
     * Handles user login process.
     */
    private static void loginUser() {
        System.out.println("\nLOGIN");
        System.out.println("=".repeat(30));

        System.out.print("Email: ");
        String email = scanner.nextLine().trim();

        System.out.print("Password: ");
        String password = scanner.nextLine().trim();

        if (authService.login(email, password)) {
            currentUser = authService.getCurrentUser();
            System.out.println("\nLogin successful!");
            if (currentUser instanceof Customer) {
                Customer customer = (Customer) currentUser;
                System.out.println("Membership: " + ((customer.getMembership() != null)?customer.getMembership().getStatus().getDisplayName() : "None"));
                System.out.println("Loyalty Points: " + customer.getLoyaltyPoints().getCurrentPoints());
            }
        } else {
            System.out.println("Login failed. Please check your credentials.");
        }
    }

    
    private static void registerCustomer() {
        System.out.println("\nCUSTOMER REGISTRATION");
        System.out.println("=".repeat(30));

        System.out.print("Full Name: ");
        String name = scanner.nextLine();

        System.out.print("Email: ");
        String email = scanner.nextLine();

        System.out.print("Password: ");
        String password = scanner.nextLine();

        System.out.print("Location: ");
        String location = scanner.nextLine();

        System.out.print("Contact Number: ");
        String contact = scanner.nextLine();

        if (authService.registerCustomer(name, email, password, location, contact)) {
            currentUser = authService.getCurrentUser();
            System.out.println("\nRegistration successful!");
            System.out.println("Welcome to Velvet Hour, " + name + "!");
        } else {
            System.out.println("Registration failed. Email might already exist.");
        }
    }

    /**
     * Handles salon manager registration.
     */
    private static void registerSalonManager() {
        System.out.println("\nSALON MANAGER REGISTRATION");
        System.out.println("=".repeat(30));
        
        // Show available salons
        List<Salon> salons = salonRepository.findAll();
        if (salons.isEmpty()) {
            System.out.println(" No salons available. Please contact system administrator.");
            return;
        }
        
        System.out.println("Available Salons:");
        for (int i = 0; i < salons.size(); i++) {
            System.out.println((i + 1) + ". " + salons.get(i).getName());
        }
        
        System.out.print("Select salon (number): ");
        int salonChoice = scanner.nextInt() - 1;
        scanner.nextLine();
        
        if (salonChoice < 0 || salonChoice >= salons.size()) {
            System.out.println("Invalid salon selection.");
            return;
        }

        System.out.print(" Full Name: ");
        String name = scanner.nextLine();
        
        System.out.print(" Email: ");
        String email = scanner.nextLine();
        
        System.out.print(" Password: ");
        String password = scanner.nextLine();
        
        System.out.print(" Location: ");
        String location = scanner.nextLine();
        
        System.out.print(" Contact Number: ");
        String contact = scanner.nextLine();
        
        if (authService.registerSalonManager(name, email, password, location, contact, salons.get(salonChoice).getSalonId())) {
            currentUser = authService.getCurrentUser();
            System.out.println("\n Registration successful!");
            System.out.println(" Welcome to Velvet Hour management, " + name + "!");
        } else {
            System.out.println(" Registration failed. Email might already exist.");
        }
    }

    /**
     * Shows the customer menu with all available options.
     */
    private static void showCustomerMenu() {
        Customer customer = (Customer) currentUser;
        
        // Use enhanced customer dashboard controller
        com.velvethour.controller.EnhancedCustomerDashboardController enhancedCustomerDashboard = 
            new com.velvethour.controller.EnhancedCustomerDashboardController(
                customer, scanner, enhancedBookingService, discoveryService, 
                paymentService, analyticsService, salonRepository, recommendationService);
        
        // Show the enhanced dashboard
        boolean shouldLogout = enhancedCustomerDashboard.showDashboard();
        if (shouldLogout) {
            currentUser = null;
            System.out.println(" Logged out successfully!");
        }
    }

    /**
     * Shows the salon manager menu with all management options.
     */
    private static void showManagerMenu() {
        SalonManager manager = (SalonManager) currentUser;
        
        // Use enhanced salon manager dashboard controller
        com.velvethour.controller.EnhancedSalonManagerDashboardController enhancedManagerDashboard = 
            new com.velvethour.controller.EnhancedSalonManagerDashboardController(
                manager, scanner, analyticsService, enhancedBookingService, paymentService);
        
        // Show the enhanced dashboard
        boolean shouldLogout = enhancedManagerDashboard.showDashboard();
        if (shouldLogout) {
            currentUser = null;
            System.out.println(" Logged out successfully!");
        }
    }

}

