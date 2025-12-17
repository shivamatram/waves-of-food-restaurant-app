package com.example.wavesoffood;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.example.wavesoffood.database.EnhancedDatabaseManager;
import com.example.wavesoffood.models.User;
import com.example.wavesoffood.utils.SessionManager;
import com.example.wavesoffood.services.CartService;
import com.example.wavesoffood.services.OrderService;
import com.example.wavesoffood.utils.DataSeeder;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    // Navigation Components
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private BottomNavigationView bottomNavigationView;
    private Toolbar toolbar;
    private ActionBarDrawerToggle drawerToggle;
    
    // UI Components
    private LinearLayout locationContainer;
    private TextView currentLocationText;
    private ImageView searchButton;
    private ImageView notificationsButton;
    private TextView notificationBadge;
    private ImageView profileButton;
    private ImageView profileImage;
    private FloatingActionButton cartFab;
    private TextView cartBadge;
    private FrameLayout fragmentContainer;
    
    // Backend Components
    private SharedPreferences preferences;
    private EnhancedDatabaseManager databaseManager;
    private boolean isBackPressed = false;
    private String currentUserId;
    private int currentFragmentId = R.id.nav_home;
    private int cartItemCount = 0;
    private int notificationCount = 3;

    private SessionManager sessionManager;
    private CartService cartService;
    private OrderService orderService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize services and managers
        sessionManager = SessionManager.getInstance(this);
        databaseManager = EnhancedDatabaseManager.getInstance();
        cartService = CartService.getInstance(this);
        orderService = OrderService.getInstance(this);
        
        // Validate user session
        validateUserSession();
        currentUserId = sessionManager.getUserId();

        // Initialize UI Components
        initializeViews();
        
        // Setup Navigation
        setupToolbar();
        setupDrawerNavigation();
        setupBottomNavigation();
        
        // Setup Click Listeners
        setupClickListeners();
        
        // Setup cart listener
        setupCartListener();
        
        // Initialize database with sample data
        initializeDatabaseData();
        
        // Load user data and update UI
        loadUserData();
        updateUI();

        // Load DashboardFragment by default
        if (savedInstanceState == null) {
            loadDashboardFragment();
            bottomNavigationView.setSelectedItemId(R.id.nav_home);
        }
    }

    private void validateUserSession() {
        sessionManager.validateSession(new SessionManager.SessionValidationCallback() {
            @Override
            public void onSessionValid(User user) {
                // Session is valid, continue
            }

            @Override
            public void onSessionInvalid() {
                // Session invalid, redirect to login
                redirectToLogin();
            }
        });
    }

    private void setupCartListener() {
        cartService.addCartUpdateListener(cart -> {
            runOnUiThread(() -> {
                cartItemCount = cart.getTotalItemCount();
                updateCartBadge();
            });
        });
        
        // Load existing cart
        String userId = sessionManager.getUserId();
        if (userId != null) {
            cartService.loadCartFromFirebase(userId, new CartService.CartLoadCallback() {
                @Override
                public void onCartLoaded(com.example.wavesoffood.models.Cart cart) {
                    cartItemCount = cart.getTotalItemCount();
                    runOnUiThread(() -> updateCartBadge());
                }

                @Override
                public void onError(String error) {
                    // Handle error silently
                }
            });
        }
    }

    private void loadUserData() {
        User currentUser = sessionManager.getCurrentUser();
        if (currentUser != null) {
            updateNavigationHeader(currentUser);
        }
    }

    private void initializeViews() {
        // Navigation Components
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.navigation_view);
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        toolbar = findViewById(R.id.toolbar);
        fragmentContainer = findViewById(R.id.fragment_container);
        
        // Toolbar Components
        locationContainer = findViewById(R.id.location_container);
        currentLocationText = findViewById(R.id.current_location);
        searchButton = findViewById(R.id.search_button);
        notificationsButton = findViewById(R.id.notifications_button);
        notificationBadge = findViewById(R.id.notification_badge);
        profileButton = findViewById(R.id.profile_button);
        profileImage = findViewById(R.id.profile_image);
        
        // FAB and Badges
        cartFab = findViewById(R.id.cart_fab);
        cartBadge = findViewById(R.id.cart_badge);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
    }

    private void setupDrawerNavigation() {
        // Only setup drawer navigation if DrawerLayout exists in the layout
        if (drawerLayout != null && navigationView != null) {
            drawerToggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close);
            drawerLayout.addDrawerListener(drawerToggle);
            drawerToggle.syncState();
            
            navigationView.setNavigationItemSelectedListener(this);
        }
    }

    private void setupBottomNavigation() {
        // Only setup bottom navigation if it exists in the layout
        if (bottomNavigationView != null) {
            bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            
            if (itemId == currentFragmentId) {
                return true; // Already selected
            }
            
            currentFragmentId = itemId;
            
            if (itemId == R.id.nav_home) {
                loadDashboardFragment();
                return true;
            } else if (itemId == R.id.nav_search) {
                startActivity(new Intent(this, SearchActivity.class));
                return true;
            } else if (itemId == R.id.nav_orders) {
                startActivity(new Intent(this, OrderTrackingActivity.class));
                return true;
            } else if (itemId == R.id.nav_favorites) {
                Intent favoritesIntent = new Intent(this, RestaurantListActivity.class);
                favoritesIntent.putExtra("show_favorites", true);
                startActivity(favoritesIntent);
                return true;
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                return true;
            }
            
            return false;
            });
        }
    }

    private void setupClickListeners() {
        // Location Container Click
        if (locationContainer != null) {
            locationContainer.setOnClickListener(v -> {
                Toast.makeText(this, "Location selection coming soon!", Toast.LENGTH_SHORT).show();
            });
        }
        
        // Search Button Click
        if (searchButton != null) {
            searchButton.setOnClickListener(v -> {
                startActivity(new Intent(this, SearchActivity.class));
            });
        }
        
        // Notifications Button Click
        if (notificationsButton != null) {
            notificationsButton.setOnClickListener(v -> {
                Toast.makeText(this, "Notifications clicked", Toast.LENGTH_SHORT).show();
            });
        }
        
        // Profile Button Click
        if (profileButton != null) {
            profileButton.setOnClickListener(v -> {
                startActivity(new Intent(this, ProfileActivity.class));
            });
        }
        
        // Cart FAB Click
        if (cartFab != null) {
            cartFab.setOnClickListener(v -> {
                if (cartService.isCartEmpty()) {
                    Toast.makeText(this, "Your cart is empty", Toast.LENGTH_SHORT).show();
                } else {
                    Intent cartIntent = new Intent(this, CartActivity.class);
                    startActivity(cartIntent);
                }
            });
        }
    }

    private void updateUI() {
        // Update location text
        String savedLocation = sessionManager.getUserAddress();
        if (currentLocationText != null) {
            currentLocationText.setText("Home - " + savedLocation);
        }
        
        // Update notification badge
        updateNotificationBadge();
        
        // Update cart badge
        updateCartBadge();
        
        // Update navigation header
        updateNavigationHeader(sessionManager.getCurrentUser());
    }

    private void updateNotificationBadge() {
        if (notificationBadge != null) {
            if (notificationCount > 0) {
                notificationBadge.setVisibility(View.VISIBLE);
                notificationBadge.setText(String.valueOf(notificationCount));
            } else {
                notificationBadge.setVisibility(View.GONE);
            }
        }
    }

    private void updateCartBadge() {
        if (cartBadge != null) {
            if (cartItemCount > 0) {
                cartBadge.setVisibility(View.VISIBLE);
                cartBadge.setText(String.valueOf(cartItemCount));
            } else {
                cartBadge.setVisibility(View.GONE);
            }
        }
    }

    private void updateNavigationHeader(User user) {
        if (navigationView != null) {
            // Skip navigation header updates for now since IDs don't exist
            // This will be fixed when proper navigation header layout is created
        }
    }

    public void loadDashboardFragment() {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();

        DashboardFragment dashboardFragment = new DashboardFragment();
        fragmentTransaction.replace(R.id.fragment_container, dashboardFragment);
        fragmentTransaction.commit();
        
    }

    private void showLogoutDialog() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    // Logout using session manager
                    sessionManager.logout();
                    
                    // Navigate to login
                    redirectToLogin();
                })
                .setNegativeButton("No", null)
                .show();
    }
    
    private void redirectToLogin() {
        Intent intent = new Intent(this, DemoLoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        
        if (itemId == R.id.nav_home) {
            loadDashboardFragment();
            bottomNavigationView.setSelectedItemId(R.id.nav_home);
        } else if (itemId == R.id.nav_restaurants) {
            startActivity(new Intent(this, RestaurantListActivity.class));
        } else if (itemId == R.id.nav_search) {
            startActivity(new Intent(this, SearchActivity.class));
        } else if (itemId == R.id.nav_orders) {
            startActivity(new Intent(this, OrderTrackingActivity.class));
        } else if (itemId == R.id.nav_favorites) {
            // Show user's favorite restaurants
            Intent favoritesIntent = new Intent(this, RestaurantListActivity.class);
            favoritesIntent.putExtra("show_favorites", true);
            startActivity(favoritesIntent);
        } else if (itemId == R.id.nav_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
        } else if (itemId == R.id.nav_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
        } else if (itemId == R.id.nav_help) {
            showHelpDialog();
        } else if (itemId == R.id.nav_logout) {
            showLogoutDialog();
        }
        
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private void showHelpDialog() {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Help & Support");
        builder.setMessage("Need help with your order or have questions?\n\n" +
                          "📞 Call us: +1-800-WAVES-FOOD\n" +
                          "📧 Email: support@wavesoffood.com\n" +
                          "💬 Live Chat: Available 24/7\n\n" +
                          "We're here to help you!");
        builder.setPositiveButton("Contact Support", (dialog, which) -> {
            Toast.makeText(this, "Opening support chat...", Toast.LENGTH_SHORT).show();
        });
        builder.setNegativeButton("Close", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    public void addToCart() {
        // This method is kept for backward compatibility
        // Actual cart operations should use CartService directly
        cartItemCount++;
        updateCartBadge();
        Toast.makeText(this, "Item added to cart", Toast.LENGTH_SHORT).show();
    }
    
    public void removeFromCart() {
        // This method is kept for backward compatibility
        // Actual cart operations should use CartService directly
        if (cartItemCount > 0) {
            cartItemCount--;
            updateCartBadge();
            Toast.makeText(this, "Item removed from cart", Toast.LENGTH_SHORT).show();
        }
    }
    
    // Public getters for services (for use by fragments)
    public CartService getCartService() {
        return cartService;
    }
    
    public OrderService getOrderService() {
        return orderService;
    }
    
    public SessionManager getSessionManager() {
        return sessionManager;
    }

    public void addNotification() {
        notificationCount++;
        updateNotificationBadge();
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
            return;
        }
        
        FragmentManager fragmentManager = getSupportFragmentManager();
        if (fragmentManager.getBackStackEntryCount() > 0) {
            // Navigate back in fragment stack
            fragmentManager.popBackStack();
        } else {
            // Handle app exit with double back press
            if (isBackPressed) {
                // Exit app if back pressed twice
                super.onBackPressed();
                finishAffinity(); // Close all activities and exit app
            } else {
                // Show exit confirmation
                isBackPressed = true;
                Toast.makeText(this, "Press back again to exit app", Toast.LENGTH_SHORT).show();
                
                // Reset back pressed flag after 2 seconds
                new Handler().postDelayed(() -> isBackPressed = false, 2000);
            }
        }
    }

    private void initializeDatabaseData() {
        // Initialize database with sample data on first run
        SharedPreferences prefs = getSharedPreferences("app_data", MODE_PRIVATE);
        boolean isFirstRun = prefs.getBoolean("is_first_run", true);
        
        if (isFirstRun) {
            DataSeeder.initializeDatabase(new DataSeeder.SeedingCallback() {
                @Override
                public void onSeedingComplete() {
                    runOnUiThread(() -> {
                        Toast.makeText(MainActivity.this, "Welcome! Sample data loaded.", Toast.LENGTH_SHORT).show();
                    });
                }
            });
            
            // Mark as not first run
            prefs.edit().putBoolean("is_first_run", false).apply();
        }
    }
    
    @Override
    protected void onPause() {
        super.onPause();
        // Save any pending data when app goes to background
    }
}