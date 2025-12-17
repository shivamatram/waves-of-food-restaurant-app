package com.example.wavesoffood;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.switchmaterial.SwitchMaterial;

public class SettingsActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private SwitchMaterial notificationsSwitch;
    private SwitchMaterial darkModeSwitch;
    private TextView currentLanguageText;
    
    private static final String PREFS_NAME = "WavesOfFoodSettings";
    private static final String NOTIFICATIONS_KEY = "notifications_enabled";
    private static final String DARK_MODE_KEY = "dark_mode_enabled";
    
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        
        initializeViews();
        setupToolbar();
        loadSettings();
        setupClickListeners();
    }

    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        notificationsSwitch = findViewById(R.id.notifications_switch);
        darkModeSwitch = findViewById(R.id.dark_mode_switch);
        currentLanguageText = findViewById(R.id.current_language_text);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Settings");
        }
        
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void loadSettings() {
        boolean notificationsEnabled = sharedPreferences.getBoolean(NOTIFICATIONS_KEY, true);
        boolean darkModeEnabled = sharedPreferences.getBoolean(DARK_MODE_KEY, false);
        
        if (notificationsSwitch != null) {
            notificationsSwitch.setChecked(notificationsEnabled);
        }
        
        if (darkModeSwitch != null) {
            darkModeSwitch.setChecked(darkModeEnabled);
        }
        
        if (currentLanguageText != null) {
            currentLanguageText.setText("English");
        }
    }

    private void setupClickListeners() {
        if (notificationsSwitch != null) {
            notificationsSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
                saveSetting(NOTIFICATIONS_KEY, isChecked);
                String message = isChecked ? "Notifications enabled" : "Notifications disabled";
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            });
        }
        
        if (darkModeSwitch != null) {
            darkModeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
                saveSetting(DARK_MODE_KEY, isChecked);
                String message = isChecked ? "Dark mode enabled" : "Dark mode disabled";
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            });
        }
    }

    private void saveSetting(String key, boolean value) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(key, value);
        editor.apply();
    }
}
