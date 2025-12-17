package com.example.wavesoffood.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.wavesoffood.R;
import com.example.wavesoffood.models.NotificationItem;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder> {

    private List<NotificationItem> notifications;
    private OnNotificationClickListener listener;
    private Context context;

    public interface OnNotificationClickListener {
        void onNotificationClick(NotificationItem notification);
    }

    public NotificationAdapter(List<NotificationItem> notifications, OnNotificationClickListener listener) {
        this.notifications = notifications;
        this.listener = listener;
    }

    @NonNull
    @Override
    public NotificationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        // Use a simple layout for now, will be replaced with proper notification item layout
        View view = LayoutInflater.from(context).inflate(android.R.layout.simple_list_item_2, parent, false);
        return new NotificationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NotificationViewHolder holder, int position) {
        NotificationItem notification = notifications.get(position);
        holder.bind(notification);
    }

    @Override
    public int getItemCount() {
        return notifications.size();
    }

    public void updateNotifications(List<NotificationItem> newNotifications) {
        this.notifications.clear();
        this.notifications.addAll(newNotifications);
        notifyDataSetChanged();
    }

    class NotificationViewHolder extends RecyclerView.ViewHolder {
        private MaterialCardView notificationCard;
        private ImageView notificationIcon;
        private TextView notificationTitle;
        private TextView notificationMessage;
        private TextView notificationTimestamp;
        private TextView notificationTypeText;
        private View readIndicator;

        public NotificationViewHolder(@NonNull View itemView) {
            super(itemView);
            initViews(itemView);
        }

        private void initViews(View itemView) {
            // For now, use standard Android layout views
            notificationTitle = itemView.findViewById(android.R.id.text1);
            notificationMessage = itemView.findViewById(android.R.id.text2);
            
            // These will be null for now but can be implemented when proper layout exists
            notificationCard = null;
            notificationIcon = null;
            notificationTimestamp = null;
            notificationTypeText = null;
            readIndicator = null;
        }

        public void bind(NotificationItem notification) {
            // Set title and message
            if (notificationTitle != null) {
                String titleText = notification.getTypeIcon() + " " + notification.getTitle();
                if (!notification.isRead()) {
                    titleText = "🔴 " + titleText; // Red dot for unread
                }
                notificationTitle.setText(titleText);
            }
            
            if (notificationMessage != null) {
                String messageText = notification.getMessage() + "\n" + 
                                   notification.getTypeDisplayName() + " • " + notification.getTimestamp();
                notificationMessage.setText(messageText);
            }

            // Set click listener
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onNotificationClick(notification);
                }
            });

            // Set background based on read status
            if (!notification.isRead()) {
                itemView.setBackgroundColor(0x10000000); // Light grey for unread
            } else {
                itemView.setBackgroundColor(0x00000000); // Transparent for read
            }

            // When proper layout is available, implement these:
            /*
            if (notificationIcon != null) {
                // Set notification type icon
                switch (notification.getType()) {
                    case "order_update":
                        notificationIcon.setImageResource(R.drawable.ic_order);
                        break;
                    case "promotional":
                        notificationIcon.setImageResource(R.drawable.ic_offer);
                        break;
                    case "new_restaurant":
                        notificationIcon.setImageResource(R.drawable.ic_restaurant);
                        break;
                    default:
                        notificationIcon.setImageResource(R.drawable.ic_notification);
                        break;
                }
            }

            if (notificationTimestamp != null) {
                notificationTimestamp.setText(notification.getTimestamp());
            }

            if (notificationTypeText != null) {
                notificationTypeText.setText(notification.getTypeDisplayName());
                notificationTypeText.setTextColor(notification.getTypeColor());
            }

            if (readIndicator != null) {
                readIndicator.setVisibility(notification.isRead() ? View.GONE : View.VISIBLE);
            }

            if (notificationCard != null) {
                notificationCard.setCardElevation(notification.isRead() ? 2f : 6f);
                notificationCard.setAlpha(notification.isRead() ? 0.8f : 1.0f);
            }
            */
        }
    }
}
