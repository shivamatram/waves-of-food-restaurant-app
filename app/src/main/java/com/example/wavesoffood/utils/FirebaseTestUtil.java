package com.example.wavesoffood.utils;

import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import com.example.wavesoffood.database.EnhancedDatabaseManager;
import com.example.wavesoffood.models.*;
import com.example.wavesoffood.services.CartService;
import com.example.wavesoffood.services.OrderService;

import java.util.List;

public class FirebaseTestUtil {
    private static final String TAG = "FirebaseTestUtil";
    
    public static void testFirebaseIntegration(Context context) {
        Log.d(TAG, "Starting Firebase integration test...");
        
        // Test 1: Database Manager
        testDatabaseManager(context);
        
        // Test 2: Session Manager
        testSessionManager(context);
        
        // Test 3: Cart Service
        testCartService(context);
        
        // Test 4: Order Service
        testOrderService(context);
        
        // Test 5: Data Seeder
        testDataSeeder();
        
        Toast.makeText(context, "Firebase integration test completed. Check logs for details.", Toast.LENGTH_LONG).show();
    }
    
    private static void testDatabaseManager(Context context) {
        Log.d(TAG, "Testing EnhancedDatabaseManager...");
        
        EnhancedDatabaseManager dbManager = EnhancedDatabaseManager.getInstance();
        
        // Test user creation
        User testUser = new User();
        testUser.setUserId("test_user_" + System.currentTimeMillis());
        testUser.setEmail("test@example.com");
        testUser.setName("Test User");
        testUser.setLoginType("test");
        
        dbManager.saveUser(testUser, new EnhancedDatabaseManager.DatabaseCallback() {
            @Override
            public void onSuccess(String message) {
                Log.d(TAG, "✅ User save test: " + message);
                
                // Test user retrieval
                dbManager.getUser(testUser.getUserId(), new EnhancedDatabaseManager.UserCallback() {
                    @Override
                    public void onUserLoaded(User user) {
                        Log.d(TAG, "✅ User load test: User retrieved successfully");
                    }

                    @Override
                    public void onUserNotFound() {
                        Log.e(TAG, "❌ User load test: User not found");
                    }

                    @Override
                    public void onError(String error) {
                        Log.e(TAG, "❌ User load test error: " + error);
                    }
                });
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "❌ User save test error: " + error);
            }
        });
        
