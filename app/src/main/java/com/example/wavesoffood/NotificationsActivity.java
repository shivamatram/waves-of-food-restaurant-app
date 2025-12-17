package com.example.wavesoffood;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.switchmaterial.SwitchMaterial;

public class NotificationsActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private SwitchMaterial orderUpdatesSwitch;
    private SwitchMaterial promotionalOffersSwitch;
    private SwitchMaterial newRestaurantsSwitch;
    private TextView clearAllText;
    
    private SharedPreferences sharedPreferences;
    private static final String PREFS_NAME = "WavesOfFoodPrefs";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        
        initializeViews();
        setupToolbar();
        setupClickListeners();
        loadNotificationSettings();
    }

    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        orderUpdatesSwitch = findViewById(R.id.order_updates_switch);
        promotionalOffersSwitch = findViewById(R.id.promotional_offers_switch);
        newRestaurantsSwitch = findViewById(R.id.new_restaurants_switch);
        clearAllText = findViewById(R.id.clear_all_text);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Notifications");
        }
        
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupClickListeners() {
        // Order Updates Switch
        if (orderUpdatesSwitch != null) {
            orderUpdatesSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
                saveNotificationSetting("order_updates_enabled", isChecked);
                String message = isChecked ? "Order update notifications enabled" : "Order update notifications disabled";
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            });
        }
        
        // Promotional Offers Switch
        if (promotionalOffersSwitch != null) {
            promotionalOffersSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
                saveNotificationSetting("promotional_offers_enabled", isChecked);
                String message = isChecked ? "Promotional notifications enabled" : "Promotional notifications disabled";
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            });
        }
        
        // New Restaurants Switch
        if (newRestaurantsSwitch != null) {
            newRestaurantsSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
                saveNotificationSetting("new_restaurants_enabled", isChecked);
                String message = isChecked ? "New restaurant notifications enabled" : "New restaurant notifications disabled";
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            });
        }
        
        // Clear All Notifications
        if (clearAllText != null) {
            clearAllText.setOnClickListener(v -> {
                clearAllNotifications();
            });
        }
    }

    private void loadNotificationSettings() {
        // Load notification preferences
        boolean orderUpdatesEnabled = sharedPreferences.getBoolean("order_updates_enabled", true);
        boolean promotionalOffersEnabled = sharedPreferences.getBoolean("promotional_offers_enabled", true);
        boolean newRestaurantsEnabled = sharedPreferences.getBoolean("new_restaurants_enabled", false);
        
        if (orderUpdatesSwitch != null) {
            orderUpdatesSwitch.setChecked(orderUpdatesEnabled);
        }
        
        if (promotionalOffersSwitch != null) {
            promotionalOffersSwitch.setChecked(promotionalOffersEnabled);
        }
        
        if (newRestaurantsSwitch != null) {
            newRestaurantsSwitch.setChecked(newRestaurantsEnabled);
        }
    }

    private void saveNotificationSetting(String key, boolean value) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(key, value);
        editor.apply();
    }

    private void clearAllNotifications() {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Clear All Notifications");
        builder.setMessage("Are you sure you want to clear all notifications? This action cannot be undone.");
        
        builder.setPositiveButton("Clear All", (dialog, which) -> {
            Toast.makeText(this, "All notifications cleared", Toast.LENGTH_SHORT).show();
        });
        
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    public void markNotificationAsRead(String notificationId) {
        Toast.makeText(this, "Notification marked as read", Toast.LENGTH_SHORT).show();
    }

    public void deleteNotification(String notificationId) {
        Toast.makeText(this, "Notification deleted", Toast.LENGTH_SHORT).show();
    }
}
