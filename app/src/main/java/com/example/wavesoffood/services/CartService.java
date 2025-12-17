package com.example.wavesoffood.services;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.example.wavesoffood.database.EnhancedDatabaseManager;
import com.example.wavesoffood.models.Cart;
import com.example.wavesoffood.models.CartItem;
import com.example.wavesoffood.models.Coupon;
import com.example.wavesoffood.models.MenuItem;

import java.util.ArrayList;
import java.util.List;

public class CartService {
    private static final String TAG = "CartService";
    private static final String CART_PREFS = "cart_preferences";
    private static final String CART_COUNT_KEY = "cart_count";
    
    private static CartService instance;
    private Context context;
    private Cart currentCart;
    private EnhancedDatabaseManager dbManager;
    private SharedPreferences cartPrefs;
    private List<CartUpdateListener> listeners;

    private CartService(Context context) {
        this.context = context.getApplicationContext();
        this.dbManager = EnhancedDatabaseManager.getInstance();
        this.cartPrefs = context.getSharedPreferences(CART_PREFS, Context.MODE_PRIVATE);
        this.listeners = new ArrayList<>();
        this.currentCart = new Cart();
    }

    public static synchronized CartService getInstance(Context context) {
        if (instance == null) {
            instance = new CartService(context);
        }
        return instance;
    }

    // ==================== CART OPERATIONS ====================
    
    public void addToCart(MenuItem menuItem, int quantity, String customizations) {
        addToCart(menuItem, quantity, customizations, null);
    }

    public void addToCart(MenuItem menuItem, int quantity, String customizations, CartOperationCallback callback) {
        if (menuItem == null || quantity <= 0) {
            if (callback != null) callback.onError("Invalid item or quantity");
            return;
        }

        // Check if cart is empty or from different restaurant
        if (!currentCart.isEmpty() && !currentCart.getRestaurantId().equals(menuItem.getRestaurantId())) {
            if (callback != null) {
                callback.onRestaurantMismatch(currentCart.getRestaurantName(), getRestaurantName(menuItem.getRestaurantId()));
            }
            return;
        }

        // Set restaurant info if cart is empty
        if (currentCart.isEmpty()) {
            currentCart.setRestaurantId(menuItem.getRestaurantId());
            currentCart.setRestaurantName(getRestaurantName(menuItem.getRestaurantId()));
        }

        // Create cart item
        CartItem cartItem = new CartItem(menuItem, quantity);
        if (customizations != null && !customizations.trim().isEmpty()) {
            cartItem.setCustomizations(customizations.trim());
        }

        // Add to cart
        currentCart.addItem(cartItem);
        
        // Save to local storage
        saveCartLocally();
        
        // Save to Firebase if user is logged in
        String userId = getCurrentUserId();
        if (userId != null) {
            currentCart.setUserId(userId);
            dbManager.saveCart(currentCart, new EnhancedDatabaseManager.DatabaseCallback() {
                @Override
                public void onSuccess(String message) {
                    Log.d(TAG, "Cart saved to Firebase successfully");
                }

                @Override
                public void onError(String error) {
                    Log.e(TAG, "Failed to save cart to Firebase: " + error);
                }
            });
        }

        // Notify listeners
        notifyCartUpdated();
        
        if (callback != null) {
            callback.onSuccess("Item added to cart successfully");
        }

        Log.d(TAG, "Added " + quantity + " " + menuItem.getName() + " to cart");
    }

    public void removeFromCart(String itemId) {
        removeFromCart(itemId, null);
    }

    public void removeFromCart(String itemId, CartOperationCallback callback) {
        if (itemId == null || itemId.isEmpty()) {
            if (callback != null) callback.onError("Invalid item ID");
            return;
        }

        currentCart.removeItem(itemId);
        saveCartLocally();
        
        // Update Firebase
        String userId = getCurrentUserId();
        if (userId != null) {
            if (currentCart.isEmpty()) {
                dbManager.clearCart(userId, null);
            } else {
                dbManager.saveCart(currentCart, null);
            }
        }

        notifyCartUpdated();
        
        if (callback != null) {
            callback.onSuccess("Item removed from cart");
        }

        Log.d(TAG, "Removed item " + itemId + " from cart");
    }

