package data;

import com.velvethour.model.booking.Booking;
import com.velvethour.model.booking.Payment;
import com.velvethour.model.engagement.LoyaltyPoints;
import com.velvethour.model.engagement.LoyaltyTransaction;
import com.velvethour.model.engagement.Membership;
import com.velvethour.model.enums.MembershipStatus;
import com.velvethour.model.enums.PaymentStatus;
import com.velvethour.model.salon.Salon;
import com.velvethour.model.salon.Service;
import com.velvethour.model.salon.Stylist;
import com.velvethour.model.salon.Product;
import com.velvethour.model.user.Customer;
import com.velvethour.model.user.SalonManager;
import com.velvethour.model.user.User;
import com.velvethour.model.Location;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;


public class DataPersistenceService {
    
    private static final String DATA_DIR = "data";
    private static final String USERS_FILE = "users.csv";
    private static final String SALONS_FILE = "salons.csv";
    private static final String BOOKINGS_FILE = "bookings.csv";
    private static final String PAYMENTS_FILE = "payments.csv";
    private static final String LOYALTY_POINTS_FILE = "loyalty_points.csv";
    private static final String MEMBERSHIPS_FILE = "memberships.csv";
    private static final String LOYALTY_TRANSACTIONS_FILE = "loyalty_transactions.csv";
    private static final String PREFERRED_STYLISTS_FILE = "preferred_stylists.csv";
    private static final String REVIEWS_FILE = "reviews.csv";
    private static final String DISCOUNTS_FILE = "discounts.csv";
    private static final String PRODUCTS_FILE = "products.csv";
    private static final String SERVICES_FILE = "services.csv";
    private static final String STYLISTS_FILE = "stylists.csv";
    private static final String SALON_MANAGERS_FILE = "salon_managers.csv";
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    private static DataPersistenceService instance;
    private final ReadWriteLock lock = new ReentrantReadWriteLock();
    private final Map<String, Object> cache = new ConcurrentHashMap<>();
    
    private DataPersistenceService() {
        createDataDirectory();
    }
    
    public static DataPersistenceService getInstance() {
        if (instance == null) {
            instance = new DataPersistenceService();
        }
        return instance;
    }
    
