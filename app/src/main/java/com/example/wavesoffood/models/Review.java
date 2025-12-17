package com.example.wavesoffood.models;

import java.util.HashMap;
import java.util.Map;

public class Review {
    private String reviewId;
    private String userId;
    private String userName;
    private String userImage;
    private String restaurantId;
    private String orderId;
    private double rating;
    private String comment;
    private long reviewDate;
    private boolean isVerifiedPurchase;
    private int helpfulCount;
    private String restaurantReply;
    private long replyDate;

    // Constructors
    public Review() {}

    public Review(String userId, String userName, String restaurantId, double rating, String comment) {
        this.userId = userId;
        this.userName = userName;
        this.restaurantId = restaurantId;
        this.rating = rating;
        this.comment = comment;
        this.reviewDate = System.currentTimeMillis();
        this.helpfulCount = 0;
        this.isVerifiedPurchase = false;
    }

    // Getters and Setters
    public String getReviewId() { return reviewId; }
    public void setReviewId(String reviewId) { this.reviewId = reviewId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getUserImage() { return userImage; }
    public void setUserImage(String userImage) { this.userImage = userImage; }

    public String getRestaurantId() { return restaurantId; }
    public void setRestaurantId(String restaurantId) { this.restaurantId = restaurantId; }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public long getReviewDate() { return reviewDate; }
    public void setReviewDate(long reviewDate) { this.reviewDate = reviewDate; }

    public boolean isVerifiedPurchase() { return isVerifiedPurchase; }
    public void setVerifiedPurchase(boolean verifiedPurchase) { isVerifiedPurchase = verifiedPurchase; }

    public int getHelpfulCount() { return helpfulCount; }
    public void setHelpfulCount(int helpfulCount) { this.helpfulCount = helpfulCount; }

    public String getRestaurantReply() { return restaurantReply; }
    public void setRestaurantReply(String restaurantReply) { this.restaurantReply = restaurantReply; }

    public long getReplyDate() { return replyDate; }
    public void setReplyDate(long replyDate) { this.replyDate = replyDate; }

    // Helper methods
    public String getFormattedRating() {
        return String.format("%.1f", rating);
    }

    public String getFormattedDate() {
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault());
        return sdf.format(new java.util.Date(reviewDate));
    }

    public String getTimeAgo() {
        long now = System.currentTimeMillis();
        long diff = now - reviewDate;
        
        long seconds = diff / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;
        
        if (days > 0) {
            return days + " day" + (days > 1 ? "s" : "") + " ago";
        } else if (hours > 0) {
            return hours + " hour" + (hours > 1 ? "s" : "") + " ago";
        } else if (minutes > 0) {
            return minutes + " minute" + (minutes > 1 ? "s" : "") + " ago";
        } else {
            return "Just now";
        }
    }

    public boolean hasReply() {
        return restaurantReply != null && !restaurantReply.trim().isEmpty();
    }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("reviewId", reviewId);
        map.put("userId", userId);
        map.put("userName", userName);
        map.put("userImage", userImage);
        map.put("restaurantId", restaurantId);
        map.put("orderId", orderId);
        map.put("rating", rating);
        map.put("comment", comment);
        map.put("reviewDate", reviewDate);
        map.put("isVerifiedPurchase", isVerifiedPurchase);
        map.put("helpfulCount", helpfulCount);
        map.put("restaurantReply", restaurantReply);
        map.put("replyDate", replyDate);
        return map;
    }
}
