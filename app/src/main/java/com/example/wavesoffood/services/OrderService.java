package com.example.wavesoffood.services;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.example.wavesoffood.database.EnhancedDatabaseManager;
import com.example.wavesoffood.models.*;

import java.util.ArrayList;
import java.util.List;

public class OrderService {
    private static final String TAG = "OrderService";
    private static OrderService instance;
    private Context context;
    private EnhancedDatabaseManager dbManager;
    private List<OrderUpdateListener> listeners;

    private OrderService(Context context) {
        this.context = context.getApplicationContext();
        this.dbManager = EnhancedDatabaseManager.getInstance();
        this.listeners = new ArrayList<>();
    }

    public static synchronized OrderService getInstance(Context context) {
        if (instance == null) {
            instance = new OrderService(context);
        }
        return instance;
    }

    // ==================== ORDER PLACEMENT ====================
    
    public void placeOrder(Cart cart, Address deliveryAddress, String paymentMethod, 
                          String specialInstructions, OrderCallback callback) {
        
        if (cart == null || cart.isEmpty()) {
            if (callback != null) callback.onError("Cart is empty");
            return;
        }

        if (deliveryAddress == null) {
            if (callback != null) callback.onError("Delivery address is required");
            return;
        }

        if (paymentMethod == null || paymentMethod.trim().isEmpty()) {
            if (callback != null) callback.onError("Payment method is required");
            return;
        }

        // Create order from cart
        Order order = createOrderFromCart(cart, deliveryAddress, paymentMethod, specialInstructions);
        
        // Save order to Firebase
        dbManager.saveOrder(order, new EnhancedDatabaseManager.DatabaseCallback() {
            @Override
            public void onSuccess(String message) {
                Log.d(TAG, "Order placed successfully: " + order.getOrderId());
                
                // Clear the cart after successful order placement
                CartService.getInstance(context).clearCart();
                
                // Notify listeners
                notifyOrderPlaced(order);
                
                if (callback != null) {
                    callback.onOrderPlaced(order);
                }
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Failed to place order: " + error);
                if (callback != null) callback.onError("Failed to place order: " + error);
            }
        });
    }

    private Order createOrderFromCart(Cart cart, Address deliveryAddress, 
                                    String paymentMethod, String specialInstructions) {
        Order order = new Order(cart.getUserId(), cart.getRestaurantId(), cart.getRestaurantName());
        
        // Convert cart items to order items
        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem cartItem : cart.getItems()) {
            OrderItem orderItem = new OrderItem();
            orderItem.setItemId(cartItem.getItemId());
            orderItem.setName(cartItem.getName());
            orderItem.setPrice(cartItem.getPrice());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setCustomizations(cartItem.getCustomizations());
            orderItem.setTotalPrice(cartItem.getTotalPrice());
            orderItem.setVeg(cartItem.isVeg());
            orderItems.add(orderItem);
        }
        order.setItems(orderItems);
        
        // Set pricing details
        order.setSubtotal(cart.getSubtotal());
        order.setDeliveryFee(cart.getDeliveryFee());
        order.setTaxes(cart.getTaxes());
        order.setDiscount(cart.getDiscount());
        order.setTotalAmount(cart.getTotalAmount());
        
        // Set delivery and payment details
        order.setDeliveryAddress(deliveryAddress.getFullAddress());
        order.setPaymentMethod(paymentMethod);
        order.setSpecialInstructions(specialInstructions);
        
        // Set timing
        long currentTime = System.currentTimeMillis();
        order.setOrderTime(currentTime);
        order.setEstimatedDeliveryTime(currentTime + (45 * 60 * 1000)); // 45 minutes
        
        // Set initial status
        order.setStatus(Order.OrderStatus.PLACED);
        
