package com.example.wavesoffood.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.wavesoffood.R;
import com.example.wavesoffood.models.CartItem;

import java.util.ArrayList;
import java.util.List;

public class CartItemAdapter extends RecyclerView.Adapter<CartItemAdapter.CartItemViewHolder> {
    
    private List<CartItem> cartItems;
    private OnCartItemClickListener listener;
    
    public interface OnCartItemClickListener {
        void onIncreaseQuantity(CartItem item);
        void onDecreaseQuantity(CartItem item);
        void onRemoveItem(CartItem item);
    }
    
    public CartItemAdapter() {
        this.cartItems = new ArrayList<>();
    }
    
    public void setCartItems(List<CartItem> cartItems) {
        this.cartItems = cartItems != null ? cartItems : new ArrayList<>();
        notifyDataSetChanged();
    }
    
    public void setOnCartItemClickListener(OnCartItemClickListener listener) {
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public CartItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart_food, parent, false);
        return new CartItemViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull CartItemViewHolder holder, int position) {
        CartItem item = cartItems.get(position);
        holder.bind(item);
    }
    
    @Override
    public int getItemCount() {
        return cartItems.size();
    }
    
    class CartItemViewHolder extends RecyclerView.ViewHolder {
        private ImageView foodTypeIndicator;
        private TextView foodName;
        private TextView foodCustomization;
        private TextView foodPrice;
        private ImageView decreaseButton;
        private TextView quantityText;
        private ImageView increaseButton;
        
        public CartItemViewHolder(@NonNull View itemView) {
            super(itemView);
            
            foodTypeIndicator = itemView.findViewById(R.id.food_type_indicator);
            foodName = itemView.findViewById(R.id.food_name);
            foodCustomization = itemView.findViewById(R.id.food_customization);
            foodPrice = itemView.findViewById(R.id.food_price);
            decreaseButton = itemView.findViewById(R.id.decrease_button);
            quantityText = itemView.findViewById(R.id.quantity_text);
            increaseButton = itemView.findViewById(R.id.increase_button);
            
            setupClickListeners();
        }
        
        private void setupClickListeners() {
            decreaseButton.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onDecreaseQuantity(cartItems.get(position));
                }
            });
            
            increaseButton.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onIncreaseQuantity(cartItems.get(position));
                }
            });
        }
        
        public void bind(CartItem item) {
            if (item == null) return;
            
            // Set food name
            foodName.setText(item.getName());
            
            // Set customizations
            if (item.getCustomizations() != null && !item.getCustomizations().isEmpty()) {
                foodCustomization.setText(item.getCustomizations());
                foodCustomization.setVisibility(View.VISIBLE);
            } else {
                foodCustomization.setVisibility(View.GONE);
            }
            
            // Set price
            foodPrice.setText("₹" + String.format("%.0f", item.getTotalPrice()));
            
            // Set quantity
            quantityText.setText(String.valueOf(item.getQuantity()));
            
            // Set food type indicator (veg/non-veg)
            if (item.isVeg()) {
                foodTypeIndicator.setImageResource(R.drawable.ic_veg_indicator);
            } else {
                foodTypeIndicator.setImageResource(R.drawable.ic_non_veg_indicator);
            }
        }
    }
}
