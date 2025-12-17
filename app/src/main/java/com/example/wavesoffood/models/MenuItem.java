package com.example.wavesoffood.models;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MenuItem {
    private String itemId;
    private String restaurantId;
    private String name;
    private String description;
    private double price;
    private String imageUrl;
    private boolean isVeg;
    private String category;
    private boolean isAvailable;
    private double rating;
    private int reviewCount;
    private List<String> ingredients;
    private List<String> allergens;
    private int preparationTime; // in minutes
    private boolean isPopular;
    private boolean isRecommended;
    private double discount; // percentage
    private String spiceLevel; // MILD, MEDIUM, HOT
    private int calories;
    private boolean isBestseller;

    // Constructors
    public MenuItem() {}

    public MenuItem(String itemId, String restaurantId, String name, double price) {
        this.itemId = itemId;
        this.restaurantId = restaurantId;
        this.name = name;
        this.price = price;
        this.isAvailable = true;
        this.rating = 0.0;
        this.reviewCount = 0;
    }

    // Getters and Setters
    public String getItemId() { return itemId; }
    public void setItemId(String itemId) { this.itemId = itemId; }

    public String getRestaurantId() { return restaurantId; }
    public void setRestaurantId(String restaurantId) { this.restaurantId = restaurantId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public boolean isVeg() { return isVeg; }
    public void setVeg(boolean veg) { isVeg = veg; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { isAvailable = available; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public int getReviewCount() { return reviewCount; }
    public void setReviewCount(int reviewCount) { this.reviewCount = reviewCount; }

    public List<String> getIngredients() { return ingredients; }
    public void setIngredients(List<String> ingredients) { this.ingredients = ingredients; }

    public List<String> getAllergens() { return allergens; }
    public void setAllergens(List<String> allergens) { this.allergens = allergens; }

    public int getPreparationTime() { return preparationTime; }
    public void setPreparationTime(int preparationTime) { this.preparationTime = preparationTime; }

    public boolean isPopular() { return isPopular; }
    public void setPopular(boolean popular) { isPopular = popular; }

    public boolean isRecommended() { return isRecommended; }
    public void setRecommended(boolean recommended) { isRecommended = recommended; }

    public double getDiscount() { return discount; }
    public void setDiscount(double discount) { this.discount = discount; }

    public String getSpiceLevel() { return spiceLevel; }
    public void setSpiceLevel(String spiceLevel) { this.spiceLevel = spiceLevel; }

    public int getCalories() { return calories; }
    public void setCalories(int calories) { this.calories = calories; }

    public boolean isBestseller() { return isBestseller; }
    public void setBestseller(boolean bestseller) { isBestseller = bestseller; }

    // Helper methods
    public String getFormattedPrice() {
        return "₹" + String.format("%.2f", price);
    }

    public double getDiscountedPrice() {
        if (discount > 0) {
            return price - (price * discount / 100);
        }
        return price;
    }

    public String getFormattedDiscountedPrice() {
        return "₹" + String.format("%.2f", getDiscountedPrice());
    }

    public String getFormattedRating() {
        return String.format("%.1f", rating);
    }

    public String getPreparationTimeText() {
        return preparationTime + " mins";
    }

    public String getAvailabilityStatus() {
        return isAvailable ? "Available" : "Not Available";
    }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("itemId", itemId);
        map.put("restaurantId", restaurantId);
        map.put("name", name);
        map.put("description", description);
        map.put("price", price);
        map.put("imageUrl", imageUrl);
        map.put("isVeg", isVeg);
        map.put("category", category);
        map.put("isAvailable", isAvailable);
        map.put("rating", rating);
        map.put("reviewCount", reviewCount);
        map.put("ingredients", ingredients);
        map.put("allergens", allergens);
        map.put("preparationTime", preparationTime);
        map.put("isPopular", isPopular);
        map.put("isRecommended", isRecommended);
        map.put("discount", discount);
        map.put("spiceLevel", spiceLevel);
        map.put("calories", calories);
        map.put("isBestseller", isBestseller);
        return map;
    }
}
