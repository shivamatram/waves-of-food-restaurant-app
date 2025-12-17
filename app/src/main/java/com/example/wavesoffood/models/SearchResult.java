package com.example.wavesoffood.models;

public class SearchResult {
    public enum Type {
        RESTAURANT, FOOD_ITEM, CUISINE
    }

    private String id;
    private String title;
    private String subtitle;
    private String imageUrl;
    private Type type;
    private float rating;
    private String category;
    private String restaurantId;
    private String restaurantName;
    private double price;
    private boolean isVeg;
    private String deliveryTime;
    private String distance;

    // Constructors
    public SearchResult() {}

    public SearchResult(String id, String title, String subtitle, Type type) {
        this.id = id;
        this.title = title;
        this.subtitle = subtitle;
        this.type = type;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getSubtitle() { return subtitle; }
    public void setSubtitle(String subtitle) { this.subtitle = subtitle; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public Type getType() { return type; }
    public void setType(Type type) { this.type = type; }

    public float getRating() { return rating; }
    public void setRating(float rating) { this.rating = rating; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getRestaurantId() { return restaurantId; }
    public void setRestaurantId(String restaurantId) { this.restaurantId = restaurantId; }

    public String getRestaurantName() { return restaurantName; }
    public void setRestaurantName(String restaurantName) { this.restaurantName = restaurantName; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public boolean isVeg() { return isVeg; }
    public void setVeg(boolean veg) { isVeg = veg; }

    public String getDeliveryTime() { return deliveryTime; }
    public void setDeliveryTime(String deliveryTime) { this.deliveryTime = deliveryTime; }

    public String getDistance() { return distance; }
    public void setDistance(String distance) { this.distance = distance; }

    // Helper methods
    public String getFormattedPrice() {
        if (price <= 0) return "";
        return "₹" + String.format("%.0f", price);
    }

    public String getFormattedRating() {
        return String.format("%.1f", rating);
    }

    public boolean matchesQuery(String query) {
        if (query == null || query.trim().isEmpty()) return true;
        
        String lowerQuery = query.toLowerCase();
        return (title != null && title.toLowerCase().contains(lowerQuery)) ||
               (subtitle != null && subtitle.toLowerCase().contains(lowerQuery)) ||
               (category != null && category.toLowerCase().contains(lowerQuery)) ||
               (restaurantName != null && restaurantName.toLowerCase().contains(lowerQuery));
    }
}
