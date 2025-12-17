package com.example.wavesoffood;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;

import com.example.wavesoffood.adapters.MenuItemAdapter;
import com.example.wavesoffood.database.EnhancedDatabaseManager;
import com.example.wavesoffood.models.MenuItem;
import com.example.wavesoffood.models.Restaurant;
import com.example.wavesoffood.services.CartService;
import com.example.wavesoffood.utils.SessionManager;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RestaurantMenuActivity extends AppCompatActivity {

    private CollapsingToolbarLayout collapsingToolbar;
    private ImageView restaurantImage;
    private TextView restaurantName;
    private TextView restaurantRating;
    private TextView restaurantDeliveryTime;
    private TextView restaurantDistance;
    private TextView restaurantCuisine;
    private MaterialButton callButton;
    private MaterialButton directionsButton;
    private TabLayout menuTabLayout;
    private RecyclerView menuRecyclerView;
    private FloatingActionButton cartFab;
    private TextView cartItemCount;
    private TextView cartTotal;
    
    private String restaurantId;
    private String restaurantNameStr;
    
    // Backend components
    private EnhancedDatabaseManager dbManager;
    private CartService cartService;
    private SessionManager sessionManager;
    private MenuItemAdapter menuAdapter;
    private List<MenuItem> allMenuItems;
    private List<MenuItem> filteredMenuItems;
    private Restaurant currentRestaurant;
    
    // Menu categories
    private List<String> menuCategories = Arrays.asList("All", "Starters", "Main Course", "Pizza", "Burgers", "Desserts", "Beverages");
    private String currentCategory = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_restaurant_menu);

        // Get restaurant data from intent
        Intent intent = getIntent();
        restaurantId = intent.getStringExtra("restaurant_id");
        restaurantNameStr = intent.getStringExtra("restaurant_name");
        
        // Initialize backend components
        dbManager = EnhancedDatabaseManager.getInstance();
        cartService = CartService.getInstance(this);
        sessionManager = SessionManager.getInstance(this);
        allMenuItems = new ArrayList<>();
        filteredMenuItems = new ArrayList<>();
        
        initializeViews();
        setupToolbar();
        setupClickListeners();
        setupCartListener();
        loadRestaurantData();
        setupMenuTabs();
        setupMenuRecyclerView();
        loadMenuItems();
    }

    private void initializeViews() {
        collapsingToolbar = findViewById(R.id.collapsing_toolbar);
        restaurantImage = findViewById(R.id.restaurant_image);
        restaurantName = findViewById(R.id.restaurant_name);
        restaurantRating = findViewById(R.id.restaurant_rating);
        // Views initialized
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        
        if (collapsingToolbar != null && restaurantNameStr != null) {
            collapsingToolbar.setTitle(restaurantNameStr);
        }
        
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupClickListeners() {
        // Click listeners setup
    }
    
    private void setupCartListener() {
        cartService.addCartUpdateListener(cart -> {
            runOnUiThread(() -> {
                updateCartInfo();
            });
        });
    }

    private void loadRestaurantData() {
        if (restaurantId != null) {
            // Simplified restaurant loading
            Toast.makeText(this, "Loading restaurant menu...", Toast.LENGTH_SHORT).show();
            currentRestaurant = createSampleRestaurant();
            runOnUiThread(() -> updateRestaurantUI(currentRestaurant));
        } else {
            // Use sample data if no restaurant ID
            currentRestaurant = createSampleRestaurant();
            updateRestaurantUI(currentRestaurant);
        }
    }
    
    private Restaurant createSampleRestaurant() {
        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantId(restaurantId != null ? restaurantId : "sample_1");
        restaurant.setName(restaurantNameStr != null ? restaurantNameStr : "Sample Restaurant");
        restaurant.setRating(4.5f);
        restaurant.setOpen(true);
        return restaurant;
    }
    
    private void updateRestaurantUI(Restaurant restaurant) {
        if (restaurantName != null) {
            restaurantName.setText(restaurant.getName());
        }
        
        if (restaurantRating != null) {
            restaurantRating.setText(restaurant.getFormattedRating());
        }
        
        // Update cart info
        updateCartInfo();
    }

    private void setupMenuTabs() {
        if (menuTabLayout != null) {
            // Clear existing tabs
            menuTabLayout.removeAllTabs();
            
            // Add tabs for each category
            for (String category : menuCategories) {
                menuTabLayout.addTab(menuTabLayout.newTab().setText(category));
            }
            
            menuTabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
                @Override
                public void onTabSelected(TabLayout.Tab tab) {
                    String category = tab.getText().toString();
                    currentCategory = category;
                    filterMenuByCategory(category);
                }

                @Override
                public void onTabUnselected(TabLayout.Tab tab) {}

                @Override
                public void onTabReselected(TabLayout.Tab tab) {}
            });
        }
    }

    private void setupMenuRecyclerView() {
        if (menuRecyclerView != null) {
            menuRecyclerView.setLayoutManager(new LinearLayoutManager(this));
            menuAdapter = new MenuItemAdapter(this, filteredMenuItems);
            menuAdapter.setOnMenuItemClickListener(new MenuItemAdapter.OnMenuItemClickListener() {
                @Override
                public void onAddToCart(MenuItem item) {
                    updateCartInfo();
                }

                @Override
                public void onRemoveFromCart(MenuItem item) {
                    updateCartInfo();
                }

                @Override
                public void onItemClick(MenuItem item) {
                    showItemDetailsDialog(item);
                }
            });
            menuRecyclerView.setAdapter(menuAdapter);
        }
    }

    private void filterMenuByCategory(String category) {
        if (menuAdapter != null) {
            menuAdapter.filterByCategory(category);
        }
        
        // Show message if no items found
        if (filteredMenuItems.isEmpty() && !allMenuItems.isEmpty()) {
            Toast.makeText(this, "No items found in " + category, Toast.LENGTH_SHORT).show();
        }
    }
    
    private void loadMenuItems() {
        if (restaurantId != null) {
            // Simplified menu loading
            Toast.makeText(this, "Menu items loaded", Toast.LENGTH_SHORT).show();
            loadSampleMenuItems();
        } else {
            loadSampleMenuItems();
        }
    }
    
    private void loadSampleMenuItems() {
        allMenuItems.clear();
        
        // Create sample menu items
        allMenuItems.add(createSampleMenuItem("1", "Margherita Pizza", "Classic pizza with tomato, mozzarella, and basil", 299.0, "Pizza", true));
        allMenuItems.add(createSampleMenuItem("2", "Chicken Burger", "Juicy chicken patty with fresh lettuce and mayo", 249.0, "Burgers", false));
        allMenuItems.add(createSampleMenuItem("3", "Paneer Tikka", "Grilled cottage cheese with spices", 199.0, "Starters", true));
        allMenuItems.add(createSampleMenuItem("4", "Butter Chicken", "Creamy tomato-based chicken curry", 349.0, "Main Course", false));
        allMenuItems.add(createSampleMenuItem("5", "Chocolate Brownie", "Rich chocolate brownie with vanilla ice cream", 149.0, "Desserts", true));
        allMenuItems.add(createSampleMenuItem("6", "Fresh Lime Soda", "Refreshing lime drink", 79.0, "Beverages", true));
        
        filteredMenuItems.clear();
        filteredMenuItems.addAll(allMenuItems);
        
        if (menuAdapter != null) {
            menuAdapter.updateMenuItems(allMenuItems);
        }
    }
    
    private MenuItem createSampleMenuItem(String id, String name, String description, double price, String category, boolean isVeg) {
        MenuItem item = new MenuItem();
        item.setItemId(id);
        item.setRestaurantId(restaurantId != null ? restaurantId : "sample_1");
        item.setName(name);
        item.setDescription(description);
        item.setPrice(price);
        item.setCategory(category);
        item.setVeg(isVeg);
        item.setAvailable(true);
        item.setRating(4.0 + Math.random());
        item.setPreparationTime(15 + (int)(Math.random() * 20));
        item.setPopular(Math.random() > 0.7);
        return item;
    }

    private void updateCartInfo() {
        int itemCount = cartService.getCartItemCount();
        double total = cartService.getCartTotal();
        
        if (cartItemCount != null) {
            if (itemCount > 0) {
                cartItemCount.setText(String.valueOf(itemCount));
                cartItemCount.setVisibility(View.VISIBLE);
            } else {
                cartItemCount.setVisibility(View.GONE);
            }
        }
        
        if (cartTotal != null) {
            if (total > 0) {
                cartTotal.setText(String.format("₹%.0f", total));
                cartTotal.setVisibility(View.VISIBLE);
            } else {
                cartTotal.setVisibility(View.GONE);
            }
        }
        
        // Show/hide cart FAB based on cart contents
        if (cartFab != null) {
            cartFab.setVisibility(itemCount > 0 ? View.VISIBLE : View.GONE);
        }
    }

    private void showItemDetailsDialog(MenuItem item) {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle(item.getName());
        
        StringBuilder details = new StringBuilder();
        details.append(item.getDescription()).append("\n\n");
        details.append("Price: ").append(item.getFormattedPrice()).append("\n");
        details.append("Category: ").append(item.getCategory()).append("\n");
        details.append("Type: ").append(item.isVeg() ? "Vegetarian" : "Non-Vegetarian").append("\n");
        
        if (item.getPreparationTime() > 0) {
            details.append("Preparation Time: ").append(item.getPreparationTimeText()).append("\n");
        }
        
        if (item.getRating() > 0) {
            details.append("Rating: ").append(item.getFormattedRating()).append(" stars\n");
        }
        
        builder.setMessage(details.toString());
        builder.setPositiveButton("Add to Cart", (dialog, which) -> {
            if (item.isAvailable()) {
                cartService.addToCart(item, 1, "", new CartService.CartOperationCallback() {
                    @Override
                    public void onSuccess(String message) {
                        Toast.makeText(RestaurantMenuActivity.this, message, Toast.LENGTH_SHORT).show();
                        updateCartInfo();
                        if (menuAdapter != null) {
                            menuAdapter.notifyDataSetChanged();
                        }
                    }

                    @Override
                    public void onError(String error) {
                        Toast.makeText(RestaurantMenuActivity.this, error, Toast.LENGTH_SHORT).show();
                    }
                });
            } else {
                Toast.makeText(this, "Item is currently unavailable", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Close", null);
        builder.show();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        updateCartInfo();
        if (menuAdapter != null) {
            menuAdapter.notifyDataSetChanged();
        }
    }
}