    public void updateItemQuantity(String itemId, int quantity) {
        updateItemQuantity(itemId, quantity, null);
    }

    public void updateItemQuantity(String itemId, int quantity, CartOperationCallback callback) {
        if (itemId == null || itemId.isEmpty()) {
            if (callback != null) callback.onError("Invalid item ID");
            return;
        }

        if (quantity <= 0) {
            removeFromCart(itemId, callback);
            return;
        }

        currentCart.updateItemQuantity(itemId, quantity);
        saveCartLocally();
        
        // Update Firebase
        String userId = getCurrentUserId();
        if (userId != null) {
            dbManager.saveCart(currentCart, null);
        }

        notifyCartUpdated();
        
        if (callback != null) {
            callback.onSuccess("Item quantity updated");
        }

        Log.d(TAG, "Updated item " + itemId + " quantity to " + quantity);
    }

    public void clearCart() {
        clearCart(null);
    }

    public void clearCart(CartOperationCallback callback) {
        currentCart.clearCart();
        saveCartLocally();
        
        // Clear from Firebase
        String userId = getCurrentUserId();
        if (userId != null) {
            dbManager.clearCart(userId, null);
        }

        notifyCartUpdated();
        
        if (callback != null) {
            callback.onSuccess("Cart cleared successfully");
        }

        Log.d(TAG, "Cart cleared");
    }

    // ==================== COUPON OPERATIONS ====================
    
    public void applyCoupon(Coupon coupon, CartOperationCallback callback) {
        if (coupon == null) {
            if (callback != null) callback.onError("Invalid coupon");
            return;
        }

        if (!coupon.isValid()) {
            if (callback != null) callback.onError("Coupon is expired or inactive");
            return;
        }

        if (currentCart.getSubtotal() < coupon.getMinOrderAmount()) {
            if (callback != null) {
                callback.onError("Minimum order amount ₹" + coupon.getMinOrderAmount() + " required");
            }
            return;
        }

        currentCart.applyCoupon(coupon);
        saveCartLocally();
        
        // Update Firebase
        String userId = getCurrentUserId();
        if (userId != null) {
            dbManager.saveCart(currentCart, null);
        }

        notifyCartUpdated();
        
        if (callback != null) {
            callback.onSuccess("Coupon applied successfully! You saved ₹" + currentCart.getDiscount());
        }

        Log.d(TAG, "Applied coupon: " + coupon.getCode());
    }

    public void removeCoupon(CartOperationCallback callback) {
        String couponCode = currentCart.getAppliedCouponCode();
        currentCart.removeCoupon();
        saveCartLocally();
        
        // Update Firebase
        String userId = getCurrentUserId();
        if (userId != null) {
            dbManager.saveCart(currentCart, null);
        }

        notifyCartUpdated();
        
        if (callback != null) {
            callback.onSuccess("Coupon removed");
        }

        Log.d(TAG, "Removed coupon: " + couponCode);
    }

    // ==================== CART STATE MANAGEMENT ====================
    
    public Cart getCurrentCart() {
        return currentCart;
    }

    public boolean isCartEmpty() {
        return currentCart.isEmpty();
    }

    public int getCartItemCount() {
        return currentCart.getTotalItemCount();
    }

    public double getCartTotal() {
        return currentCart.getTotalAmount();
    }

    public String getFormattedCartTotal() {
        return currentCart.getFormattedTotalAmount();
    }

    public boolean canCheckout() {
        return currentCart.canCheckout();
    }

    // ==================== CART PERSISTENCE ====================
    
    private void saveCartLocally() {
        // Save cart count for badge display
        cartPrefs.edit()
                .putInt(CART_COUNT_KEY, currentCart.getTotalItemCount())
                .apply();
    }

