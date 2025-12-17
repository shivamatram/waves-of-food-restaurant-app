package com.example.wavesoffood.models;

import java.util.HashMap;
import java.util.Map;

public class CartItem {
    private String itemId;
    private String name;
    private String description;
    private double price;
    private int quantity;
    private String imageUrl;
    private boolean isVeg;
    private String category;
    private String customizations;
    private double totalPrice;
    private String restaurantId;

    // Constructors
    public CartItem() {}

    public CartItem(String itemId, String name, double price, int quantity) {
        this.itemId = itemId;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.customizations = "";
        calculateTotalPrice();
    }

    public CartItem(MenuItem menuItem, int quantity) {
        this.itemId = menuItem.getItemId();
        this.name = menuItem.getName();
        this.description = menuItem.getDescription();
        this.price = menuItem.getDiscountedPrice();
        this.quantity = quantity;
        this.imageUrl = menuItem.getImageUrl();
        this.isVeg = menuItem.isVeg();
        this.category = menuItem.getCategory();
        this.restaurantId = menuItem.getRestaurantId();
        this.customizations = "";
        calculateTotalPrice();
    }

    // Getters and Setters
    public String getItemId() { return itemId; }
    public void setItemId(String itemId) { this.itemId = itemId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getPrice() { return price; }
    public void setPrice(double price) { 
        this.price = price;
        calculateTotalPrice();
    }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { 
        this.quantity = quantity;
        calculateTotalPrice();
    }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public boolean isVeg() { return isVeg; }
    public void setVeg(boolean veg) { isVeg = veg; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getCustomizations() { return customizations; }
    public void setCustomizations(String customizations) { this.customizations = customizations; }

    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }

    public String getRestaurantId() { return restaurantId; }
    public void setRestaurantId(String restaurantId) { this.restaurantId = restaurantId; }

    // Helper methods
    private void calculateTotalPrice() {
        this.totalPrice = price * quantity;
    }

    public void incrementQuantity() {
        this.quantity++;
        calculateTotalPrice();
    }

    public void decrementQuantity() {
        if (this.quantity > 1) {
            this.quantity--;
            calculateTotalPrice();
        }
    }

    public String getFormattedPrice() {
        return "₹" + String.format("%.2f", price);
    }

    public String getFormattedTotalPrice() {
        return "₹" + String.format("%.2f", totalPrice);
    }

    public String getQuantityText() {
        return String.valueOf(quantity);
    }

    public boolean hasCustomizations() {
        return customizations != null && !customizations.trim().isEmpty();
    }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("itemId", itemId);
        map.put("name", name);
        map.put("description", description);
        map.put("price", price);
        map.put("quantity", quantity);
        map.put("imageUrl", imageUrl);
        map.put("isVeg", isVeg);
        map.put("category", category);
        map.put("customizations", customizations);
        map.put("totalPrice", totalPrice);
        map.put("restaurantId", restaurantId);
        return map;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        CartItem cartItem = (CartItem) obj;
        return itemId.equals(cartItem.itemId) && 
               customizations.equals(cartItem.customizations);
    }

    @Override
    public int hashCode() {
        return itemId.hashCode() + customizations.hashCode();
    }
}
