package com.example.wavesoffood.models;

import java.util.HashMap;
import java.util.Map;

public class User {
    private String userId;
    private String email;
    private String name;
    private String phone;
    private String profileImage;
    private String address;
    private String city;
    private String loginType;
    private long registrationDate;
    private long lastLoginDate;
    private boolean isActive;
    private Map<String, Object> preferences;

    // Default constructor required for Firebase
    public User() {
        this.preferences = new HashMap<>();
        this.isActive = true;
        this.registrationDate = System.currentTimeMillis();
        this.lastLoginDate = System.currentTimeMillis();
    }

    // Constructor with basic info
    public User(String userId, String email, String name, String loginType) {
        this();
        this.userId = userId;
        this.email = email;
        this.name = name;
        this.loginType = loginType;
    }

    // Getters and Setters
    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getProfileImage() {
        return profileImage;
    }

    public void setProfileImage(String profileImage) {
        this.profileImage = profileImage;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getLoginType() {
        return loginType;
    }

    public void setLoginType(String loginType) {
        this.loginType = loginType;
    }

    public long getRegistrationDate() {
        return registrationDate;
    }

    public void setRegistrationDate(long registrationDate) {
        this.registrationDate = registrationDate;
    }

    public long getLastLoginDate() {
        return lastLoginDate;
    }

    public void setLastLoginDate(long lastLoginDate) {
        this.lastLoginDate = lastLoginDate;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public Map<String, Object> getPreferences() {
        return preferences;
    }

    public void setPreferences(Map<String, Object> preferences) {
        this.preferences = preferences;
    }

    // Helper methods
    public void updateLastLogin() {
        this.lastLoginDate = System.currentTimeMillis();
    }

    public Map<String, Object> toMap() {
        Map<String, Object> result = new HashMap<>();
        result.put("userId", userId);
        result.put("email", email);
        result.put("name", name);
        result.put("phone", phone);
        result.put("profileImage", profileImage);
        result.put("address", address);
        result.put("city", city);
        result.put("loginType", loginType);
        result.put("registrationDate", registrationDate);
        result.put("lastLoginDate", lastLoginDate);
        result.put("isActive", isActive);
        result.put("preferences", preferences);
        return result;
    }
}