        return order;
    }

    // ==================== ORDER TRACKING ====================
    
    public void trackOrder(String orderId, OrderTrackingCallback callback) {
        if (orderId == null || orderId.isEmpty()) {
            if (callback != null) callback.onError("Invalid order ID");
            return;
        }

        // In a real app, this would listen for real-time updates
        // For now, we'll simulate order status updates
        simulateOrderTracking(orderId, callback);
    }

    private void simulateOrderTracking(String orderId, OrderTrackingCallback callback) {
        // This is a simulation - in real app, you'd listen to Firebase changes
        new Thread(() -> {
            try {
                // Simulate order progression
                Thread.sleep(2000);
                if (callback != null) {
                    callback.onStatusUpdate(orderId, Order.OrderStatus.CONFIRMED, "Order confirmed by restaurant");
                }

                Thread.sleep(5000);
                if (callback != null) {
                    callback.onStatusUpdate(orderId, Order.OrderStatus.PREPARING, "Your food is being prepared");
                }

                Thread.sleep(10000);
                if (callback != null) {
                    callback.onStatusUpdate(orderId, Order.OrderStatus.OUT_FOR_DELIVERY, "Order is out for delivery");
                }

                Thread.sleep(15000);
                if (callback != null) {
                    callback.onStatusUpdate(orderId, Order.OrderStatus.DELIVERED, "Order delivered successfully");
                }
            } catch (InterruptedException e) {
                Log.e(TAG, "Order tracking simulation interrupted", e);
            }
        }).start();
    }

    public void updateOrderStatus(String orderId, Order.OrderStatus status, OrderCallback callback) {
        dbManager.updateOrderStatus(orderId, status, new EnhancedDatabaseManager.DatabaseCallback() {
            @Override
            public void onSuccess(String message) {
                Log.d(TAG, "Order status updated: " + orderId + " -> " + status);
                notifyOrderStatusChanged(orderId, status);
                if (callback != null) callback.onSuccess("Order status updated");
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Failed to update order status: " + error);
                if (callback != null) callback.onError(error);
            }
        });
    }

    // ==================== ORDER HISTORY ====================
    
    public void getUserOrders(String userId, OrderHistoryCallback callback) {
        if (userId == null || userId.isEmpty()) {
            if (callback != null) callback.onError("User ID is required");
            return;
        }

        dbManager.getUserOrders(userId, new EnhancedDatabaseManager.OrdersCallback() {
            @Override
            public void onOrdersLoaded(List<Order> orders) {
                Log.d(TAG, "Loaded " + orders.size() + " orders for user: " + userId);
                if (callback != null) callback.onOrdersLoaded(orders);
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Failed to load user orders: " + error);
                if (callback != null) callback.onError(error);
            }
        });
    }

    public void getOrderDetails(String orderId, OrderDetailsCallback callback) {
        // In a real implementation, you'd fetch specific order details
        // For now, we'll use the user orders method and filter
        String userId = getCurrentUserId();
        if (userId == null) {
            if (callback != null) callback.onError("User not logged in");
            return;
        }

        getUserOrders(userId, new OrderHistoryCallback() {
            @Override
            public void onOrdersLoaded(List<Order> orders) {
                for (Order order : orders) {
                    if (order.getOrderId().equals(orderId)) {
                        if (callback != null) callback.onOrderLoaded(order);
                        return;
                    }
                }
                if (callback != null) callback.onError("Order not found");
            }

            @Override
            public void onError(String error) {
                if (callback != null) callback.onError(error);
            }
        });
    }

    // ==================== ORDER ACTIONS ====================
    
    public void cancelOrder(String orderId, String reason, OrderCallback callback) {
        // Check if order can be cancelled (only if not yet preparing)
        getOrderDetails(orderId, new OrderDetailsCallback() {
            @Override
            public void onOrderLoaded(Order order) {
                if (order.getStatus() == Order.OrderStatus.DELIVERED || 
                    order.getStatus() == Order.OrderStatus.CANCELLED) {
                    if (callback != null) callback.onError("Order cannot be cancelled");
                    return;
                }

                if (order.getStatus() == Order.OrderStatus.PREPARING || 
                    order.getStatus() == Order.OrderStatus.OUT_FOR_DELIVERY) {
                    if (callback != null) callback.onError("Order is already being prepared and cannot be cancelled");
                    return;
                }

                // Cancel the order
                updateOrderStatus(orderId, Order.OrderStatus.CANCELLED, new OrderCallback() {
                    @Override
                    public void onOrderPlaced(Order order) {
                        // Not used
                    }

                    @Override
                    public void onSuccess(String message) {
                        Log.d(TAG, "Order cancelled: " + orderId + " Reason: " + reason);
                        if (callback != null) callback.onSuccess("Order cancelled successfully");
                    }

                    @Override
                    public void onError(String error) {
                        if (callback != null) callback.onError(error);
                    }
                });
            }

            @Override
            public void onError(String error) {
                if (callback != null) callback.onError(error);
            }
        });
    }

    public void reorderItems(String orderId, OrderCallback callback) {
        getOrderDetails(orderId, new OrderDetailsCallback() {
            @Override
            public void onOrderLoaded(Order order) {
                // Clear current cart and add items from previous order
                CartService cartService = CartService.getInstance(context);
                cartService.clearCart();

                // Add each item to cart
                for (OrderItem orderItem : order.getItems()) {
                    // Convert OrderItem back to MenuItem (simplified)
                    MenuItem menuItem = createMenuItemFromOrderItem(orderItem, order.getRestaurantId());
                    cartService.addToCart(menuItem, orderItem.getQuantity(), orderItem.getCustomizations());
                }

                if (callback != null) callback.onSuccess("Items added to cart successfully");
                Log.d(TAG, "Reordered items from order: " + orderId);
            }

            @Override
            public void onError(String error) {
                if (callback != null) callback.onError(error);
            }
        });
    }

    private MenuItem createMenuItemFromOrderItem(OrderItem orderItem, String restaurantId) {
        MenuItem menuItem = new MenuItem();
        menuItem.setItemId(orderItem.getItemId());
        menuItem.setName(orderItem.getName());
        menuItem.setPrice(orderItem.getPrice());
        menuItem.setRestaurantId(restaurantId);
        menuItem.setVeg(orderItem.isVeg());
        menuItem.setAvailable(true);
        return menuItem;
    }

    // ==================== RATING AND REVIEW ====================
    
    public void rateOrder(String orderId, float rating, String reviewText, OrderCallback callback) {
        if (rating < 1 || rating > 5) {
            if (callback != null) callback.onError("Rating must be between 1 and 5");
            return;
        }

        getOrderDetails(orderId, new OrderDetailsCallback() {
            @Override
            public void onOrderLoaded(Order order) {
                if (order.getStatus() != Order.OrderStatus.DELIVERED) {
                    if (callback != null) callback.onError("You can only rate delivered orders");
                    return;
                }

                // Create review
                Review review = new Review();
                review.setUserId(order.getUserId());
                review.setRestaurantId(order.getRestaurantId());
                review.setOrderId(orderId);
                review.setRating(rating);
                review.setComment(reviewText);
                review.setReviewDate(System.currentTimeMillis());

                // Save review
                dbManager.saveReview(review, new EnhancedDatabaseManager.DatabaseCallback() {
                    @Override
                    public void onSuccess(String message) {
                        // Update order with rating
                        order.setRestaurantRating(rating);
                        dbManager.saveOrder(order, null);
                        
                        if (callback != null) callback.onSuccess("Thank you for your feedback!");
                        Log.d(TAG, "Order rated: " + orderId + " Rating: " + rating);
                    }

                    @Override
                    public void onError(String error) {
                        if (callback != null) callback.onError("Failed to save rating: " + error);
                    }
                });
            }

            @Override
            public void onError(String error) {
                if (callback != null) callback.onError(error);
            }
        });
    }

    // ==================== LISTENERS ====================
    
    public void addOrderUpdateListener(OrderUpdateListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeOrderUpdateListener(OrderUpdateListener listener) {
        listeners.remove(listener);
    }

    private void notifyOrderPlaced(Order order) {
        for (OrderUpdateListener listener : listeners) {
            listener.onOrderPlaced(order);
        }
    }

    private void notifyOrderStatusChanged(String orderId, Order.OrderStatus status) {
        for (OrderUpdateListener listener : listeners) {
            listener.onOrderStatusChanged(orderId, status);
        }
    }

    // ==================== HELPER METHODS ====================
    
    private String getCurrentUserId() {
        SharedPreferences prefs = context.getSharedPreferences("user_session", Context.MODE_PRIVATE);
        return prefs.getString("user_id", null);
    }

    public boolean canCancelOrder(Order order) {
        return order.getStatus() == Order.OrderStatus.PLACED || 
               order.getStatus() == Order.OrderStatus.CONFIRMED;
    }

    public boolean canRateOrder(Order order) {
        return order.getStatus() == Order.OrderStatus.DELIVERED;
    }

    public String getOrderStatusText(Order.OrderStatus status) {
        switch (status) {
            case PLACED: return "Order Placed";
            case CONFIRMED: return "Order Confirmed";
            case PREPARING: return "Preparing";
            case OUT_FOR_DELIVERY: return "Out for Delivery";
            case DELIVERED: return "Delivered";
            case CANCELLED: return "Cancelled";
            default: return "Unknown";
        }
    }

    public int getOrderStatusProgress(Order.OrderStatus status) {
        switch (status) {
            case PLACED: return 25;
            case CONFIRMED: return 50;
            case PREPARING: return 75;
            case OUT_FOR_DELIVERY: return 90;
            case DELIVERED: return 100;
            case CANCELLED: return 0;
            default: return 0;
        }
    }

    // ==================== CALLBACK INTERFACES ====================
    
    public interface OrderCallback {
        void onOrderPlaced(Order order);
        void onSuccess(String message);
        void onError(String error);
    }

    public interface OrderTrackingCallback {
        void onStatusUpdate(String orderId, Order.OrderStatus status, String message);
        void onError(String error);
    }

    public interface OrderHistoryCallback {
        void onOrdersLoaded(List<Order> orders);
        void onError(String error);
    }

    public interface OrderDetailsCallback {
        void onOrderLoaded(Order order);
        void onError(String error);
    }

    public interface OrderUpdateListener {
        void onOrderPlaced(Order order);
        void onOrderStatusChanged(String orderId, Order.OrderStatus status);
    }
}
