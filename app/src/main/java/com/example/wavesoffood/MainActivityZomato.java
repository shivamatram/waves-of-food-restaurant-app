package com.example.wavesoffood;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MainActivityZomato extends AppCompatActivity {

    // UI Components
    private Toolbar toolbar;
    private BottomNavigationView bottomNavigationView;
    private LinearLayout locationContainer;
    private MaterialCardView profileCard;
    private MaterialCardView searchCard;
    private MaterialCardView deliveryCard;
    private MaterialCardView diningCard;
    private LinearLayout filterContainer;

    // Data
    private List<String> categories;
    private List<String> restaurants;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_zomato_final);

        // Initialize services
        initializeServices();
        
        // Initialize UI components
        initializeViews();
        
        // Setup toolbar
        setupToolbar();
        
        // Setup navigation
        setupBottomNavigation();
        
        // Setup click listeners
        setupClickListeners();
        
        // Setup RecyclerViews
        setupRecyclerViews();
        
        // Load data
        loadData();
        
        // Initialize sample data if needed
        initializeSampleData();
    }

    private void initializeServices() {
        // Services will be initialized later
    }

    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        locationContainer = findViewById(R.id.location_container);
        profileCard = findViewById(R.id.profile_card);
        searchCard = findViewById(R.id.search_card);
        deliveryCard = findViewById(R.id.delivery_card);
        diningCard = findViewById(R.id.dining_card);
        filterContainer = findViewById(R.id.filter_container);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
    }

    private void setupBottomNavigation() {
        bottomNavigationView.setOnItemSelectedListener(new BottomNavigationView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();
                
                if (itemId == R.id.nav_home) {
                    // Already on home
                    return true;
                } else if (itemId == R.id.nav_search) {
                    startActivity(new Intent(MainActivityZomato.this, SearchActivity.class));
                    return true;
                } else if (itemId == R.id.nav_orders) {
                    startActivity(new Intent(MainActivityZomato.this, OrderTrackingActivity.class));
                    return true;
                } else if (itemId == R.id.nav_profile) {
                    startActivity(new Intent(MainActivityZomato.this, ProfileActivity.class));
                    return true;
                }
                
                return false;
            }
        });
    }

    private void setupClickListeners() {
        // Location selector
        locationContainer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Open location selector
                Toast.makeText(MainActivityZomato.this, "Select Location", Toast.LENGTH_SHORT).show();
            }
        });

        // Profile card
        profileCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivityZomato.this, ProfileActivity.class));
            }
        });

        // Search card
        searchCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivityZomato.this, SearchActivity.class));
            }
        });

        // Delivery card
        deliveryCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivityZomato.this, RestaurantListActivity.class));
            }
        });

        // Dining card
        diningCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivityZomato.this, "Dining feature coming soon!", Toast.LENGTH_SHORT).show();
            }
        });

        // Filter container
        filterContainer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Open filters
                Toast.makeText(MainActivityZomato.this, "Filters", Toast.LENGTH_SHORT).show();
            }
        });

        // Setup filter chips
        setupFilterChips();
    }

    private void setupFilterChips() {
        // Filter chips will be implemented later
        Toast.makeText(this, "Filter chips setup", Toast.LENGTH_SHORT).show();
    }

    private void setupRecyclerViews() {
        // Initialize data lists
        categories = new ArrayList<>();
        restaurants = new ArrayList<>();
    }

    private void loadData() {
        // Load categories
        categories.clear();
        categories.addAll(Arrays.asList(
            "Pizza", "Burger", "Chinese", "Indian", "Italian", 
            "Mexican", "Thai", "Japanese", "Desserts", "Beverages"
        ));
        // Categories loaded

        // Load restaurants from database or create sample data
        loadRestaurants();
    }

    private void loadRestaurants() {
        // Load sample restaurant names
        restaurants.clear();
        restaurants.add("McDonald's");
        restaurants.add("KFC");
        restaurants.add("Pizza Hut");
        restaurants.add("Domino's Pizza");
        restaurants.add("Subway");
    }

    private void initializeSampleData() {
        // Sample data initialized
    }

    // Filter methods
    private void filterByRating() {
        Toast.makeText(this, "Showing restaurants with 4.0+ rating", Toast.LENGTH_SHORT).show();
    }

    private void filterByDeliveryTime() {
        Toast.makeText(this, "Showing fast delivery restaurants", Toast.LENGTH_SHORT).show();
    }

    private void filterByOffers() {
        Toast.makeText(this, "Showing restaurants with offers", Toast.LENGTH_SHORT).show();
    }

    private void filterByVeg() {
        Toast.makeText(this, "Showing pure veg restaurants", Toast.LENGTH_SHORT).show();
    }

    private void filterRestaurantsByCategory(String category) {
        Toast.makeText(this, "Showing " + category + " restaurants", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Update cart badge if needed
        updateCartBadge();
    }

    private void updateCartBadge() {
        // Update cart badge when implemented
    }

    @Override
    public void onBackPressed() {
        // Handle back press - exit app with double tap
        super.onBackPressed();
    }
}
