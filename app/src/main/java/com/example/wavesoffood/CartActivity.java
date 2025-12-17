package com.example.wavesoffood;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import com.example.wavesoffood.adapters.CartItemAdapter;
import com.example.wavesoffood.models.CartItem;
import com.example.wavesoffood.services.CartService;

import java.util.ArrayList;
import java.util.List;

public class CartActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private TextView restaurantName;
    private TextView restaurantInfo;
    private MaterialButton callRestaurantButton;
    private RecyclerView cartItemsRecyclerView;
    private TextInputEditText couponEditText;
    private MaterialButton applyCouponButton;
    private TextView itemTotalText;
    private TextView deliveryChargeText;
    private TextView taxesText;
    private TextView discountText;
    private TextView grandTotalText;
    private TextView deliveryAddressText;
    private MaterialButton changeAddressButton;
    private TextView paymentMethodText;
    private MaterialButton changePaymentButton;
    private MaterialButton checkoutButton;
    
    // Cart components
    private CartService cartService;
    private CartItemAdapter cartAdapter;
    
    // Cart data
    private double itemTotal = 0.0;
    private double deliveryCharge = 40.0;
    private double taxes = 0.0;
    private double discount = 0.0;
    private double grandTotal = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);
        
        initializeViews();
        setupToolbar();
        setupCartService();
        setupRecyclerView();
        setupClickListeners();
        loadCartData();
        calculateTotals();
    }

    private void initializeViews() {
        // Initialize views that exist in the layout
        toolbar = findViewById(R.id.toolbar);
        restaurantName = findViewById(R.id.restaurant_name);
        cartItemsRecyclerView = findViewById(R.id.cart_items_recycler_view);
        checkoutButton = findViewById(R.id.checkout_button);
        
        // Initialize bill detail views
        itemTotalText = findViewById(R.id.item_total);
        deliveryChargeText = findViewById(R.id.delivery_fee);
        taxesText = findViewById(R.id.taxes_charges);
        discountText = findViewById(R.id.discount_amount);
        grandTotalText = findViewById(R.id.total_amount);
        
        // Initialize address and payment views
        deliveryAddressText = findViewById(R.id.delivery_address);
        changeAddressButton = findViewById(R.id.change_address);
        changePaymentButton = findViewById(R.id.change_payment);
        
        // Views that don't exist in current layout
        callRestaurantButton = null;
        restaurantInfo = null;
        couponEditText = null;
        applyCouponButton = null;
        paymentMethodText = null;
    }

    private void setupToolbar() {
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setTitle("Cart");
            }
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        }
    }

    private void setupCartService() {
        cartService = CartService.getInstance(this);
    }

    private void setupRecyclerView() {
        if (cartItemsRecyclerView != null) {
            cartAdapter = new CartItemAdapter();
            cartItemsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
            cartItemsRecyclerView.setAdapter(cartAdapter);
            
            cartAdapter.setOnCartItemClickListener(new CartItemAdapter.OnCartItemClickListener() {
                @Override
                public void onIncreaseQuantity(CartItem item) {
                    cartService.updateItemQuantity(item.getItemId(), item.getQuantity() + 1, new CartService.CartOperationCallback() {
                        @Override
                        public void onSuccess(String message) {
                            loadCartData();
                            calculateTotals();
                        }

                        @Override
                        public void onError(String error) {
                            Toast.makeText(CartActivity.this, error, Toast.LENGTH_SHORT).show();
                        }
                    });
                }

                @Override
                public void onDecreaseQuantity(CartItem item) {
                    if (item.getQuantity() > 1) {
                        cartService.updateItemQuantity(item.getItemId(), item.getQuantity() - 1, new CartService.CartOperationCallback() {
                            @Override
                            public void onSuccess(String message) {
                                loadCartData();
                                calculateTotals();
                            }

                            @Override
                            public void onError(String error) {
                                Toast.makeText(CartActivity.this, error, Toast.LENGTH_SHORT).show();
                            }
                        });
                    } else {
                        onRemoveItem(item);
                    }
                }

                @Override
                public void onRemoveItem(CartItem item) {
                    cartService.removeFromCart(item.getItemId(), new CartService.CartOperationCallback() {
                        @Override
                        public void onSuccess(String message) {
                            Toast.makeText(CartActivity.this, message, Toast.LENGTH_SHORT).show();
                            loadCartData();
                            calculateTotals();
                            
                            // If cart is empty, finish activity
                            if (cartService.isCartEmpty()) {
                                finish();
                            }
                        }

                        @Override
                        public void onError(String error) {
                            Toast.makeText(CartActivity.this, error, Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            });
        }
    }

    private void setupClickListeners() {
        if (callRestaurantButton != null) {
            callRestaurantButton.setOnClickListener(v -> {
                Toast.makeText(this, "Calling restaurant...", Toast.LENGTH_SHORT).show();
            });
        }

        if (applyCouponButton != null) {
            applyCouponButton.setOnClickListener(v -> applyCoupon());
        }

        if (changeAddressButton != null) {
            changeAddressButton.setOnClickListener(v -> {
                Toast.makeText(this, "Change address clicked", Toast.LENGTH_SHORT).show();
            });
        }

        if (changePaymentButton != null) {
            changePaymentButton.setOnClickListener(v -> {
                Toast.makeText(this, "Change payment method clicked", Toast.LENGTH_SHORT).show();
            });
        }

        if (checkoutButton != null) {
            checkoutButton.setOnClickListener(v -> proceedToCheckout());
        }
        
        // Clear cart button
        View clearCartButton = findViewById(R.id.clear_cart_button);
        if (clearCartButton != null) {
            clearCartButton.setOnClickListener(v -> {
                cartService.clearCart(new CartService.CartOperationCallback() {
                    @Override
                    public void onSuccess(String message) {
                        Toast.makeText(CartActivity.this, "Cart cleared", Toast.LENGTH_SHORT).show();
                        finish();
                    }

                    @Override
                    public void onError(String error) {
                        Toast.makeText(CartActivity.this, error, Toast.LENGTH_SHORT).show();
                    }
                });
            });
        }
        
        // Add more items button
        View addMoreItemsButton = findViewById(R.id.add_more_items);
        if (addMoreItemsButton != null) {
            addMoreItemsButton.setOnClickListener(v -> {
                onBackPressed(); // Go back to restaurant menu
            });
        }
    }

    private void loadCartData() {
        if (cartService == null) return;
        
        // Load cart items
        List<CartItem> cartItems = cartService.getCartItems();
        if (cartAdapter != null) {
            cartAdapter.setCartItems(cartItems);
        }
        
        // Load restaurant info from cart
        if (restaurantName != null) {
            String restaurantNameText = cartService.getCurrentCart().getRestaurantName();
            if (restaurantNameText != null && !restaurantNameText.isEmpty()) {
                restaurantName.setText(restaurantNameText);
            } else {
                restaurantName.setText("Restaurant");
            }
        }
        
        // Load delivery address
        if (deliveryAddressText != null) {
            deliveryAddressText.setText("Home\n123 Main Street, City - 123456");
        }
        
        // Calculate totals from cart
        itemTotal = cartService.getCurrentCart().getSubtotal();
        
        // Update item count
        TextView itemsCount = findViewById(R.id.items_count);
        if (itemsCount != null) {
            int count = cartService.getCartItemCount();
            itemsCount.setText(count + " item" + (count != 1 ? "s" : ""));
        }
        
        // Check if cart is empty
        if (cartService.isCartEmpty()) {
            Toast.makeText(this, "Your cart is empty", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
    }

    private void applyCoupon() {
        if (couponEditText != null) {
            String couponCode = couponEditText.getText().toString().trim();
            
            if (couponCode.isEmpty()) {
                Toast.makeText(this, "Please enter a coupon code", Toast.LENGTH_SHORT).show();
                return;
            }
            
            // Sample coupon validation
            if (couponCode.equalsIgnoreCase("SAVE20")) {
                discount = itemTotal * 0.20; // 20% discount
                Toast.makeText(this, "Coupon applied! You saved ₹" + String.format("%.0f", discount), Toast.LENGTH_SHORT).show();
                calculateTotals();
            } else {
                Toast.makeText(this, "Invalid coupon code", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void calculateTotals() {
        taxes = (itemTotal - discount) * 0.05; // 5% tax
        grandTotal = itemTotal + deliveryCharge + taxes - discount;
        
        // Update UI
        if (itemTotalText != null) {
            itemTotalText.setText("₹" + String.format("%.0f", itemTotal));
        }
        if (deliveryChargeText != null) {
            deliveryChargeText.setText("₹" + String.format("%.0f", deliveryCharge));
        }
        if (taxesText != null) {
            taxesText.setText("₹" + String.format("%.0f", taxes));
        }
        if (discountText != null) {
            discountText.setText("-₹" + String.format("%.0f", discount));
        }
        if (grandTotalText != null) {
            grandTotalText.setText("₹" + String.format("%.0f", grandTotal));
        }
        if (checkoutButton != null) {
            checkoutButton.setText("Proceed to Pay ₹" + String.format("%.0f", grandTotal));
        }
    }

    private void proceedToCheckout() {
        Toast.makeText(this, "Proceeding to payment...", Toast.LENGTH_SHORT).show();
        // In a real app, you would navigate to payment activity
        Intent intent = new Intent(this, OrderTrackingActivity.class);
        startActivity(intent);
    }

    public void removeCartItem(String itemId) {
        // Remove item from cart
        Toast.makeText(this, "Item removed from cart", Toast.LENGTH_SHORT).show();
        calculateTotals();
    }
}
