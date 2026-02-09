package com.velvethour.data;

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

/**
 * Service class for handling CSV file persistence for all application data.
 * Manages separate CSV files for users, salons, bookings, and related data.
 */
public class DataPersistenceService {
    
    private static final String DATA_DIR = "data";
    private static final String USERS_FILE = "users.csv";
    private static final String SALONS_FILE = "salons.csv";
    private static final String BOOKINGS_FILE = "bookings.csv";
    private static final String SERVICES_FILE = "services.csv";
    private static final String STYLISTS_FILE = "stylists.csv";
    private static final String PRODUCTS_FILE = "products.csv";
    private static final String PAYMENTS_FILE = "payments.csv";
    private static final String LOYALTY_POINTS_FILE = "loyalty_points.csv";
    private static final String MEMBERSHIPS_FILE = "memberships.csv";
    private static final String LOYALTY_TRANSACTIONS_FILE = "loyalty_transactions.csv";
    private static final String PREFERRED_STYLISTS_FILE = "preferred_stylists.csv";
    private static final String REVIEWS_FILE = "reviews.csv";
    private static final String DISCOUNTS_FILE = "discounts.csv";
    private static final String SALON_MANAGERS_FILE = "salon_managers.csv";
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    private static DataPersistenceService instance;
    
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

    /**
     * Resolves a data file by checking common fallback paths to be resilient to different run directories.
     */
    private File resolveFile(String filename) {
        String sep = File.separator;
        String[] candidates = new String[] {
            DATA_DIR + sep + filename,
            "." + sep + DATA_DIR + sep + filename,
            ".." + sep + DATA_DIR + sep + filename,
            "VelvetHour" + sep + DATA_DIR + sep + filename
        };
        for (String path : candidates) {
            File f = new File(path);
            if (f.exists()) return f;
        }
        // Fallback to default path even if it does not exist
        return new File(DATA_DIR + sep + filename);
    }
    
    // ========== USER DATA PERSISTENCE ==========
    
