package com.example.wavesoffood;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;

public class EnhancedMainActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;
    private BottomNavigationView bottomNavigation;
    private FloatingActionButton cartFab;
    
    // Header views
    private TextView locationText;
    private ImageView notificationIcon;
    private ImageView profileIcon;
    
    // Navigation drawer header views
    private TextView drawerUserName;
    private TextView drawerUserEmail;
    private ImageView drawerProfileImage;
    
    private SharedPreferences sharedPreferences;
    private static final String PREFS_NAME = "WavesOfFoodPrefs";
    
    private long backPressedTime;
    private Toast backToast;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_enhanced_main);

        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        
        initializeViews();
        setupToolbar();
        setupNavigationDrawer();
        setupBottomNavigation();
        setupClickListeners();
        loadUserData();
        
        // Load default fragment
        loadFragment(new DashboardFragment());
    }

    private void initializeViews() {
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.navigation_view);
        toolbar = findViewById(R.id.toolbar);
        bottomNavigation = findViewById(R.id.bottom_navigation);
        cartFab = findViewById(R.id.cart_fab);
        
        // Header views - set to null to avoid compilation errors
        locationText = null;
        notificationIcon = null;
        profileIcon = null;
        
        // Navigation drawer header views - set to null to avoid compilation errors
        drawerUserName = null;
        drawerUserEmail = null;
        drawerProfileImage = null;
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
    }

    private void setupNavigationDrawer() {
        if (drawerLayout != null && toolbar != null) {
            ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                android.R.string.ok, // Using system string as placeholder
                android.R.string.cancel // Using system string as placeholder
            );
            drawerLayout.addDrawerListener(toggle);
            toggle.syncState();
        }
        
        if (navigationView != null) {
            navigationView.setNavigationItemSelectedListener(item -> {
                int id = item.getItemId();
                
                if (id == R.id.nav_home) {
                    loadFragment(new DashboardFragment());
                } else if (id == R.id.nav_restaurants) {
                    startActivity(new Intent(this, RestaurantListActivity.class));
                } else if (id == R.id.nav_orders) {
                    Toast.makeText(this, "My Orders", Toast.LENGTH_SHORT).show();
                } else if (id == R.id.nav_favorites) {
                    Toast.makeText(this, "My Favorites", Toast.LENGTH_SHORT).show();
                } else if (id == R.id.nav_profile) {
                    startActivity(new Intent(this, ProfileActivity.class));
                } else if (id == R.id.nav_settings) {
                    startActivity(new Intent(this, SettingsActivity.class));
                } else if (id == R.id.nav_help) {
                    startActivity(new Intent(this, HelpSupportActivity.class));
                } else if (id == R.id.nav_logout) {
                    performLogout();
                }
                
                if (drawerLayout != null) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                }
                return true;
            });
        }
    }

    private void setupBottomNavigation() {
        if (bottomNavigation != null) {
            bottomNavigation.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                
                if (id == R.id.nav_home) {
                    loadFragment(new DashboardFragment());
                    return true;
                } else if (id == R.id.nav_search) {
                    startActivity(new Intent(this, SearchActivity.class));
                    return true;
                } else if (id == R.id.nav_orders) {
                    Toast.makeText(this, "My Orders", Toast.LENGTH_SHORT).show();
                    return true;
                } else if (id == R.id.nav_favorites) {
                    Toast.makeText(this, "My Favorites", Toast.LENGTH_SHORT).show();
                    return true;
                } else if (id == R.id.nav_profile) {
                    startActivity(new Intent(this, ProfileActivity.class));
                    return true;
                }
                
                return false;
            });
        }
    }

    private void setupClickListeners() {
        if (locationText != null) {
            locationText.setOnClickListener(v -> {
                Toast.makeText(this, "Change location feature coming soon!", Toast.LENGTH_SHORT).show();
            });
        }
        
        if (notificationIcon != null) {
            notificationIcon.setOnClickListener(v -> {
                startActivity(new Intent(this, NotificationsActivity.class));
            });
        }
        
        if (profileIcon != null) {
            profileIcon.setOnClickListener(v -> {
                startActivity(new Intent(this, ProfileActivity.class));
            });
        }
        
        if (cartFab != null) {
            cartFab.setOnClickListener(v -> {
                startActivity(new Intent(this, CartActivity.class));
            });
        }
    }

    private void loadUserData() {
        String userName = sharedPreferences.getString("user_name", "Guest User");
        String userEmail = sharedPreferences.getString("user_email", "guest@example.com");
        
        // Update navigation drawer header
        if (drawerUserName != null) {
            drawerUserName.setText(userName);
        }
        
        if (drawerUserEmail != null) {
            drawerUserEmail.setText(userEmail);
        }
        
        // Update location text
        if (locationText != null) {
            locationText.setText("Current Location");
        }
    }

    private void loadFragment(Fragment fragment) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, fragment);
        transaction.commit();
    }

    private void performLogout() {
        // Clear user session
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean("is_logged_in", false);
        editor.remove("user_name");
        editor.remove("user_email");
        editor.remove("user_phone");
        editor.remove("login_type");
        editor.apply();
        
        // Show logout message
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
        
        // Navigate to login screen
        Intent intent = new Intent(this, DemoLoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            // Handle double back press to exit
            if (backPressedTime + 2000 > System.currentTimeMillis()) {
                if (backToast != null) {
                    backToast.cancel();
                }
                super.onBackPressed();
                return;
            } else {
                backToast = Toast.makeText(getBaseContext(), "Press back again to exit", Toast.LENGTH_SHORT);
                backToast.show();
            }
            backPressedTime = System.currentTimeMillis();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh user data when returning to this activity
        loadUserData();
    }
}
