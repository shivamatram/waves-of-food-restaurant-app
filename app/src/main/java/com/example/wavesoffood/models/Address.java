package com.example.wavesoffood.models;

import java.util.HashMap;
import java.util.Map;

public class Address {
    public enum AddressType {
        HOME, WORK, OTHER
    }

    private String addressId;
    private String userId;
    private String title;
    private AddressType type;
    private String fullAddress;
    private String landmark;
    private String city;
    private String state;
    private String pincode;
    private double latitude;
    private double longitude;
    private String contactName;
    private String contactPhone;
    private boolean isDefault;
    private String deliveryInstructions;

    // Constructors
    public Address() {}

    public Address(String userId, String title, AddressType type, String fullAddress) {
        this.userId = userId;
        this.title = title;
        this.type = type;
        this.fullAddress = fullAddress;
        this.isDefault = false;
    }

    // Getters and Setters
    public String getAddressId() { return addressId; }
    public void setAddressId(String addressId) { this.addressId = addressId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public AddressType getType() { return type; }
    public void setType(AddressType type) { this.type = type; }

    public String getFullAddress() { return fullAddress; }
    public void setFullAddress(String fullAddress) { this.fullAddress = fullAddress; }

    public String getLandmark() { return landmark; }
    public void setLandmark(String landmark) { this.landmark = landmark; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getPincode() { return pincode; }
    public void setPincode(String pincode) { this.pincode = pincode; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public String getContactName() { return contactName; }
    public void setContactName(String contactName) { this.contactName = contactName; }

    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }

    public boolean isDefault() { return isDefault; }
    public void setDefault(boolean aDefault) { isDefault = aDefault; }

    public String getDeliveryInstructions() { return deliveryInstructions; }
    public void setDeliveryInstructions(String deliveryInstructions) { this.deliveryInstructions = deliveryInstructions; }

    // Helper methods
    public String getFormattedAddress() {
        StringBuilder formatted = new StringBuilder();
        formatted.append(fullAddress);
        if (landmark != null && !landmark.isEmpty()) {
            formatted.append(", ").append(landmark);
        }
        if (city != null && !city.isEmpty()) {
            formatted.append(", ").append(city);
        }
        if (pincode != null && !pincode.isEmpty()) {
            formatted.append(" - ").append(pincode);
        }
        return formatted.toString();
    }

    public String getTypeText() {
        switch (type) {
            case HOME: return "Home";
            case WORK: return "Work";
            case OTHER: return "Other";
            default: return "Address";
        }
    }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("addressId", addressId);
        map.put("userId", userId);
        map.put("title", title);
        map.put("type", type.name());
        map.put("fullAddress", fullAddress);
        map.put("landmark", landmark);
        map.put("city", city);
        map.put("state", state);
        map.put("pincode", pincode);
        map.put("latitude", latitude);
        map.put("longitude", longitude);
        map.put("contactName", contactName);
        map.put("contactPhone", contactPhone);
        map.put("isDefault", isDefault);
        map.put("deliveryInstructions", deliveryInstructions);
        return map;
    }
}