    private void createDataDirectory() {
        try {
            Path dataPath = Paths.get(DATA_DIR);
            if (!Files.exists(dataPath)) {
                Files.createDirectories(dataPath);
            }
        } catch (IOException e) {
            System.err.println("Error creating data directory: " + e.getMessage());
        }
    }
    
    
    public void saveUsers(List<User> users) {
        if (users == null || users.isEmpty()) {
            System.err.println("Warning: Attempting to save null or empty users list");
            return;
        }
        
        lock.writeLock().lock();
        try {
            // Create backup before writing
            createBackup(USERS_FILE);
            
            try (PrintWriter writer = new PrintWriter(new FileWriter(DATA_DIR + File.separator + USERS_FILE))) {
                // Write header
                writer.println("userId,name,email,password,location,contactNumber,userType,salonId");
                
                for (User user : users) {
                    if (user == null) {
                        System.err.println("Warning: Skipping null user");
                        continue;
                    }
                    
                    String salonId = "";
                    if (user instanceof SalonManager) {
                        salonId = ((SalonManager) user).getSalonId();
                    }
                    
                    // Validate user data
                    if (!isValidUser(user)) {
                        System.err.println("Warning: Skipping invalid user: " + user.getUserId());
                        continue;
                    }
                    
                    writer.println(String.format("%s,%s,%s,%s,%s,%s,%s,%s",
                        user.getUserId(),
                        escapeCsv(user.getName()),
                        escapeCsv(user.getEmail()),
                        escapeCsv(user.getPassword()),
                        escapeCsv(user.getLocation()),
                        escapeCsv(user.getContactNumber()),
                        user instanceof Customer ? "CUSTOMER" : "SALON_MANAGER",
                        salonId
                    ));
                }
                
                // Clear cache after successful write
                cache.remove("users");
                System.out.println("Successfully saved " + users.size() + " users");
            }
        } catch (IOException e) {
            System.err.println("Error saving users: " + e.getMessage());
            e.printStackTrace();
            // Restore from backup if available
            restoreBackup(USERS_FILE);
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    /**
     * Loads all users from CSV file
     */
    public List<User> loadUsers() {
        List<User> users = new ArrayList<>();
        File file = new File(DATA_DIR + File.separator + USERS_FILE);
        
        if (!file.exists()) {
            return users;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // Skip header
            while ((line = reader.readLine()) != null) {
                String[] fields = parseCsvLine(line);
                if (fields.length >= 7) {
                    String userId = fields[0];
                    String name = unescapeCsv(fields[1]);
                    String email = unescapeCsv(fields[2]);
                    String password = unescapeCsv(fields[3]);
                    String location = unescapeCsv(fields[4]);
                    String contactNumber = unescapeCsv(fields[5]);
                    String userType = fields[6];
                    String salonId = fields.length > 7 ? unescapeCsv(fields[7]) : "";
                    
                    User user;
                    if ("CUSTOMER".equals(userType)) {
                        user = new Customer(name, email, password, location, contactNumber);
                    } else {
                        user = new SalonManager(name, email, password, location, contactNumber, salonId);
                    }
                    user.setUserId(userId);
                    users.add(user);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading users: " + e.getMessage());
        }
        
        return users;
    }
    
    // ========== SALON DATA PERSISTENCE ==========
    
    /**
     * Saves all salons to CSV file
     */
    public void saveSalons(List<Salon> salons) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(DATA_DIR + File.separator + SALONS_FILE))) {
            // Write header
            writer.println("salonId,name,address,latitude,longitude,totalCapacity,onlineBookingCapacity,currentOnlineBookings");
            
            for (Salon salon : salons) {
                Location location = salon.getLocation();
                writer.println(String.format("%s,%s,%s,%f,%f,%d,%d,%d",
                    salon.getSalonId(),
                    escapeCsv(salon.getName()),
                    escapeCsv(salon.getAddress()),
                    location.getLatitude(),
                    location.getLongitude(),
                    salon.getTotalCapacity(),
                    salon.getOnlineBookingCapacity(),
                    salon.getCurrentOnlineBookings()
                ));
            }
        } catch (IOException e) {
            System.err.println("Error saving salons: " + e.getMessage());
        }
    }
    
    /**
     * Loads all salons from CSV file
     */
    public List<Salon> loadSalons() {
        List<Salon> salons = new ArrayList<>();
        File file = new File(DATA_DIR + File.separator + SALONS_FILE);
        
        if (!file.exists()) {
            return salons;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // Skip header
            while ((line = reader.readLine()) != null) {
                String[] fields = parseCsvLine(line);
                if (fields.length >= 8) {
                    String salonId = fields[0];
                    String name = unescapeCsv(fields[1]);
                    String address = unescapeCsv(fields[2]);
                    double latitude = Double.parseDouble(fields[3]);
                    double longitude = Double.parseDouble(fields[4]);
                    int totalCapacity = Integer.parseInt(fields[5]);
                    int onlineBookingCapacity = Integer.parseInt(fields[6]);
                    int currentOnlineBookings = Integer.parseInt(fields[7]);
                    
                    Location location = new Location(latitude, longitude);
                    Salon salon = new Salon(name, address, location, totalCapacity);
                    salon.setSalonId(salonId);
                    salon.setOnlineBookingCapacity(onlineBookingCapacity);
                    salon.setCurrentOnlineBookings(currentOnlineBookings);
                    
                    salons.add(salon);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading salons: " + e.getMessage());
        }
        
        return salons;
    }
    
    // ========== BOOKING DATA PERSISTENCE ==========
    
    /**
     * Saves all bookings to CSV file
     */
    public void saveBookings(List<Booking> bookings) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(DATA_DIR + File.separator + BOOKINGS_FILE))) {
            // Write header
            writer.println("bookingId,customerId,salonId,serviceId,stylistId,bookingTime,baseAmount");
            
            for (Booking booking : bookings) {
                writer.println(String.format("%s,%s,%s,%s,%s,%s,%.2f",
                    booking.getBookingId(),
                    booking.getCustomer().getUserId(),
                    booking.getSalon().getSalonId(),
                    booking.getService().getServiceId(),
                    booking.getStylist().getStylistId(),
                    booking.getBookingTime().format(DATETIME_FORMATTER),
                    booking.getBaseAmount()
                ));
            }
        } catch (IOException e) {
            System.err.println("Error saving bookings: " + e.getMessage());
        }
    }
    
