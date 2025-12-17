package com.example.wavesoffood;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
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

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import com.example.wavesoffood.models.SearchResult;
import com.example.wavesoffood.adapters.SearchAdapter;

public class SearchActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private TextInputEditText searchEditText;
    private ImageView clearSearchButton;
    private ChipGroup quickSearchChips;
    private RecyclerView searchResultsRecyclerView;
    private LinearLayout emptyStateLayout;
    private TextView emptyStateText;
    private ImageView emptyStateImage;
    
    // Quick search chips
    private Chip pizzaChip;
    private Chip burgerChip;
    private Chip chineseChip;
    private Chip dessertChip;
    private Chip healthyChip;
    
    // Removed duplicate declarations - using the ones in the comprehensive section above

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        initializeViews();
        setupToolbar();
        setupSearchInput();
        setupQuickSearchChips();
        setupViewToggle();
        setupRecyclerView();
        setupClickListeners();
        loadInitialData();
        showInitialState();
    }

    // Additional UI elements
    private ImageView voiceSearchButton;
    private MaterialButton filterButton;
    private MaterialButton sortButton;
    private ImageView listViewButton;
    private ImageView gridViewButton;
    private LinearLayout searchResultsHeader;
    private TextView searchResultsCount;
    private TextView clearSearchResults;
    private ChipGroup activeFiltersChips;
    private LinearLayout recentSearchesSection;
    private RecyclerView recentSearchesRecyclerView;
    private LinearLayout popularSearchesSection;
    private RecyclerView popularSearchesRecyclerView;
    private LinearLayout categoriesSection;
    private RecyclerView categoriesRecyclerView;
    private TextView clearRecentSearches;
    private View loadingOverlay;
    
    // Backend data
    private List<SearchResult> allSearchResults;
    private List<SearchResult> filteredSearchResults;
    private List<String> recentSearches;
    private List<String> popularSearches;
    private SearchAdapter searchAdapter;
    private String currentQuery = "";
    private boolean isGridView = false;
    private SharedPreferences sharedPreferences;
    private static final String PREFS_NAME = "WavesOfFoodPrefs";
    private static final String RECENT_SEARCHES_KEY = "recent_searches";

    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        searchEditText = findViewById(R.id.search_edit_text);
        clearSearchButton = findViewById(R.id.clear_search_button);
        voiceSearchButton = findViewById(R.id.voice_search_button);
        quickSearchChips = findViewById(R.id.quick_search_chips);
        filterButton = findViewById(R.id.filter_button);
        sortButton = findViewById(R.id.sort_button);
        listViewButton = findViewById(R.id.list_view_button);
        gridViewButton = findViewById(R.id.grid_view_button);
        searchResultsRecyclerView = findViewById(R.id.search_results_recycler_view);
        searchResultsHeader = findViewById(R.id.search_results_header);
        searchResultsCount = findViewById(R.id.search_results_count);
        clearSearchResults = findViewById(R.id.clear_search_results);
        activeFiltersChips = findViewById(R.id.active_filters_chips);
        recentSearchesSection = findViewById(R.id.recent_searches_section);
        recentSearchesRecyclerView = findViewById(R.id.recent_searches_recycler_view);
        popularSearchesSection = findViewById(R.id.popular_searches_section);
        popularSearchesRecyclerView = findViewById(R.id.popular_searches_recycler_view);
        categoriesSection = findViewById(R.id.categories_section);
        categoriesRecyclerView = findViewById(R.id.categories_recycler_view);
        clearRecentSearches = findViewById(R.id.clear_recent_searches);
        emptyStateLayout = findViewById(R.id.empty_state_layout);
        emptyStateText = findViewById(R.id.empty_state_message);
        loadingOverlay = findViewById(R.id.loading_overlay);
        
        // Quick search chips
        pizzaChip = findViewById(R.id.chip_pizza);
        burgerChip = findViewById(R.id.chip_burger);
        chineseChip = findViewById(R.id.chip_chinese);
        dessertChip = findViewById(R.id.chip_dessert);
        healthyChip = null; // Not in current layout
        
        // Initialize backend data
        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        allSearchResults = new ArrayList<>();
        filteredSearchResults = new ArrayList<>();
        recentSearches = new ArrayList<>();
        popularSearches = new ArrayList<>();
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Search Food");
        }
        
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupSearchInput() {
        if (searchEditText != null) {
            searchEditText.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    currentQuery = s.toString().trim();
                    
                    // Show/hide clear button
                    if (clearSearchButton != null) {
                        clearSearchButton.setVisibility(
                            TextUtils.isEmpty(currentQuery) ? View.GONE : View.VISIBLE
                        );
                    }
                    
                    // Perform search
                    performSearch(currentQuery);
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
            
            // Focus on search input
            searchEditText.requestFocus();
        }
        
        if (clearSearchButton != null) {
            clearSearchButton.setOnClickListener(v -> {
                if (searchEditText != null) {
                    searchEditText.setText("");
                }
            });
        }
    }

    private void setupQuickSearchChips() {
        if (pizzaChip != null) {
            pizzaChip.setOnClickListener(v -> performQuickSearch("Pizza"));
        }
        
        if (burgerChip != null) {
            burgerChip.setOnClickListener(v -> performQuickSearch("Burger"));
        }
        
        if (chineseChip != null) {
            chineseChip.setOnClickListener(v -> performQuickSearch("Chinese"));
        }
        
        if (dessertChip != null) {
            dessertChip.setOnClickListener(v -> performQuickSearch("Dessert"));
        }
        
        if (healthyChip != null) {
            healthyChip.setOnClickListener(v -> performQuickSearch("Healthy"));
        }
    }

    private void setupViewToggle() {
        if (listViewButton != null) {
            listViewButton.setOnClickListener(v -> {
                if (isGridView) {
                    switchToListView();
                }
            });
        }
        
        if (gridViewButton != null) {
            gridViewButton.setOnClickListener(v -> {
                if (!isGridView) {
                    switchToGridView();
                }
            });
        }
    }

    private void setupRecyclerView() {
        if (searchResultsRecyclerView != null) {
            searchResultsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
            searchAdapter = new SearchAdapter(this, filteredSearchResults, isGridView);
            searchAdapter.setOnSearchResultClickListener(new SearchAdapter.OnSearchResultClickListener() {
                @Override
                public void onSearchResultClick(SearchResult result) {
                    handleSearchResultClick(result);
                }

                @Override
                public void onAddToCartClick(SearchResult result) {
                    handleAddToCartClick(result);
                }
            });
            searchResultsRecyclerView.setAdapter(searchAdapter);
        }
    }

    private void handleSearchResultClick(SearchResult result) {
        // Add to recent searches if it's a search term
        if (result.getType() == SearchResult.Type.CUISINE) {
            addToRecentSearches(result.getTitle());
        }
        
        // Handle navigation based on result type
        switch (result.getType()) {
            case RESTAURANT:
                Intent restaurantIntent = new Intent(this, RestaurantMenuActivity.class);
                restaurantIntent.putExtra("restaurant_id", result.getId());
                restaurantIntent.putExtra("restaurant_name", result.getTitle());
                startActivity(restaurantIntent);
                break;
            case FOOD_ITEM:
                Intent foodIntent = new Intent(this, RestaurantMenuActivity.class);
                foodIntent.putExtra("restaurant_id", result.getRestaurantId());
                foodIntent.putExtra("restaurant_name", result.getRestaurantName());
                foodIntent.putExtra("highlight_item", result.getId());
                startActivity(foodIntent);
                break;
            case CUISINE:
                // Navigate to restaurant list with cuisine filter
                Intent cuisineIntent = new Intent(this, RestaurantListActivity.class);
                cuisineIntent.putExtra("filter_category", result.getTitle().toLowerCase());
                startActivity(cuisineIntent);
                break;
        }
    }

    private void handleAddToCartClick(SearchResult result) {
        if (result.getType() == SearchResult.Type.FOOD_ITEM) {
            Toast.makeText(this, result.getTitle() + " added to cart", Toast.LENGTH_SHORT).show();
            // In a real app, you would add the item to the cart
        }
    }

    private void performQuickSearch(String query) {
        if (searchEditText != null) {
            searchEditText.setText(query);
        }
        performSearch(query);
    }

    // Removed duplicate performSearch and simulateSearch methods - using comprehensive ones below

    // Removed duplicate showEmptyState method - using comprehensive one below

    private void switchToListView() {
        isGridView = false;
        
        // Update RecyclerView layout manager
        if (searchResultsRecyclerView != null) {
            searchResultsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        }
        
        // Update button states (you would update the visual state here)
        Toast.makeText(this, "Switched to list view", Toast.LENGTH_SHORT).show();
    }

    private void switchToGridView() {
        isGridView = true;
        
        // Update RecyclerView layout manager
        if (searchResultsRecyclerView != null) {
            searchResultsRecyclerView.setLayoutManager(
                new androidx.recyclerview.widget.GridLayoutManager(this, 2)
            );
        }
        
        // Update button states (you would update the visual state here)
        Toast.makeText(this, "Switched to grid view", Toast.LENGTH_SHORT).show();
    }

    // Method to handle search result item clicks (would be called from adapter)
    public void onSearchResultClick(String itemId, String itemType) {
        if ("restaurant".equals(itemType)) {
            Intent intent = new Intent(this, RestaurantMenuActivity.class);
            intent.putExtra("restaurant_id", itemId);
            startActivity(intent);
        } else if ("food".equals(itemType)) {
            // Handle food item click
            Toast.makeText(this, "Opening food item: " + itemId, Toast.LENGTH_SHORT).show();
        }
    }

    private void setupClickListeners() {
        // Voice search button
        if (voiceSearchButton != null) {
            voiceSearchButton.setOnClickListener(v -> {
                Toast.makeText(this, "Voice search feature coming soon!", Toast.LENGTH_SHORT).show();
            });
        }

        // Filter button
        if (filterButton != null) {
            filterButton.setOnClickListener(v -> showFilterDialog());
        }

        // Sort button
        if (sortButton != null) {
            sortButton.setOnClickListener(v -> showSortDialog());
        }

        // Clear search results
        if (clearSearchResults != null) {
            clearSearchResults.setOnClickListener(v -> clearSearch());
        }

        // Clear recent searches
        if (clearRecentSearches != null) {
            clearRecentSearches.setOnClickListener(v -> clearRecentSearches());
        }
    }

    private void loadInitialData() {
        // Load recent searches from preferences
        loadRecentSearches();
        
        // Load popular searches
        loadPopularSearches();
        
        // Generate sample search data
        generateSampleSearchData();
    }

    private void loadRecentSearches() {
        String recentSearchesStr = sharedPreferences.getString(RECENT_SEARCHES_KEY, "");
        if (!recentSearchesStr.isEmpty()) {
            recentSearches.addAll(Arrays.asList(recentSearchesStr.split(",")));
        }
    }

    private void loadPopularSearches() {
        popularSearches.addAll(Arrays.asList(
            "Pizza", "Burger", "Chinese", "Biryani", "Desserts",
            "South Indian", "North Indian", "Italian", "Mexican", "Thai"
        ));
    }

    private void generateSampleSearchData() {
        allSearchResults.clear();
        
        // Add sample restaurants
        SearchResult restaurant1 = new SearchResult("r1", "Pizza Palace", "Italian, Fast Food", SearchResult.Type.RESTAURANT);
        restaurant1.setRating(4.5f);
        restaurant1.setDeliveryTime("25-30 min");
        restaurant1.setDistance("1.2 km");
        allSearchResults.add(restaurant1);

        SearchResult restaurant2 = new SearchResult("r2", "Burger King", "American, Fast Food", SearchResult.Type.RESTAURANT);
        restaurant2.setRating(4.2f);
        restaurant2.setDeliveryTime("15-20 min");
        restaurant2.setDistance("0.8 km");
        allSearchResults.add(restaurant2);

        // Add sample food items
        SearchResult food1 = new SearchResult("f1", "Margherita Pizza", "Classic cheese pizza", SearchResult.Type.FOOD_ITEM);
        food1.setRestaurantId("r1");
        food1.setRestaurantName("Pizza Palace");
        food1.setPrice(299);
        food1.setVeg(true);
        food1.setRating(4.6f);
        allSearchResults.add(food1);

        SearchResult food2 = new SearchResult("f2", "Chicken Burger", "Grilled chicken burger", SearchResult.Type.FOOD_ITEM);
        food2.setRestaurantId("r2");
        food2.setRestaurantName("Burger King");
        food2.setPrice(199);
        food2.setVeg(false);
        food2.setRating(4.3f);
        allSearchResults.add(food2);

        // Add sample cuisines
        SearchResult cuisine1 = new SearchResult("c1", "Italian Cuisine", "Pizza, Pasta, Risotto", SearchResult.Type.CUISINE);
        allSearchResults.add(cuisine1);

        SearchResult cuisine2 = new SearchResult("c2", "Chinese Cuisine", "Noodles, Fried Rice, Manchurian", SearchResult.Type.CUISINE);
        allSearchResults.add(cuisine2);
    }

    // Removed duplicate performSearch method - using the comprehensive one below 

    private void performSearch(String query) {
        if (TextUtils.isEmpty(query)) {
            showInitialState();
            return;
        }

        currentQuery = query;
        showLoading(true);

        // Add to recent searches
        addToRecentSearches(query);

        // Simulate search delay
        new android.os.Handler().postDelayed(() -> {
            // Filter results based on query
            filteredSearchResults.clear();
            for (SearchResult result : allSearchResults) {
                if (result.matchesQuery(query)) {
                    filteredSearchResults.add(result);
                }
            }

            showLoading(false);
            showSearchResults();
        }, 1000);
    }

    private void addToRecentSearches(String query) {
        if (recentSearches.contains(query)) {
            recentSearches.remove(query);
        }
        recentSearches.add(0, query);
        
        // Keep only last 10 searches
        if (recentSearches.size() > 10) {
            recentSearches = recentSearches.subList(0, 10);
        }
        
        // Save to preferences
        String recentSearchesStr = String.join(",", recentSearches);
        sharedPreferences.edit().putString(RECENT_SEARCHES_KEY, recentSearchesStr).apply();
    }

    private void showSearchResults() {
        // Hide initial sections
        hideInitialSections();
        
        // Show search results
        if (searchResultsRecyclerView != null) {
            searchResultsRecyclerView.setVisibility(View.VISIBLE);
        }
        
        if (searchResultsHeader != null) {
            searchResultsHeader.setVisibility(View.VISIBLE);
        }
        
        // Update results count
        if (searchResultsCount != null) {
            String countText = "Found " + filteredSearchResults.size() + " results";
            if (!currentQuery.isEmpty()) {
                countText += " for \"" + currentQuery + "\"";
            }
            searchResultsCount.setText(countText);
        }
        
        // Update adapter
        if (searchAdapter != null) {
            searchAdapter.updateSearchResults(filteredSearchResults);
        }
        
        // Show empty state if no results
        if (filteredSearchResults.isEmpty()) {
            showEmptyState();
        } else {
            hideEmptyState();
        }
    }

    private void showInitialState() {
        // Hide search results
        if (searchResultsRecyclerView != null) {
            searchResultsRecyclerView.setVisibility(View.GONE);
        }
        
        if (searchResultsHeader != null) {
            searchResultsHeader.setVisibility(View.GONE);
        }
        
        // Show initial sections
        showInitialSections();
        hideEmptyState();
    }

    private void showInitialSections() {
        if (recentSearchesSection != null) {
            recentSearchesSection.setVisibility(recentSearches.isEmpty() ? View.GONE : View.VISIBLE);
        }
        
        if (popularSearchesSection != null) {
            popularSearchesSection.setVisibility(View.VISIBLE);
        }
        
        if (categoriesSection != null) {
            categoriesSection.setVisibility(View.VISIBLE);
        }
    }

    private void hideInitialSections() {
        if (recentSearchesSection != null) {
            recentSearchesSection.setVisibility(View.GONE);
        }
        
        if (popularSearchesSection != null) {
            popularSearchesSection.setVisibility(View.GONE);
        }
        
        if (categoriesSection != null) {
            categoriesSection.setVisibility(View.GONE);
        }
    }

    private void showEmptyState() {
        if (emptyStateLayout != null) {
            emptyStateLayout.setVisibility(View.VISIBLE);
        }
        
        if (emptyStateText != null) {
            String message = "No results found";
            if (!currentQuery.isEmpty()) {
                message += " for \"" + currentQuery + "\"";
            }
            message += "\nTry searching for something else or check your spelling";
            emptyStateText.setText(message);
        }
    }

    private void hideEmptyState() {
        if (emptyStateLayout != null) {
            emptyStateLayout.setVisibility(View.GONE);
        }
    }

    private void showLoading(boolean show) {
        if (loadingOverlay != null) {
            loadingOverlay.setVisibility(show ? View.VISIBLE : View.GONE);
        }
    }

    private void clearSearch() {
        if (searchEditText != null) {
            searchEditText.setText("");
        }
        currentQuery = "";
        filteredSearchResults.clear();
        showInitialState();
    }

    private void clearRecentSearches() {
        recentSearches.clear();
        sharedPreferences.edit().remove(RECENT_SEARCHES_KEY).apply();
        
        if (recentSearchesSection != null) {
            recentSearchesSection.setVisibility(View.GONE);
        }
        
        Toast.makeText(this, "Recent searches cleared", Toast.LENGTH_SHORT).show();
    }

    private void showFilterDialog() {
        String[] filterOptions = {"All", "Restaurants", "Food Items", "Cuisines", "Vegetarian Only"};
        
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Filter Results");
        builder.setItems(filterOptions, (dialog, which) -> {
            applyFilter(filterOptions[which]);
        });
        builder.show();
    }

    private void showSortDialog() {
        String[] sortOptions = {"Relevance", "Rating", "Distance", "Price (Low to High)", "Price (High to Low)"};
        
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Sort Results");
        builder.setItems(sortOptions, (dialog, which) -> {
            sortResults(sortOptions[which]);
        });
        builder.show();
    }

    private void applyFilter(String filter) {
        // Apply filter logic here
        Toast.makeText(this, "Applied filter: " + filter, Toast.LENGTH_SHORT).show();
        
        // In a real app, you would filter the results based on the selected filter
        // For now, just show a message
    }

    private void sortResults(String sortBy) {
        switch (sortBy) {
            case "Rating":
                filteredSearchResults.sort((r1, r2) -> Float.compare(r2.getRating(), r1.getRating()));
                break;
            case "Price (Low to High)":
                filteredSearchResults.sort((r1, r2) -> Double.compare(r1.getPrice(), r2.getPrice()));
                break;
            case "Price (High to Low)":
                filteredSearchResults.sort((r1, r2) -> Double.compare(r2.getPrice(), r1.getPrice()));
                break;
            default:
                // Keep original order for relevance
                break;
        }
        
        if (searchAdapter != null) {
            searchAdapter.updateSearchResults(filteredSearchResults);
        }
        
        Toast.makeText(this, "Sorted by: " + sortBy, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }
}
