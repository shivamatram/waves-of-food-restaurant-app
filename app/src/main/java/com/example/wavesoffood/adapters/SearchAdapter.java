package com.example.wavesoffood.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.wavesoffood.R;
import com.example.wavesoffood.RestaurantMenuActivity;
import com.example.wavesoffood.models.SearchResult;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;

import java.util.List;

public class SearchAdapter extends RecyclerView.Adapter<SearchAdapter.SearchViewHolder> {

    private Context context;
    private List<SearchResult> searchResults;
    private boolean isGridView;
    private OnSearchResultClickListener listener;

    public interface OnSearchResultClickListener {
        void onSearchResultClick(SearchResult result);
        void onAddToCartClick(SearchResult result);
    }

    public SearchAdapter(Context context, List<SearchResult> searchResults, boolean isGridView) {
        this.context = context;
        this.searchResults = searchResults;
        this.isGridView = isGridView;
    }

    public void setOnSearchResultClickListener(OnSearchResultClickListener listener) {
        this.listener = listener;
    }

    public void updateSearchResults(List<SearchResult> newResults) {
        this.searchResults = newResults;
        notifyDataSetChanged();
    }

    public void setGridView(boolean gridView) {
        this.isGridView = gridView;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SearchViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Use the restaurant card layout for search results
        View view = LayoutInflater.from(context).inflate(R.layout.item_restaurant_card, parent, false);
        return new SearchViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SearchViewHolder holder, int position) {
        SearchResult result = searchResults.get(position);
        holder.bind(result);
    }

    @Override
    public int getItemCount() {
        return searchResults.size();
    }

    class SearchViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardView;
        ImageView resultImage;
        TextView resultTitle;
        TextView resultSubtitle;
        TextView resultRating;
        TextView resultPrice;
        TextView deliveryTime;
        TextView distance;
        Chip typeChip;
        Chip vegChip;

        public SearchViewHolder(@NonNull View itemView) {
            super(itemView);
            
            cardView = (MaterialCardView) itemView;
            resultImage = itemView.findViewById(R.id.restaurant_image);
            resultTitle = itemView.findViewById(R.id.restaurant_name);
            resultSubtitle = itemView.findViewById(R.id.cuisine_types);
            resultRating = itemView.findViewById(R.id.restaurant_rating);
            resultPrice = itemView.findViewById(R.id.delivery_fee); // Reuse for price
            deliveryTime = itemView.findViewById(R.id.delivery_time);
            distance = itemView.findViewById(R.id.restaurant_distance);
            // Type and veg chips would be added if they exist in layout
            typeChip = null;
            vegChip = null;
        }

        public void bind(SearchResult result) {
            // Set result title
            if (resultTitle != null) {
                resultTitle.setText(result.getTitle());
            }

            // Set result subtitle
            if (resultSubtitle != null) {
                String subtitle = result.getSubtitle();
                if (result.getType() == SearchResult.Type.FOOD_ITEM && result.getRestaurantName() != null) {
                    subtitle = result.getRestaurantName();
                }
                resultSubtitle.setText(subtitle);
            }

            // Set rating
            if (resultRating != null && result.getRating() > 0) {
                resultRating.setText(result.getFormattedRating());
            }

            // Set price or delivery info
            if (resultPrice != null) {
                if (result.getType() == SearchResult.Type.FOOD_ITEM && result.getPrice() > 0) {
                    resultPrice.setText(result.getFormattedPrice());
                } else {
                    resultPrice.setText("View Menu");
                }
            }

            // Set delivery time
            if (deliveryTime != null && result.getDeliveryTime() != null) {
                deliveryTime.setText(result.getDeliveryTime());
            }

            // Set distance
            if (distance != null && result.getDistance() != null) {
                distance.setText(result.getDistance());
            }

            // Set result image (placeholder for now)
            if (resultImage != null) {
                resultImage.setImageResource(getImageResource(result));
            }

            // Set click listener
            if (cardView != null) {
                cardView.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onSearchResultClick(result);
                    } else {
                        // Default behavior - navigate based on type
                        handleDefaultClick(result);
                    }
                });
            }
        }

        private int getImageResource(SearchResult result) {
            switch (result.getType()) {
                case RESTAURANT:
                    return R.drawable.ic_restaurant;
                case FOOD_ITEM:
                    return result.isVeg() ? R.drawable.ic_local_dining : R.drawable.ic_restaurant;
                case CUISINE:
                    return R.drawable.ic_category;
                default:
                    return R.drawable.ic_search;
            }
        }

        private void handleDefaultClick(SearchResult result) {
            switch (result.getType()) {
                case RESTAURANT:
                    // Navigate to restaurant menu
                    Intent intent = new Intent(context, RestaurantMenuActivity.class);
                    intent.putExtra("restaurant_id", result.getId());
                    intent.putExtra("restaurant_name", result.getTitle());
                    context.startActivity(intent);
                    break;
                case FOOD_ITEM:
                    // Navigate to restaurant menu with food item highlighted
                    Intent foodIntent = new Intent(context, RestaurantMenuActivity.class);
                    foodIntent.putExtra("restaurant_id", result.getRestaurantId());
                    foodIntent.putExtra("restaurant_name", result.getRestaurantName());
                    foodIntent.putExtra("highlight_item", result.getId());
                    context.startActivity(foodIntent);
                    break;
                case CUISINE:
                    // Could navigate to restaurant list with cuisine filter
                    // For now, just show a toast
                    android.widget.Toast.makeText(context, 
                        "Showing " + result.getTitle() + " restaurants", 
                        android.widget.Toast.LENGTH_SHORT).show();
                    break;
            }
        }
    }
}
