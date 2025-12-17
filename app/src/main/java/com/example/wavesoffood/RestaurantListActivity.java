package com.example.wavesoffood;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import com.example.wavesoffood.models.Restaurant;
import com.example.wavesoffood.adapters.RestaurantAdapter;

public class RestaurantListActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private CollapsingToolbarLayout collapsingToolbar;
    private ImageView headerImage;
    private TextView locationText;
    private TextView restaurantCountText;
    private ChipGroup filterChipGroup;
    private RecyclerView restaurantsRecyclerView;
    
    // Filter chips
    private Chip allChip;
    private Chip fastFoodChip;
    private Chip italianChip;
    private Chip chineseChip;
    private Chip indianChip;
    private Chip dessertChip;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_restaurant_list);

        initializeViews();
        setupToolbar();
        setupFilterChips();
        setupRecyclerView();
        setupClickListeners();
        loadRestaurants();
    }

    // Additional UI elements
    private ImageView searchIcon;
    private LinearLayout sortLayout;
    private ImageView listViewToggle;
    private ImageView gridViewToggle;
    private FloatingActionButton mapFab;
    private LinearLayout emptyStateLayout;
    private View loadingOverlay;
    private TextView clearFiltersText;
    
    // Backend data
    private List<Restaurant> allRestaurants;
    private List<Restaurant> filteredRestaurants;
    private RestaurantAdapter restaurantAdapter;
    private String currentFilter = "all";
    private boolean isGridView = false;
    private SharedPreferences sharedPreferences;
    private static final String PREFS_NAME = "WavesOfFoodPrefs";

    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        collapsingToolbar = findViewById(R.id.collapsing_toolbar);
        // headerImage = findViewById(R.id.header_image); // Not in current layout
        locationText = findViewById(R.id.location_text);
        restaurantCountText = findViewById(R.id.restaurant_count_text);
        filterChipGroup = findViewById(R.id.filter_chip_group);
        restaurantsRecyclerView = findViewById(R.id.restaurants_recycler_view);
        
        // Additional UI elements
        searchIcon = findViewById(R.id.search_icon);
        sortLayout = findViewById(R.id.sort_layout);
        listViewToggle = findViewById(R.id.list_view_toggle);
        gridViewToggle = findViewById(R.id.grid_view_toggle);
        mapFab = findViewById(R.id.map_fab);
        emptyStateLayout = findViewById(R.id.empty_state_layout);
        loadingOverlay = findViewById(R.id.loading_overlay);
        clearFiltersText = findViewById(R.id.clear_filters_text);
        
        // Initialize filter chips
        allChip = findViewById(R.id.chip_all);
        fastFoodChip = findViewById(R.id.chip_fast_food);
        italianChip = findViewById(R.id.chip_italian);
        chineseChip = findViewById(R.id.chip_chinese);
        indianChip = findViewById(R.id.chip_indian);
        dessertChip = findViewById(R.id.chip_dessert);
        
        // Initialize backend data
        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        allRestaurants = new ArrayList<>();
        filteredRestaurants = new ArrayList<>();
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        
        toolbar.setNavigationOnClickListener(v -> finish());
        
        // Set collapsing toolbar title
        if (collapsingToolbar != null) {
            collapsingToolbar.setTitle("Restaurants Near You");
        }
    }

    private void setupFilterChips() {
        // Set default selection
        if (allChip != null) {
            allChip.setChecked(true);
        }
        
        // Setup chip click listeners
        if (allChip != null) {
            allChip.setOnClickListener(v -> filterRestaurants("all"));
        }
        
        if (fastFoodChip != null) {
            fastFoodChip.setOnClickListener(v -> filterRestaurants("fast_food"));
        }
        
        if (italianChip != null) {
            italianChip.setOnClickListener(v -> filterRestaurants("italian"));
        }
        
        if (chineseChip != null) {
            chineseChip.setOnClickListener(v -> filterRestaurants("chinese"));
        }
        
        if (indianChip != null) {
            indianChip.setOnClickListener(v -> filterRestaurants("indian"));
        }
        
        if (dessertChip != null) {
            dessertChip.setOnClickListener(v -> filterRestaurants("dessert"));
        }
    }

    private void setupRecyclerView() {
        if (restaurantsRecyclerView != null) {
            restaurantsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
            restaurantAdapter = new RestaurantAdapter(this, filteredRestaurants, isGridView);
            restaurantAdapter.setOnRestaurantClickListener(new RestaurantAdapter.OnRestaurantClickListener() {
                @Override
                public void onRestaurantClick(Restaurant restaurant) {
                    openRestaurantMenu(restaurant);
                }

                @Override
                public void onFavoriteClick(Restaurant restaurant) {
                    toggleFavorite(restaurant);
                }
            });
            restaurantsRecyclerView.setAdapter(restaurantAdapter);
        }
    }

    private void setupClickListeners() {
        // Search icon click
        if (searchIcon != null) {
            searchIcon.setOnClickListener(v -> {
                Intent intent = new Intent(this, SearchActivity.class);
                startActivity(intent);
            });
        }

        // Sort layout click
        if (sortLayout != null) {
            sortLayout.setOnClickListener(v -> showSortDialog());
        }

        // View toggle clicks
        if (listViewToggle != null) {
            listViewToggle.setOnClickListener(v -> switchToListView());
        }

        if (gridViewToggle != null) {
            gridViewToggle.setOnClickListener(v -> switchToGridView());
        }

        // Map FAB click
        if (mapFab != null) {
            mapFab.setOnClickListener(v -> openMapView());
        }

        // Clear filters click
        if (clearFiltersText != null) {
            clearFiltersText.setOnClickListener(v -> clearAllFilters());
        }
    }

    private void loadRestaurants() {
        showLoading(true);
        
        // Load location
        if (locationText != null) {
            locationText.setText("Current Location");
        }
        
        // Simulate loading delay
        new android.os.Handler().postDelayed(() -> {
            // Generate sample restaurant data
            generateSampleRestaurants();
            
            // Apply current filter
            applyFilter(currentFilter);
            
            showLoading(false);
            Toast.makeText(this, allRestaurants.size() + " restaurants loaded successfully!", Toast.LENGTH_SHORT).show();
        }, 2000);
    }

    private void generateSampleRestaurants() {
        allRestaurants.clear();
        
        // Sample restaurants data
        allRestaurants.add(new Restaurant("1", "Pizza Palace", "Authentic Italian pizzas with fresh ingredients", 
            "", "italian", 4.5f, 120, "25-30 min", "1.2 km", 0, true));
        
        allRestaurants.add(new Restaurant("2", "Burger King", "Flame-grilled burgers and crispy fries", 
            "", "fast_food", 4.2f, 85, "15-20 min", "0.8 km", 25, true));
        
        allRestaurants.add(new Restaurant("3", "Dragon Palace", "Authentic Chinese cuisine with traditional flavors", 
            "", "chinese", 4.3f, 95, "30-35 min", "2.1 km", 30, true));
        
        allRestaurants.add(new Restaurant("4", "Spice Garden", "Traditional Indian dishes with aromatic spices", 
            "", "indian", 4.4f, 150, "20-25 min", "1.5 km", 0, true));
        
        allRestaurants.add(new Restaurant("5", "Sweet Dreams", "Delicious desserts and sweet treats", 
            "", "dessert", 4.6f, 75, "10-15 min", "0.5 km", 20, false));
        
        allRestaurants.add(new Restaurant("6", "Taco Bell", "Mexican-inspired fast food", 
            "", "fast_food", 4.0f, 65, "15-20 min", "1.8 km", 35, true));
        
        allRestaurants.add(new Restaurant("7", "Pasta Corner", "Fresh pasta and Italian specialties", 
            "", "italian", 4.7f, 200, "25-30 min", "2.5 km", 40, true));
        
        allRestaurants.add(new Restaurant("8", "Wok Express", "Quick Chinese stir-fry and noodles", 
            "", "chinese", 4.1f, 45, "20-25 min", "1.0 km", 25, true));

        // Set some restaurants as favorites randomly
        if (allRestaurants.size() > 2) {
            allRestaurants.get(0).setFavorite(true);
            allRestaurants.get(3).setFavorite(true);
        }

        // Set discount offers for some restaurants
        if (allRestaurants.size() > 4) {
            allRestaurants.get(1).setHasDiscount(true);
            allRestaurants.get(1).setDiscountText("20% OFF");
            allRestaurants.get(4).setHasDiscount(true);
            allRestaurants.get(4).setDiscountText("Free Delivery");
        }
    }

    private void filterRestaurants(String category) {
        // Clear all chip selections first
        clearChipSelections();
        
        // Set the clicked chip as selected
        switch (category) {
            case "all":
                if (allChip != null) allChip.setChecked(true);
                updateRestaurantCount("25+ restaurants");
                break;
            case "fast_food":
                if (fastFoodChip != null) fastFoodChip.setChecked(true);
                updateRestaurantCount("8 fast food restaurants");
                break;
            case "italian":
                if (italianChip != null) italianChip.setChecked(true);
                updateRestaurantCount("5 Italian restaurants");
                break;
            case "chinese":
                if (chineseChip != null) chineseChip.setChecked(true);
                updateRestaurantCount("6 Chinese restaurants");
                break;
            case "indian":
                if (indianChip != null) indianChip.setChecked(true);
                updateRestaurantCount("4 Indian restaurants");
                break;
            case "dessert":
                if (dessertChip != null) dessertChip.setChecked(true);
                updateRestaurantCount("3 dessert places");
                break;
        }
        
        // Apply the filter and update UI
        applyFilter(category);
    }

    private void applyFilter(String category) {
        currentFilter = category;
        
        if ("all".equals(category)) {
            filteredRestaurants.clear();
            filteredRestaurants.addAll(allRestaurants);
        } else {
            filteredRestaurants.clear();
            for (Restaurant restaurant : allRestaurants) {
                if (restaurant.matchesCategory(category)) {
                    filteredRestaurants.add(restaurant);
                }
            }
        }
        
        updateRestaurantCount();
        updateRecyclerView();
        showEmptyStateIfNeeded();
    }

    private void updateRestaurantCount() {
        if (restaurantCountText != null) {
            String countText = filteredRestaurants.size() + " restaurants available";
            restaurantCountText.setText(countText);
        }
    }

    private void updateRecyclerView() {
        if (restaurantAdapter != null) {
            restaurantAdapter.updateRestaurants(filteredRestaurants);
        }
    }

    private void showEmptyStateIfNeeded() {
        if (emptyStateLayout != null && restaurantsRecyclerView != null) {
            if (filteredRestaurants.isEmpty()) {
                emptyStateLayout.setVisibility(View.VISIBLE);
                restaurantsRecyclerView.setVisibility(View.GONE);
            } else {
                emptyStateLayout.setVisibility(View.GONE);
                restaurantsRecyclerView.setVisibility(View.VISIBLE);
            }
        }
    }

    private void showLoading(boolean show) {
        if (loadingOverlay != null) {
            loadingOverlay.setVisibility(show ? View.VISIBLE : View.GONE);
        }
    }

    private void openRestaurantMenu(Restaurant restaurant) {
        Intent intent = new Intent(this, RestaurantMenuActivity.class);
        intent.putExtra("restaurant_id", restaurant.getId());
        intent.putExtra("restaurant_name", restaurant.getName());
        intent.putExtra("restaurant_rating", restaurant.getRating());
        intent.putExtra("restaurant_delivery_time", restaurant.getDeliveryTime());
        startActivity(intent);
    }

    private void toggleFavorite(Restaurant restaurant) {
        restaurant.setFavorite(!restaurant.isFavorite());
        
        // Save to preferences
        saveFavoriteStatus(restaurant.getId(), restaurant.isFavorite());
        
        // Update UI
        updateRecyclerView();
        
        String message = restaurant.isFavorite() ? 
            restaurant.getName() + " added to favorites" : 
            restaurant.getName() + " removed from favorites";
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void saveFavoriteStatus(String restaurantId, boolean isFavorite) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean("favorite_" + restaurantId, isFavorite);
        editor.apply();
    }

    private void showSortDialog() {
        String[] sortOptions = {"Relevance", "Rating", "Delivery Time", "Distance", "Price"};
        
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Sort by");
        builder.setItems(sortOptions, (dialog, which) -> {
            sortRestaurants(sortOptions[which]);
        });
        builder.show();
    }

    private void sortRestaurants(String sortBy) {
        switch (sortBy) {
            case "Rating":
                filteredRestaurants.sort((r1, r2) -> Float.compare(r2.getRating(), r1.getRating()));
                break;
            case "Delivery Time":
                filteredRestaurants.sort((r1, r2) -> {
                    int time1 = extractDeliveryTime(r1.getDeliveryTime());
                    int time2 = extractDeliveryTime(r2.getDeliveryTime());
                    return Integer.compare(time1, time2);
                });
                break;
            case "Distance":
                filteredRestaurants.sort((r1, r2) -> {
                    double dist1 = extractDistance(r1.getDistance());
                    double dist2 = extractDistance(r2.getDistance());
                    return Double.compare(dist1, dist2);
                });
                break;
            case "Price":
                filteredRestaurants.sort((r1, r2) -> Double.compare(r1.getDeliveryFee(), r2.getDeliveryFee()));
                break;
            default:
                // Relevance - keep original order
                break;
        }
        
        updateRecyclerView();
        Toast.makeText(this, "Sorted by " + sortBy, Toast.LENGTH_SHORT).show();
    }

    private int extractDeliveryTime(String timeString) {
        try {
            String[] parts = timeString.split("-");
            return Integer.parseInt(parts[0].trim());
        } catch (Exception e) {
            return 30; // Default value
        }
    }

    private double extractDistance(String distanceString) {
        try {
            return Double.parseDouble(distanceString.replace(" km", ""));
        } catch (Exception e) {
            return 1.0; // Default value
        }
    }

    private void switchToListView() {
        if (isGridView) {
            isGridView = false;
            updateViewToggleUI();
            updateRecyclerViewLayout();
        }
    }

    private void switchToGridView() {
        if (!isGridView) {
            isGridView = true;
            updateViewToggleUI();
            updateRecyclerViewLayout();
        }
    }

    private void updateViewToggleUI() {
        if (listViewToggle != null && gridViewToggle != null) {
            if (isGridView) {
                listViewToggle.setBackgroundResource(android.R.color.transparent);
                gridViewToggle.setBackgroundResource(R.drawable.view_toggle_selected);
            } else {
                listViewToggle.setBackgroundResource(R.drawable.view_toggle_selected);
                gridViewToggle.setBackgroundResource(android.R.color.transparent);
            }
        }
    }

    private void updateRecyclerViewLayout() {
        if (restaurantsRecyclerView != null) {
            if (isGridView) {
                restaurantsRecyclerView.setLayoutManager(new GridLayoutManager(this, 2));
            } else {
                restaurantsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
            }
            
            if (restaurantAdapter != null) {
                restaurantAdapter.setGridView(isGridView);
            }
        }
    }

    private void openMapView() {
        Toast.makeText(this, "Map view feature coming soon!", Toast.LENGTH_SHORT).show();
        // In a real app, you would open a map activity showing restaurant locations
    }

    private void clearAllFilters() {
        currentFilter = "all";
        if (allChip != null) {
            allChip.setChecked(true);
        }
        clearChipSelections();
        if (allChip != null) {
            allChip.setChecked(true);
        }
        applyFilter("all");
        Toast.makeText(this, "Filters cleared", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh favorite status from preferences
        loadFavoriteStatus();
    }

    private void loadFavoriteStatus() {
        for (Restaurant restaurant : allRestaurants) {
            boolean isFavorite = sharedPreferences.getBoolean("favorite_" + restaurant.getId(), false);
            restaurant.setFavorite(isFavorite);
        }
        updateRecyclerView();
    }

    private void clearChipSelections() {
        if (allChip != null) allChip.setChecked(false);
        if (fastFoodChip != null) fastFoodChip.setChecked(false);
        if (italianChip != null) italianChip.setChecked(false);
        if (chineseChip != null) chineseChip.setChecked(false);
        if (indianChip != null) indianChip.setChecked(false);
        if (dessertChip != null) dessertChip.setChecked(false);
    }

    private void updateRestaurantCount(String count) {
        if (restaurantCountText != null) {
            restaurantCountText.setText(count + " available");
        }
    }

    // Method to handle restaurant item clicks (would be called from adapter)
    public void onRestaurantClick(String restaurantId) {
        Intent intent = new Intent(this, RestaurantMenuActivity.class);
        intent.putExtra("restaurant_id", restaurantId);
        startActivity(intent);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }
}
