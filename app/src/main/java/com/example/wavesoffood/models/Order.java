package com.example.wavesoffood.models;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Order {
    public enum OrderStatus {
        PLACED, CONFIRMED, PREPARING, OUT_FOR_DELIVERY, DELIVERED, CANCELLED
    }

    private String orderId;
    private String userId;
    private String restaurantId;
    private String restaurantName;
    private List<OrderItem> items;
    private double subtotal;
    private double deliveryFee;
    private double taxes;
    private double discount;
    private double totalAmount;
    private OrderStatus status;
    private String deliveryAddress;
    private String paymentMethod;
    private long orderTime;
    private long estimatedDeliveryTime;
    private long actualDeliveryTime;
    private String specialInstructions;
    private String deliveryPersonName;
    private String deliveryPersonPhone;
    private double restaurantRating;
    private String orderNotes;

    // Constructors
    public Order() {}

    public Order(String userId, String restaurantId, String restaurantName) {
        this.userId = userId;
        this.restaurantId = restaurantId;
        this.restaurantName = restaurantName;
        this.orderTime = System.currentTimeMillis();
        this.status = OrderStatus.PLACED;
    }

    // Getters and Setters
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getRestaurantId() { return restaurantId; }
    public void setRestaurantId(String restaurantId) { this.restaurantId = restaurantId; }

    public String getRestaurantName() { return restaurantName; }
    public void setRestaurantName(String restaurantName) { this.restaurantName = restaurantName; }

    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }

    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }

    public double getDeliveryFee() { return deliveryFee; }
    public void setDeliveryFee(double deliveryFee) { this.deliveryFee = deliveryFee; }

    public double getTaxes() { return taxes; }
    public void setTaxes(double taxes) { this.taxes = taxes; }

    public double getDiscount() { return discount; }
    public void setDiscount(double discount) { this.discount = discount; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }

    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public long getOrderTime() { return orderTime; }
    public void setOrderTime(long orderTime) { this.orderTime = orderTime; }

    public long getEstimatedDeliveryTime() { return estimatedDeliveryTime; }
    public void setEstimatedDeliveryTime(long estimatedDeliveryTime) { this.estimatedDeliveryTime = estimatedDeliveryTime; }

    public long getActualDeliveryTime() { return actualDeliveryTime; }
    public void setActualDeliveryTime(long actualDeliveryTime) { this.actualDeliveryTime = actualDeliveryTime; }

    public String getSpecialInstructions() { return specialInstructions; }
    public void setSpecialInstructions(String specialInstructions) { this.specialInstructions = specialInstructions; }

    public String getDeliveryPersonName() { return deliveryPersonName; }
    public void setDeliveryPersonName(String deliveryPersonName) { this.deliveryPersonName = deliveryPersonName; }

    public String getDeliveryPersonPhone() { return deliveryPersonPhone; }
    public void setDeliveryPersonPhone(String deliveryPersonPhone) { this.deliveryPersonPhone = deliveryPersonPhone; }

    public double getRestaurantRating() { return restaurantRating; }
    public void setRestaurantRating(double restaurantRating) { this.restaurantRating = restaurantRating; }

    public String getOrderNotes() { return orderNotes; }
    public void setOrderNotes(String orderNotes) { this.orderNotes = orderNotes; }

    // Helper methods
    public void calculateTotalAmount() {
        this.totalAmount = subtotal + deliveryFee + taxes - discount;
    }

    public String getFormattedTotalAmount() {
        return "₹" + String.format("%.2f", totalAmount);
    }

    public String getStatusText() {
        switch (status) {
            case PLACED: return "Order Placed";
            case CONFIRMED: return "Order Confirmed";
            case PREPARING: return "Preparing Your Food";
            case OUT_FOR_DELIVERY: return "Out for Delivery";
            case DELIVERED: return "Delivered";
            case CANCELLED: return "Cancelled";
            default: return "Unknown Status";
        }
    }

    public boolean canBeCancelled() {
        return status == OrderStatus.PLACED || status == OrderStatus.CONFIRMED;
    }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("orderId", orderId);
        map.put("userId", userId);
        map.put("restaurantId", restaurantId);
        map.put("restaurantName", restaurantName);
        map.put("items", items);
        map.put("subtotal", subtotal);
        map.put("deliveryFee", deliveryFee);
        map.put("taxes", taxes);
        map.put("discount", discount);
        map.put("totalAmount", totalAmount);
        map.put("status", status.name());
        map.put("deliveryAddress", deliveryAddress);
        map.put("paymentMethod", paymentMethod);
        map.put("orderTime", orderTime);
        map.put("estimatedDeliveryTime", estimatedDeliveryTime);
        map.put("actualDeliveryTime", actualDeliveryTime);
        map.put("specialInstructions", specialInstructions);
        map.put("deliveryPersonName", deliveryPersonName);
        map.put("deliveryPersonPhone", deliveryPersonPhone);
        map.put("restaurantRating", restaurantRating);
        map.put("orderNotes", orderNotes);
        return map;
    }
}
