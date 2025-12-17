package com.example.wavesoffood.models;

public class NotificationItem {
    private String id;
    private String title;
    private String message;
    private String timestamp;
    private String type;
    private boolean isRead;
    private String imageUrl;
    private String actionUrl;

    public NotificationItem() {
        // Default constructor for Firebase
    }

    public NotificationItem(String title, String message, String timestamp, String type, boolean isRead) {
        this.id = String.valueOf(System.currentTimeMillis());
        this.title = title;
        this.message = message;
        this.timestamp = timestamp;
        this.type = type;
        this.isRead = isRead;
    }

    public NotificationItem(String id, String title, String message, String timestamp, String type, boolean isRead) {
        this.id = id;
        this.title = title;
        this.message = message;
        this.timestamp = timestamp;
        this.type = type;
        this.isRead = isRead;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean read) {
        isRead = read;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getActionUrl() {
        return actionUrl;
    }

    public void setActionUrl(String actionUrl) {
        this.actionUrl = actionUrl;
    }

    // Helper methods
    public String getTypeDisplayName() {
        switch (type) {
            case "order_update":
                return "Order Update";
            case "promotional":
                return "Promotion";
            case "new_restaurant":
                return "New Restaurant";
            case "test":
                return "Test";
            default:
                return "Notification";
        }
    }

    public int getTypeColor() {
        switch (type) {
            case "order_update":
                return 0xFF4CAF50; // Green
            case "promotional":
                return 0xFFFF9800; // Orange
            case "new_restaurant":
                return 0xFF2196F3; // Blue
            case "test":
                return 0xFF9C27B0; // Purple
            default:
                return 0xFF757575; // Grey
        }
    }

    public String getTypeIcon() {
        switch (type) {
            case "order_update":
                return "🍽️";
            case "promotional":
                return "🎉";
            case "new_restaurant":
                return "🏪";
            case "test":
                return "🔔";
            default:
                return "📢";
        }
    }
}
