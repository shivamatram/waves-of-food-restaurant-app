package com.example.wavesoffood;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;

import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import com.example.wavesoffood.utils.SessionManager;
import com.example.wavesoffood.models.User;
import com.example.wavesoffood.services.OrderService;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ProfileActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private CollapsingToolbarLayout collapsingToolbar;
    private ImageView profileImage;
    private TextView profileName;
    private TextView profileEmail;
    private TextView ordersCount;
    private TextView favoritesCount;
    private TextView pointsCount;
    private FloatingActionButton editProfileFab;
    
    private String userId;
    private String userName = "John Doe";
    private String userEmail = "john.doe@example.com";
    private String userPhone = "+91 9876543210";
    private int totalOrders = 24;
    private int favoriteRestaurants = 8;
    private int loyaltyPoints = 1250;
    
    // Backend components
    private SessionManager sessionManager;
    private OrderService orderService;
    private User currentUser;
    
    // Menu items
    private LinearLayout personalInfoItem;
    private LinearLayout addressesItem;
    private LinearLayout paymentMethodsItem;
    private LinearLayout orderHistoryItem;
    private LinearLayout favoritesItem;
    private LinearLayout notificationsItem;
    private LinearLayout helpSupportItem;
    private LinearLayout aboutItem;
    private LinearLayout logoutItem;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Initialize backend components
        sessionManager = SessionManager.getInstance(this);
        orderService = OrderService.getInstance(this);
        
        // Get user data from intent or load from preferences
        loadUserData();
        
        initializeViews();
        setupToolbar();
        setupClickListeners();
        updateUserInfo();
    }

    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        collapsingToolbar = findViewById(R.id.collapsing_toolbar);
        profileImage = findViewById(R.id.profile_image);
        profileName = findViewById(R.id.user_name);
        profileEmail = findViewById(R.id.user_email);
        ordersCount = findViewById(R.id.orders_count);
        favoritesCount = findViewById(R.id.favorites_count);
        pointsCount = findViewById(R.id.points_count);
        editProfileFab = findViewById(R.id.edit_profile_fab);
        
        // Menu items
        personalInfoItem = findViewById(R.id.personal_info_item);
        addressesItem = findViewById(R.id.addresses_item);
        paymentMethodsItem = findViewById(R.id.payment_methods_item);
        orderHistoryItem = findViewById(R.id.order_history_item);
        favoritesItem = findViewById(R.id.favorite_restaurants_item);
        notificationsItem = findViewById(R.id.notifications_item);
        helpSupportItem = findViewById(R.id.help_support_item);
        aboutItem = findViewById(R.id.about_item);
        logoutItem = findViewById(R.id.logout_item);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        
        toolbar.setNavigationOnClickListener(v -> finish());
        
        if (collapsingToolbar != null) {
            collapsingToolbar.setTitle("My Profile");
        }
    }

    private void loadUserData() {
        currentUser = sessionManager.getCurrentUser();
        if (currentUser != null) {
            userId = currentUser.getUserId();
            userName = currentUser.getName() != null ? currentUser.getName() : "User";
            userEmail = currentUser.getEmail() != null ? currentUser.getEmail() : "";
            userPhone = currentUser.getPhone() != null ? currentUser.getPhone() : "";
        } else {
            // Fallback to sample data
            userId = "demo_user";
            userName = "Demo User";
            userEmail = "demo@wavesoffood.com";
            userPhone = "+91 9999999999";
        }
        
        // Load user statistics
        loadUserStatistics();
    }
    
    private void loadUserStatistics() {
        if (userId != null) {
            // In a real implementation, these would be loaded from the database
            // For now, using sample data
            totalOrders = 24;
            favoriteRestaurants = 8;
            loyaltyPoints = 1250;
        }
    }

    private void updateUserInfo() {
        // Set user info
        if (profileName != null) {
            profileName.setText(userName);
        }
        
        // Update collapsing toolbar title
        if (collapsingToolbar != null) {
            collapsingToolbar.setTitle(userName);
        }
        
        if (profileEmail != null) {
            profileEmail.setText(userEmail);
        }
        
        // Load user stats (in a real app, these would come from your database)
        if (ordersCount != null) {
            ordersCount.setText(String.valueOf(totalOrders));
        }
        
        if (favoritesCount != null) {
            favoritesCount.setText(String.valueOf(favoriteRestaurants));
        }
        
        if (pointsCount != null) {
            pointsCount.setText(String.format(Locale.getDefault(), "%,d", loyaltyPoints));
        }
    }

    private void showPersonalInfoDialog() {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Personal Information");
        
        StringBuilder info = new StringBuilder();
        info.append("Name: ").append(userName).append("\n\n");
        info.append("Email: ").append(userEmail).append("\n\n");
        info.append("Phone: ").append(userPhone).append("\n\n");
        info.append("Member Since: ").append("January 2024").append("\n\n");
        info.append("Total Orders: ").append(totalOrders).append("\n\n");
        info.append("Loyalty Points: ").append(loyaltyPoints);
        
        builder.setMessage(info.toString());
        builder.setPositiveButton("Edit", (dialog, which) -> showEditProfileDialog());
        builder.setNegativeButton("Close", null);
        builder.show();
    }
    
    private void showAddressesDialog() {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Saved Addresses");
        
        String[] addresses = {
            "🏠 Home\n123 Main Street, City, State 12345",
            "🏢 Office\n456 Business Park, Corporate District",
            "📍 Other\n789 Friend's Place, Another Area"
        };
        
        builder.setItems(addresses, (dialog, which) -> {
            Toast.makeText(this, "Selected: " + addresses[which].split("\n")[0], Toast.LENGTH_SHORT).show();
        });
        builder.setNegativeButton("Close", null);
        builder.show();
    }
    
    private void showPaymentMethodsDialog() {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Payment Methods");
        
        String[] paymentMethods = {
            "💳 Credit Card ending in 1234",
            "💳 Debit Card ending in 5678",
            "📱 UPI - user@paytm",
            "💰 Cash on Delivery",
            "🏦 Net Banking"
        };
        
        builder.setItems(paymentMethods, (dialog, which) -> {
            Toast.makeText(this, "Selected: " + paymentMethods[which], Toast.LENGTH_SHORT).show();
        });
        builder.setNegativeButton("Close", null);
        builder.show();
    }
    
    private void showEditProfileDialog() {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Edit Profile");
        builder.setMessage("Profile editing functionality will be available in the next update. For now, you can contact support to update your profile information.");
        builder.setPositiveButton("Contact Support", (dialog, which) -> {
            Toast.makeText(this, "Opening support chat...", Toast.LENGTH_SHORT).show();
        });
        builder.setNegativeButton("Close", null);
        builder.show();
    }
    
    private void showLogoutDialog() {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Logout");
        builder.setMessage("Are you sure you want to logout?");
        builder.setPositiveButton("Yes, Logout", (dialog, which) -> {
            // Perform logout
            sessionManager.logout();
            
            // Navigate to login screen
            Intent loginIntent = new Intent(this, DemoLoginActivity.class);
            loginIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(loginIntent);
            finish();
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void setupClickListeners() {
        if (editProfileFab != null) {
            editProfileFab.setOnClickListener(v -> {
                showPersonalInfoDialog();
            });
        }
        
        if (personalInfoItem != null) {
            personalInfoItem.setOnClickListener(v -> {
                showPersonalInfoDialog();
            });
        }
        
        if (addressesItem != null) {
            addressesItem.setOnClickListener(v -> {
                showAddressesDialog();
            });
        }
        
        if (paymentMethodsItem != null) {
            paymentMethodsItem.setOnClickListener(v -> {
                showPaymentMethodsDialog();
            });
        }
        
        if (orderHistoryItem != null) {
            orderHistoryItem.setOnClickListener(v -> {
                Toast.makeText(this, "Order history feature coming soon!", Toast.LENGTH_SHORT).show();
            });
        }
        
        if (favoritesItem != null) {
            favoritesItem.setOnClickListener(v -> {
                Toast.makeText(this, "Favorites feature coming soon!", Toast.LENGTH_SHORT).show();
            });
        }
        
        if (notificationsItem != null) {
            notificationsItem.setOnClickListener(v -> {
                startActivity(new Intent(this, NotificationsActivity.class));
            });
        }
        
        if (helpSupportItem != null) {
            helpSupportItem.setOnClickListener(v -> {
                startActivity(new Intent(this, HelpSupportActivity.class));
            });
        }
        
        if (aboutItem != null) {
            aboutItem.setOnClickListener(v -> {
                startActivity(new Intent(this, AboutActivity.class));
            });
        }
        
        if (logoutItem != null) {
            logoutItem.setOnClickListener(v -> {
                showLogoutDialog();
            });
        }
        
        // Add food preferences click handler
        LinearLayout foodPreferencesItem = findViewById(R.id.food_preferences_item);
        if (foodPreferencesItem != null) {
            foodPreferencesItem.setOnClickListener(v -> {
                showFoodPreferences();
            });
        }
    }

    private void showFoodPreferences() {
        String[] preferences = {
            "Vegetarian - ON",
            "Vegan - OFF",
            "Gluten-Free - OFF",
            "Spicy Food - ON",
            "Dairy-Free - OFF"
        };
        
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Food Preferences");
        builder.setItems(preferences, (dialog, which) -> {
            Toast.makeText(this, "Toggle: " + preferences[which], Toast.LENGTH_SHORT).show();
        });
        builder.setNegativeButton("Close", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }
}
