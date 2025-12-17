package com.example.wavesoffood;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;

public class EnhancedProfileActivity extends AppCompatActivity {

    private ImageView backButton;
    private ImageView editProfileButton;
    private ImageView profileImage;
    private ImageView editProfileImage;
    private TextView userName;
    private TextView userEmail;
    private TextView ordersCount;
    private TextView favoritesCount;
    private TextView rewardsPoints;
    private MaterialButton logoutButton;
    
    private View personalInfoItem;
    private View addressesItem;
    private View paymentMethodsItem;
    private View tableBookingItem;
    private View orderHistoryItem;
    private View favoritesItem;
    private View reviewsItem;
    private View notificationsItem;
    private View helpSupportItem;
    private View settingsItem;
    
    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_enhanced_profile);

        preferences = getSharedPreferences("WavesOfFoodPrefs", MODE_PRIVATE);
        
        initializeViews();
        setupClickListeners();
        loadUserData();
    }

    private void initializeViews() {
        backButton = findViewById(R.id.back_button);
        editProfileButton = findViewById(R.id.edit_profile_button);
        profileImage = findViewById(R.id.profile_image);
        editProfileImage = findViewById(R.id.edit_profile_image);
        userName = findViewById(R.id.user_name);
        userEmail = findViewById(R.id.user_email);
        ordersCount = findViewById(R.id.orders_count);
        favoritesCount = findViewById(R.id.favorites_count);
        rewardsPoints = findViewById(R.id.rewards_points);
        logoutButton = findViewById(R.id.logout_button);
        
        // Menu items
        personalInfoItem = findViewById(R.id.personal_info_item);
        addressesItem = findViewById(R.id.addresses_item);
        paymentMethodsItem = findViewById(R.id.payment_methods_item);
        tableBookingItem = findViewById(R.id.table_booking_item);
        orderHistoryItem = findViewById(R.id.order_history_item);
        favoritesItem = findViewById(R.id.favorites_item);
        reviewsItem = findViewById(R.id.reviews_item);
        notificationsItem = findViewById(R.id.notifications_item);
        helpSupportItem = findViewById(R.id.help_support_item);
        settingsItem = findViewById(R.id.settings_item);
    }

    private void setupClickListeners() {
        backButton.setOnClickListener(v -> finish());
        
        editProfileButton.setOnClickListener(v -> {
            Toast.makeText(this, "Edit Profile", Toast.LENGTH_SHORT).show();
        });
        
        editProfileImage.setOnClickListener(v -> {
            Toast.makeText(this, "Change Profile Picture", Toast.LENGTH_SHORT).show();
        });
        
        personalInfoItem.setOnClickListener(v -> {
            Toast.makeText(this, "Personal Information", Toast.LENGTH_SHORT).show();
        });
        
        addressesItem.setOnClickListener(v -> {
            Toast.makeText(this, "Manage Addresses", Toast.LENGTH_SHORT).show();
        });
        
        paymentMethodsItem.setOnClickListener(v -> {
            Intent intent = new Intent(this, PaymentMethodsActivity.class);
            startActivity(intent);
        });
        
        tableBookingItem.setOnClickListener(v -> {
            Intent intent = new Intent(this, TableBookingActivity.class);
            startActivity(intent);
        });
        
        orderHistoryItem.setOnClickListener(v -> {
            Toast.makeText(this, "Order History", Toast.LENGTH_SHORT).show();
        });
        
        favoritesItem.setOnClickListener(v -> {
            Toast.makeText(this, "Favorite Restaurants", Toast.LENGTH_SHORT).show();
        });
        
        reviewsItem.setOnClickListener(v -> {
            Toast.makeText(this, "My Reviews", Toast.LENGTH_SHORT).show();
        });
        
        notificationsItem.setOnClickListener(v -> {
            Toast.makeText(this, "Notifications", Toast.LENGTH_SHORT).show();
        });
        
        helpSupportItem.setOnClickListener(v -> {
            Toast.makeText(this, "Help & Support", Toast.LENGTH_SHORT).show();
        });
        
        settingsItem.setOnClickListener(v -> {
            Toast.makeText(this, "App Settings", Toast.LENGTH_SHORT).show();
        });
        
        logoutButton.setOnClickListener(v -> {
            performLogout();
        });
    }

    private void loadUserData() {
        String name = preferences.getString("userName", "User");
        String email = preferences.getString("userEmail", "user@example.com");
        
        userName.setText(name);
        userEmail.setText(email);
        
        // Load sample data
        ordersCount.setText("24");
        favoritesCount.setText("12");
        rewardsPoints.setText("1,250");
    }

    private void performLogout() {
        SharedPreferences.Editor editor = preferences.edit();
        editor.clear();
        editor.apply();
        
        Intent intent = new Intent(this, ModernLoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
        
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
    }
}
