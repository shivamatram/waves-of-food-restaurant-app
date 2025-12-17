package com.example.wavesoffood.models;

import java.util.HashMap;
import java.util.Map;

public class Coupon {
    public enum CouponType {
        PERCENTAGE, FIXED_AMOUNT, FLAT_AMOUNT, FREE_DELIVERY
    }

    public enum CouponStatus {
        ACTIVE, EXPIRED, USED, DISABLED
    }

    private String couponId;
    private String code;
    private String title;
    private String description;
    private CouponType type;
    private double value; // percentage or fixed amount
    private double minimumOrderAmount;
    private double maximumDiscountAmount;
    private long validFrom;
    private long validUntil;
    private int usageLimit;
    private int usedCount;
    private CouponStatus status;
    private String[] applicableRestaurants; // null means all restaurants
    private String[] applicableCategories; // null means all categories
    private boolean isFirstOrderOnly;
    
    private String imageUrl;
    private String termsAndConditions;

    // Constructors
    public Coupon() {}

    public Coupon(String code, String title, CouponType type, double value) {
        this.code = code;
        this.title = title;
        this.type = type;
        this.value = value;
        this.status = CouponStatus.ACTIVE;
        this.usedCount = 0;
        this.isFirstOrderOnly = false;
    }

    // Getters and Setters
    public String getCouponId() { return couponId; }
    public void setCouponId(String couponId) { this.couponId = couponId; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public CouponType getType() { return type; }
    public void setType(CouponType type) { this.type = type; }

    public double getValue() { return value; }
    public void setValue(double value) { this.value = value; }

    public double getMinimumOrderAmount() { return minimumOrderAmount; }
    public void setMinimumOrderAmount(double minimumOrderAmount) { this.minimumOrderAmount = minimumOrderAmount; }

    public double getMaximumDiscountAmount() { return maximumDiscountAmount; }
    public void setMaximumDiscountAmount(double maximumDiscountAmount) { this.maximumDiscountAmount = maximumDiscountAmount; }

    public long getValidFrom() { return validFrom; }
    public void setValidFrom(long validFrom) { this.validFrom = validFrom; }

    public long getValidUntil() { return validUntil; }
    public void setValidUntil(long validUntil) { this.validUntil = validUntil; }

    public int getUsageLimit() { return usageLimit; }
    public void setUsageLimit(int usageLimit) { this.usageLimit = usageLimit; }

    public int getUsedCount() { return usedCount; }
    public void setUsedCount(int usedCount) { this.usedCount = usedCount; }

    public CouponStatus getStatus() { return status; }
    public void setStatus(CouponStatus status) { this.status = status; }

    public String[] getApplicableRestaurants() { return applicableRestaurants; }
    public void setApplicableRestaurants(String[] applicableRestaurants) { this.applicableRestaurants = applicableRestaurants; }

    public String[] getApplicableCategories() { return applicableCategories; }
    public void setApplicableCategories(String[] applicableCategories) { this.applicableCategories = applicableCategories; }

    public boolean isFirstOrderOnly() { return isFirstOrderOnly; }
    public void setFirstOrderOnly(boolean firstOrderOnly) { isFirstOrderOnly = firstOrderOnly; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getTermsAndConditions() { return termsAndConditions; }
    public void setTermsAndConditions(String termsAndConditions) { this.termsAndConditions = termsAndConditions; }

    // Alias methods for compatibility
    public double getMinOrderAmount() { return minimumOrderAmount; }
    public void setMinOrderAmount(double minOrderAmount) { this.minimumOrderAmount = minOrderAmount; }
    
    public void setMaxDiscount(double maxDiscount) { this.maximumDiscountAmount = maxDiscount; }
    
    public void setActive(boolean active) { 
        this.status = active ? CouponStatus.ACTIVE : CouponStatus.DISABLED; 
    }

    // Helper methods
    public boolean isValid() {
        long now = System.currentTimeMillis();
        return status == CouponStatus.ACTIVE && 
               now >= validFrom && 
               now <= validUntil && 
               (usageLimit == 0 || usedCount < usageLimit);
    }

    public boolean isExpired() {
        return System.currentTimeMillis() > validUntil;
    }

    public double calculateDiscount(double orderAmount) {
        if (!isValid() || orderAmount < minimumOrderAmount) {
            return 0;
        }

        double discount = 0;
        switch (type) {
            case PERCENTAGE:
                discount = orderAmount * (value / 100);
                if (maximumDiscountAmount > 0 && discount > maximumDiscountAmount) {
                    discount = maximumDiscountAmount;
                }
                break;
            case FIXED_AMOUNT:
                discount = value;
                break;
            case FREE_DELIVERY:
                // This would be handled separately for delivery fee
                discount = 0;
                break;
        }
        
        return Math.min(discount, orderAmount);
    }

    public String getDiscountText() {
        switch (type) {
            case PERCENTAGE:
                return (int)value + "% OFF";
            case FIXED_AMOUNT:
                return "₹" + (int)value + " OFF";
            case FREE_DELIVERY:
                return "FREE DELIVERY";
            default:
                return "DISCOUNT";
        }
    }

    public String getValidityText() {
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault());
        return "Valid until " + sdf.format(new java.util.Date(validUntil));
    }

    public String getMinOrderText() {
        if (minimumOrderAmount > 0) {
            return "Min order ₹" + (int)minimumOrderAmount;
        }
        return "No minimum order";
    }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("couponId", couponId);
        map.put("code", code);
        map.put("title", title);
        map.put("description", description);
        map.put("type", type.name());
        map.put("value", value);
        map.put("minimumOrderAmount", minimumOrderAmount);
        map.put("maximumDiscountAmount", maximumDiscountAmount);
        map.put("validFrom", validFrom);
        map.put("validUntil", validUntil);
        map.put("usageLimit", usageLimit);
        map.put("usedCount", usedCount);
        map.put("status", status.name());
        map.put("applicableRestaurants", applicableRestaurants);
        map.put("applicableCategories", applicableCategories);
        map.put("isFirstOrderOnly", isFirstOrderOnly);
        map.put("imageUrl", imageUrl);
        map.put("termsAndConditions", termsAndConditions);
        return map;
    }
}
