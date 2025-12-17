package com.example.wavesoffood.database;

import android.util.Log;
import androidx.annotation.NonNull;

import com.example.wavesoffood.models.User;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

public class DatabaseManager {
    private static final String TAG = "DatabaseManager";
    private static DatabaseManager instance;
    private FirebaseDatabase database;
    private DatabaseReference usersRef;
    private DatabaseReference ordersRef;
    private DatabaseReference restaurantsRef;

    private DatabaseManager() {
        database = FirebaseDatabase.getInstance();
        usersRef = database.getReference("users");
        ordersRef = database.getReference("orders");
        restaurantsRef = database.getReference("restaurants");
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    // User Management
    public void saveUser(User user, DatabaseCallback callback) {
        if (user.getUserId() == null || user.getUserId().isEmpty()) {
            user.setUserId(usersRef.push().getKey());
        }

        usersRef.child(user.getUserId()).setValue(user.toMap())
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "User saved successfully: " + user.getEmail());
                    if (callback != null) callback.onSuccess("User saved successfully");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to save user: " + e.getMessage());
                    if (callback != null) callback.onError(e.getMessage());
                });
    }

    public void getUser(String userId, UserCallback callback) {
        usersRef.child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    User user = snapshot.getValue(User.class);
                    if (callback != null) callback.onUserLoaded(user);
                } else {
                    if (callback != null) callback.onUserNotFound();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Failed to get user: " + error.getMessage());
                if (callback != null) callback.onError(error.getMessage());
            }
        });
    }

    public void getUserByEmail(String email, UserCallback callback) {
        usersRef.orderByChild("email").equalTo(email)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            for (DataSnapshot userSnapshot : snapshot.getChildren()) {
                                User user = userSnapshot.getValue(User.class);
                                if (callback != null) callback.onUserLoaded(user);
                                return;
                            }
                        }
                        if (callback != null) callback.onUserNotFound();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e(TAG, "Failed to get user by email: " + error.getMessage());
                        if (callback != null) callback.onError(error.getMessage());
                    }
                });
    }

    public void updateUser(String userId, Map<String, Object> updates, DatabaseCallback callback) {
        usersRef.child(userId).updateChildren(updates)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "User updated successfully");
                    if (callback != null) callback.onSuccess("User updated successfully");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to update user: " + e.getMessage());
                    if (callback != null) callback.onError(e.getMessage());
                });
    }

    public void updateUserLastLogin(String userId) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("lastLoginDate", System.currentTimeMillis());
        updateUser(userId, updates, null);
    }

    // Order Management
    public void saveOrder(String userId, Map<String, Object> orderData, DatabaseCallback callback) {
        String orderId = ordersRef.push().getKey();
        orderData.put("orderId", orderId);
        orderData.put("userId", userId);
        orderData.put("orderDate", System.currentTimeMillis());
        orderData.put("status", "pending");

        ordersRef.child(orderId).setValue(orderData)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Order saved successfully: " + orderId);
                    if (callback != null) callback.onSuccess("Order placed successfully");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to save order: " + e.getMessage());
                    if (callback != null) callback.onError(e.getMessage());
                });
    }

    public void getUserOrders(String userId, OrdersCallback callback) {
        ordersRef.orderByChild("userId").equalTo(userId)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        Map<String, Object> orders = new HashMap<>();
                        for (DataSnapshot orderSnapshot : snapshot.getChildren()) {
                            orders.put(orderSnapshot.getKey(), orderSnapshot.getValue());
                        }
                        if (callback != null) callback.onOrdersLoaded(orders);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e(TAG, "Failed to get user orders: " + error.getMessage());
                        if (callback != null) callback.onError(error.getMessage());
                    }
                });
    }

    // Restaurant Management
    public void saveRestaurant(Map<String, Object> restaurantData, DatabaseCallback callback) {
        String restaurantId = restaurantsRef.push().getKey();
        restaurantData.put("restaurantId", restaurantId);
        restaurantData.put("createdDate", System.currentTimeMillis());

        restaurantsRef.child(restaurantId).setValue(restaurantData)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Restaurant saved successfully: " + restaurantId);
                    if (callback != null) callback.onSuccess("Restaurant added successfully");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to save restaurant: " + e.getMessage());
                    if (callback != null) callback.onError(e.getMessage());
                });
    }

    public void getAllRestaurants(RestaurantsCallback callback) {
        restaurantsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Map<String, Object> restaurants = new HashMap<>();
                for (DataSnapshot restaurantSnapshot : snapshot.getChildren()) {
                    restaurants.put(restaurantSnapshot.getKey(), restaurantSnapshot.getValue());
                }
                if (callback != null) callback.onRestaurantsLoaded(restaurants);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Failed to get restaurants: " + error.getMessage());
                if (callback != null) callback.onError(error.getMessage());
            }
        });
    }

    // Callback Interfaces
    public interface DatabaseCallback {
        void onSuccess(String message);
        void onError(String error);
    }

    public interface UserCallback {
        void onUserLoaded(User user);
        void onUserNotFound();
        void onError(String error);
    }

    public interface OrdersCallback {
        void onOrdersLoaded(Map<String, Object> orders);
        void onError(String error);
    }

    public interface RestaurantsCallback {
        void onRestaurantsLoaded(Map<String, Object> restaurants);
        void onError(String error);
    }
}
