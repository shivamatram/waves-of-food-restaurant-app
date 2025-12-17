package com.example.wavesoffood.models;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Cart {
    private String cartId;
    private String userId;
    private String restaurantId;
    private String restaurantName;
    private List<CartItem> items;
    private double subtotal;
    private double deliveryFee;
    private double taxes;
    private double discount;
    private double totalAmount;
    private String appliedCouponCode;
    private long lastUpdated;

    // Constructors
    public Cart() {
        this.items = new ArrayList<>();
        this.lastUpdated = System.currentTimeMillis();
    }

    public Cart(String userId, String restaurantId, String restaurantName) {
        this.userId = userId;
        this.restaurantId = restaurantId;
        this.restaurantName = restaurantName;
        this.items = new ArrayList<>();
        this.lastUpdated = System.currentTimeMillis();
    }

    // Getters and Setters
    public String getCartId() { return cartId; }
    public void setCartId(String cartId) { this.cartId = cartId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getRestaurantId() { return restaurantId; }
    public void setRestaurantId(String restaurantId) { this.restaurantId = restaurantId; }

    public String getRestaurantName() { return restaurantName; }
    public void setRestaurantName(String restaurantName) { this.restaurantName = restaurantName; }

    public List<CartItem> getItems() { return items; }
    public void setItems(List<CartItem> items) { 
        this.items = items;
        calculateTotals();
    }

    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }

    public double getDeliveryFee() { return deliveryFee; }
    public void setDeliveryFee(double deliveryFee) { this.deliveryFee = deliveryFee; }

    public double getTaxes() { return taxes; }
    public void setTaxes(double taxes) { this.taxes = taxes; }

    public double getDiscount() { return discount; }
    public void setDiscount(double discount) { this.discount = discount; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public String getAppliedCouponCode() { return appliedCouponCode; }
    public void setAppliedCouponCode(String appliedCouponCode) { this.appliedCouponCode = appliedCouponCode; }

    public long getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(long lastUpdated) { this.lastUpdated = lastUpdated; }

    // Cart operations
    public void addItem(CartItem item) {
        // Check if item already exists
        for (CartItem existingItem : items) {
            if (existingItem.getItemId().equals(item.getItemId()) && 
                existingItem.getCustomizations().equals(item.getCustomizations())) {
                existingItem.setQuantity(existingItem.getQuantity() + item.getQuantity());
                calculateTotals();
                updateTimestamp();
                return;
            }
        }
        
        // Add new item
        items.add(item);
        calculateTotals();
        updateTimestamp();
    }

    public void removeItem(String itemId) {
        items.removeIf(item -> item.getItemId().equals(itemId));
        calculateTotals();
        updateTimestamp();
    }

    public void updateItemQuantity(String itemId, int quantity) {
        for (CartItem item : items) {
            if (item.getItemId().equals(itemId)) {
                if (quantity <= 0) {
                    removeItem(itemId);
                } else {
                    item.setQuantity(quantity);
                    calculateTotals();
                    updateTimestamp();
                }
                return;
            }
        }
    }

    public void clearCart() {
        items.clear();
        subtotal = 0;
        deliveryFee = 0;
        taxes = 0;
        discount = 0;
        totalAmount = 0;
        appliedCouponCode = null;
        updateTimestamp();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public int getTotalItemCount() {
        int count = 0;
        for (CartItem item : items) {
            count += item.getQuantity();
        }
        return count;
    }

    public void calculateTotals() {
        subtotal = 0;
        for (CartItem item : items) {
            subtotal += item.getTotalPrice();
        }
        
        // Calculate delivery fee (example: free delivery above ₹300)
        deliveryFee = subtotal >= 300 ? 0 : 40;
        
        // Calculate taxes (example: 5% GST)
        taxes = subtotal * 0.05;
        
        // Calculate total
        totalAmount = subtotal + deliveryFee + taxes - discount;
    }

    public void applyCoupon(Coupon coupon) {
        if (coupon != null && coupon.isValid()) {
            discount = coupon.calculateDiscount(subtotal);
            appliedCouponCode = coupon.getCode();
            
            // Handle free delivery coupon
            if (coupon.getType() == Coupon.CouponType.FREE_DELIVERY) {
                deliveryFee = 0;
            }
            
            calculateTotals();
            updateTimestamp();
        }
    }

    public void removeCoupon() {
        discount = 0;
        appliedCouponCode = null;
        calculateTotals();
        updateTimestamp();
    }

    private void updateTimestamp() {
        lastUpdated = System.currentTimeMillis();
    }

    // Helper methods
    public String getFormattedSubtotal() {
        return "₹" + String.format("%.2f", subtotal);
    }

    public String getFormattedDeliveryFee() {
        return deliveryFee == 0 ? "FREE" : "₹" + String.format("%.2f", deliveryFee);
    }

    public String getFormattedTaxes() {
        return "₹" + String.format("%.2f", taxes);
    }

    public String getFormattedDiscount() {
        return "₹" + String.format("%.2f", discount);
    }

    public String getFormattedTotalAmount() {
        return "₹" + String.format("%.2f", totalAmount);
    }

    public boolean canCheckout() {
        return !isEmpty() && totalAmount > 0;
    }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("cartId", cartId);
        map.put("userId", userId);
        map.put("restaurantId", restaurantId);
        map.put("restaurantName", restaurantName);
        
        List<Map<String, Object>> itemMaps = new ArrayList<>();
        for (CartItem item : items) {
            itemMaps.add(item.toMap());
        }
        map.put("items", itemMaps);
        
        map.put("subtotal", subtotal);
        map.put("deliveryFee", deliveryFee);
        map.put("taxes", taxes);
        map.put("discount", discount);
        map.put("totalAmount", totalAmount);
        map.put("appliedCouponCode", appliedCouponCode);
        map.put("lastUpdated", lastUpdated);
        return map;
    }
}