    /**
     * Saves all users to CSV file
     */
    public void saveUsers(List<User> users) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(DATA_DIR + File.separator + USERS_FILE))) {
            // Write header
            writer.println("userId,name,email,password,location,contactNumber,userType,salonId");
            
            for (User user : users) {
                String salonId = "";
                if (user instanceof SalonManager) {
                    salonId = ((SalonManager) user).getSalonId();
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
        } catch (IOException e) {
            System.err.println("Error saving users: " + e.getMessage());
        }
    }
    
    /**
     * Loads all users from CSV file
     */
    public List<User> loadUsers() {
        return loadUsers(new ArrayList<>());
    }

    /**
     * Loads all users from CSV file and links SalonManager instances to Salon objects when possible.
     */
    public List<User> loadUsers(List<Salon> salons) {
        Map<String, User> emailToUser = new LinkedHashMap<>();
        File file = resolveFile(USERS_FILE);

        if (!file.exists()) {
            System.err.println(" users.csv not found at: " + file.getPath());
            return new ArrayList<>();
        }

        Map<String, Salon> salonMap = salons.stream().collect(Collectors.toMap(Salon::getSalonId, s -> s));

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
                        Salon linked = salonMap.getOrDefault(salonId, null);
                        user = new SalonManager(name, email, password, location, contactNumber, linked);
                    }
                    user.setUserId(userId);
                    String key = email != null ? email.toLowerCase() : (name + "|" + contactNumber);
                    emailToUser.putIfAbsent(key, user);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading users: " + e.getMessage());
        }

        return new ArrayList<>(emailToUser.values());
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
        File file = resolveFile(SALONS_FILE);
        
        if (!file.exists()) {
            System.err.println(" salons.csv not found at: " + file.getPath());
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
        File file = resolveFile(BOOKINGS_FILE);
        
        if (!file.exists()) {
            System.err.println(" bookings.csv not found at: " + file.getPath());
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
        File file = resolveFile(LOYALTY_POINTS_FILE);
        
        if (!file.exists()) {
            System.err.println(" loyalty_points.csv not found at: " + file.getPath());
            return;
        }
        
        Map<String, Customer> customerMap = customers.stream()
            .collect(Collectors.toMap(Customer::getUserId, c -> c));
        // Keep latest record per customer
        Map<String, String[]> latest = new HashMap<>();
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // Skip header
            while ((line = reader.readLine()) != null) {
                String[] fields = parseCsvLine(line);
                if (fields.length >= 6) {
                    String customerId = fields[0];
                    try {
                        LocalDateTime ts = LocalDateTime.parse(fields[5], DATETIME_FORMATTER);
                        String[] prev = latest.get(customerId);
                        if (prev == null) {
                            latest.put(customerId, fields);
                        } else {
                            LocalDateTime prevTs = LocalDateTime.parse(prev[5], DATETIME_FORMATTER);
                            if (ts.isAfter(prevTs)) latest.put(customerId, fields);
                        }
                    } catch (Exception ignored) {}
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading loyalty points: " + e.getMessage());
        }

        for (Map.Entry<String, String[]> entry : latest.entrySet()) {
            String customerId = entry.getKey();
            String[] f = entry.getValue();
            try {
                String loyaltyId = f[1];
                int currentPoints = Integer.parseInt(f[2]);
                int totalEarned = Integer.parseInt(f[3]);
                int totalRedeemed = Integer.parseInt(f[4]);
                LocalDateTime lastUpdated = LocalDateTime.parse(f[5], DATETIME_FORMATTER);
                Customer customer = customerMap.get(customerId);
                if (customer != null) {
                    LoyaltyPoints lp = customer.getLoyaltyPoints();
                    if (lp != null) {
                        lp.setLoyaltyId(loyaltyId);
                        lp.setCurrentPoints(currentPoints);
                        lp.setTotalEarned(totalEarned);
                        lp.setTotalRedeemed(totalRedeemed);
                        lp.setLastUpdated(lastUpdated);
                    }
                }
            } catch (Exception ignored) {}
        }
    }
    
    // ========== MEMBERSHIP PERSISTENCE ==========
    
    /**
     * Saves membership data
     */
    public void saveMemberships(List<Customer> customers) {
        File target = resolveFile(MEMBERSHIPS_FILE);
        try {
            // Ensure parent dir exists for the target file
            File parent = target.getParentFile();
            if (parent != null && !parent.exists()) parent.mkdirs();
        } catch (Exception ignored) {}
        try (PrintWriter writer = new PrintWriter(new FileWriter(target))) {
            writer.println("customerId,membershipId,status,startDate,expiryDate,lastPaymentDate,totalBookings,totalSpent,autoRenewal");
            
            for (Customer customer : customers) {
                Membership membership = customer.getMembership();
                if (membership != null) {
                    // Null-safe date formatting
                    String start = membership.getStartDate() != null ? membership.getStartDate().format(DATE_FORMATTER) : "";
                    String expiry = membership.getExpiryDate() != null ? membership.getExpiryDate().format(DATE_FORMATTER) : "";
                    String lastPayment = membership.getLastPaymentDate() != null ? membership.getLastPaymentDate().format(DATE_FORMATTER) : "";

                    // totalSpent is stored as a double in Membership
                    double totalSpent = membership.getTotalSpent();

                    writer.println(String.format("%s,%s,%s,%s,%s,%s,%d,%.2f,%b",
                        customer.getUserId(),
                        membership.getMembershipId(),
                        membership.getStatus().name(),
                        start,
                        expiry,
                        lastPayment,
                        membership.getTotalBookings(),
                        totalSpent,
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
        File file = resolveFile(MEMBERSHIPS_FILE);
        
        if (!file.exists()) {
            System.err.println(" memberships.csv not found at: " + file.getPath());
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
        File file = resolveFile(PREFERRED_STYLISTS_FILE);
        
        if (!file.exists()) {
            System.err.println(" preferred_stylists.csv not found at: " + file.getPath());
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
        // Persist catalog so subsequent runs can load services/stylists/products from CSV
        saveProducts(salons);
        saveServices(salons);
        saveStylists(salons);
        // Persist reviews, discounts and salon manager metadata
        saveReviews(salons);
        saveDiscounts(salons);
        saveSalonManagers(users);
    }
    
    /**
     * Loads all application data from CSV files
     */
    public DataContainer loadAllData() {
        // Load salons first so we can link salon managers to Salon objects when loading users
        List<Salon> salons = loadSalons();

        // Populate salons with catalog data before loading users/bookings
        loadServices(salons);
        loadStylists(salons);
        loadProducts(salons);

        // Deduplicate salons by (name,address), keep the instance with richer catalog
        salons = deduplicateAndPrioritizeSalons(salons);

        // Load users after salons so SalonManager instances can be linked to Salon objects
        List<User> users = loadUsers(salons);

        List<Booking> bookings = loadBookings(users, salons);

        List<Customer> customers = users.stream()
            .filter(u -> u instanceof Customer)
            .map(u -> (Customer) u)
            .collect(Collectors.toList());

        loadLoyaltyPoints(customers);
        loadMemberships(customers);
        loadPreferredStylists(customers, salons);
        // Load discounts and reviews (if present)
        loadDiscounts(salons);
        loadReviews(salons, users);

        return new DataContainer(users, salons, bookings);
    }

    private List<Salon> deduplicateAndPrioritizeSalons(List<Salon> salons) {
        Map<String, Salon> best = new LinkedHashMap<>();
        for (Salon s : salons) {
            String key = (s.getName() + "|" + s.getAddress()).toLowerCase();
            Salon existing = best.get(key);
            if (existing == null) {
                best.put(key, s);
            } else {
                int scoreExisting = existing.getServices().size() + existing.getStylists().size() + existing.getProducts().size();
                int scoreNew = s.getServices().size() + s.getStylists().size() + s.getProducts().size();
                if (scoreNew > scoreExisting) best.put(key, s);
            }
        }
        List<Salon> result = new ArrayList<>(best.values());
        result.sort((a, b) -> Integer.compare(
            (b.getServices().size() + b.getStylists().size()),
            (a.getServices().size() + a.getStylists().size())));
        return result;
    }

    // ========== CATALOG LOADERS (SERVICES / STYLISTS / PRODUCTS) ==========

    private void loadServices(List<Salon> salons) {
        File file = resolveFile(SERVICES_FILE);
        if (!file.exists()) return;

        Map<String, Salon> salonMap = salons.stream()
            .collect(Collectors.toMap(Salon::getSalonId, s -> s));

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // header
            while ((line = reader.readLine()) != null) {
                String[] f = parseCsvLine(line);
                // serviceId,salonId,name,description,price,durationMinutes
                if (f.length < 6) continue;
                String serviceId = f[0];
                String salonId = f[1];
                String name = unescapeCsv(f[2]);
                String description = unescapeCsv(f[3]);
                double price = 0.0;
                int duration = 0;
                try { price = Double.parseDouble(f[4]); } catch (Exception ignored) {}
                try { duration = Integer.parseInt(f[5]); } catch (Exception ignored) {}

                Salon salon = salonMap.get(salonId);
                if (salon == null) continue;

                Service service = new Service(name, description, price, duration);
                service.setServiceId(serviceId);
                service.setSalon(salon);
                salon.addService(service);
            }
        } catch (IOException e) {
            System.err.println("Error loading services: " + e.getMessage());
        }
    }

    private void loadStylists(List<Salon> salons) {
        File file = resolveFile(STYLISTS_FILE);
        if (!file.exists()) return;

        Map<String, Salon> salonMap = salons.stream()
            .collect(Collectors.toMap(Salon::getSalonId, s -> s));

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // header
            while ((line = reader.readLine()) != null) {
                String[] f = parseCsvLine(line);
                // stylistId,salonId,name,specialization,experienceYears,rating
                if (f.length < 4) continue;
                String stylistId = f[0];
                String salonId = f[1];
                String name = unescapeCsv(f[2]);
                String specialization = unescapeCsv(f[3]);

                Salon salon = salonMap.get(salonId);
                if (salon == null) continue;

                Stylist stylist = new Stylist(name, specialization, salonId);
                stylist.setStylistId(stylistId);
                salon.addStylist(stylist);
            }
        } catch (IOException e) {
            System.err.println("Error loading stylists: " + e.getMessage());
        }
    }

    private void loadProducts(List<Salon> salons) {
        File file = resolveFile(PRODUCTS_FILE);
        if (!file.exists()) return;

        Map<String, Salon> salonMap = salons.stream()
            .collect(Collectors.toMap(Salon::getSalonId, s -> s));

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // header
            while ((line = reader.readLine()) != null) {
                String[] f = parseCsvLine(line);
                // productId,salonId,name,description,price,stockQuantity
                if (f.length < 6) continue;
                String productId = f[0];
                String salonId = f[1];
                String name = unescapeCsv(f[2]);
                String description = unescapeCsv(f[3]);
                double price = 0.0;
                int stock = 0;
                try { price = Double.parseDouble(f[4]); } catch (Exception ignored) {}
                try { stock = Integer.parseInt(f[5]); } catch (Exception ignored) {}

                Salon salon = salonMap.get(salonId);
                if (salon == null) continue;

                Product product = new Product(name, description, price, stock);
                product.setProductId(productId);
                salon.getProducts().add(product);
            }
        } catch (IOException e) {
            System.err.println("Error loading products: " + e.getMessage());
        }
    }

    // ========== CATALOG SAVERS (SERVICES / STYLISTS / PRODUCTS) ==========

    private void saveProducts(List<Salon> salons) {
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

    // ========== REVIEWS PERSISTENCE ==========

    private void saveReviews(List<Salon> salons) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(DATA_DIR + File.separator + REVIEWS_FILE))) {
            writer.println("reviewId,customerId,salonId,serviceId,stylistId,overallRating,serviceRating,cleanlinessRating,staffRating,atmosphereRating,valueRating,comment,tags,reviewDate,isVerified,helpfulVotes,isFeatured,response,responseDate");
            for (Salon salon : salons) {
                for (com.velvethour.model.engagement.Review review : salon.getReviews()) {
                    String tags = String.join(";", review.getTags());
                    writer.println(String.format("%s,%s,%s,%s,%s,%d,%d,%d,%d,%d,%d,%s,%s,%s,%b,%d,%b,%s,%s",
                        review.getReviewId(),
                        review.getCustomer() != null ? review.getCustomer().getUserId() : "",
                        review.getSalon() != null ? review.getSalon().getSalonId() : salon.getSalonId(),
                        review.getService() != null ? review.getService().getServiceId() : "",
                        review.getStylist() != null ? review.getStylist().getStylistId() : "",
                        review.getOverallRating(),
                        review.getServiceRating(),
                        review.getCleanlinessRating(),
                        review.getStaffRating(),
                        review.getAtmosphereRating(),
                        review.getValueRating(),
                        escapeCsv(review.getComment()),
                        escapeCsv(tags),
                        review.getReviewDate() != null ? review.getReviewDate().format(DATETIME_FORMATTER) : "",
                        review.isVerified(),
                        review.getHelpfulVotes(),
                        review.isFeatured(),
                        escapeCsv(review.getResponse() == null ? "" : review.getResponse()),
                        review.getResponseDate() != null ? review.getResponseDate().format(DATETIME_FORMATTER) : ""
                    ));
                }
            }
        } catch (IOException e) {
            System.err.println("Error saving reviews: " + e.getMessage());
        }
    }

    private void loadReviews(List<Salon> salons, List<User> users) {
        File file = resolveFile(REVIEWS_FILE);
        if (!file.exists()) return;

        Map<String, Customer> customerMap = users.stream()
            .filter(u -> u instanceof Customer)
            .map(u -> (Customer) u)
            .collect(Collectors.toMap(Customer::getUserId, c -> c));

        Map<String, Salon> salonMap = salons.stream()
            .collect(Collectors.toMap(Salon::getSalonId, s -> s));

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // header
            while ((line = reader.readLine()) != null) {
                String[] f = parseCsvLine(line);
                if (f.length < 13) continue;
                String reviewId = f[0];
                String customerId = f[1];
                String salonId = f[2];
                String serviceId = f[3];
                String stylistId = f[4];
                int overall = 1;
                try { overall = Integer.parseInt(f[5]); } catch (Exception ignored) {}
                int serviceR = 0, clean = 0, staff = 0, atmos = 0, value = 0;
                try { serviceR = Integer.parseInt(f[6]); } catch (Exception ignored) {}
                try { clean = Integer.parseInt(f[7]); } catch (Exception ignored) {}
                try { staff = Integer.parseInt(f[8]); } catch (Exception ignored) {}
                try { atmos = Integer.parseInt(f[9]); } catch (Exception ignored) {}
                try { value = Integer.parseInt(f[10]); } catch (Exception ignored) {}
                String comment = unescapeCsv(f[11]);
                String tagsRaw = f.length > 12 ? unescapeCsv(f[12]) : "";
                String dateRaw = f.length > 13 ? f[13] : "";

                Customer customer = customerMap.get(customerId);
                Salon salon = salonMap.get(salonId);
                if (customer == null || salon == null) continue;

                Service service = salon.getServices().stream().filter(s -> s.getServiceId().equals(serviceId)).findFirst().orElse(null);
                Stylist stylist = salon.getStylists().stream().filter(s -> s.getStylistId().equals(stylistId)).findFirst().orElse(null);

                com.velvethour.model.engagement.Review review = new com.velvethour.model.engagement.Review(customer, salon, service, stylist, overall, comment);
                review.setReviewId(reviewId);
                if (!dateRaw.isEmpty()) {
                    try { review.setReviewDate(LocalDateTime.parse(dateRaw, DATETIME_FORMATTER)); } catch (Exception ignored) {}
                }
                review.setDetailedRatings(serviceR, clean, staff, atmos, value);
                if (tagsRaw != null && !tagsRaw.isEmpty()) {
                    String[] tags = tagsRaw.split(";");
                    for (String t : tags) if (!t.isEmpty()) review.addTag(t);
                }
                salon.addReview(review);
            }
        } catch (IOException e) {
            System.err.println("Error loading reviews: " + e.getMessage());
        }
    }

    // ========== DISCOUNTS PERSISTENCE ==========

    private void saveDiscounts(List<Salon> salons) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(DATA_DIR + File.separator + DISCOUNTS_FILE))) {
            writer.println("discountId,salonId,discountName,discountAmount,discountPercentage,minimumAmount,validFrom,validTo,isActive,maxUses,currentUses,applicableServiceIds,description");
            for (Salon salon : salons) {
                List<com.velvethour.model.discount.SalonSpecificDiscount> discounts = salon.getDiscounts();
                if (discounts == null) continue;
                for (com.velvethour.model.discount.SalonSpecificDiscount d : discounts) {
                    String services = String.join(";", d.getApplicableServiceIds());
                    writer.println(String.format("%s,%s,%s,%.2f,%.2f,%.2f,%s,%s,%b,%d,%d,%s,%s",
                        d.getDiscountId(),
                        salon.getSalonId(),
                        escapeCsv(d.getDiscountName()),
                        d.getDiscountAmount(),
                        d.getDiscountPercentage(),
                        d.getMinimumAmount(),
                        d.getStartDate() != null ? d.getStartDate().toString() : "",
                        d.getEndDate() != null ? d.getEndDate().toString() : "",
                        d.isActive(),
                        d.getMaxUses(),
                        d.getCurrentUses(),
                        escapeCsv(services),
                        escapeCsv(d.getDescription() == null ? "" : d.getDescription())
                    ));
                }
            }
        } catch (IOException e) {
            System.err.println("Error saving discounts: " + e.getMessage());
        }
    }

    private void loadDiscounts(List<Salon> salons) {
        File file = resolveFile(DISCOUNTS_FILE);
        if (!file.exists()) return;

        Map<String, Salon> salonMap = salons.stream().collect(Collectors.toMap(Salon::getSalonId, s -> s));

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // header
            while ((line = reader.readLine()) != null) {
                String[] f = parseCsvLine(line);
                if (f.length < 8) continue;
                String discountId = f[0];
                String salonId = f[1];
                String name = unescapeCsv(f[2]);
                double amount = 0; try { amount = Double.parseDouble(f[3]); } catch (Exception ignored) {}
                double percent = 0; try { percent = Double.parseDouble(f[4]); } catch (Exception ignored) {}
                double min = 0; try { min = Double.parseDouble(f[5]); } catch (Exception ignored) {}
                java.time.LocalDate from = null; try { from = f[6].isEmpty() ? null : java.time.LocalDate.parse(f[6]); } catch (Exception ignored) {}
                java.time.LocalDate to = null; try { to = f[7].isEmpty() ? null : java.time.LocalDate.parse(f[7]); } catch (Exception ignored) {}
                boolean isActive = f.length > 8 ? Boolean.parseBoolean(f[8]) : true;
                int maxUses = f.length > 9 ? Integer.parseInt(f[9]) : -1;
                // skip currentUses (f[10])
                String servicesRaw = f.length > 11 ? unescapeCsv(f[11]) : "";
                String desc = f.length > 12 ? unescapeCsv(f[12]) : "";

                Salon salon = salonMap.get(salonId);
                if (salon == null) continue;

                com.velvethour.model.discount.SalonSpecificDiscount sd;
                if (percent > 0) {
                    sd = new com.velvethour.model.discount.SalonSpecificDiscount(salon, name, percent, min, from, to, true);
                } else {
                    sd = new com.velvethour.model.discount.SalonSpecificDiscount(salon, name, amount, min, from, to);
                }
                sd.setDiscountName(name);
                sd.setDiscountPercentage(percent);
                sd.setStartDate(from);
                sd.setEndDate(to);
                sd.setDescription(desc);
                sd.setMaxUses(maxUses);
                if (!isActive) sd.deactivate();

                if (!servicesRaw.isEmpty()) {
                    String[] sids = servicesRaw.split(";");
                    for (String sid : sids) if (!sid.isEmpty()) sd.addApplicableService(sid);
                }

                salon.addDiscount(sd);
            }
        } catch (IOException e) {
            System.err.println("Error loading discounts: " + e.getMessage());
        }
    }

    // ========== SALON MANAGERS PERSISTENCE ==========

    private void saveSalonManagers(List<User> users) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(DATA_DIR + File.separator + SALON_MANAGERS_FILE))) {
            writer.println("managerId,name,email,password,location,contactNumber,salonId,joinDate,experience,specialization");
            for (User user : users) {
                if (user instanceof com.velvethour.model.user.SalonManager) {
                    com.velvethour.model.user.SalonManager m = (com.velvethour.model.user.SalonManager) user;
                    String salonId = m.getSalon() != null ? m.getSalon().getSalonId() : "";
                    writer.println(String.format("%s,%s,%s,%s,%s,%s,%s,%s,%d,%s",
                        m.getUserId(),
                        escapeCsv(m.getName()),
                        escapeCsv(m.getEmail()),
                        escapeCsv(m.getPassword()),
                        escapeCsv(m.getLocation()),
                        escapeCsv(m.getContactNumber()),
                        salonId,
                        java.time.LocalDate.now().toString(),
                        5,
                        "Salon Management"
                    ));
                }
            }
        } catch (IOException e) {
            System.err.println("Error saving salon managers: " + e.getMessage());
        }
    }

    private void saveServices(List<Salon> salons) {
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

    private void saveStylists(List<Salon> salons) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(DATA_DIR + File.separator + STYLISTS_FILE))) {
            writer.println("stylistId,salonId,name,specialization");
            for (Salon salon : salons) {
                for (Stylist stylist : salon.getStylists()) {
                    writer.println(String.format("%s,%s,%s,%s",
                        stylist.getStylistId(),
                        salon.getSalonId(),
                        escapeCsv(stylist.getName()),
                        escapeCsv(stylist.getSpecialization())
                    ));
                }
            }
        } catch (IOException e) {
            System.err.println("Error saving stylists: " + e.getMessage());
        }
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
}

