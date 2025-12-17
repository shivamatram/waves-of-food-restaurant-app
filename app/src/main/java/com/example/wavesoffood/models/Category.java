package com.example.wavesoffood.models;

import java.util.HashMap;
import java.util.Map;

public class Category {
    private String categoryId;
    private String name;
    private String description;
    private String imageUrl;
    private String iconUrl;
    private boolean isActive;
    private int sortOrder;
    private String colorCode;
    private int itemCount;

    // Constructors
    public Category() {}

    public Category(String categoryId, String name, String description) {
        this.categoryId = categoryId;
        this.name = name;
        this.description = description;
        this.isActive = true;
        this.sortOrder = 0;
        this.itemCount = 0;
    }

    public Category(String categoryId, String name, String description, String imageUrl, boolean isActive, int sortOrder) {
        this.categoryId = categoryId;
        this.name = name;
        this.description = description;
        this.imageUrl = imageUrl;
        this.isActive = isActive;
        this.sortOrder = sortOrder;
        this.itemCount = 0;
    }

    // Getters and Setters
    public String getCategoryId() { return categoryId; }
    public void setCategoryId(String categoryId) { this.categoryId = categoryId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getIconUrl() { return iconUrl; }
    public void setIconUrl(String iconUrl) { this.iconUrl = iconUrl; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }

    public String getColorCode() { return colorCode; }
    public void setColorCode(String colorCode) { this.colorCode = colorCode; }

    public int getItemCount() { return itemCount; }
    public void setItemCount(int itemCount) { this.itemCount = itemCount; }

    // Helper methods
    public String getItemCountText() {
        return itemCount + " item" + (itemCount != 1 ? "s" : "");
    }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("categoryId", categoryId);
        map.put("name", name);
        map.put("description", description);
        map.put("imageUrl", imageUrl);
        map.put("iconUrl", iconUrl);
        map.put("isActive", isActive);
        map.put("sortOrder", sortOrder);
        map.put("colorCode", colorCode);
        map.put("itemCount", itemCount);
        return map;
    }
}
