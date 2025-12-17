package com.example.wavesoffood.database;

import android.util.Log;
import androidx.annotation.NonNull;

import com.example.wavesoffood.models.*;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.database.Query;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EnhancedDatabaseManager {
    private static final String TAG = "EnhancedDatabaseManager";
    private static EnhancedDatabaseManager instance;
    private FirebaseDatabase database;
    
    // Database References
    private DatabaseReference usersRef;
    private DatabaseReference restaurantsRef;
    private DatabaseReference menuItemsRef;
    private DatabaseReference ordersRef;
    private DatabaseReference reviewsRef;
    private DatabaseReference categoriesRef;
    private DatabaseReference couponsRef;
    private DatabaseReference cartsRef;
    private DatabaseReference addressesRef;

    private EnhancedDatabaseManager() {
        database = FirebaseDatabase.getInstance();
        initializeReferences();
    }

    private void initializeReferences() {
        usersRef = database.getReference("users");
        restaurantsRef = database.getReference("restaurants");
        menuItemsRef = database.getReference("menuItems");
        ordersRef = database.getReference("orders");
        reviewsRef = database.getReference("reviews");
        categoriesRef = database.getReference("categories");
        couponsRef = database.getReference("coupons");
        cartsRef = database.getReference("carts");
        addressesRef = database.getReference("addresses");
    }

    public static synchronized EnhancedDatabaseManager getInstance() {
        if (instance == null) {
            instance = new EnhancedDatabaseManager();
        }
        return instance;
    }

    // ==================== USER MANAGEMENT ====================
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
                        if (user != null) {
                            if (callback != null) callback.onUserLoaded(user);
                            return;
                        }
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

    // ==================== RESTAURANT MANAGEMENT ====================
    public void saveRestaurant(Restaurant restaurant, DatabaseCallback callback) {
        if (restaurant.getRestaurantId() == null || restaurant.getRestaurantId().isEmpty()) {
            restaurant.setRestaurantId(restaurantsRef.push().getKey());
        }

        restaurantsRef.child(restaurant.getRestaurantId()).setValue(restaurant.toMap())
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Restaurant saved successfully: " + restaurant.getName());
                    if (callback != null) callback.onSuccess("Restaurant saved successfully");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to save restaurant: " + e.getMessage());
                    if (callback != null) callback.onError(e.getMessage());
                });
    }

    public void getAllRestaurants(RestaurantsCallback callback) {
        restaurantsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Restaurant> restaurants = new ArrayList<>();
                for (DataSnapshot restaurantSnapshot : snapshot.getChildren()) {
                    Restaurant restaurant = restaurantSnapshot.getValue(Restaurant.class);
                    if (restaurant != null) {
                        restaurants.add(restaurant);
                    }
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

    // ==================== MENU ITEMS MANAGEMENT ====================
    public void saveMenuItem(MenuItem menuItem, DatabaseCallback callback) {
        if (menuItem.getItemId() == null || menuItem.getItemId().isEmpty()) {
            menuItem.setItemId(menuItemsRef.push().getKey());
        }

        menuItemsRef.child(menuItem.getItemId()).setValue(menuItem.toMap())
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Menu item saved successfully: " + menuItem.getName());
                    if (callback != null) callback.onSuccess("Menu item saved successfully");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to save menu item: " + e.getMessage());
                    if (callback != null) callback.onError(e.getMessage());
                });
    }

    public void getMenuItemsByRestaurant(String restaurantId, MenuItemsCallback callback) {
        menuItemsRef.orderByChild("restaurantId").equalTo(restaurantId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<MenuItem> menuItems = new ArrayList<>();
                for (DataSnapshot itemSnapshot : snapshot.getChildren()) {
                    MenuItem menuItem = itemSnapshot.getValue(MenuItem.class);
                    if (menuItem != null) {
                        menuItems.add(menuItem);
                    }
                }
                if (callback != null) callback.onMenuItemsLoaded(menuItems);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Failed to get menu items: " + error.getMessage());
                if (callback != null) callback.onError(error.getMessage());
            }
        });
    }

    // ==================== ORDER MANAGEMENT ====================
    public void saveOrder(Order order, DatabaseCallback callback) {
        if (order.getOrderId() == null || order.getOrderId().isEmpty()) {
            order.setOrderId(ordersRef.push().getKey());
        }

        ordersRef.child(order.getOrderId()).setValue(order.toMap())
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Order saved successfully: " + order.getOrderId());
                    if (callback != null) callback.onSuccess("Order placed successfully");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to save order: " + e.getMessage());
                    if (callback != null) callback.onError(e.getMessage());
                });
    }

    public void getUserOrders(String userId, OrdersCallback callback) {
        ordersRef.orderByChild("userId").equalTo(userId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Order> orders = new ArrayList<>();
                for (DataSnapshot orderSnapshot : snapshot.getChildren()) {
                    Order order = orderSnapshot.getValue(Order.class);
                    if (order != null) {
                        orders.add(order);
                    }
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

    public void updateOrderStatus(String orderId, Order.OrderStatus status, DatabaseCallback callback) {
        ordersRef.child(orderId).child("status").setValue(status.name())
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Order status updated successfully: " + orderId);
                    if (callback != null) callback.onSuccess("Order status updated");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to update order status: " + e.getMessage());
                    if (callback != null) callback.onError(e.getMessage());
                });
    }

    // ==================== CART MANAGEMENT ====================
    public void saveCart(Cart cart, DatabaseCallback callback) {
        if (cart.getCartId() == null || cart.getCartId().isEmpty()) {
            cart.setCartId(cart.getUserId()); // Use userId as cartId for simplicity
        }

        cartsRef.child(cart.getCartId()).setValue(cart.toMap())
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Cart saved successfully: " + cart.getCartId());
                    if (callback != null) callback.onSuccess("Cart saved successfully");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to save cart: " + e.getMessage());
                    if (callback != null) callback.onError(e.getMessage());
                });
    }

    public void getUserCart(String userId, CartCallback callback) {
        cartsRef.child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    Cart cart = snapshot.getValue(Cart.class);
                    if (callback != null) callback.onCartLoaded(cart);
                } else {
                    if (callback != null) callback.onCartEmpty();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Failed to get cart: " + error.getMessage());
                if (callback != null) callback.onError(error.getMessage());
            }
        });
    }

    public void clearCart(String userId, DatabaseCallback callback) {
        cartsRef.child(userId).removeValue()
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Cart cleared successfully: " + userId);
                    if (callback != null) callback.onSuccess("Cart cleared successfully");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to clear cart: " + e.getMessage());
                    if (callback != null) callback.onError(e.getMessage());
                });
    }

    // ==================== ADDRESS MANAGEMENT ====================
    public void saveAddress(Address address, DatabaseCallback callback) {
        if (address.getAddressId() == null || address.getAddressId().isEmpty()) {
            address.setAddressId(addressesRef.push().getKey());
        }

        addressesRef.child(address.getAddressId()).setValue(address.toMap())
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Address saved successfully: " + address.getTitle());
                    if (callback != null) callback.onSuccess("Address saved successfully");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to save address: " + e.getMessage());
                    if (callback != null) callback.onError(e.getMessage());
                });
    }

    public void getUserAddresses(String userId, AddressesCallback callback) {
        addressesRef.orderByChild("userId").equalTo(userId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Address> addresses = new ArrayList<>();
                for (DataSnapshot addressSnapshot : snapshot.getChildren()) {
                    Address address = addressSnapshot.getValue(Address.class);
                    if (address != null) {
                        addresses.add(address);
                    }
                }
                if (callback != null) callback.onAddressesLoaded(addresses);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Failed to get addresses: " + error.getMessage());
                if (callback != null) callback.onError(error.getMessage());
            }
        });
    }

    // ==================== REVIEW MANAGEMENT ====================
    public void saveReview(Review review, DatabaseCallback callback) {
        if (review.getReviewId() == null || review.getReviewId().isEmpty()) {
            review.setReviewId(reviewsRef.push().getKey());
        }

        reviewsRef.child(review.getReviewId()).setValue(review.toMap())
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Review saved successfully: " + review.getReviewId());
                    if (callback != null) callback.onSuccess("Review saved successfully");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to save review: " + e.getMessage());
                    if (callback != null) callback.onError(e.getMessage());
                });
    }

    public void getRestaurantReviews(String restaurantId, ReviewsCallback callback) {
        reviewsRef.orderByChild("restaurantId").equalTo(restaurantId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Review> reviews = new ArrayList<>();
                for (DataSnapshot reviewSnapshot : snapshot.getChildren()) {
                    Review review = reviewSnapshot.getValue(Review.class);
                    if (review != null) {
                        reviews.add(review);
                    }
                }
                if (callback != null) callback.onReviewsLoaded(reviews);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Failed to get reviews: " + error.getMessage());
                if (callback != null) callback.onError(error.getMessage());
            }
        });
    }

    // ==================== COUPON MANAGEMENT ====================
    public void getAvailableCoupons(CouponsCallback callback) {
        couponsRef.orderByChild("status").equalTo("ACTIVE")
                .addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Coupon> coupons = new ArrayList<>();
                for (DataSnapshot couponSnapshot : snapshot.getChildren()) {
                    Coupon coupon = couponSnapshot.getValue(Coupon.class);
                    if (coupon != null && coupon.isValid()) {
                        coupons.add(coupon);
                    }
                }
                if (callback != null) callback.onCouponsLoaded(coupons);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Failed to get coupons: " + error.getMessage());
                if (callback != null) callback.onError(error.getMessage());
            }
        });
    }

    // ==================== CATEGORY MANAGEMENT ====================
    public void getAllCategories(CategoriesCallback callback) {
        categoriesRef.orderByChild("sortOrder")
                .addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Category> categories = new ArrayList<>();
                for (DataSnapshot categorySnapshot : snapshot.getChildren()) {
                    Category category = categorySnapshot.getValue(Category.class);
                    if (category != null && category.isActive()) {
                        categories.add(category);
                    }
                }
                if (callback != null) callback.onCategoriesLoaded(categories);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Failed to get categories: " + error.getMessage());
                if (callback != null) callback.onError(error.getMessage());
            }
        });
    }

    // ==================== SEARCH FUNCTIONALITY ====================
    public void searchRestaurants(String query, RestaurantsCallback callback) {
        restaurantsRef.orderByChild("name").startAt(query).endAt(query + "\uf8ff")
                .addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Restaurant> restaurants = new ArrayList<>();
                for (DataSnapshot restaurantSnapshot : snapshot.getChildren()) {
                    Restaurant restaurant = restaurantSnapshot.getValue(Restaurant.class);
                    if (restaurant != null) {
                        restaurants.add(restaurant);
                    }
                }
                if (callback != null) callback.onRestaurantsLoaded(restaurants);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Failed to search restaurants: " + error.getMessage());
                if (callback != null) callback.onError(error.getMessage());
            }
        });
    }

    public void searchMenuItems(String query, MenuItemsCallback callback) {
        menuItemsRef.orderByChild("name").startAt(query).endAt(query + "\uf8ff")
                .addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<MenuItem> menuItems = new ArrayList<>();
                for (DataSnapshot itemSnapshot : snapshot.getChildren()) {
                    MenuItem menuItem = itemSnapshot.getValue(MenuItem.class);
                    if (menuItem != null && menuItem.isAvailable()) {
                        menuItems.add(menuItem);
                    }
                }
                if (callback != null) callback.onMenuItemsLoaded(menuItems);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Failed to search menu items: " + error.getMessage());
                if (callback != null) callback.onError(error.getMessage());
            }
        });
    }

    // ==================== CALLBACK INTERFACES ====================
    public interface DatabaseCallback {
        void onSuccess(String message);
        void onError(String error);
    }

    public interface UserCallback {
        void onUserLoaded(User user);
        void onUserNotFound();
        void onError(String error);
    }

    public interface RestaurantsCallback {
        void onRestaurantsLoaded(List<Restaurant> restaurants);
        void onError(String error);
    }

    public interface MenuItemsCallback {
        void onMenuItemsLoaded(List<MenuItem> menuItems);
        void onError(String error);
    }

    public interface OrdersCallback {
        void onOrdersLoaded(List<Order> orders);
        void onError(String error);
    }

    public interface CartCallback {
        void onCartLoaded(Cart cart);
        void onCartEmpty();
        void onError(String error);
    }

    public interface AddressesCallback {
        void onAddressesLoaded(List<Address> addresses);
        void onError(String error);
    }

    public interface ReviewsCallback {
        void onReviewsLoaded(List<Review> reviews);
        void onError(String error);
    }

    public interface CouponsCallback {
        void onCouponsLoaded(List<Coupon> coupons);
        void onError(String error);
    }

    public interface CategoriesCallback {
        void onCategoriesLoaded(List<Category> categories);
        void onError(String error);
    }
}
