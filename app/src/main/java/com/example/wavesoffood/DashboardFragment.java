package com.example.wavesoffood;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class DashboardFragment extends Fragment {

    // UI Components
    private LinearLayout searchContainer;
    private ImageView profileImage;
    private TextView locationText;
    private RecyclerView categoriesRecyclerView;
    private RecyclerView restaurantsRecyclerView;
    private RecyclerView featuredDishesRecyclerView;
    private RecyclerView trendingDishesRecyclerView;
    private RecyclerView favoritesRecyclerView;
    private RecyclerView recommendationsRecyclerView;
    private RecyclerView quickActionsRecyclerView;
    private LinearLayout quickActionsContainer;
    private TextView seeAllCategories;
    private TextView seeAllRestaurants;
    private TextView seeAllDishes;
    private TextView refreshRecommendations;
    private ImageView darkModeToggle;
    private ImageView notificationBell;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_dashboard, container, false);
        
        // Initialize views
        searchContainer = view.findViewById(R.id.search_container);
        profileImage = view.findViewById(R.id.profile_image);
        locationText = view.findViewById(R.id.location_text);
        categoriesRecyclerView = view.findViewById(R.id.categories_recycler_view);
        restaurantsRecyclerView = view.findViewById(R.id.restaurants_recycler_view);
        featuredDishesRecyclerView = view.findViewById(R.id.featured_dishes_recycler_view);
        trendingDishesRecyclerView = view.findViewById(R.id.trending_dishes_recycler_view);
        favoritesRecyclerView = view.findViewById(R.id.favorites_recycler_view);
        recommendationsRecyclerView = view.findViewById(R.id.recommendations_recycler_view);
        quickActionsRecyclerView = view.findViewById(R.id.quick_actions_recycler_view);
        quickActionsContainer = view.findViewById(R.id.quick_actions_container);
        seeAllCategories = view.findViewById(R.id.see_all_categories);
        seeAllRestaurants = view.findViewById(R.id.see_all_restaurants);
        seeAllDishes = view.findViewById(R.id.see_all_dishes);
        refreshRecommendations = view.findViewById(R.id.refresh_recommendations);
        darkModeToggle = view.findViewById(R.id.dark_mode_toggle);
        notificationBell = view.findViewById(R.id.notification_bell);
        
        // Setup click listeners and load data
        setupClickListeners();
        loadDashboardData();
        
        return view;
    }

    private void setupClickListeners() {
        // Search container click
        if (searchContainer != null) {
            searchContainer.setOnClickListener(v -> {
                Toast.makeText(getContext(), "Advanced search coming soon!", Toast.LENGTH_SHORT).show();
            });
        }

        // Profile image click
        if (profileImage != null) {
            profileImage.setOnClickListener(v -> {
                Toast.makeText(getContext(), "Profile & Settings", Toast.LENGTH_SHORT).show();
            });
        }

        // Location text click
        if (locationText != null) {
            locationText.setOnClickListener(v -> {
                // Navigate back to location selection
                Toast.makeText(getContext(), "Location selection clicked", Toast.LENGTH_SHORT).show();
            });
        }

        // Dark mode toggle
        if (darkModeToggle != null) {
            darkModeToggle.setOnClickListener(v -> {
                Toast.makeText(getContext(), "Dark mode toggle coming soon!", Toast.LENGTH_SHORT).show();
            });
        }

        // Notification bell
        if (notificationBell != null) {
            notificationBell.setOnClickListener(v -> {
                Toast.makeText(getContext(), "Notifications", Toast.LENGTH_SHORT).show();
            });
        }

        // See all categories
        if (seeAllCategories != null) {
            seeAllCategories.setOnClickListener(v -> {
                Toast.makeText(getContext(), "All categories coming soon!", Toast.LENGTH_SHORT).show();
            });
        }

        // See all dishes
        if (seeAllDishes != null) {
            seeAllDishes.setOnClickListener(v -> {
                Toast.makeText(getContext(), "All dishes coming soon!", Toast.LENGTH_SHORT).show();
            });
        }

        // Refresh recommendations
        if (refreshRecommendations != null) {
            refreshRecommendations.setOnClickListener(v -> {
                Toast.makeText(getContext(), "Refreshing recommendations...", Toast.LENGTH_SHORT).show();
                // In a real app, this would refresh the recommendations data
            });
        }

        // Setup quick actions
        setupQuickActions();
    }

    private void setupQuickActions() {
        // Quick Actions Grid - use the already initialized view reference
        if (quickActionsRecyclerView != null) {
            quickActionsRecyclerView.setLayoutManager(new GridLayoutManager(getContext(), 4));
            quickActionsRecyclerView.setAdapter(new QuickActionsAdapter());
        }
    }

    private void loadDashboardData() {
        // Set current location (from previous selection)
        if (locationText != null) {
            locationText.setText("Mumbai");
        }
    }

    // Enhanced Adapters
    private class CategoriesAdapter extends RecyclerView.Adapter<CategoriesAdapter.ViewHolder> {
        private String[] categories = {"Pizza", "Burger", "Chinese", "Indian", "Italian", "Mexican"};

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_featured_dish, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            holder.dishName.setText(categories[position]);
            holder.itemView.setOnClickListener(v -> {
                Toast.makeText(getContext(), "Category: " + categories[position], Toast.LENGTH_SHORT).show();
            });
        }

        @Override
        public int getItemCount() {
            return categories.length;
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView dishName;

            ViewHolder(View itemView) {
                super(itemView);
                dishName = itemView.findViewById(R.id.dish_name);
            }
        }
    }

    private class TrendingDishesAdapter extends RecyclerView.Adapter<TrendingDishesAdapter.ViewHolder> {
        private String[] trending = {"Spicy Chicken Wings", "Loaded Nachos", "BBQ Ribs", "Chocolate Lava Cake"};

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_featured_dish, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            holder.dishName.setText(trending[position]);
            holder.itemView.setOnClickListener(v -> {
                Toast.makeText(getContext(), "Trending: " + trending[position], Toast.LENGTH_SHORT).show();
            });
        }

        @Override
        public int getItemCount() {
            return trending.length;
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView dishName;

            ViewHolder(View itemView) {
                super(itemView);
                dishName = itemView.findViewById(R.id.dish_name);
            }
        }
    }

    private class FavoritesAdapter extends RecyclerView.Adapter<FavoritesAdapter.ViewHolder> {
        private String[] favorites = {"Pasta Primavera", "Caesar Salad", "Garlic Bread"};

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_featured_dish, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            holder.dishName.setText(favorites[position]);
            holder.itemView.setOnClickListener(v -> {
                Toast.makeText(getContext(), "Favorite: " + favorites[position], Toast.LENGTH_SHORT).show();
            });
        }

        @Override
        public int getItemCount() {
            return favorites.length;
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView dishName;

            ViewHolder(View itemView) {
                super(itemView);
                dishName = itemView.findViewById(R.id.dish_name);
            }
        }
    }

    private class RecommendationsAdapter extends RecyclerView.Adapter<RecommendationsAdapter.ViewHolder> {
        private String[] recommendations = {"Sushi Platter", "Thai Curry", "Steak Frites", "Tiramisu"};

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_featured_dish, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            holder.dishName.setText(recommendations[position]);
            holder.itemView.setOnClickListener(v -> {
                Toast.makeText(getContext(), "Recommended: " + recommendations[position], Toast.LENGTH_SHORT).show();
            });
        }

        @Override
        public int getItemCount() {
            return recommendations.length;
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView dishName;

            ViewHolder(View itemView) {
                super(itemView);
                dishName = itemView.findViewById(R.id.dish_name);
            }
        }
    }

    private class QuickActionsAdapter extends RecyclerView.Adapter<QuickActionsAdapter.ViewHolder> {
        private String[] actions = {"Reorder", "Offers", "Favorites", "Track Order", "Help", "Share", "Reviews", "Settings"};
        private int[] icons = {
            R.drawable.ic_reorder,
            R.drawable.ic_offers,
            R.drawable.ic_favorites,
            R.drawable.ic_track,
            R.drawable.ic_help,
            R.drawable.ic_share,
            R.drawable.ic_reviews,
            R.drawable.ic_settings
        };

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_quick_action, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            holder.actionName.setText(actions[position]);
            // In a real app, you'd set the icon here
            holder.itemView.setOnClickListener(v -> {
                Toast.makeText(getContext(), "Action: " + actions[position], Toast.LENGTH_SHORT).show();
            });
        }

        @Override
        public int getItemCount() {
            return actions.length;
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView actionName;

            ViewHolder(View itemView) {
                super(itemView);
                actionName = itemView.findViewById(R.id.action_name);
            }
        }
    }
}
