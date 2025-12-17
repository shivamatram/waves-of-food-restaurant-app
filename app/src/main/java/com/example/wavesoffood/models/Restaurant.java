package com.example.wavesoffood.models;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Restaurant {
    private String id;
    private String name;
    private String description;
    private String imageUrl;
    private String category;
    private float rating;
    private int reviewCount;
    private String deliveryTime;
    private String distance;
    private double deliveryFee;
    private boolean isOpen;
    private boolean isFavorite;
    private String address;
    private String phone;
    private List<String> cuisineTypes;
    private List<String> offers;
    private double latitude;
    private double longitude;
    private int minOrderAmount;
    private boolean hasDiscount;
    private String discountText;

    // Constructors
    public Restaurant() {}

    public Restaurant(String id, String name, String description, String imageUrl, 
                     String category, float rating, int reviewCount, String deliveryTime, 
                     String distance, double deliveryFee, boolean isOpen) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.imageUrl = imageUrl;
        this.category = category;
        this.rating = rating;
        this.reviewCount = reviewCount;
        this.deliveryTime = deliveryTime;
        this.distance = distance;
        this.deliveryFee = deliveryFee;
        this.isOpen = isOpen;
        this.isFavorite = false;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public float getRating() { return rating; }
    public void setRating(float rating) { this.rating = rating; }

    public int getReviewCount() { return reviewCount; }
    public void setReviewCount(int reviewCount) { this.reviewCount = reviewCount; }

    public String getDeliveryTime() { return deliveryTime; }
    public void setDeliveryTime(String deliveryTime) { this.deliveryTime = deliveryTime; }
    public void setDeliveryTime(int deliveryTime) { this.deliveryTime = deliveryTime + " mins"; }

    public String getDistance() { return distance; }
    public void setDistance(String distance) { this.distance = distance; }
    public void setDistance(double distance) { this.distance = String.format("%.1f km", distance); }

    public double getDeliveryFee() { return deliveryFee; }
    public void setDeliveryFee(double deliveryFee) { this.deliveryFee = deliveryFee; }

    public boolean isOpen() { return isOpen; }
    public void setOpen(boolean open) { isOpen = open; }

    public boolean isFavorite() { return isFavorite; }
    public void setFavorite(boolean favorite) { isFavorite = favorite; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public List<String> getCuisineTypes() { return cuisineTypes; }
    public void setCuisineTypes(List<String> cuisineTypes) { this.cuisineTypes = cuisineTypes; }

    public List<String> getOffers() { return offers; }
    public void setOffers(List<String> offers) { this.offers = offers; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public int getMinOrderAmount() { return minOrderAmount; }
    public void setMinOrderAmount(int minOrderAmount) { this.minOrderAmount = minOrderAmount; }
    public void setMinOrderAmount(double minOrderAmount) { this.minOrderAmount = (int) minOrderAmount; }

    public boolean hasDiscount() { return hasDiscount; }
    public void setHasDiscount(boolean hasDiscount) { this.hasDiscount = hasDiscount; }

    public String getDiscountText() { return discountText; }
    public void setDiscountText(String discountText) { this.discountText = discountText; }

    // Helper methods
    public String getFormattedRating() {
        return String.format("%.1f", rating);
    }

    public String getFormattedDeliveryFee() {
        if (deliveryFee == 0) {
            return "Free delivery";
        }
        return "₹" + String.format("%.0f", deliveryFee) + " delivery";
    }

    public String getStatusText() {
        return isOpen ? "Open" : "Closed";
    }

    public boolean matchesCategory(String category) {
        if ("all".equals(category)) return true;
        return this.category != null && this.category.toLowerCase().contains(category.toLowerCase());
    }

    public boolean matchesSearch(String query) {
        if (query == null || query.trim().isEmpty()) return true;
        
        String lowerQuery = query.toLowerCase();
        return (name != null && name.toLowerCase().contains(lowerQuery)) ||
               (description != null && description.toLowerCase().contains(lowerQuery)) ||
               (category != null && category.toLowerCase().contains(lowerQuery)) ||
               (cuisineTypes != null && cuisineTypes.stream().anyMatch(cuisine -> 
                   cuisine.toLowerCase().contains(lowerQuery)));
    }

    // Firebase integration methods
    public Map<String, Object> toMap() {
        Map<String, Object> result = new HashMap<>();
        result.put("restaurantId", id);
        result.put("name", name);
        result.put("description", description);
        result.put("imageUrl", imageUrl);
        result.put("category", category);
        result.put("rating", rating);
        result.put("reviewCount", reviewCount);
        result.put("deliveryTime", deliveryTime);
        result.put("distance", distance);
        result.put("deliveryFee", deliveryFee);
        result.put("isOpen", isOpen);
        result.put("isFavorite", isFavorite);
        result.put("address", address);
        result.put("phone", phone);
        result.put("cuisineTypes", cuisineTypes);
        result.put("offers", offers);
        result.put("latitude", latitude);
        result.put("longitude", longitude);
        result.put("minOrderAmount", minOrderAmount);
        result.put("hasDiscount", hasDiscount);
        result.put("discountText", discountText);
        return result;
    }

    // Getters for Firebase compatibility
    public String getRestaurantId() { return id; }
    public void setRestaurantId(String restaurantId) { this.id = restaurantId; }
    
    public String getCuisineType() { 
        return cuisineTypes != null && !cuisineTypes.isEmpty() ? cuisineTypes.get(0) : category; 
    }
    public void setCuisineType(String cuisineType) { 
        if (cuisineTypes == null) {
            cuisineTypes = new java.util.ArrayList<>();
        }
        if (!cuisineTypes.contains(cuisineType)) {
            cuisineTypes.add(cuisineType);
        }
    }
    
    public String getOperatingHours() { return "9:00 AM - 11:00 PM"; } // Default hours
    public void setOperatingHours(String hours) { /* Can be expanded later */ }
}