        // Test restaurant retrieval
        dbManager.getAllRestaurants(new EnhancedDatabaseManager.RestaurantsCallback() {
            @Override
            public void onRestaurantsLoaded(List<Restaurant> restaurants) {
                Log.d(TAG, "✅ Restaurants test: Loaded " + restaurants.size() + " restaurants");
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "❌ Restaurants test error: " + error);
            }
        });
    }
    
    private static void testSessionManager(Context context) {
        Log.d(TAG, "Testing SessionManager...");
        
        SessionManager sessionManager = SessionManager.getInstance(context);
        
        // Test demo session creation
        sessionManager.createDemoSession(new SessionManager.DemoLoginCallback() {
            @Override
            public void onDemoLoginSuccess(User user) {
                Log.d(TAG, "✅ Demo session test: Session created for " + user.getEmail());
                
                // Test session validation
                sessionManager.validateSession(new SessionManager.SessionValidationCallback() {
                    @Override
                    public void onSessionValid(User user) {
                        Log.d(TAG, "✅ Session validation test: Session is valid");
                    }

                    @Override
                    public void onSessionInvalid() {
                        Log.e(TAG, "❌ Session validation test: Session is invalid");
                    }
                });
            }

            @Override
            public void onDemoLoginFailed(String error) {
                Log.e(TAG, "❌ Demo session test error: " + error);
            }
        });
    }
    
    private static void testCartService(Context context) {
        Log.d(TAG, "Testing CartService...");
        
        CartService cartService = CartService.getInstance(context);
        
        // Create a test menu item
        MenuItem testItem = new MenuItem();
        testItem.setItemId("test_item_" + System.currentTimeMillis());
        testItem.setName("Test Pizza");
        testItem.setPrice(299.0);
        testItem.setRestaurantId("test_restaurant");
        testItem.setVeg(true);
        testItem.setAvailable(true);
        
        // Test adding to cart
        cartService.addToCart(testItem, 2, "Extra cheese", new CartService.CartOperationCallback() {
            @Override
            public void onSuccess(String message) {
                Log.d(TAG, "✅ Cart add test: " + message);
                
                // Test cart retrieval
                Cart currentCart = cartService.getCurrentCart();
                if (currentCart != null && !currentCart.isEmpty()) {
                    Log.d(TAG, "✅ Cart retrieval test: Cart has " + currentCart.getTotalItemCount() + " items");
                    Log.d(TAG, "✅ Cart total test: " + currentCart.getFormattedTotalAmount());
                } else {
                    Log.e(TAG, "❌ Cart retrieval test: Cart is empty");
                }
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "❌ Cart add test error: " + error);
            }
        });
    }
    
    private static void testOrderService(Context context) {
        Log.d(TAG, "Testing OrderService...");
        
        OrderService orderService = OrderService.getInstance(context);
        SessionManager sessionManager = SessionManager.getInstance(context);
        
        String userId = sessionManager.getUserId();
        if (userId != null) {
            // Test order history retrieval
            orderService.getUserOrders(userId, new OrderService.OrderHistoryCallback() {
                @Override
                public void onOrdersLoaded(List<Order> orders) {
                    Log.d(TAG, "✅ Order history test: Loaded " + orders.size() + " orders");
                }

                @Override
                public void onError(String error) {
                    Log.e(TAG, "❌ Order history test error: " + error);
                }
            });
        } else {
            Log.e(TAG, "❌ Order service test: No user logged in");
        }
    }
    
    private static void testDataSeeder() {
        Log.d(TAG, "Testing DataSeeder...");
        
        try {
            DataSeeder.initializeDatabase();
            Log.d(TAG, "✅ Data seeder test: Database initialization completed");
        } catch (Exception e) {
            Log.e(TAG, "❌ Data seeder test error: " + e.getMessage());
        }
    }
    
    public static void logSystemInfo(Context context) {
        Log.d(TAG, "=== SYSTEM INFORMATION ===");
        Log.d(TAG, "App Package: " + context.getPackageName());
        Log.d(TAG, "Android Version: " + android.os.Build.VERSION.RELEASE);
        Log.d(TAG, "Device Model: " + android.os.Build.MODEL);
        Log.d(TAG, "Device Manufacturer: " + android.os.Build.MANUFACTURER);
        Log.d(TAG, "=== FIREBASE INTEGRATION STATUS ===");
        
        // Check if Firebase is initialized
        try {
            com.google.firebase.FirebaseApp.getInstance();
            Log.d(TAG, "✅ Firebase: Initialized");
        } catch (Exception e) {
            Log.e(TAG, "❌ Firebase: Not initialized - " + e.getMessage());
        }
        
        Log.d(TAG, "=== SERVICE STATUS ===");
        
        try {
            EnhancedDatabaseManager.getInstance();
            Log.d(TAG, "✅ EnhancedDatabaseManager: Available");
        } catch (Exception e) {
            Log.e(TAG, "❌ EnhancedDatabaseManager: Error - " + e.getMessage());
        }
        
        try {
            SessionManager.getInstance(context);
            Log.d(TAG, "✅ SessionManager: Available");
        } catch (Exception e) {
            Log.e(TAG, "❌ SessionManager: Error - " + e.getMessage());
        }
        
        try {
            CartService.getInstance(context);
            Log.d(TAG, "✅ CartService: Available");
        } catch (Exception e) {
            Log.e(TAG, "❌ CartService: Error - " + e.getMessage());
        }
        
        try {
            OrderService.getInstance(context);
            Log.d(TAG, "✅ OrderService: Available");
        } catch (Exception e) {
            Log.e(TAG, "❌ OrderService: Error - " + e.getMessage());
        }
        
        Log.d(TAG, "=== END SYSTEM INFO ===");
    }
}
