package com.velvethour.model.order;

import com.velvethour.model.salon.Product;
import com.velvethour.model.salon.Salon;
import com.velvethour.model.user.Customer;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a product order placed by a customer.
 */
public class ProductOrder {
    private String orderId;
    private Customer customer;
    private Salon salon;
    private List<OrderItem> items;
    private LocalDateTime orderDate;
    private LocalDateTime deliveryDate;
    private OrderStatus status;
    private double subtotal;
    private double discountAmount;
    private double totalAmount;
    private String deliveryAddress;
    private String notes;

    public ProductOrder(Customer customer, Salon salon) {
        this.orderId = java.util.UUID.randomUUID().toString();
        this.customer = customer;
        this.salon = salon;
        this.items = new ArrayList<>();
        this.orderDate = LocalDateTime.now();
        this.status = OrderStatus.PENDING;
        this.subtotal = 0.0;
        this.discountAmount = 0.0;
        this.totalAmount = 0.0;
    }

    /**
     * Adds a product to the order.
     * @param product Product to add
     * @param quantity Quantity to order
     * @return true if added successfully, false if insufficient stock
     */
    public boolean addProduct(Product product, int quantity) {
        if (product.getStock() < quantity) {
            return false;
        }

        // Check if product already exists in order
        for (OrderItem item : items) {
            if (item.getProduct().getProductId().equals(product.getProductId())) {
                item.setQuantity(item.getQuantity() + quantity);
                calculateTotals();
                return true;
            }
        }

        // Add new item
        OrderItem newItem = new OrderItem(product, quantity);
        items.add(newItem);
        calculateTotals();
        return true;
    }

    /**
     * Removes a product from the order.
     * @param productId Product ID to remove
     * @return true if removed successfully, false if not found
     */
    public boolean removeProduct(String productId) {
        boolean removed = items.removeIf(item -> item.getProduct().getProductId().equals(productId));
        if (removed) {
            calculateTotals();
        }
        return removed;
    }

    /**
     * Updates the quantity of a product in the order.
     * @param productId Product ID to update
     * @param newQuantity New quantity
     * @return true if updated successfully, false if product not found or insufficient stock
     */
    public boolean updateProductQuantity(String productId, int newQuantity) {
        for (OrderItem item : items) {
            if (item.getProduct().getProductId().equals(productId)) {
                if (item.getProduct().getStock() < newQuantity) {
                    return false;
                }
                item.setQuantity(newQuantity);
                calculateTotals();
                return true;
            }
        }
        return false;
    }

    /**
     * Calculates subtotal, discount, and total amounts.
     */
    private void calculateTotals() {
        subtotal = 0.0;
        for (OrderItem item : items) {
            subtotal += item.getTotalPrice();
        }
        
        // Apply discounts (membership, salon-specific, etc.)
        calculateDiscounts();
        
        totalAmount = subtotal - discountAmount;
    }

    /**
     * Calculates discount amounts based on customer membership and salon discounts.
     */
    private void calculateDiscounts() {
        discountAmount = 0.0;
        
        // Apply membership discount on products
        if (customer.getMembership() != null && customer.getMembership().isActive()) {
            for (OrderItem item : items) {
                double itemDiscount = customer.getMembership().getProductDiscount(item.getTotalPrice());
                discountAmount += itemDiscount;
            }
        }
    }

    /**
     * Confirms the order and processes payment.
     * @return true if order confirmed successfully, false otherwise
     */
    public boolean confirmOrder() {
        if (items.isEmpty()) {
            return false;
        }

        // Check stock availability
        for (OrderItem item : items) {
            if (item.getProduct().getStock() < item.getQuantity()) {
                return false;
            }
        }

        // Update stock levels
        for (OrderItem item : items) {
            item.getProduct().updateStock(-item.getQuantity());
        }

        // Update order status
        this.status = OrderStatus.CONFIRMED;
        this.deliveryDate = LocalDateTime.now().plusDays(2); // 2 days delivery

        // Earn loyalty points for the customer
        customer.earnLoyaltyPoints(totalAmount, "product_purchase");

        return true;
    }

    /**
     * Cancels the order and restores stock.
     * @return true if cancelled successfully, false if order cannot be cancelled
     */
    public boolean cancelOrder() {
        if (status == OrderStatus.DELIVERED || status == OrderStatus.CANCELLED) {
            return false;
        }

        // Restore stock levels
        for (OrderItem item : items) {
            item.getProduct().updateStock(item.getQuantity());
        }

        this.status = OrderStatus.CANCELLED;
        return true;
    }

    /**
     * Gets a formatted order summary.
     * @return Formatted order summary string
     */
    public String getOrderSummary() {
        StringBuilder summary = new StringBuilder();
        summary.append("Order ID: ").append(orderId).append("\n");
        summary.append("Salon: ").append(salon.getName()).append("\n");
        summary.append("Customer: ").append(customer.getName()).append("\n");
        summary.append("Order Date: ").append(orderDate.toString()).append("\n");
        summary.append("Status: ").append(status).append("\n");
        summary.append("\nItems:\n");
        
        for (OrderItem item : items) {
            summary.append(" ").append(item.getProduct().getName())
                   .append(" x").append(item.getQuantity())
                   .append(" = $").append(String.format("%.2f", item.getTotalPrice()))
                   .append("\n");
        }
        
        summary.append("\nSubtotal: $").append(String.format("%.2f", subtotal)).append("\n");
        summary.append("Discount: $").append(String.format("%.2f", discountAmount)).append("\n");
        summary.append("Total: $").append(String.format("%.2f", totalAmount)).append("\n");
        
        if (deliveryDate != null) {
            summary.append("Expected Delivery: ").append(deliveryDate.toString()).append("\n");
        }
        
        return summary.toString();
    }

    // Getters and Setters
    public String getOrderId() { return orderId; }
    public Customer getCustomer() { return customer; }
    public Salon getSalon() { return salon; }
    public List<OrderItem> getItems() { return items; }
    public LocalDateTime getOrderDate() { return orderDate; }
    public LocalDateTime getDeliveryDate() { return deliveryDate; }
    public OrderStatus getStatus() { return status; }
    public double getSubtotal() { return subtotal; }
    public double getDiscountAmount() { return discountAmount; }
    public double getTotalAmount() { return totalAmount; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public String getNotes() { return notes; }
    
    public void setDeliveryDate(LocalDateTime deliveryDate) { this.deliveryDate = deliveryDate; }
    public void setStatus(OrderStatus status) { this.status = status; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }
    public void setNotes(String notes) { this.notes = notes; }
}

/**
 * Represents an item in a product order.
 */
class OrderItem {
    private Product product;
    private int quantity;
    private double unitPrice;

    public OrderItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
        this.unitPrice = product.getPrice();
    }

    public double getTotalPrice() {
        return quantity * unitPrice;
    }

    // Getters and Setters
    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public double getUnitPrice() { return unitPrice; }
    
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }
}

/**
 * Enumeration for order status.
 */
enum OrderStatus {
    PENDING,
    CONFIRMED,
    PROCESSING,
    SHIPPED,
    DELIVERED,
    CANCELLED
}

