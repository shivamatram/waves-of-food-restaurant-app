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
import com.example.wavesoffood.models.Restaurant;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;

import java.util.List;

public class RestaurantAdapter extends RecyclerView.Adapter<RestaurantAdapter.RestaurantViewHolder> {

    private Context context;
    private List<Restaurant> restaurants;
    private boolean isGridView;
    private OnRestaurantClickListener listener;

    public interface OnRestaurantClickListener {
        void onRestaurantClick(Restaurant restaurant);
        void onFavoriteClick(Restaurant restaurant);
    }

    public RestaurantAdapter(Context context, List<Restaurant> restaurants, boolean isGridView) {
        this.context = context;
        this.restaurants = restaurants;
        this.isGridView = isGridView;
    }

    public void setOnRestaurantClickListener(OnRestaurantClickListener listener) {
        this.listener = listener;
    }

    public void updateRestaurants(List<Restaurant> newRestaurants) {
        this.restaurants = newRestaurants;
        notifyDataSetChanged();
    }

    public void setGridView(boolean gridView) {
        this.isGridView = gridView;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RestaurantViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Use the same layout for both list and grid view for now
        View view = LayoutInflater.from(context).inflate(R.layout.item_restaurant_card, parent, false);
        return new RestaurantViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RestaurantViewHolder holder, int position) {
        Restaurant restaurant = restaurants.get(position);
        holder.bind(restaurant);
    }

    @Override
    public int getItemCount() {
        return restaurants.size();
    }

    class RestaurantViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardView;
        ImageView restaurantImage;
        TextView restaurantName;
        TextView restaurantDescription;
        TextView restaurantRating;
        TextView reviewCount;
        TextView deliveryTime;
        TextView distance;
        TextView deliveryFee;
        ImageView favoriteIcon;
        Chip statusChip;
        Chip discountChip;
        View closedOverlay;

        public RestaurantViewHolder(@NonNull View itemView) {
            super(itemView);
            
            cardView = (MaterialCardView) itemView; // The root view is the card
            restaurantImage = itemView.findViewById(R.id.restaurant_image);
            restaurantName = itemView.findViewById(R.id.restaurant_name);
            restaurantDescription = itemView.findViewById(R.id.cuisine_types); // Use cuisine_types as description
            restaurantRating = itemView.findViewById(R.id.restaurant_rating);
            reviewCount = null; // Not in current layout
            deliveryTime = itemView.findViewById(R.id.delivery_time);
            distance = itemView.findViewById(R.id.restaurant_distance);
            deliveryFee = itemView.findViewById(R.id.delivery_fee);
            favoriteIcon = itemView.findViewById(R.id.favorite_icon);
            // Set non-existent views to null to avoid compilation errors
            statusChip = null;
            discountChip = null;
            closedOverlay = null;
        }

        public void bind(Restaurant restaurant) {
            // Set restaurant name
            if (restaurantName != null) {
                restaurantName.setText(restaurant.getName());
            }

            // Set restaurant description
            if (restaurantDescription != null) {
                restaurantDescription.setText(restaurant.getDescription());
            }

            // Set rating
            if (restaurantRating != null) {
                restaurantRating.setText(restaurant.getFormattedRating());
            }

            // Set review count
            if (reviewCount != null) {
                reviewCount.setText("(" + restaurant.getReviewCount() + ")");
            }

            // Set delivery time
            if (deliveryTime != null) {
                deliveryTime.setText(restaurant.getDeliveryTime());
            }

            // Set distance
            if (distance != null) {
                distance.setText(restaurant.getDistance());
            }

            // Set delivery fee
            if (deliveryFee != null) {
                deliveryFee.setText(restaurant.getFormattedDeliveryFee());
            }

            // Set favorite icon
            if (favoriteIcon != null) {
                favoriteIcon.setImageResource(restaurant.isFavorite() ? 
                    R.drawable.ic_favorite : R.drawable.ic_favorite_border);
                favoriteIcon.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onFavoriteClick(restaurant);
                    }
                });
            }

            // Set status chip
            if (statusChip != null) {
                statusChip.setText(restaurant.getStatusText());
                statusChip.setChipBackgroundColorResource(restaurant.isOpen() ? 
                    R.color.success : R.color.error);
                statusChip.setVisibility(View.VISIBLE);
            }

            // Set discount chip
            if (discountChip != null) {
                if (restaurant.hasDiscount() && restaurant.getDiscountText() != null) {
                    discountChip.setText(restaurant.getDiscountText());
                    discountChip.setVisibility(View.VISIBLE);
                } else {
                    discountChip.setVisibility(View.GONE);
                }
            }

            // Set closed overlay
            if (closedOverlay != null) {
                closedOverlay.setVisibility(restaurant.isOpen() ? View.GONE : View.VISIBLE);
            }

            // Set restaurant image (placeholder for now)
            if (restaurantImage != null) {
                restaurantImage.setImageResource(getRestaurantImageResource(restaurant.getCategory()));
            }

            // Set click listener
            if (cardView != null) {
                cardView.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onRestaurantClick(restaurant);
                    } else {
                        // Default behavior - navigate to restaurant menu
                        Intent intent = new Intent(context, RestaurantMenuActivity.class);
                        intent.putExtra("restaurant_id", restaurant.getId());
                        intent.putExtra("restaurant_name", restaurant.getName());
                        context.startActivity(intent);
                    }
                });
            }
        }

        private int getRestaurantImageResource(String category) {
            // Use a generic restaurant icon for all categories
            return R.drawable.ic_restaurant;
        }
    }
}
