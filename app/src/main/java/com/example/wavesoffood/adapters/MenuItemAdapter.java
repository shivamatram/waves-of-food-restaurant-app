package com.example.wavesoffood.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.wavesoffood.R;
import com.example.wavesoffood.models.MenuItem;
import com.example.wavesoffood.services.CartService;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

public class MenuItemAdapter extends RecyclerView.Adapter<MenuItemAdapter.MenuItemViewHolder> {

    private Context context;
    private List<MenuItem> menuItems;
    private List<MenuItem> filteredItems;
    private CartService cartService;
    private OnMenuItemClickListener listener;

    public interface OnMenuItemClickListener {
        void onAddToCart(MenuItem item);
        void onRemoveFromCart(MenuItem item);
        void onItemClick(MenuItem item);
    }

    public MenuItemAdapter(Context context, List<MenuItem> menuItems) {
        this.context = context;
        this.menuItems = menuItems != null ? menuItems : new ArrayList<>();
        this.filteredItems = new ArrayList<>(this.menuItems);
        this.cartService = CartService.getInstance(context);
    }

    public void setOnMenuItemClickListener(OnMenuItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public MenuItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Use a simple layout for now, will be replaced with proper menu item layout
        View view = LayoutInflater.from(context).inflate(android.R.layout.simple_list_item_2, parent, false);
        return new MenuItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MenuItemViewHolder holder, int position) {
        MenuItem item = filteredItems.get(position);
        holder.bind(item);
    }

    @Override
    public int getItemCount() {
        return filteredItems.size();
    }

    public void updateMenuItems(List<MenuItem> newItems) {
        this.menuItems.clear();
        this.menuItems.addAll(newItems);
        this.filteredItems.clear();
        this.filteredItems.addAll(newItems);
        notifyDataSetChanged();
    }

    public void filterByCategory(String category) {
        filteredItems.clear();
        if (category == null || category.equals("All")) {
            filteredItems.addAll(menuItems);
        } else {
            for (MenuItem item : menuItems) {
                if (item.getCategory().equalsIgnoreCase(category)) {
                    filteredItems.add(item);
                }
            }
        }
        notifyDataSetChanged();
    }

    class MenuItemViewHolder extends RecyclerView.ViewHolder {
        private MaterialCardView itemCard;
        private ImageView itemImage;
        private ImageView vegNonVegIndicator;
        private TextView itemName;
        private TextView itemDescription;
        private TextView itemPrice;
        private TextView itemRating;
        private TextView itemPreparationTime;
        private MaterialButton addButton;
        private View quantityControls;
        private MaterialButton decreaseButton;
        private TextView quantityText;
        private MaterialButton increaseButton;
        private TextView discountText;
        private TextView popularTag;

        public MenuItemViewHolder(@NonNull View itemView) {
            super(itemView);
            initViews(itemView);
        }

        private void initViews(View itemView) {
            // Using simple layout, no item_card needed
            // itemImage = itemView.findViewById(R.id.item_image); // Will be added when layout exists
            // vegNonVegIndicator = itemView.findViewById(R.id.veg_nonveg_indicator); // Will be added when layout exists
            // Use standard Android layout views for now
            itemName = itemView.findViewById(android.R.id.text1);
            itemDescription = itemView.findViewById(android.R.id.text2);
            // itemPrice = itemView.findViewById(R.id.item_price); // Will be added when layout exists
            // itemRating = itemView.findViewById(R.id.item_rating); // Will be added when layout exists
            // itemPreparationTime = itemView.findViewById(R.id.preparation_time); // Will be added when layout exists
            // addButton = itemView.findViewById(R.id.add_button); // Will be added when layout exists
            // quantityControls = itemView.findViewById(R.id.quantity_controls); // Will be added when layout exists
            // decreaseButton = itemView.findViewById(R.id.decrease_button); // Will be added when layout exists
            // quantityText = itemView.findViewById(R.id.quantity_text); // Will be added when layout exists
            // increaseButton = itemView.findViewById(R.id.increase_button); // Will be added when layout exists
            // discountText = itemView.findViewById(R.id.discount_text); // Will be added when layout exists
            // popularTag = itemView.findViewById(R.id.popular_tag); // Will be added when layout exists
        }

        public void bind(MenuItem item) {
            // Set basic item info
            if (itemName != null) {
                itemName.setText(item.getName() + " - " + item.getFormattedPrice() + (item.isVeg() ? " [VEG]" : " [NON-VEG]"));
            }
            
            if (itemDescription != null) {
                itemDescription.setText(item.getDescription() + "\nCategory: " + item.getCategory());
            }
            
            if (itemPrice != null) {
                if (item.getDiscount() > 0) {
                    itemPrice.setText(item.getFormattedDiscountedPrice());
                } else {
                    itemPrice.setText(item.getFormattedPrice());
                }
            }

            // Set veg/non-veg indicator (will be implemented when proper layout exists)
            // if (vegNonVegIndicator != null) {
            //     if (item.isVeg()) {
            //         vegNonVegIndicator.setImageResource(R.drawable.ic_veg);
            //     } else {
            //         vegNonVegIndicator.setImageResource(R.drawable.ic_non_veg);
            //     }
            // }

            // Set rating
            if (itemRating != null && item.getRating() > 0) {
                itemRating.setText(item.getFormattedRating());
                itemRating.setVisibility(View.VISIBLE);
            } else if (itemRating != null) {
                itemRating.setVisibility(View.GONE);
            }

            // Set preparation time
            if (itemPreparationTime != null && item.getPreparationTime() > 0) {
                itemPreparationTime.setText(item.getPreparationTimeText());
                itemPreparationTime.setVisibility(View.VISIBLE);
            } else if (itemPreparationTime != null) {
                itemPreparationTime.setVisibility(View.GONE);
            }

            // Set discount text
            if (discountText != null && item.getDiscount() > 0) {
                discountText.setText(String.format("%.0f%% OFF", item.getDiscount()));
                discountText.setVisibility(View.VISIBLE);
            } else if (discountText != null) {
                discountText.setVisibility(View.GONE);
            }

            // Set popular tag
            if (popularTag != null && item.isPopular()) {
                popularTag.setVisibility(View.VISIBLE);
            } else if (popularTag != null) {
                popularTag.setVisibility(View.GONE);
            }

            // Check if item is in cart and update UI accordingly
            int cartQuantity = cartService.getItemQuantity(item.getItemId());
            updateQuantityUI(cartQuantity);

            // Set click listeners
            setupClickListeners(item);

            // Set availability
            itemView.setAlpha(item.isAvailable() ? 1.0f : 0.6f);
            if (addButton != null) {
                addButton.setEnabled(item.isAvailable());
            }
        }

