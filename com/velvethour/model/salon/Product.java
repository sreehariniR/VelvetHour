package com.velvethour.model.salon;

/**
 * Represents a retail product sold by a salon.
 */
public class Product {
    private String productId;
    private String name;
    private String description;
    private double price;
    private int stock;

    public Product(String name, String description, double price, int stock) {
        this.productId = java.util.UUID.randomUUID().toString();
        this.name = name;
        this.description = description;
        this.price = price;
        this.stock = stock;
    }
    
    public Product(String name, double price, String description) {
        this.productId = java.util.UUID.randomUUID().toString();
        this.name = name;
        this.price = price;
        this.description = description;
        this.stock = 0;
    }

    public String getProductDetails() {
        return String.format("%s - %.2f (Stock: %d)\n%s", name, price, stock, description);
    }

    public void updateStock(int quantity) {
        // Use negative quantity for sales
        this.stock += quantity;
    }

    // Getters and Setters
    public String getProductId() { return productId; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public double getPrice() { return price; }
    public int getStock() { return stock; }
    public int getStockQuantity() { return stock; } // Alias for compatibility
    public void setProductId(String productId) { this.productId = productId; }
}