    /**
     * Loads all bookings from CSV file
     */
    public List<Booking> loadBookings(List<User> users, List<Salon> salons) {
        List<Booking> bookings = new ArrayList<>();
        File file = new File(DATA_DIR + File.separator + BOOKINGS_FILE);
        
        if (!file.exists()) {
            return bookings;
        }
        
        // Create lookup maps
        Map<String, Customer> customerMap = users.stream()
            .filter(u -> u instanceof Customer)
            .map(u -> (Customer) u)
            .collect(Collectors.toMap(Customer::getUserId, c -> c));
        
        Map<String, Salon> salonMap = salons.stream()
            .collect(Collectors.toMap(Salon::getSalonId, s -> s));
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // Skip header
            while ((line = reader.readLine()) != null) {
                String[] fields = parseCsvLine(line);
                if (fields.length >= 7) {
                    String bookingId = fields[0];
                    String customerId = fields[1];
                    String salonId = fields[2];
                    String serviceId = fields[3];
                    String stylistId = fields[4];
                    LocalDateTime bookingTime = LocalDateTime.parse(fields[5], DATETIME_FORMATTER);
                    double baseAmount = Double.parseDouble(fields[6]);
                    
                    Customer customer = customerMap.get(customerId);
                    Salon salon = salonMap.get(salonId);
                    
                    if (customer != null && salon != null) {
                        Service service = salon.getServices().stream()
                            .filter(s -> s.getServiceId().equals(serviceId))
                            .findFirst().orElse(null);
                        
                        Stylist stylist = salon.getStylists().stream()
                            .filter(s -> s.getStylistId().equals(stylistId))
                            .findFirst().orElse(null);
                        
                        if (service != null && stylist != null) {
                            Booking booking = new Booking(customer, salon, service, stylist, bookingTime);
                            booking.setBookingId(bookingId);
                            booking.setBaseAmount(baseAmount);
                            bookings.add(booking);
                        }
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading bookings: " + e.getMessage());
        }
        
        return bookings;
    }
    
    // ========== LOYALTY POINTS PERSISTENCE ==========
    
    /**
     * Saves loyalty points data
     */
    public void saveLoyaltyPoints(List<Customer> customers) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(DATA_DIR + File.separator + LOYALTY_POINTS_FILE))) {
            writer.println("customerId,loyaltyId,currentPoints,totalEarned,totalRedeemed,lastUpdated");
            
            for (Customer customer : customers) {
                LoyaltyPoints loyaltyPoints = customer.getLoyaltyPoints();
                if (loyaltyPoints != null) {
                    writer.println(String.format("%s,%s,%d,%d,%d,%s",
                        customer.getUserId(),
                        loyaltyPoints.getLoyaltyId(),
                        loyaltyPoints.getCurrentPoints(),
                        loyaltyPoints.getTotalEarned(),
                        loyaltyPoints.getTotalRedeemed(),
                        loyaltyPoints.getLastUpdated().format(DATETIME_FORMATTER)
                    ));
                }
            }
        } catch (IOException e) {
            System.err.println("Error saving loyalty points: " + e.getMessage());
        }
    }
    
    /**
     * Loads loyalty points data
     */
    public void loadLoyaltyPoints(List<Customer> customers) {
        File file = new File(DATA_DIR + File.separator + LOYALTY_POINTS_FILE);
        
        if (!file.exists()) {
            return;
        }
        
        Map<String, Customer> customerMap = customers.stream()
            .collect(Collectors.toMap(Customer::getUserId, c -> c));
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // Skip header
            while ((line = reader.readLine()) != null) {
                String[] fields = parseCsvLine(line);
                if (fields.length >= 6) {
                    String customerId = fields[0];
                    String loyaltyId = fields[1];
                    int currentPoints = Integer.parseInt(fields[2]);
                    int totalEarned = Integer.parseInt(fields[3]);
                    int totalRedeemed = Integer.parseInt(fields[4]);
                    LocalDateTime lastUpdated = LocalDateTime.parse(fields[5], DATETIME_FORMATTER);
                    
                    Customer customer = customerMap.get(customerId);
                    if (customer != null) {
                        LoyaltyPoints loyaltyPoints = customer.getLoyaltyPoints();
                        if (loyaltyPoints != null) {
                            loyaltyPoints.setLoyaltyId(loyaltyId);
                            loyaltyPoints.setCurrentPoints(currentPoints);
                            loyaltyPoints.setTotalEarned(totalEarned);
                            loyaltyPoints.setTotalRedeemed(totalRedeemed);
                            loyaltyPoints.setLastUpdated(lastUpdated);
                        }
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading loyalty points: " + e.getMessage());
        }
    }
    
    // ========== MEMBERSHIP PERSISTENCE ==========
    
    /**
     * Saves membership data
     */
    public void saveMemberships(List<Customer> customers) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(DATA_DIR + File.separator + MEMBERSHIPS_FILE))) {
            writer.println("customerId,membershipId,status,startDate,expiryDate,lastPaymentDate,totalBookings,totalSpent,autoRenewal");
            
            for (Customer customer : customers) {
                Membership membership = customer.getMembership();
                if (membership != null) {
                    writer.println(String.format("%s,%s,%s,%s,%s,%s,%d,%.2f,%s",
                        customer.getUserId(),
                        membership.getMembershipId(),
                        membership.getStatus().name(),
                        membership.getStartDate().format(DATE_FORMATTER),
                        membership.getExpiryDate().format(DATE_FORMATTER),
                        membership.getLastPaymentDate().format(DATE_FORMATTER),
                        membership.getTotalBookings(),
                        membership.getTotalSpent(),
                        membership.isAutoRenewal()
                    ));
                }
            }
        } catch (IOException e) {
            System.err.println("Error saving memberships: " + e.getMessage());
        }
    }
    
    /**
     * Loads membership data
     */
    public void loadMemberships(List<Customer> customers) {
        File file = new File(DATA_DIR + File.separator + MEMBERSHIPS_FILE);
        
        if (!file.exists()) {
            return;
        }
        
        Map<String, Customer> customerMap = customers.stream()
            .collect(Collectors.toMap(Customer::getUserId, c -> c));
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // Skip header
            while ((line = reader.readLine()) != null) {
                String[] fields = parseCsvLine(line);
                if (fields.length >= 9) {
                    String customerId = fields[0];
                    String membershipId = fields[1];
                    MembershipStatus status = MembershipStatus.valueOf(fields[2]);
                    LocalDate startDate = LocalDate.parse(fields[3], DATE_FORMATTER);
                    LocalDate expiryDate = LocalDate.parse(fields[4], DATE_FORMATTER);
                    LocalDate lastPaymentDate = LocalDate.parse(fields[5], DATE_FORMATTER);
                    int totalBookings = Integer.parseInt(fields[6]);
                    double totalSpent = Double.parseDouble(fields[7]);
                    boolean autoRenewal = Boolean.parseBoolean(fields[8]);
                    
                    Customer customer = customerMap.get(customerId);
                    if (customer != null) {
                        Membership membership = new Membership(customer, status);
                        membership.setMembershipId(membershipId);
                        membership.setStartDate(startDate);
                        membership.setExpiryDate(expiryDate);
                        membership.setLastPaymentDate(lastPaymentDate);
                        membership.setTotalBookings(totalBookings);
                        membership.setTotalSpent(totalSpent);
                        membership.setAutoRenewal(autoRenewal);
                        customer.setMembership(membership);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading memberships: " + e.getMessage());
        }
    }
    
    // ========== PREFERRED STYLISTS PERSISTENCE ==========
    
    /**
     * Saves preferred stylists data
     */
    public void savePreferredStylists(List<Customer> customers) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(DATA_DIR + File.separator + PREFERRED_STYLISTS_FILE))) {
            writer.println("customerId,stylistId");
            
            for (Customer customer : customers) {
                for (Stylist stylist : customer.getPreferredStylists()) {
                    writer.println(String.format("%s,%s",
                        customer.getUserId(),
                        stylist.getStylistId()
                    ));
                }
            }
        } catch (IOException e) {
            System.err.println("Error saving preferred stylists: " + e.getMessage());
        }
    }
    
    /**
     * Loads preferred stylists data
     */
    public void loadPreferredStylists(List<Customer> customers, List<Salon> salons) {
        File file = new File(DATA_DIR + File.separator + PREFERRED_STYLISTS_FILE);
        
        if (!file.exists()) {
            return;
        }
        
        Map<String, Customer> customerMap = customers.stream()
            .collect(Collectors.toMap(Customer::getUserId, c -> c));
        
        Map<String, Stylist> stylistMap = salons.stream()
            .flatMap(salon -> salon.getStylists().stream())
            .collect(Collectors.toMap(Stylist::getStylistId, s -> s));
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // Skip header
            while ((line = reader.readLine()) != null) {
                String[] fields = parseCsvLine(line);
                if (fields.length >= 2) {
                    String customerId = fields[0];
                    String stylistId = fields[1];
                    
                    Customer customer = customerMap.get(customerId);
                    Stylist stylist = stylistMap.get(stylistId);
                    
                    if (customer != null && stylist != null) {
                        customer.addPreferredStylist(stylist);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading preferred stylists: " + e.getMessage());
        }
    }
    
    // ========== REVIEWS PERSISTENCE ==========
    
    /**
     * Saves reviews data
     */
    public void saveReviews(List<Salon> salons) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(DATA_DIR + File.separator + REVIEWS_FILE))) {
            writer.println("reviewId,customerId,salonId,serviceId,stylistId,rating,comment,detailedRatings,tags,reviewDate");
            
            for (Salon salon : salons) {
                for (com.velvethour.model.engagement.Review review : salon.getReviews()) {
                    String detailedRatings = String.format("%d,%d,%d,%d,%d", 
                        review.getServiceRating(), review.getStylistRating(), 
                        review.getAmbienceRating(), review.getValueRating(), review.getOverallRating());
                    String tags = String.join(";", review.getTags());
                    
                    writer.println(String.format("%s,%s,%s,%s,%s,%d,%s,%s,%s,%s",
                        review.getReviewId(),
                        review.getCustomer().getUserId(),
                        review.getSalon().getSalonId(),
                        review.getService() != null ? review.getService().getServiceId() : "",
                        review.getStylist() != null ? review.getStylist().getStylistId() : "",
                        review.getRating(),
                        escapeCsv(review.getComment()),
                        detailedRatings,
                        escapeCsv(tags),
                        review.getReviewDate().format(DATETIME_FORMATTER)
                    ));
                }
            }
        } catch (IOException e) {
            System.err.println("Error saving reviews: " + e.getMessage());
        }
    }
    
    /**
     * Loads reviews data
     */
    public void loadReviews(List<Salon> salons, List<User> users) {
        File file = new File(DATA_DIR + File.separator + REVIEWS_FILE);
        
        if (!file.exists()) {
            return;
        }
        
        Map<String, Customer> customerMap = users.stream()
            .filter(u -> u instanceof Customer)
            .map(u -> (Customer) u)
            .collect(Collectors.toMap(Customer::getUserId, c -> c));
        
        Map<String, Salon> salonMap = salons.stream()
            .collect(Collectors.toMap(Salon::getSalonId, s -> s));
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // Skip header
            while ((line = reader.readLine()) != null) {
                String[] fields = parseCsvLine(line);
                if (fields.length >= 10) {
                    String reviewId = fields[0];
                    String customerId = fields[1];
                    String salonId = fields[2];
                    String serviceId = fields[3];
                    String stylistId = fields[4];
                    int rating = Integer.parseInt(fields[5]);
                    String comment = unescapeCsv(fields[6]);
                    String[] detailedRatings = fields[7].split(",");
                    String[] tags = fields[8].isEmpty() ? new String[0] : unescapeCsv(fields[8]).split(";");
                    LocalDateTime reviewDate = LocalDateTime.parse(fields[9], DATETIME_FORMATTER);
                    
                    Customer customer = customerMap.get(customerId);
                    Salon salon = salonMap.get(salonId);
                    
                    if (customer != null && salon != null) {
                        Service service = salon.getServices().stream()
                            .filter(s -> s.getServiceId().equals(serviceId))
                            .findFirst().orElse(null);
                        
                        Stylist stylist = salon.getStylists().stream()
                            .filter(s -> s.getStylistId().equals(stylistId))
                            .findFirst().orElse(null);
                        
                        com.velvethour.model.engagement.Review review = new com.velvethour.model.engagement.Review(
                            customer, salon, service, stylist, rating, comment);
                        review.setReviewId(reviewId);
                        review.setReviewDate(reviewDate);
                        
                        if (detailedRatings.length >= 5) {
                            review.setDetailedRatings(
                                Integer.parseInt(detailedRatings[0]),
                                Integer.parseInt(detailedRatings[1]),
                                Integer.parseInt(detailedRatings[2]),
                                Integer.parseInt(detailedRatings[3]),
                                Integer.parseInt(detailedRatings[4])
                            );
                        }
                        
                        for (String tag : tags) {
                            if (!tag.isEmpty()) {
                                review.addTag(tag);
                            }
                        }
                        
                        salon.addReview(review);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading reviews: " + e.getMessage());
        }
    }
    
    // ========== DISCOUNTS PERSISTENCE ==========
    
    /**
     * Saves discounts data
     */
    public void saveDiscounts(List<Salon> salons) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(DATA_DIR + File.separator + DISCOUNTS_FILE))) {
            writer.println("discountId,salonId,discountType,name,description,discountPercentage,minimumAmount,validFrom,validTo,isActive");
            
            for (Salon salon : salons) {
                // Note: Salon class doesn't have getDiscounts() method in the current model
                // This would need to be implemented in the Salon class
                // For now, we'll skip discount persistence
                System.out.println("Warning: Discount persistence not implemented - Salon class needs getDiscounts() method");
            }
        } catch (IOException e) {
            System.err.println("Error saving discounts: " + e.getMessage());
        }
    }
    
    // ========== PRODUCTS PERSISTENCE ==========
    
    /**
     * Saves products data
     */
    public void saveProducts(List<Salon> salons) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(DATA_DIR + File.separator + PRODUCTS_FILE))) {
            writer.println("productId,salonId,name,description,price,stockQuantity");
            
            for (Salon salon : salons) {
                for (Product product : salon.getProducts()) {
                    writer.println(String.format("%s,%s,%s,%s,%.2f,%d",
                        product.getProductId(),
                        salon.getSalonId(),
                        escapeCsv(product.getName()),
                        escapeCsv(product.getDescription()),
                        product.getPrice(),
                        product.getStockQuantity()
                    ));
                }
            }
        } catch (IOException e) {
            System.err.println("Error saving products: " + e.getMessage());
        }
    }
    
    // ========== SERVICES PERSISTENCE ==========
    
    /**
     * Saves services data
     */
    public void saveServices(List<Salon> salons) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(DATA_DIR + File.separator + SERVICES_FILE))) {
            writer.println("serviceId,salonId,name,description,price,durationMinutes");
            
            for (Salon salon : salons) {
                for (Service service : salon.getServices()) {
                    writer.println(String.format("%s,%s,%s,%s,%.2f,%d",
                        service.getServiceId(),
                        salon.getSalonId(),
                        escapeCsv(service.getName()),
                        escapeCsv(service.getDescription()),
                        service.getCost(),
                        service.getDurationInMinutes()
                    ));
                }
            }
        } catch (IOException e) {
            System.err.println("Error saving services: " + e.getMessage());
        }
    }
    
    // ========== STYLISTS PERSISTENCE ==========
    
    /**
     * Saves stylists data
     */
    public void saveStylists(List<Salon> salons) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(DATA_DIR + File.separator + STYLISTS_FILE))) {
            writer.println("stylistId,salonId,name,specialization,experienceYears,rating");
            
            for (Salon salon : salons) {
                for (Stylist stylist : salon.getStylists()) {
                    writer.println(String.format("%s,%s,%s,%s,%d,%.2f",
                        stylist.getStylistId(),
                        salon.getSalonId(),
                        escapeCsv(stylist.getName()),
                        escapeCsv(stylist.getSpecialization()),
                        stylist.getExperienceYears(),
                        stylist.getRating()
                    ));
                }
            }
        } catch (IOException e) {
            System.err.println("Error saving stylists: " + e.getMessage());
        }
    }
    
    // ========== SALON MANAGER PERSISTENCE ==========
    
    /**
     * Saves salon manager data
     */
    public void saveSalonManagers(List<User> users) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(DATA_DIR + File.separator + SALON_MANAGERS_FILE))) {
            writer.println("managerId,name,email,password,location,contactNumber,salonId,joinDate,experience,specialization");
            
            for (User user : users) {
                if (user instanceof SalonManager) {
                    SalonManager manager = (SalonManager) user;
                    writer.println(String.format("%s,%s,%s,%s,%s,%s,%s,%s,%d,%s",
                        manager.getUserId(),
                        escapeCsv(manager.getName()),
                        escapeCsv(manager.getEmail()),
                        escapeCsv(manager.getPassword()),
                        escapeCsv(manager.getLocation()),
                        escapeCsv(manager.getContactNumber()),
                        manager.getSalonId(),
                        LocalDate.now().format(DATE_FORMATTER), // Default join date
                        5, // Default experience
                        "Salon Management" // Default specialization
                    ));
                }
            }
        } catch (IOException e) {
            System.err.println("Error saving salon managers: " + e.getMessage());
        }
    }
    
    // ========== UTILITY METHODS ==========
    
    private String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
    
    private String unescapeCsv(String value) {
        if (value == null) return "";
        if (value.startsWith("\"") && value.endsWith("\"")) {
            return value.substring(1, value.length() - 1).replace("\"\"", "\"");
        }
        return value;
    }
    
    private String[] parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        boolean inQuotes = false;
        StringBuilder currentField = new StringBuilder();
        
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            
            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    currentField.append('"');
                    i++; // Skip next quote
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                fields.add(currentField.toString());
                currentField = new StringBuilder();
            } else {
                currentField.append(c);
            }
        }
        fields.add(currentField.toString());
        
        return fields.toArray(new String[0]);
    }
    
    // ========== COMPLETE DATA SAVE/LOAD ==========
    
    /**
     * Saves all application data to CSV files
     */
    public void saveAllData(List<User> users, List<Salon> salons, List<Booking> bookings) {
        List<Customer> customers = users.stream()
            .filter(u -> u instanceof Customer)
            .map(u -> (Customer) u)
            .collect(Collectors.toList());
        
        saveUsers(users);
        saveSalons(salons);
        saveBookings(bookings);
        saveLoyaltyPoints(customers);
        saveMemberships(customers);
        savePreferredStylists(customers);
        saveReviews(salons);
        saveDiscounts(salons);
        saveProducts(salons);
        saveServices(salons);
        saveStylists(salons);
        saveSalonManagers(users);
    }
    
    /**
     * Loads all application data from CSV files
     */
    public DataContainer loadAllData() {
        List<User> users = loadUsers();
        List<Salon> salons = loadSalons();
        List<Booking> bookings = loadBookings(users, salons);
        
        List<Customer> customers = users.stream()
            .filter(u -> u instanceof Customer)
            .map(u -> (Customer) u)
            .collect(Collectors.toList());
        
        loadLoyaltyPoints(customers);
        loadMemberships(customers);
        loadPreferredStylists(customers, salons);
        loadReviews(salons, users);
        
        return new DataContainer(users, salons, bookings);
    }
    
    /**
     * Container class for holding all loaded data
     */
    public static class DataContainer {
        public final List<User> users;
        public final List<Salon> salons;
        public final List<Booking> bookings;
        
        public DataContainer(List<User> users, List<Salon> salons, List<Booking> bookings) {
            this.users = users;
            this.salons = salons;
            this.bookings = bookings;
        }
    }
    
    // ========== VALIDATION AND UTILITY METHODS ==========
    
    /**
     * Validates user data before saving
     */
    private boolean isValidUser(User user) {
        if (user.getUserId() == null || user.getUserId().trim().isEmpty()) {
            return false;
        }
        if (user.getName() == null || user.getName().trim().isEmpty()) {
            return false;
        }
        if (user.getEmail() == null || user.getEmail().trim().isEmpty() || !isValidEmail(user.getEmail())) {
            return false;
        }
        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            return false;
        }
        return true;
    }
    
    /**
     * Validates email format
     */
    private boolean isValidEmail(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@([A-Za-z0-9.-]+\\.[A-Za-z]{2,})$");
    }
    
    /**
     * Creates backup of a file before modification
     */
    private void createBackup(String filename) {
        try {
            File originalFile = new File(DATA_DIR + File.separator + filename);
            if (originalFile.exists()) {
                File backupFile = new File(DATA_DIR + File.separator + filename + ".backup");
                Files.copy(originalFile.toPath(), backupFile.toPath(), 
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            System.err.println("Warning: Could not create backup for " + filename + ": " + e.getMessage());
        }
    }
    
    /**
     * Restores file from backup
     */
    private void restoreBackup(String filename) {
        try {
            File backupFile = new File(DATA_DIR + File.separator + filename + ".backup");
            if (backupFile.exists()) {
                File originalFile = new File(DATA_DIR + File.separator + filename);
                Files.copy(backupFile.toPath(), originalFile.toPath(), 
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                System.out.println("Restored " + filename + " from backup");
            }
        } catch (IOException e) {
            System.err.println("Error restoring backup for " + filename + ": " + e.getMessage());
        }
    }
    
    /**
     * Prevents duplicate data by checking existing records
     */
    public boolean isDuplicateUser(String email) {
        List<User> existingUsers = loadUsers();
        return existingUsers.stream()
            .anyMatch(user -> user.getEmail().equalsIgnoreCase(email));
    }
    
    /**
     * Prevents duplicate salon by checking existing records
     */
    public boolean isDuplicateSalon(String name, String address) {
        List<Salon> existingSalons = loadSalons();
        return existingSalons.stream()
            .anyMatch(salon -> salon.getName().equalsIgnoreCase(name) && 
                             salon.getAddress().equalsIgnoreCase(address));
    }
    
    /**
     * Cleans up old backup files
     */
    public void cleanupOldBackups() {
        try {
            File dataDir = new File(DATA_DIR);
            File[] backupFiles = dataDir.listFiles((dir, name) -> name.endsWith(".backup"));
            if (backupFiles != null) {
                for (File backupFile : backupFiles) {
                    // Delete backups older than 7 days
                    long fileAge = System.currentTimeMillis() - backupFile.lastModified();
                    if (fileAge > 7 * 24 * 60 * 60 * 1000) { // 7 days in milliseconds
                        backupFile.delete();
                        System.out.println("Deleted old backup: " + backupFile.getName());
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error cleaning up old backups: " + e.getMessage());
        }
    }
    
    /**
     * Validates CSV file integrity
     */
    public boolean validateCsvFile(String filename) {
        File file = new File(DATA_DIR + File.separator + filename);
        if (!file.exists()) {
            return false;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // Header
            if (line == null || line.trim().isEmpty()) {
                return false;
            }
            
            int lineCount = 1;
            while ((line = reader.readLine()) != null) {
                lineCount++;
                if (line.trim().isEmpty()) {
                    System.err.println("Warning: Empty line " + lineCount + " in " + filename);
                }
            }
            
            System.out.println("CSV file " + filename + " validated successfully (" + lineCount + " lines)");
            return true;
        } catch (IOException e) {
            System.err.println("Error validating " + filename + ": " + e.getMessage());
            return false;
        }
    }
}