        private void updateQuantityUI(int quantity) {
            if (quantity > 0) {
                if (addButton != null) addButton.setVisibility(View.GONE);
                if (quantityControls != null) quantityControls.setVisibility(View.VISIBLE);
                if (quantityText != null) quantityText.setText(String.valueOf(quantity));
            } else {
                if (addButton != null) addButton.setVisibility(View.VISIBLE);
                if (quantityControls != null) quantityControls.setVisibility(View.GONE);
            }
        }

        private void setupClickListeners(MenuItem item) {
            // Item card click
            if (itemCard != null) {
                itemCard.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onItemClick(item);
                    }
                });
            }

            // Add button click
            if (addButton != null) {
                addButton.setOnClickListener(v -> {
                    if (!item.isAvailable()) {
                        Toast.makeText(context, "Item is currently unavailable", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    cartService.addToCart(item, 1, "", new CartService.CartOperationCallback() {
                        @Override
                        public void onSuccess(String message) {
                            updateQuantityUI(1);
                            Toast.makeText(context, item.getName() + " added to cart", Toast.LENGTH_SHORT).show();
                            if (listener != null) {
                                listener.onAddToCart(item);
                            }
                        }

                        @Override
                        public void onError(String error) {
                            Toast.makeText(context, error, Toast.LENGTH_SHORT).show();
                        }

                        @Override
                        public void onRestaurantMismatch(String currentRestaurant, String newRestaurant) {
                            showRestaurantMismatchDialog(currentRestaurant, newRestaurant, item);
                        }
                    });
                });
            }

            // Decrease button click
            if (decreaseButton != null) {
                decreaseButton.setOnClickListener(v -> {
                    int currentQuantity = cartService.getItemQuantity(item.getItemId());
                    if (currentQuantity > 1) {
                        cartService.updateItemQuantity(item.getItemId(), currentQuantity - 1, new CartService.CartOperationCallback() {
                            @Override
                            public void onSuccess(String message) {
                                updateQuantityUI(currentQuantity - 1);
                            }

                            @Override
                            public void onError(String error) {
                                Toast.makeText(context, error, Toast.LENGTH_SHORT).show();
                            }
                        });
                    } else {
                        cartService.removeFromCart(item.getItemId(), new CartService.CartOperationCallback() {
                            @Override
                            public void onSuccess(String message) {
                                updateQuantityUI(0);
                                if (listener != null) {
                                    listener.onRemoveFromCart(item);
                                }
                            }

                            @Override
                            public void onError(String error) {
                                Toast.makeText(context, error, Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                });
            }

            // Increase button click
            if (increaseButton != null) {
                increaseButton.setOnClickListener(v -> {
                    int currentQuantity = cartService.getItemQuantity(item.getItemId());
                    cartService.updateItemQuantity(item.getItemId(), currentQuantity + 1, new CartService.CartOperationCallback() {
                        @Override
                        public void onSuccess(String message) {
                            updateQuantityUI(currentQuantity + 1);
                            if (listener != null) {
                                listener.onAddToCart(item);
                            }
                        }

                        @Override
                        public void onError(String error) {
                            Toast.makeText(context, error, Toast.LENGTH_SHORT).show();
                        }
                    });
                });
            }
        }

        private void showRestaurantMismatchDialog(String currentRestaurant, String newRestaurant, MenuItem item) {
            new androidx.appcompat.app.AlertDialog.Builder(context)
                    .setTitle("Different Restaurant")
                    .setMessage("You have items from " + currentRestaurant + " in your cart. Do you want to clear your cart and add items from " + newRestaurant + "?")
                    .setPositiveButton("Clear Cart & Add", (dialog, which) -> {
                        cartService.clearCart(new CartService.CartOperationCallback() {
                            @Override
                            public void onSuccess(String message) {
                                cartService.addToCart(item, 1, "", new CartService.CartOperationCallback() {
                                    @Override
                                    public void onSuccess(String message) {
                                        updateQuantityUI(1);
                                        Toast.makeText(context, item.getName() + " added to cart", Toast.LENGTH_SHORT).show();
                                        if (listener != null) {
                                            listener.onAddToCart(item);
                                        }
                                    }

                                    @Override
                                    public void onError(String error) {
                                        Toast.makeText(context, error, Toast.LENGTH_SHORT).show();
                                    }
                                });
                            }

                            @Override
                            public void onError(String error) {
                                Toast.makeText(context, error, Toast.LENGTH_SHORT).show();
                            }
                        });
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        }
    }
}