    public void loadCartFromFirebase(String userId, CartLoadCallback callback) {
        if (userId == null || userId.isEmpty()) {
            if (callback != null) callback.onCartLoaded(currentCart);
            return;
        }

        dbManager.getUserCart(userId, new EnhancedDatabaseManager.CartCallback() {
            @Override
            public void onCartLoaded(Cart cart) {
                if (cart != null) {
                    currentCart = cart;
                    saveCartLocally();
                    notifyCartUpdated();
                    Log.d(TAG, "Cart loaded from Firebase: " + cart.getTotalItemCount() + " items");
                }
                if (callback != null) callback.onCartLoaded(currentCart);
            }

            @Override
            public void onCartEmpty() {
                currentCart = new Cart();
                if (userId != null) {
                    currentCart.setUserId(userId);
                }
                saveCartLocally();
                notifyCartUpdated();
                if (callback != null) callback.onCartLoaded(currentCart);
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Failed to load cart from Firebase: " + error);
                if (callback != null) callback.onError(error);
            }
        });
    }

    public int getLocalCartCount() {
        return cartPrefs.getInt(CART_COUNT_KEY, 0);
    }

    // ==================== LISTENERS ====================
    
    public void addCartUpdateListener(CartUpdateListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeCartUpdateListener(CartUpdateListener listener) {
        listeners.remove(listener);
    }

    private void notifyCartUpdated() {
        for (CartUpdateListener listener : listeners) {
            listener.onCartUpdated(currentCart);
        }
    }

    // ==================== HELPER METHODS ====================
    
    private String getCurrentUserId() {
        // Get from SharedPreferences or session manager
        SharedPreferences prefs = context.getSharedPreferences("user_session", Context.MODE_PRIVATE);
        return prefs.getString("user_id", null);
    }

    private String getRestaurantName(String restaurantId) {
        // This would typically fetch from database or cache
        // For now, return a placeholder
        return "Restaurant"; // In real implementation, fetch from database
    }

    // ==================== CALLBACK INTERFACES ====================
    
    public interface CartOperationCallback {
        void onSuccess(String message);
        void onError(String error);
        default void onRestaurantMismatch(String currentRestaurant, String newRestaurant) {
            onError("You can only order from one restaurant at a time. Clear cart to order from " + newRestaurant);
        }
    }

    public interface CartLoadCallback {
        void onCartLoaded(Cart cart);
        void onError(String error);
    }

    public interface CartUpdateListener {
        void onCartUpdated(Cart cart);
    }

    // ==================== UTILITY METHODS ====================
    
    public void syncCartWithUser(String userId) {
        if (userId != null) {
            currentCart.setUserId(userId);
            try {
                loadCartFromFirebase(userId, new CartLoadCallback() {
                    @Override
                    public void onCartLoaded(Cart cart) {
                        Log.d(TAG, "Cart synced successfully with user: " + userId);
                    }

                    @Override
                    public void onError(String error) {
                        Log.w(TAG, "Failed to sync cart with Firebase, continuing offline: " + error);
                        // Continue with local cart even if Firebase sync fails
                    }
                });
            } catch (Exception e) {
                Log.w(TAG, "Firebase not available for cart sync, continuing offline: " + e.getMessage());
                // Continue with local cart even if Firebase is not available
            }
        }
    }

    public boolean hasItemsFromRestaurant(String restaurantId) {
        return !currentCart.isEmpty() && currentCart.getRestaurantId().equals(restaurantId);
    }

    public List<CartItem> getCartItems() {
        return new ArrayList<>(currentCart.getItems());
    }

    public CartItem findCartItem(String itemId) {
        for (CartItem item : currentCart.getItems()) {
            if (item.getItemId().equals(itemId)) {
                return item;
            }
        }
        return null;
    }

    public boolean hasItem(String itemId) {
        return findCartItem(itemId) != null;
    }

    public int getItemQuantity(String itemId) {
        CartItem item = findCartItem(itemId);
        return item != null ? item.getQuantity() : 0;
    }
}
