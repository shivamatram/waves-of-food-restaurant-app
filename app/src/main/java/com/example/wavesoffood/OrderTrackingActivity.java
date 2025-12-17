package com.example.wavesoffood;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

public class OrderTrackingActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private TextView orderNumberText;
    private TextView orderStatusText;
    private TextView estimatedTimeText;
    private ProgressBar orderProgressBar;
    private ImageView orderStatusIcon;
    
    // Order timeline views
    private View orderPlacedIndicator;
    private View orderConfirmedIndicator;
    private View orderPreparingIndicator;
    private View orderReadyIndicator;
    private View orderDeliveredIndicator;
    
    private TextView orderPlacedTime;
    private TextView orderConfirmedTime;
    private TextView orderPreparingTime;
    private TextView orderReadyTime;
    private TextView orderDeliveredTime;
    
    // Restaurant info
    private TextView restaurantName;
    private TextView restaurantAddress;
    private MaterialButton callRestaurantButton;
    
    // Order items
    private RecyclerView orderItemsRecyclerView;
    
    // Delivery info
    private TextView deliveryAddressText;
    private TextView orderTotalText;
    
    // Action buttons
    private MaterialButton cancelOrderButton;
    private MaterialButton reorderButton;
    private androidx.appcompat.widget.AppCompatImageView helpButton;
    
    private String orderId;
    private double orderTotal;
    private int currentOrderStatus = 1; // 1=Placed, 2=Confirmed, 3=Preparing, 4=Ready, 5=Delivered
    private Handler statusUpdateHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_tracking);

        // Get order data from intent
        Intent intent = getIntent();
        orderTotal = intent.getDoubleExtra("order_total", 0.0);
        orderId = intent.getStringExtra("order_id");
        
        if (orderId == null) {
            orderId = "ORD" + System.currentTimeMillis();
        }

        initializeViews();
        setupToolbar();
        setupClickListeners();
        loadOrderData();
        setupOrderItemsRecyclerView();
        startOrderStatusUpdates();
    }

    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        orderNumberText = null;
        orderStatusText = null;
        estimatedTimeText = null;
        orderProgressBar = null;
        orderStatusIcon = null;
        
        // Timeline indicators - set to null
        orderPlacedIndicator = null;
        orderConfirmedIndicator = null;
        orderPreparingIndicator = null;
        orderReadyIndicator = null;
        orderDeliveredIndicator = null;
        
        // Timeline timestamps - set to null
        orderPlacedTime = null;
        orderConfirmedTime = null;
        orderPreparingTime = null;
        orderReadyTime = null;
        orderDeliveredTime = null;
        
        // Restaurant info - set to null
        restaurantName = null;
        restaurantAddress = null;
        callRestaurantButton = null;
        
        // Order details - set to null
        orderItemsRecyclerView = null;
        deliveryAddressText = null;
        orderTotalText = null;
        
        // Action buttons - set to null
        cancelOrderButton = null;
        reorderButton = null;
        helpButton = findViewById(R.id.help_button);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Track Order");
        }
        
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupClickListeners() {
        if (callRestaurantButton != null) {
            callRestaurantButton.setOnClickListener(v -> {
                Toast.makeText(this, "Calling restaurant...", Toast.LENGTH_SHORT).show();
            });
        }
        
        if (cancelOrderButton != null) {
            cancelOrderButton.setOnClickListener(v -> {
                cancelOrder();
            });
        }
        
        if (reorderButton != null) {
            reorderButton.setOnClickListener(v -> {
                reorder();
            });
        }
        
        if (helpButton != null) {
            helpButton.setOnClickListener(v -> {
                Toast.makeText(this, "Opening help & support...", Toast.LENGTH_SHORT).show();
            });
        }
    }

    private void loadOrderData() {
        // Load order details
        if (orderNumberText != null) {
            orderNumberText.setText("Order #" + orderId);
        }
        
        // Load restaurant info
        if (restaurantName != null) {
            restaurantName.setText("The Spice Garden");
        }
        
        if (restaurantAddress != null) {
            restaurantAddress.setText("123 Restaurant Street, Food District");
        }
        
        // Load delivery address
        if (deliveryAddressText != null) {
            deliveryAddressText.setText("Home\n123 Main Street, City, State 12345");
        }
        
        // Load order total
        if (orderTotalText != null) {
            orderTotalText.setText("₹" + String.format("%.0f", orderTotal));
        }
        
        // Set initial order status
        updateOrderStatus(currentOrderStatus);
    }

    private void setupOrderItemsRecyclerView() {
        if (orderItemsRecyclerView != null) {
            orderItemsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
            // In a real app, you would set up an adapter with order items
            // orderItemsRecyclerView.setAdapter(new OrderItemsAdapter(orderItems));
        }
    }

    private void startOrderStatusUpdates() {
        statusUpdateHandler = new Handler();
        
        // Simulate order status updates every 30 seconds
        statusUpdateHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (currentOrderStatus < 5) {
                    currentOrderStatus++;
                    updateOrderStatus(currentOrderStatus);
                    
                    // Continue updating until delivered
                    if (currentOrderStatus < 5) {
                        statusUpdateHandler.postDelayed(this, 30000); // 30 seconds
                    }
                }
            }
        }, 30000); // Start after 30 seconds
    }

    private void updateOrderStatus(int status) {
        String statusText = "";
        String estimatedTime = "";
        int progressPercentage = 0;
        
        // Reset all indicators
        resetTimelineIndicators();
        
        switch (status) {
            case 1: // Order Placed
                statusText = "Order Placed";
                estimatedTime = "25-30 mins";
                progressPercentage = 20;
                updateTimelineIndicator(orderPlacedIndicator, orderPlacedTime, getCurrentTime());
                break;
                
            case 2: // Order Confirmed
                statusText = "Order Confirmed";
                estimatedTime = "20-25 mins";
                progressPercentage = 40;
                updateTimelineIndicator(orderPlacedIndicator, orderPlacedTime, getCurrentTime(-5));
                updateTimelineIndicator(orderConfirmedIndicator, orderConfirmedTime, getCurrentTime());
                break;
                
            case 3: // Preparing
                statusText = "Preparing Your Order";
                estimatedTime = "15-20 mins";
                progressPercentage = 60;
                updateTimelineIndicator(orderPlacedIndicator, orderPlacedTime, getCurrentTime(-10));
                updateTimelineIndicator(orderConfirmedIndicator, orderConfirmedTime, getCurrentTime(-5));
                updateTimelineIndicator(orderPreparingIndicator, orderPreparingTime, getCurrentTime());
                break;
                
            case 4: // Ready for Pickup/Delivery
                statusText = "Order Ready";
                estimatedTime = "5-10 mins";
                progressPercentage = 80;
                updateTimelineIndicator(orderPlacedIndicator, orderPlacedTime, getCurrentTime(-15));
                updateTimelineIndicator(orderConfirmedIndicator, orderConfirmedTime, getCurrentTime(-10));
                updateTimelineIndicator(orderPreparingIndicator, orderPreparingTime, getCurrentTime(-5));
                updateTimelineIndicator(orderReadyIndicator, orderReadyTime, getCurrentTime());
                break;
                
            case 5: // Delivered
                statusText = "Order Delivered";
                estimatedTime = "Delivered";
                progressPercentage = 100;
                updateTimelineIndicator(orderPlacedIndicator, orderPlacedTime, getCurrentTime(-20));
                updateTimelineIndicator(orderConfirmedIndicator, orderConfirmedTime, getCurrentTime(-15));
                updateTimelineIndicator(orderPreparingIndicator, orderPreparingTime, getCurrentTime(-10));
                updateTimelineIndicator(orderReadyIndicator, orderReadyTime, getCurrentTime(-5));
                updateTimelineIndicator(orderDeliveredIndicator, orderDeliveredTime, getCurrentTime());
                
                // Hide cancel button when delivered
                if (cancelOrderButton != null) {
                    cancelOrderButton.setVisibility(View.GONE);
                }
                break;
        }
        
        // Update UI
        if (orderStatusText != null) {
            orderStatusText.setText(statusText);
        }
        
        if (estimatedTimeText != null) {
            estimatedTimeText.setText(estimatedTime);
        }
        
        if (orderProgressBar != null) {
            orderProgressBar.setProgress(progressPercentage);
        }
        
        // Show toast for status updates (except initial load)
        if (status > 1) {
            Toast.makeText(this, statusText, Toast.LENGTH_SHORT).show();
        }
    }

    private void resetTimelineIndicators() {
        // Reset all timeline indicators to inactive state
        View[] indicators = {orderPlacedIndicator, orderConfirmedIndicator, 
                           orderPreparingIndicator, orderReadyIndicator, orderDeliveredIndicator};
        TextView[] times = {orderPlacedTime, orderConfirmedTime, 
                          orderPreparingTime, orderReadyTime, orderDeliveredTime};
        
        for (View indicator : indicators) {
            if (indicator != null) {
                indicator.setActivated(false);
            }
        }
        
        for (TextView time : times) {
            if (time != null) {
                time.setText("");
                time.setVisibility(View.GONE);
            }
        }
    }

    private void updateTimelineIndicator(View indicator, TextView timeText, String time) {
        if (indicator != null) {
            indicator.setActivated(true);
        }
        
        if (timeText != null) {
            timeText.setText(time);
            timeText.setVisibility(View.VISIBLE);
        }
    }

    private String getCurrentTime() {
        return getCurrentTime(0);
    }

    private String getCurrentTime(int minutesOffset) {
        // Simple time formatting (in a real app, use proper date/time formatting)
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.add(java.util.Calendar.MINUTE, minutesOffset);
        
        int hour = cal.get(java.util.Calendar.HOUR_OF_DAY);
        int minute = cal.get(java.util.Calendar.MINUTE);
        
        return String.format("%02d:%02d", hour, minute);
    }

    private void cancelOrder() {
        if (currentOrderStatus >= 4) {
            Toast.makeText(this, "Cannot cancel order. It's already being prepared.", Toast.LENGTH_LONG).show();
            return;
        }
        
        // Show confirmation dialog in a real app
        Toast.makeText(this, "Order cancelled successfully", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void reorder() {
        Toast.makeText(this, "Adding items to cart for reorder...", Toast.LENGTH_SHORT).show();
        // In a real app, navigate back to restaurant menu or cart
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (statusUpdateHandler != null) {
            statusUpdateHandler.removeCallbacksAndMessages(null);
        }
    }
}
